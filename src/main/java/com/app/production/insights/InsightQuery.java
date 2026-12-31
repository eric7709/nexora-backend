package com.app.production.insights;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Runs the assistant's own SQL. What it can see is decided by the database login, so this login
 * must be the restricted one from insights-reader.sql, never the app's own.
 */
@Component
public class InsightQuery {
    private static final int MAX_ROWS = 200;

    @Value("${INSIGHTS_DB_URL:}")
    private String url;

    @Value("${INSIGHTS_DB_USER:}")
    private String user;

    @Value("${INSIGHTS_DB_PASSWORD:}")
    private String password;

    /** The tables and columns the restricted login is allowed to read. */
    public Map<String, Object> describe() {
        return run("select table_name, string_agg(column_name || ' ' || data_type, ', ') as columns "
            + "from information_schema.columns where table_schema = 'public' group by table_name");
    }

    public Map<String, Object> run(String sql) {
        if (url.isBlank() || user.isBlank()) return Map.of("error", "Database questions are not set up yet.");
        String query = sql == null ? "" : sql.strip().replaceAll(";+$", "");
        if (!query.matches("(?is)^(select|with)\\b.*") || query.contains(";")) {
            return Map.of("error", "Only a single SELECT statement is allowed.");
        }
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setReadOnly(true);
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.setQueryTimeout(10);
                statement.setMaxRows(MAX_ROWS + 1);
                try (ResultSet result = statement.executeQuery(query)) {
                    List<Map<String, Object>> rows = new ArrayList<>();
                    int columns = result.getMetaData().getColumnCount();
                    while (result.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columns; i++) {
                            Object value = result.getObject(i);
                            row.put(result.getMetaData().getColumnLabel(i),
                                value == null || value instanceof Number || value instanceof Boolean
                                    ? value : value.toString());
                        }
                        rows.add(row);
                    }
                    boolean cut = rows.size() > MAX_ROWS;
                    return Map.of("rows", cut ? rows.subList(0, MAX_ROWS) : rows, "cutOff", cut);
                }
            } finally {
                connection.rollback();
            }
        } catch (SQLException e) {
            // Sent back to the model so it can correct its query.
            return Map.of("error", String.valueOf(e.getMessage()));
        }
    }
}
