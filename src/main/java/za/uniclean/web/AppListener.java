package za.uniclean.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import za.uniclean.dao.Sql;
import za.uniclean.util.Db;
import za.uniclean.util.Passwords;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** On start-up: open the connection pool, create the tables, and load sample data into an empty database. */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        Db.start();
        try (Connection c = waitForDatabase()) {
            Sql.script(c, resource("/db/schema.sql"));
            boolean empty;
            try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM users")) {
                rs.next();
                empty = rs.getLong(1) == 0;
            }
            if (empty) {
                // Users are created here so their passwords are hashed by the application.
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)")) {
                    String[][] users = {
                        {"supervisor", "supervisor@uniclean.example", "Supervisor123", "SUPERVISOR"},
                        {"storekeeper", "storekeeper@uniclean.example", "Storekeeper123", "STOREKEEPER"}
                    };
                    for (String[] u : users) {
                        ps.setString(1, u[0]);
                        ps.setString(2, u[1]);
                        ps.setString(3, Passwords.hash(u[2]));
                        ps.setString(4, u[3]);
                        ps.executeUpdate();
                    }
                }
                if (!"false".equalsIgnoreCase(System.getenv("SEED_SAMPLE_DATA"))) Sql.script(c, resource("/db/seed.sql"));
                event.getServletContext().log("UniClean: created the database and sample data");
            }
        } catch (Exception e) {
            System.err.println("UniClean could not prepare the database: " + e);
            throw new IllegalStateException("UniClean could not prepare the database: " + e.getMessage(), e);
        }
    }

    /** A hosted database can still be starting when the app starts, so keep trying for up to two minutes. */
    private static Connection waitForDatabase() throws java.sql.SQLException, InterruptedException {
        long giveUpAt = System.currentTimeMillis() + 120_000;
        while (true) {
            try {
                return Db.get();
            } catch (java.sql.SQLException e) {
                if (System.currentTimeMillis() > giveUpAt) throw e;
                System.out.println("Waiting for the database: " + e.getMessage());
                Thread.sleep(5_000);
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Db.stop();
    }

    private static String resource(String path) throws IOException {
        try (InputStream in = AppListener.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Missing " + path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
