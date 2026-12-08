package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Shared helpers for the page servlets. */
public abstract class Page extends HttpServlet {

    @FunctionalInterface
    protected interface Action {
        void run() throws IOException, ServletException;
    }

    @SuppressWarnings("unchecked")
    protected static Map<String, Object> user(HttpServletRequest req) {
        return (Map<String, Object>) req.getSession().getAttribute("user");
    }

    protected static Integer userId(HttpServletRequest req) {
        Map<String, Object> u = user(req);
        return u == null ? null : (Integer) u.get("id");
    }

    protected static boolean supervisor(HttpServletRequest req) {
        Map<String, Object> u = user(req);
        return u != null && "SUPERVISOR".equals(u.get("role"));
    }

    protected static void view(HttpServletRequest req, HttpServletResponse resp, String name, String title)
            throws ServletException, IOException {
        req.setAttribute("title", title);
        Object flash = req.getSession().getAttribute("flash");
        if (flash != null) {
            req.setAttribute("flash", flash);
            req.getSession().removeAttribute("flash");
        }
        req.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(req, resp);
    }

    protected static void flash(HttpServletRequest req, String kind, String message) {
        req.getSession().setAttribute("flash", Map.of("kind", kind, "message", message));
    }

    protected static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected static String path(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null || p.equals("/") ? "" : p;
    }

    protected static Integer intParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try {
            return Integer.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Form values as a map, so a form can be shown again with what the user typed. */
    protected static Map<String, Object> form(HttpServletRequest req) {
        Map<String, Object> m = new LinkedHashMap<>();
        req.getParameterMap().forEach((k, v) -> m.put(k, v.length == 1 ? v[0] : v));
        return m;
    }

    /**
     * Runs a form submission. Rule-breaking input shows the form again with the message;
     * success follows the action's own redirect.
     */
    protected static void submit(HttpServletRequest req, HttpServletResponse resp, Action action, Action showFormAgain)
            throws IOException, ServletException {
        try {
            action.run();
        } catch (Validation | Sql.DataException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", form(req));
            showFormAgain.run();
        }
    }

    protected static void notFound(HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "That page or record does not exist.");
    }
}
