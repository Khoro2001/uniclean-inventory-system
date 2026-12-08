package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Inventory;
import za.uniclean.dao.Sql;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.util.Map;

/** /materials, /materials/edit, /materials/receive, /materials/delete */
@WebServlet("/materials/*")
public class MaterialServlet extends Page {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "" -> list(req, resp);
            case "/edit" -> edit(req, resp);
            case "/receive" -> receiveForm(req, resp);
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "/edit" -> submit(req, resp, () -> save(req, resp), () -> edit(req, resp));
            case "/receive" -> submit(req, resp, () -> receive(req, resp), () -> receiveForm(req, resp));
            case "/delete" -> {
                try {
                    Sql.update("DELETE FROM stock_receipts WHERE material_id = ? AND NOT EXISTS (SELECT 1 FROM issuances WHERE material_id = ?)",
                        intParam(req, "id"), intParam(req, "id"));
                    Sql.update("DELETE FROM materials WHERE id = ?", intParam(req, "id"));
                    flash(req, "ok", "Material deleted.");
                } catch (Sql.DataException e) {
                    flash(req, "error", "This material has issuance history, so it cannot be deleted. Its records are kept for the reports.");
                }
                redirect(req, resp, "/materials");
            }
            default -> notFound(resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        boolean lowOnly = "low".equals(req.getParameter("status"));
        req.setAttribute("materials", Sql.list("""
            SELECT m.*, s.name AS supplier,
                   (SELECT COALESCE(SUM(quantity), 0) FROM issuances i WHERE i.material_id = m.id AND i.issued_at >= now() - interval '30 days') AS used_30d
            FROM materials m LEFT JOIN suppliers s ON s.id = m.supplier_id
            WHERE (? = '' OR m.name ILIKE '%' || ? || '%' OR m.description ILIKE '%' || ? || '%')
              AND (NOT ? OR m.quantity_available <= m.reorder_level)
            ORDER BY m.name
            """, q, q, q, lowOnly));
        view(req, resp, "materials", "Materials");
    }

    private void edit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = intParam(req, "id");
        if (req.getAttribute("form") == null && id != null) {
            Map<String, Object> m = Sql.one("SELECT * FROM materials WHERE id = ?", id);
            if (m == null) { notFound(resp); return; }
            req.setAttribute("form", m);
        }
        req.setAttribute("suppliers", Sql.list("SELECT id, name FROM suppliers ORDER BY name"));
        view(req, resp, "material-form", id == null ? "New material" : "Edit material");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = intParam(req, "id");
        String name = Validation.required(req.getParameter("name"), "Name", 120);
        String description = Validation.optional(req.getParameter("description"), 255, "Description");
        String unit = Validation.required(req.getParameter("unit"), "Unit", 30);
        int reorder = Validation.whole(req.getParameter("reorderLevel"), "Reorder level", 0);
        Integer supplierId = intParam(req, "supplierId");
        if (id == null) {
            int opening = Validation.whole(req.getParameter("quantityAvailable"), "Opening stock", 0);
            Sql.update("INSERT INTO materials (name, description, unit, quantity_available, reorder_level, supplier_id) VALUES (?, ?, ?, ?, ?, ?)",
                name, description, unit, opening, reorder, supplierId);
            flash(req, "ok", name + " added.");
        } else {
            // Stock only changes through issuing and receiving, so it is not edited here.
            Sql.update("UPDATE materials SET name = ?, description = ?, unit = ?, reorder_level = ?, supplier_id = ?, updated_at = now() WHERE id = ?",
                name, description, unit, reorder, supplierId, id);
            flash(req, "ok", name + " updated.");
        }
        redirect(req, resp, "/materials");
    }

    private void receiveForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, Object> m = Sql.one("SELECT * FROM materials WHERE id = ?", intParam(req, "id"));
        if (m == null) { notFound(resp); return; }
        req.setAttribute("material", m);
        req.setAttribute("suppliers", Sql.list("SELECT id, name FROM suppliers ORDER BY name"));
        req.setAttribute("receipts", Sql.list("""
            SELECT r.received_at, r.quantity, r.reference, s.name AS supplier, u.username AS received_by
            FROM stock_receipts r LEFT JOIN suppliers s ON s.id = r.supplier_id LEFT JOIN users u ON u.id = r.received_by
            WHERE r.material_id = ? ORDER BY r.received_at DESC LIMIT 10
            """, m.get("id")));
        view(req, resp, "receive", "Receive stock");
    }

    private void receive(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Validation.whole(req.getParameter("id"), "Material", 1);
        int qty = Validation.whole(req.getParameter("quantity"), "Quantity", 1);
        Inventory.receive(id, qty, intParam(req, "supplierId"), Validation.optional(req.getParameter("reference"), 60, "Reference"), userId(req));
        flash(req, "ok", qty + " received into stock.");
        redirect(req, resp, "/materials");
    }
}
