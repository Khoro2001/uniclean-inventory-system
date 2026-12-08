package za.uniclean;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.uniclean.dao.Inventory;
import za.uniclean.dao.Sql;
import za.uniclean.util.Db;
import za.uniclean.util.Validation;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The stock rules against a real PostgreSQL database (set DB_URL, DB_USER and DB_PASSWORD). */
class InventoryTest {
    static int material;
    static int cleaner;
    static int retired;

    @BeforeAll
    static void database() throws Exception {
        assumeTrue(System.getenv("DB_URL") != null, "DB_URL not set, skipping database tests");
        try (Connection c = Db.get()) {
            String schema = new String(InventoryTest.class.getResourceAsStream("/db/schema.sql").readAllBytes(), StandardCharsets.UTF_8);
            Sql.script(c, schema);
        }
    }

    @BeforeEach
    void freshRows() {
        String tag = String.valueOf(System.nanoTime());
        Sql.update("INSERT INTO materials (name, unit, quantity_available, reorder_level) VALUES (?, 'bottle', 5, 2)", "Test bleach " + tag);
        material = (Integer) Sql.one("SELECT id FROM materials WHERE name = ?", "Test bleach " + tag).get("id");
        Sql.update("INSERT INTO cleaners (employee_no, first_name, last_name, department) VALUES (?, 'Test', 'Cleaner', 'Lab')", "T" + tag.substring(tag.length() - 9));
        cleaner = (Integer) Sql.one("SELECT id FROM cleaners WHERE employee_no = ?", "T" + tag.substring(tag.length() - 9)).get("id");
        Sql.update("INSERT INTO cleaners (employee_no, first_name, last_name, department, active) VALUES (?, 'Old', 'Cleaner', 'Lab', false)", "R" + tag.substring(tag.length() - 9));
        retired = (Integer) Sql.one("SELECT id FROM cleaners WHERE employee_no = ?", "R" + tag.substring(tag.length() - 9)).get("id");
    }

    long stock() {
        return Sql.scalar("SELECT quantity_available FROM materials WHERE id = ?", material);
    }

    @Test
    void issuingDeductsStockAndRecordsTheIssue() {
        assertEquals(3, Inventory.issue(material, cleaner, 2, null, "test"));
        assertEquals(3, stock());
        assertEquals(1, Sql.scalar("SELECT COUNT(*) FROM issuances WHERE material_id = ?", material));
    }

    @Test
    void cannotIssueMoreThanIsInStock() {
        Validation e = assertThrows(Inventory.InsufficientStockException.class, () -> Inventory.issue(material, cleaner, 6, null, null));
        assertTrue(e.getMessage().startsWith("Only 5 bottles"), e.getMessage());
        assertEquals(5, stock(), "nothing changes when an issue is refused");
        assertEquals(0, Sql.scalar("SELECT COUNT(*) FROM issuances WHERE material_id = ?", material));
    }

    @Test
    void rejectsZeroQuantitiesAndInactiveCleaners() {
        assertThrows(Validation.class, () -> Inventory.issue(material, cleaner, 0, null, null));
        assertThrows(Validation.class, () -> Inventory.issue(material, retired, 1, null, null));
        assertEquals(5, stock());
    }

    @Test
    void receivingAddsStockAndRecordsTheDelivery() {
        Inventory.receive(material, 10, null, "GRN-1", null);
        assertEquals(15, stock());
        assertEquals(1, Sql.scalar("SELECT COUNT(*) FROM stock_receipts WHERE material_id = ?", material));
    }

    @Test
    void parallelIssuesNeverOversell() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 12; i++) tasks.add(() -> {
            try {
                Inventory.issue(material, cleaner, 1, null, null);
                return true;
            } catch (Inventory.InsufficientStockException e) {
                return false;
            }
        });
        int ok = 0;
        for (Future<Boolean> f : pool.invokeAll(tasks)) if (f.get()) ok++;
        pool.shutdown();
        assertEquals(5, ok, "exactly the 5 items in stock are issued");
        assertEquals(0, stock());
    }
}
