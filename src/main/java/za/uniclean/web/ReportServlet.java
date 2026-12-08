package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;
import za.uniclean.util.Csv;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * /reports/inventory, /reports/low-stock, /reports/history, /reports/usage.
 * Add ?format=csv to download any report as a spreadsheet.
 */
@WebServlet("/reports/*")
public class ReportServlet extends Page {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String type = path(req).isEmpty() ? "/inventory" : path(req);
        LocalDate to = date(req.getParameter("to"), LocalDate.now());
        LocalDate from = date(req.getParameter("from"), to.minusDays(29));
        if (from.isAfter(to)) { LocalDate t = from; from = to; to = t; }
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        boolean csv = "csv".equals(req.getParameter("format"));

        switch (type) {
            case "/inventory", "/low-stock" -> {
                boolean low = type.equals("/low-stock");
                List<Map<String, Object>> rows = Sql.list("""
                    SELECT m.name, m.unit, m.quantity_available, m.reorder_level, s.name AS supplier, s.phone AS supplier_phone,
                           CASE WHEN m.quantity_available = 0 THEN 'Out of stock'
                                WHEN m.quantity_available <= m.reorder_level THEN 'Reorder'
                                ELSE 'OK' END AS status,
                           GREATEST(m.reorder_level * 2 - m.quantity_available, 0) AS suggested_order,
                           (SELECT COALESCE(SUM(quantity), 0) FROM issuances i WHERE i.material_id = m.id AND i.issued_at >= now() - interval '30 days') AS used_30d
                    FROM materials m LEFT JOIN suppliers s ON s.id = m.supplier_id
                    WHERE (NOT ? OR m.quantity_available <= m.reorder_level)
                    ORDER BY CASE WHEN m.quantity_available = 0 THEN 0 WHEN m.quantity_available <= m.reorder_level THEN 1 ELSE 2 END, m.name
                    """, low);
                if (csv) {
                    download(resp, low ? "low-stock" : "inventory", rows,
                        new String[]{"Material", "Unit", "In stock", "Reorder level", "Status", "Suggested order", "Used (30 days)", "Supplier", "Supplier phone"},
                        new String[]{"name", "unit", "quantityAvailable", "reorderLevel", "status", "suggestedOrder", "used30d", "supplier", "supplierPhone"});
                    return;
                }
                req.setAttribute("rows", rows);
                req.setAttribute("report", low ? "low-stock" : "inventory");
                view(req, resp, "report-stock", low ? "Low-stock report" : "Inventory report");
            }
            case "/history" -> {
                Integer cleanerId = intParam(req, "cleanerId");
                Integer materialId = intParam(req, "materialId");
                String dept = req.getParameter("department") == null ? "" : req.getParameter("department");
                List<Map<String, Object>> rows = Sql.list("""
                    SELECT i.issued_at, m.name AS material, i.quantity, m.unit, c.first_name || ' ' || c.last_name AS cleaner,
                           c.employee_no, c.department, u.username AS issued_by, i.notes
                    FROM issuances i JOIN materials m ON m.id = i.material_id JOIN cleaners c ON c.id = i.cleaner_id
                    LEFT JOIN users u ON u.id = i.issued_by
                    WHERE i.issued_at >= ?::date AND i.issued_at < ?::date + 1
                      AND (?::int IS NULL OR c.id = ?::int) AND (?::int IS NULL OR m.id = ?::int) AND (? = '' OR c.department = ?)
                    ORDER BY i.issued_at DESC
                    """, from.toString(), to.toString(), cleanerId, cleanerId, materialId, materialId, dept, dept);
                if (csv) {
                    download(resp, "issuance-history", rows,
                        new String[]{"Date", "Material", "Quantity", "Unit", "Cleaner", "Employee no", "Department", "Issued by", "Notes"},
                        new String[]{"issuedAt", "material", "quantity", "unit", "cleaner", "employeeNo", "department", "issuedBy", "notes"});
                    return;
                }
                req.setAttribute("rows", rows);
                req.setAttribute("totalUnits", rows.stream().mapToLong(r -> ((Number) r.get("quantity")).longValue()).sum());
                req.setAttribute("cleaners", Sql.list("SELECT id, first_name || ' ' || last_name AS full_name FROM cleaners ORDER BY last_name"));
                req.setAttribute("materials", Sql.list("SELECT id, name FROM materials ORDER BY name"));
                req.setAttribute("departments", Sql.list("SELECT DISTINCT department FROM cleaners ORDER BY department"));
                view(req, resp, "report-history", "Issuance history");
            }
            case "/usage" -> {
                List<Map<String, Object>> byMaterial = Sql.list("""
                    SELECT m.name AS material, m.unit, COUNT(i.id) AS issues, COALESCE(SUM(i.quantity), 0) AS units,
                           ROUND(COALESCE(SUM(i.quantity), 0)::numeric / GREATEST(?::date - ?::date + 1, 1) * 30, 1) AS per_30_days,
                           m.quantity_available
                    FROM materials m
                    LEFT JOIN issuances i ON i.material_id = m.id AND i.issued_at >= ?::date AND i.issued_at < ?::date + 1
                    GROUP BY m.id ORDER BY units DESC, m.name
                    """, to.toString(), from.toString(), from.toString(), to.toString());
                List<Map<String, Object>> byDepartment = Sql.list("""
                    SELECT c.department, COUNT(i.id) AS issues, SUM(i.quantity) AS units, COUNT(DISTINCT c.id) AS cleaners
                    FROM issuances i JOIN cleaners c ON c.id = i.cleaner_id
                    WHERE i.issued_at >= ?::date AND i.issued_at < ?::date + 1
                    GROUP BY c.department ORDER BY units DESC
                    """, from.toString(), to.toString());
                if (csv) {
                    download(resp, "material-usage", byMaterial,
                        new String[]{"Material", "Unit", "Times issued", "Units issued", "Units per 30 days", "In stock now"},
                        new String[]{"material", "unit", "issues", "units", "per30Days", "quantityAvailable"});
                    return;
                }
                long max = byMaterial.stream().mapToLong(r -> ((Number) r.get("units")).longValue()).max().orElse(1);
                req.setAttribute("byMaterial", byMaterial);
                req.setAttribute("byDepartment", byDepartment);
                req.setAttribute("maxUnits", Math.max(1, max));
                view(req, resp, "report-usage", "Material usage report");
            }
            default -> notFound(resp);
        }
    }

    private static LocalDate date(String v, LocalDate fallback) {
        try {
            return v == null || v.isBlank() ? fallback : LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            return fallback;
        }
    }

    private static void download(HttpServletResponse resp, String name, List<Map<String, Object>> rows, String[] headers, String[] keys)
            throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"uniclean-" + name + "-" + LocalDate.now() + ".csv\"");
        PrintWriter w = resp.getWriter();
        w.write('﻿'); // lets Excel open the file as UTF-8
        w.write(Csv.line((Object[]) headers));
        for (Map<String, Object> r : rows) {
            Object[] vals = new Object[keys.length];
            for (int i = 0; i < keys.length; i++) vals[i] = r.get(keys[i]);
            w.write(Csv.line(vals));
        }
    }
}
