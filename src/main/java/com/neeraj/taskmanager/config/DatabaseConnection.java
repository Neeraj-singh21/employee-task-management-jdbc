// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Ye class database ke saath JDBC Connection kholne aur safely band karne ka kaam karti hai.
 * Project 1 me jahan FileStorage class file kholti-band karti thi, Project 2 me
 * wahi bhoomika DatabaseConnection nibhati hai.
 *
 * Zaroori concept:
 * Hum har operation ke liye try-with-resources me Connection kholte aur band karte hain:
 *   try (Connection connection = databaseConnection.openConnection()) {
 *       ...
 *   }
 * Isse error aaye tab bhi Connection leak nahi hota aur apne aap close() ho jata hai.
 */
public class DatabaseConnection {

    private final DatabaseConfig config;

    public DatabaseConnection(DatabaseConfig config) {
        this.config = config;
        ensureJdbcDriverAvailable();
    }

    /**
     * Check karta hai ki configured URL ke liye sahi JDBC Driver classpath me maujood hai.
     * Agar MySQL URL hai to MySQL driver load karke turant beginner ko saaf message deta hai.
     */
    private void ensureJdbcDriverAvailable() {
        String url = config.getJdbcUrl().toLowerCase();
        if (url.startsWith("jdbc:mysql:")) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException exception) {
                throw new DatabaseException(
                        "MySQL JDBC Driver ('com.mysql.cj.jdbc.Driver') nahi mila!",
                        "pom.xml me 'mysql-connector-j' dependency check karo aur 'mvn clean package' dubara chalao.",
                        exception
                );
            }
        }
    }

    /**
     * Naya JDBC Connection kholta hai.
     * Calling code ko hamesha isey try-with-resources block me use karna chahiye.
     */
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUsername(),
                config.getPassword()
        );
    }

    /**
     * App start hote hi ek baar connection test karne ke liye method.
     * Agar DB band hai ya password galat hai, to menu dikhane se pehle hi saaf message mil jata hai.
     */
    public void testConnection() {
        try (Connection connection = openConnection()) {
            if (!connection.isValid(3)) {
                throw new DatabaseException(
                        "Database connection valid nahi hai.",
                        "Check karo ki MySQL server healthy hai aur port 3306 reachable hai."
                );
            }
        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Database connection test", exception);
        }
    }

    /**
     * Manual close helper - un rare jagahon ke liye jahan try-with-resources direct na lag sake.
     * Jaise rollback ya custom cleanup ke waqt.
     */
    public static void closeQuietly(AutoCloseable resource) {
        if (resource == null) {
            return;
        }
        try {
            resource.close();
        } catch (Exception ignored) {
            // Band karte waqt aane wali chhoti galti ko ignore karte hain taaki asli error na chhupe.
        }
    }

    public DatabaseConfig getConfig() {
        return config;
    }
}
