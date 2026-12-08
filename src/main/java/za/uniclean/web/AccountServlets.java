package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import za.uniclean.dao.Sql;
import za.uniclean.util.Passwords;
import za.uniclean.util.Validation;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Sign in, register, sign out and change password. */
public final class AccountServlets {
    private AccountServlets() {}

    static void signIn(HttpServletRequest req, Map<String, Object> row) {
        // New session on sign-in, so an old session id cannot be reused (session fixation).
        req.getSession().invalidate();
        HttpSession s = req.getSession(true);
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", row.get("id"));
        user.put("username", row.get("username"));
        user.put("email", row.get("email"));
        user.put("role", row.get("role"));
        s.setAttribute("user", user);
        s.setMaxInactiveInterval(60 * 60);
    }

    static String safeNext(String next) {
        return next != null && next.startsWith("/") && !next.startsWith("//") ? next : "/dashboard";
    }

    @WebServlet("/login")
    public static class Login extends Page {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            if (user(req) != null) { redirect(req, resp, "/dashboard"); return; }
            view(req, resp, "login", "Sign in");
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            String login = req.getParameter("username") == null ? "" : req.getParameter("username").trim();
            Map<String, Object> row = Sql.one(
                "SELECT id, username, email, role, active, password_hash FROM users WHERE lower(username) = lower(?) OR lower(email) = lower(?)",
                login, login);
            if (row == null || !Passwords.matches(req.getParameter("password"), (String) row.get("passwordHash"))) {
                req.setAttribute("error", "Incorrect username or password.");
                req.setAttribute("form", form(req));
                view(req, resp, "login", "Sign in");
                return;
            }
            if (!(Boolean) row.get("active")) {
                req.setAttribute("error", "This account has been deactivated. Ask a supervisor to reactivate it.");
                view(req, resp, "login", "Sign in");
                return;
            }
            String next = safeNext(req.getParameter("next"));
            signIn(req, row);
            redirect(req, resp, next);
        }
    }

    @WebServlet("/register")
    public static class Register extends Page {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            view(req, resp, "register", "Create an account");
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            submit(req, resp, () -> {
                String username = Validation.required(req.getParameter("username"), "Username", 50);
                if (!username.matches("^[A-Za-z0-9._-]{3,50}$")) throw new Validation("Username must be 3 to 50 letters, numbers, dots, dashes or underscores.");
                String email = Validation.email(req.getParameter("email"), true);
                String password = req.getParameter("password");
                String problem = Passwords.problem(password);
                if (problem != null) throw new Validation(problem);
                if (!password.equals(req.getParameter("confirm"))) throw new Validation("The two passwords do not match.");
                if (Sql.one("SELECT id FROM users WHERE lower(username) = lower(?)", username) != null) throw new Validation("That username is taken.");
                if (Sql.one("SELECT id FROM users WHERE lower(email) = lower(?)", email) != null) throw new Validation("An account with that email already exists.");
                // New accounts are storekeepers. A supervisor can promote them on the Users page.
                Sql.update("INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, 'STOREKEEPER')",
                    username, email, Passwords.hash(password));
                signIn(req, Sql.one("SELECT id, username, email, role FROM users WHERE username = ?", username));
                flash(req, "ok", "Welcome, " + username + ". Your storekeeper account is ready.");
                redirect(req, resp, "/dashboard");
            }, () -> view(req, resp, "register", "Create an account"));
        }
    }

    @WebServlet("/logout")
    public static class Logout extends Page {
        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            req.getSession().invalidate();
            redirect(req, resp, "/login");
        }
    }

    @WebServlet("/account")
    public static class Account extends Page {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            view(req, resp, "account", "My account");
        }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            submit(req, resp, () -> {
                Map<String, Object> row = Sql.one("SELECT password_hash FROM users WHERE id = ?", userId(req));
                if (!Passwords.matches(req.getParameter("current"), (String) row.get("passwordHash"))) throw new Validation("Your current password is not correct.");
                String problem = Passwords.problem(req.getParameter("password"));
                if (problem != null) throw new Validation(problem);
                if (!req.getParameter("password").equals(req.getParameter("confirm"))) throw new Validation("The two new passwords do not match.");
                Sql.update("UPDATE users SET password_hash = ? WHERE id = ?", Passwords.hash(req.getParameter("password")), userId(req));
                flash(req, "ok", "Password changed.");
                redirect(req, resp, "/account");
            }, () -> view(req, resp, "account", "My account"));
        }
    }

    @WebServlet("/health")
    public static class Health extends Page {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("application/json");
            resp.getWriter().write("{\"status\":\"ok\",\"materials\":" + Sql.scalar("SELECT COUNT(*) FROM materials") + "}");
        }
    }
}
