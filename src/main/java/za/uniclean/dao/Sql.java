package za.uniclean.dao;

import za.uniclean.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thin JDBC helper. Every query is parameterised. Rows come back as maps keyed by camelCase
 * column names (issued_at → issuedAt), which JSP pages read directly as ${row.issuedAt}.
 */
public final class Sql {
    private Sql() {}

    public static List<Map<String, Object>> list(String sql, Object... params) {
        try (Connection c = Db.get()) {
            return list(c, sql, params);
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    public static List<Map<String, Object>> list(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = prepare(c, sql, params); ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            List<Map<String, Object>> rows = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    Object v = rs.getObject(i);
                    if (v instanceof java.sql.Timestamp ts) v = new When(ts.toInstant());
                    row.put(camel(md.getColumnLabel(i)), v);
                }
                rows.add(row);
            }
            return rows;
        }
    }

    public static Map<String, Object> one(String sql, Object... params) {
        List<Map<String, Object>> rows = list(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static int update(String sql, Object... params) {
        try (Connection c = Db.get(); PreparedStatement ps = prepare(c, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    public static long scalar(String sql, Object... params) {
        Map<String, Object> row = one(sql, params);
        if (row == null) return 0;
        Object v = row.values().iterator().next();
        return v == null ? 0 : ((Number) v).longValue();
    }

    static PreparedStatement prepare(Connection c, String sql, Object... params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }

    /** Runs a script file of ;-separated statements (comments allowed). */
    public static void script(Connection c, String text) throws SQLException {
        StringBuilder clean = new StringBuilder();
        for (String line : text.split("\n")) {
            String t = line.strip();
            if (!t.startsWith("--")) clean.append(line).append('\n');
        }
        try (Statement st = c.createStatement()) {
            for (String stmt : clean.toString().split(";")) {
                if (!stmt.isBlank()) st.execute(stmt);
            }
        }
    }

    static String camel(String column) {
        StringBuilder sb = new StringBuilder();
        boolean up = false;
        for (char ch : column.toCharArray()) {
            if (ch == '_') { up = true; continue; }
            sb.append(up ? Character.toUpperCase(ch) : ch);
            up = false;
        }
        return sb.toString();
    }

    /** Database errors, translated into messages a user can act on where possible. */
    public static class DataException extends RuntimeException {
        public DataException(SQLException e) {
            super(friendly(e), e);
        }

        static String friendly(SQLException e) {
            String state = e.getSQLState() == null ? "" : e.getSQLState();
            return switch (state) {
                case "23505" -> "That value is already in use. " + detail(e);
                case "23503" -> "This record is still referenced by other records, so it cannot be removed.";
                case "23514" -> "That value is not allowed (for example, stock cannot go below zero).";
                default -> "The database could not complete the request.";
            };
        }

        private static String detail(SQLException e) {
            String m = e.getMessage();
            int i = m == null ? -1 : m.indexOf("Key (");
            if (i < 0) return "";
            String k = m.substring(i + 5);
            int j = k.indexOf(')');
            return j > 0 ? "(" + k.substring(0, j).replace('_', ' ') + ")" : "";
        }
    }
}
