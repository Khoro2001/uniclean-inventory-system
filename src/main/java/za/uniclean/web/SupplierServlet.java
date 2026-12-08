package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.util.Map;

/** /suppliers, /suppliers/edit, /suppliers/delete */
@WebServlet("/suppliers/*")
public class SupplierServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "" -> {
                req.setAttribute("suppliers", Sql.list("""
                    SELECT s.*, (SELECT COUNT(*) FROM materials m WHERE m.supplier_id = s.id) AS materials,
                           (SELECT MAX(received_at) FROM stock_receipts r WHERE r.supplier_id = s.id) AS last_delivery
                    FROM suppliers s ORDER BY s.name
                    """));
                view(req, resp, "suppliers", "Suppliers");
            }
            case "/edit" -> edit(req, resp);
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "/edit" -> submit(req, resp, () -> {
                Integer id = intParam(req, "id");
                String name = Validation.required(req.getParameter("name"), "Supplier name", 120);
                String contact = Validation.required(req.getParameter("contactPerson"), "Contact person", 100);
                String phone = Validation.phone(req.getParameter("phone"));
                String email = Validation.email(req.getParameter("email"), false);
                String address = Validation.optional(req.getParameter("address"), 500, "Address");
                if (id == null) {
                    Sql.update("INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?)", name, contact, phone, email, address);
                } else {
                    Sql.update("UPDATE suppliers SET name = ?, contact_person = ?, phone = ?, email = ?, address = ? WHERE id = ?", name, contact, phone, email, address, id);
                }
                flash(req, "ok", name + " saved.");
                redirect(req, resp, "/suppliers");
            }, () -> edit(req, resp));
            case "/delete" -> {
                // Materials keep their history; their supplier link is cleared by the foreign key.
                Sql.update("DELETE FROM suppliers WHERE id = ?", intParam(req, "id"));
                flash(req, "ok", "Supplier deleted.");
                redirect(req, resp, "/suppliers");
            }
            default -> notFound(resp);
        }
    }

    private void edit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = intParam(req, "id");
        if (req.getAttribute("form") == null && id != null) {
            Map<String, Object> s = Sql.one("SELECT * FROM suppliers WHERE id = ?", id);
            if (s == null) { notFound(resp); return; }
            req.setAttribute("form", s);
        }
        view(req, resp, "supplier-form", id == null ? "New supplier" : "Edit supplier");
    }
}
