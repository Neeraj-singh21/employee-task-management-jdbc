// Author: Neeraj Singh

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place for opening, validating, and safely closing JDBC connections.
 * Callers should open connections inside a try-with-resources block so they
 * always close properly even when an exception occurs.
 */
public class DatabaseConnection {

    private final DatabaseConfig config;

    public DatabaseConnection(DatabaseConfig config) {
        this.config = config;
        ensureJdbcDriverAvailable();
    }

    /**
     * Checks that the MySQL driver is on the classpath when a MySQL URL is configured.
     * Skips this check for H2 URLs used in automated tests.
     */
    private void ensureJdbcDriverAvailable() {
        String url = config.getJdbcUrl().toLowerCase();
        if (url.startsWith("jdbc:mysql:")) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException exception) {
                throw new DatabaseException(
                        "MySQL JDBC driver ('com.mysql.cj.jdbc.Driver') not found.",
                        "Verify mysql-connector-j in pom.xml and rebuild with 'mvn clean package'.",
                        exception
                );
            }
        }
    }

    /**
     * Opens a new JDBC connection. Always wrap calls in try-with-resources.
     */
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUsername(),
                config.getPassword()
        );
    }

    /**
     * Runs a quick connectivity check at startup so configuration issues
     * fail fast with a clear message before the menu appears.
     */
    public void testConnection() {
        try (Connection connection = openConnection()) {
            if (!connection.isValid(3)) {
                throw new DatabaseException(
                        "Database connection check failed.",
                        "Verify that the MySQL server is healthy and reachable on port 3306."
                );
            }
        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Database connection test", exception);
        }
    }

    /**
     * Closes a JDBC resource without masking an earlier exception (handy in finally blocks).
     */
    public static void closeQuietly(AutoCloseable resource) {
        if (resource == null) {
            return;
        }
        try {
            resource.close();
        } catch (Exception ignored) {
            // Ignore close failures so the primary error is preserved.
        }
    }

    public DatabaseConfig getConfig() {
        return config;
    }
}
