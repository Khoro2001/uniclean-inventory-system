package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import za.uniclean.dao.Sql;
import za.uniclean.util.Csv;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Loads materials, suppliers or cleaners from a CSV file (for example exported from Excel).
 * Existing records are matched on their natural key and updated; new ones are added.
 * Every row is checked, and rows with problems are listed instead of stopping the whole file.
 */
@WebServlet("/import")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class ImportServlet extends Page {

    static final Map<String, String[]> COLUMNS = Map.of(
        "materials", new String[]{"name", "unit", "quantity_available", "reorder_level", "description", "supplier"},
        "suppliers", new String[]{"name", "contact_person", "phone", "email", "address"},
        "cleaners", new String[]{"employee_no", "first_name", "last_name", "department", "phone"});

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String template = req.getParameter("template");
        if (template != null && COLUMNS.containsKey(template)) {
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + template + "-template.csv\"");
            resp.getWriter().write(Csv.line((Object[]) COLUMNS.get(template)));
            resp.getWriter().write(switch (template) {
                case "materials" -> Csv.line("Floor polish 5 L", "bottle", 12, 4, "High-gloss, for vinyl floors", "CleanPro Distributors");
                case "suppliers" -> Csv.line("Sparkle Wholesale", "Zanele Mthembu", "010 555 0199", "orders@sparkle.example", "22 Main Rd, Midrand");
                default -> Csv.line("CL-2001", "Lindiwe", "Sithole", "Library", "071 555 0123");
            });
            return;
        }
        view(req, resp, "import", "Import data");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String kind = req.getParameter("kind");
        Part file = req.getPart("file");
        if (!COLUMNS.containsKey(kind) || file == null || file.getSize() == 0) {
            req.setAttribute("error", "Choose what you are importing and a CSV file.");
            view(req, resp, "import", "Import data");
            return;
        }
        String text = new String(file.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        List<Map<String, String>> records = Csv.records(text);
        List<String> problems = new ArrayList<>();
        int added = 0, updated = 0;
        for (int i = 0; i < records.size(); i++) {
            Map<String, String> r = records.get(i);
            try {
                boolean isNew = switch (kind) {
                    case "materials" -> material(r);
                    case "suppliers" -> supplier(r);
                    default -> cleaner(r);
                };
                if (isNew) added++; else updated++;
            } catch (Validation | Sql.DataException e) {
                problems.add("Row " + (i + 2) + ": " + e.getMessage());
            }
        }
        req.setAttribute("result", Map.of("kind", kind, "added", added, "updated", updated, "problems", problems, "rows", records.size()));
        view(req, resp, "import", "Import data");
    }

    private static boolean material(Map<String, String> r) {
        String name = Validation.required(r.get("name"), "name", 120);
        String unit = Validation.required(r.get("unit"), "unit", 30);
        int qty = Validation.whole(blankToZero(r.get("quantity_available")), "quantity_available", 0);
        int reorder = Validation.whole(blankToZero(r.get("reorder_level")), "reorder_level", 0);
        String description = Validation.optional(r.get("description"), 255, "description");
        Integer supplierId = null;
        String supplier = r.get("supplier");
        if (supplier != null && !supplier.isBlank()) {
            Map<String, Object> s = Sql.one("SELECT id FROM suppliers WHERE lower(name) = lower(?)", supplier.trim());
            if (s == null) throw new Validation("supplier \"" + supplier + "\" was not found; import suppliers first.");
            supplierId = (Integer) s.get("id");
        }
        Map<String, Object> existing = Sql.one("SELECT id FROM materials WHERE lower(name) = lower(?)", name);
        if (existing == null) {
            Sql.update("INSERT INTO materials (name, unit, quantity_available, reorder_level, description, supplier_id) VALUES (?, ?, ?, ?, ?, ?)",
                name, unit, qty, reorder, description, supplierId);
            return true;
        }
        // A stock count in the file replaces the system figure (a stock-take).
        Sql.update("UPDATE materials SET unit = ?, quantity_available = ?, reorder_level = ?, description = COALESCE(?, description), supplier_id = COALESCE(?, supplier_id), updated_at = now() WHERE id = ?",
            unit, qty, reorder, description, supplierId, existing.get("id"));
        return false;
    }

    private static boolean supplier(Map<String, String> r) {
        String name = Validation.required(r.get("name"), "name", 120);
        String contact = Validation.required(r.get("contact_person"), "contact_person", 100);
        String phone = Validation.phone(r.get("phone"));
        String email = Validation.email(r.get("email"), false);
        String address = Validation.optional(r.get("address"), 500, "address");
        Map<String, Object> existing = Sql.one("SELECT id FROM suppliers WHERE lower(name) = lower(?)", name);
        if (existing == null) {
            Sql.update("INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?)", name, contact, phone, email, address);
            return true;
        }
        Sql.update("UPDATE suppliers SET contact_person = ?, phone = ?, email = ?, address = ? WHERE id = ?", contact, phone, email, address, existing.get("id"));
        return false;
    }

    private static boolean cleaner(Map<String, String> r) {
        String no = Validation.required(r.get("employee_no"), "employee_no", 20).toUpperCase();
        String first = Validation.required(r.get("first_name"), "first_name", 100);
        String last = Validation.required(r.get("last_name"), "last_name", 100);
        String dept = Validation.required(r.get("department"), "department", 100);
        String phone = Validation.phone(r.get("phone"));
        Map<String, Object> existing = Sql.one("SELECT id FROM cleaners WHERE employee_no = ?", no);
        if (existing == null) {
            Sql.update("INSERT INTO cleaners (employee_no, first_name, last_name, department, phone) VALUES (?, ?, ?, ?, ?)", no, first, last, dept, phone);
            return true;
        }
        Sql.update("UPDATE cleaners SET first_name = ?, last_name = ?, department = ?, phone = ? WHERE id = ?", first, last, dept, phone, existing.get("id"));
        return false;
    }

    private static String blankToZero(String v) {
        return v == null || v.isBlank() ? "0" : v;
    }
}
