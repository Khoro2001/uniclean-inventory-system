package za.uniclean.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import za.uniclean.dao.Sql;

import java.io.IOException;

/** Supervisors manage accounts: change roles and deactivate or reactivate users. */
@WebServlet("/users/*")
public class UserServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("users", Sql.list("""
            SELECT u.id, u.username, u.email, u.role, u.active, u.created_at,
                   (SELECT COUNT(*) FROM issuances i WHERE i.issued_by = u.id) AS issues
            FROM users u ORDER BY u.active DESC, u.role DESC, u.username
            """));
        view(req, resp, "users", "Users");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = intParam(req, "id");
        if (id != null && id.equals(userId(req))) {
            flash(req, "error", "You cannot change your own role or deactivate yourself.");
        } else if ("/role".equals(path(req))) {
            String role = "SUPERVISOR".equals(req.getParameter("role")) ? "SUPERVISOR" : "STOREKEEPER";
            Sql.update("UPDATE users SET role = ? WHERE id = ?", role, id);
            flash(req, "ok", "Role updated. It applies the next time that user signs in.");
        } else if ("/toggle".equals(path(req))) {
            Sql.update("UPDATE users SET active = NOT active WHERE id = ?", id);
            flash(req, "ok", "Account status updated.");
        }
        redirect(req, resp, "/users");
    }
}
