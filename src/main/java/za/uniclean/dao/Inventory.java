package za.uniclean.dao;

import za.uniclean.util.Db;
import za.uniclean.util.Validation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The stock rules. Issuing and receiving run in one transaction each, and the material row is
 * locked first, so two storekeepers issuing the last items at the same moment cannot both succeed.
 */
public final class Inventory {
    private Inventory() {}

    public static class InsufficientStockException extends Validation {
        public InsufficientStockException(String material, int available, String unit, int requested) {
            super("Only " + available + " " + unit + (available == 1 ? "" : "s") + " of " + material
                + " in stock; you tried to issue " + requested + ".");
        }
    }

    /** Issues stock to a cleaner and returns the stock left afterwards. */
    public static int issue(int materialId, int cleanerId, int quantity, Integer userId, String notes) {
        if (quantity <= 0) throw new Validation("Quantity must be at least 1.");
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                String name;
                String unit;
                int available;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT name, unit, quantity_available FROM materials WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, materialId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new Validation("That material no longer exists.");
                        name = rs.getString(1);
                        unit = rs.getString(2);
                        available = rs.getInt(3);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT active FROM cleaners WHERE id = ?")) {
                    ps.setInt(1, cleanerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new Validation("That cleaner no longer exists.");
                        if (!rs.getBoolean(1)) throw new Validation("That cleaner is inactive and cannot receive stock.");
                    }
                }
                if (quantity > available) throw new InsufficientStockException(name, available, unit, quantity);

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE materials SET quantity_available = quantity_available - ?, updated_at = now() WHERE id = ?")) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, materialId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO issuances (material_id, cleaner_id, quantity, issued_by, notes) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, materialId);
                    ps.setInt(2, cleanerId);
                    ps.setInt(3, quantity);
                    ps.setObject(4, userId);
                    ps.setString(5, notes);
                    ps.executeUpdate();
                }
                c.commit();
                return available - quantity;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new Sql.DataException(e);
        }
    }

    /** Books a delivery into stock. */
    public static void receive(int materialId, int quantity, Integer supplierId, String reference, Integer userId) {
        if (quantity <= 0) throw new Validation("Quantity must be at least 1.");
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE materials SET quantity_available = quantity_available + ?, updated_at = now() WHERE id = ?")) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, materialId);
                    if (ps.executeUpdate() == 0) throw new Validation("That material no longer exists.");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO stock_receipts (material_id, supplier_id, quantity, received_by, reference) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, materialId);
                    ps.setObject(2, supplierId);
                    ps.setInt(3, quantity);
                    ps.setObject(4, userId);
                    ps.setString(5, reference);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new Sql.DataException(e);
        }
    }
}
