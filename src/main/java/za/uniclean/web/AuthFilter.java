package za.uniclean.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/** Sign-in check, role check, CSRF check and security headers for every request. */
@WebFilter("/*")
public class AuthFilter extends HttpFilter {
    private static final List<String> PUBLIC = List.of("/login", "/register", "/assets/", "/health");
    private static final List<String> SUPERVISOR_ONLY = List.of(
        "/users", "/reports/history", "/reports/usage", "/materials/delete", "/suppliers/delete");
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "same-origin");

        String path = req.getRequestURI().substring(req.getContextPath().length());
        HttpSession session = req.getSession();
        if (session.getAttribute("csrf") == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            session.setAttribute("csrf", HexFormat.of().formatHex(b));
        }

        if ("POST".equals(req.getMethod()) && !session.getAttribute("csrf").equals(req.getParameter("_csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Your form expired. Go back, reload the page and try again.");
            return;
        }

        if (PUBLIC.stream().anyMatch(path::startsWith)) {
            chain.doFilter(req, resp);
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) session.getAttribute("user");
        if (user == null) {
            String next = path.equals("/") ? "" : "?next=" + URLEncoder.encode(path, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login" + next);
            return;
        }
        if (SUPERVISOR_ONLY.stream().anyMatch(path::startsWith) && !"SUPERVISOR".equals(user.get("role"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only supervisors can open this page.");
            return;
        }
        chain.doFilter(req, resp);
    }
}
