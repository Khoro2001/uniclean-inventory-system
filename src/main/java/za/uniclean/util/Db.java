package za.uniclean.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;

/** Pooled PostgreSQL connections. Settings come from environment variables. */
public final class Db {
    private static HikariDataSource pool;

    private Db() {}

    public static synchronized void start() {
        if (pool != null) return;
        HikariConfig cfg = new HikariConfig();
        String databaseUrl = System.getenv("DATABASE_URL"); // e.g. postgres://user:pass@host:5432/db (Render, Heroku)
        if (databaseUrl != null && !databaseUrl.isBlank()) {
            // postgres://user:pass@host[:port]/db[?params] or postgresql://... (Render, Heroku, Railway)
            URI u = URI.create(databaseUrl.trim());
            String userInfo = u.getRawUserInfo() == null ? "" : u.getRawUserInfo();
            String[] auth = userInfo.split(":", 2);
            int port = u.getPort() == -1 ? 5432 : u.getPort();
            String query = u.getRawQuery() == null ? "" : "?" + u.getRawQuery();
            cfg.setJdbcUrl("jdbc:postgresql://" + u.getHost() + ":" + port + u.getRawPath() + query);
            cfg.setUsername(decode(auth[0]));
            cfg.setPassword(auth.length > 1 ? decode(auth[1]) : "");
        } else {
            cfg.setJdbcUrl(env("DB_URL", "jdbc:postgresql://localhost:5432/uniclean"));
            cfg.setUsername(env("DB_USER", "postgres"));
            cfg.setPassword(env("DB_PASSWORD", "postgres"));
        }
        cfg.setMaximumPoolSize(Integer.parseInt(env("DB_POOL_SIZE", "10")));
        cfg.setDriverClassName("org.postgresql.Driver"); // Tomcat does not register drivers inside WEB-INF/lib on its own
        cfg.setPoolName("uniclean");
        cfg.setInitializationFailTimeout(-1); // create the pool even if the database is not up yet
        cfg.setConnectionTimeout(10_000);
        pool = new HikariDataSource(cfg);
    }

    public static Connection get() throws SQLException {
        if (pool == null) start();
        return pool.getConnection();
    }

    public static synchronized void stop() {
        if (pool != null) {
            pool.close();
            pool = null;
        }
    }

    private static String decode(String s) {
        return java.net.URLDecoder.decode(s, java.nio.charset.StandardCharsets.UTF_8);
    }

    static String env(String key, String fallback) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) v = System.getProperty(key);
        return v == null || v.isBlank() ? fallback : v;
    }
}
