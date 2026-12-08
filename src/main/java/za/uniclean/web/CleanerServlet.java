package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.util.Map;

/** /cleaners, /cleaners/edit, /cleaners/toggle. Cleaners are deactivated rather than deleted, to keep history. */
@WebServlet("/cleaners/*")
public class CleanerServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "" -> {
                req.setAttribute("cleaners", Sql.list("""
                    SELECT c.*, c.first_name || ' ' || c.last_name AS full_name,
                           (SELECT COUNT(*) FROM issuances i WHERE i.cleaner_id = c.id AND i.issued_at >= now() - interval '30 days') AS issues_30d,
                           (SELECT MAX(issued_at) FROM issuances i WHERE i.cleaner_id = c.id) AS last_issue
                    FROM cleaners c ORDER BY c.active DESC, c.last_name, c.first_name
                    """));
                view(req, resp, "cleaners", "Cleaners");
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
                String no = Validation.required(req.getParameter("employeeNo"), "Employee number", 20).toUpperCase();
                String first = Validation.required(req.getParameter("firstName"), "First name", 100);
                String last = Validation.required(req.getParameter("lastName"), "Last name", 100);
                String phone = Validation.phone(req.getParameter("phone"));
                String dept = Validation.required(req.getParameter("department"), "Department or building", 100);
                if (id == null) {
                    Sql.update("INSERT INTO cleaners (employee_no, first_name, last_name, phone, department) VALUES (?, ?, ?, ?, ?)", no, first, last, phone, dept);
                } else {
                    Sql.update("UPDATE cleaners SET employee_no = ?, first_name = ?, last_name = ?, phone = ?, department = ? WHERE id = ?", no, first, last, phone, dept, id);
                }
                flash(req, "ok", first + " " + last + " saved.");
                redirect(req, resp, "/cleaners");
            }, () -> edit(req, resp));
            case "/toggle" -> {
                Sql.update("UPDATE cleaners SET active = NOT active WHERE id = ?", intParam(req, "id"));
                flash(req, "ok", "Cleaner status updated.");
                redirect(req, resp, "/cleaners");
            }
            default -> notFound(resp);
        }
    }

    private void edit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = intParam(req, "id");
        if (req.getAttribute("form") == null && id != null) {
            Map<String, Object> c = Sql.one("SELECT * FROM cleaners WHERE id = ?", id);
            if (c == null) { notFound(resp); return; }
            req.setAttribute("form", c);
        }
        req.setAttribute("departments", Sql.list("SELECT DISTINCT department FROM cleaners ORDER BY department"));
        view(req, resp, "cleaner-form", id == null ? "New cleaner" : "Edit cleaner");
    }
}
