package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;

import java.io.IOException;

@WebServlet(urlPatterns = {"/dashboard", ""})
public class DashboardServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("stats", Sql.one("""
            SELECT (SELECT COUNT(*) FROM materials) AS materials,
                   (SELECT COUNT(*) FROM materials WHERE quantity_available <= reorder_level) AS low_stock,
                   (SELECT COUNT(*) FROM materials WHERE quantity_available = 0) AS out_of_stock,
                   (SELECT COUNT(*) FROM cleaners WHERE active) AS cleaners,
                   (SELECT COUNT(*) FROM suppliers) AS suppliers,
                   (SELECT COUNT(*) FROM issuances WHERE issued_at >= date_trunc('month', now())) AS issues_this_month,
                   (SELECT COALESCE(SUM(quantity), 0) FROM issuances WHERE issued_at >= now() - interval '7 days') AS units_this_week
            """));
        req.setAttribute("lowStock", Sql.list("""
            SELECT m.id, m.name, m.unit, m.quantity_available, m.reorder_level, s.name AS supplier, s.phone AS supplier_phone
            FROM materials m LEFT JOIN suppliers s ON s.id = m.supplier_id
            WHERE m.quantity_available <= m.reorder_level
            ORDER BY m.quantity_available::float / GREATEST(m.reorder_level, 1), m.name
            """));
        req.setAttribute("recent", Sql.list("""
            SELECT i.issued_at, i.quantity, m.name AS material, m.unit, c.first_name || ' ' || c.last_name AS cleaner, c.department
            FROM issuances i JOIN materials m ON m.id = i.material_id JOIN cleaners c ON c.id = i.cleaner_id
            ORDER BY i.issued_at DESC LIMIT 8
            """));
        // Units issued per day for the last 14 days, for the small chart.
        req.setAttribute("daily", Sql.list("""
            SELECT to_char(d, 'DD Mon') AS day, COALESCE(SUM(i.quantity), 0) AS units
            FROM generate_series(current_date - 13, current_date, interval '1 day') AS d
            LEFT JOIN issuances i ON i.issued_at::date = d::date
            GROUP BY d ORDER BY d
            """));
        req.setAttribute("dailyMax", Math.max(1, Sql.scalar("""
            SELECT COALESCE(MAX(t), 0) FROM (SELECT SUM(quantity) AS t FROM issuances
            WHERE issued_at >= current_date - 13 GROUP BY issued_at::date) x
            """)));
        view(req, resp, "dashboard", "Dashboard");
    }
}
