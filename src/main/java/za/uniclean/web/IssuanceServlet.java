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

/** /issuances (recent list) and /issuances/new (issue stock to a cleaner). */
@WebServlet("/issuances/*")
public class IssuanceServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "" -> {
                req.setAttribute("issuances", Sql.list("""
                    SELECT i.id, i.issued_at, i.quantity, i.notes, m.name AS material, m.unit,
                           c.first_name || ' ' || c.last_name AS cleaner, c.department, u.username AS issued_by
                    FROM issuances i JOIN materials m ON m.id = i.material_id JOIN cleaners c ON c.id = i.cleaner_id
                    LEFT JOIN users u ON u.id = i.issued_by
                    ORDER BY i.issued_at DESC LIMIT 50
                    """));
                view(req, resp, "issuances", "Issuances");
            }
            case "/new" -> form(req, resp);
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/new".equals(path(req))) { notFound(resp); return; }
        submit(req, resp, () -> {
            Integer materialId = intParam(req, "materialId");
            Integer cleanerId = intParam(req, "cleanerId");
            if (materialId == null) throw new Validation("Choose a material.");
            if (cleanerId == null) throw new Validation("Choose a cleaner.");
            int qty = Validation.whole(req.getParameter("quantity"), "Quantity", 1);
            String notes = Validation.optional(req.getParameter("notes"), 255, "Notes");
            int left = Inventory.issue(materialId, cleanerId, qty, userId(req), notes);
            Map<String, Object> m = Sql.one("SELECT name, unit, reorder_level FROM materials WHERE id = ?", materialId);
            String msg = "Issued " + qty + " " + m.get("unit") + " of " + m.get("name") + ". " + left + " left in stock.";
            if (left <= (Integer) m.get("reorderLevel")) msg += " This is at or below the reorder level; order more.";
            flash(req, left <= (Integer) m.get("reorderLevel") ? "warn" : "ok", msg);
            redirect(req, resp, "/issuances/new");
        }, () -> form(req, resp));
    }

    private void form(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("materials", Sql.list("SELECT id, name, unit, quantity_available, reorder_level FROM materials ORDER BY name"));
        req.setAttribute("cleaners", Sql.list("SELECT id, first_name || ' ' || last_name AS full_name, employee_no, department FROM cleaners WHERE active ORDER BY last_name, first_name"));
        if (req.getAttribute("form") == null && req.getParameter("materialId") != null) req.setAttribute("form", form(req));
        view(req, resp, "issue", "Issue stock");
    }
}
