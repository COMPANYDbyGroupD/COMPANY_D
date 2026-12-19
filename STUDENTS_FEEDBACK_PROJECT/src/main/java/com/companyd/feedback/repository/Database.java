package com.companyd.feedback.repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens JDBC connections and creates the tables.
 * The URL, user and password come from config.properties, so the same code works
 * with H2 (demo) and MySQL.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class Database {

    private final String url;
    private final String username;
    private final String password;

    public Database(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /** A new connection. Always close it (use try-with-resources). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** Creates any missing tables from db/schema.sql. */
    public void createTables() {
        runScript("/db/schema.sql");
    }

    /** True when there are no staff users yet (first run). */
    public boolean isEmpty() {
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getInt(1) == 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not count users", e);
        }
    }

    /**
     * Runs an SQL file from the resources folder. Lines starting with -- are comments,
     * and every statement ends with a semicolon.
     */
    public void runScript(String resourceName) {
        String sql = readResource(resourceName);
        String[] statements = sql.split(";");
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            for (String statement : statements) {
                if (!statement.trim().isEmpty()) {
                    st.execute(statement.trim());
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not run " + resourceName + ": " + e.getMessage(), e);
        }
    }

    /** Reads a text file from the classpath and drops the comment lines. */
    private String readResource(String resourceName) {
        InputStream in = Database.class.getResourceAsStream(resourceName);
        if (in == null) {
            throw new IllegalStateException("Missing file " + resourceName);
        }
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().startsWith("--")) {
                    text.append(line).append('\n');
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resourceName, e);
        }
        return text.toString();
    }
}
