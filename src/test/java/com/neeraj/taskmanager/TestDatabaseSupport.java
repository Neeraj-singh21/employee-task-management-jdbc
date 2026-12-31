// Author: Neeraj Singh

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseConfig;
import com.neeraj.taskmanager.config.DatabaseConnection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Helper for tests. Spins up a fresh H2 in-memory database in MySQL mode
 * and runs the real sql/schema.sql script so tests do not require a live MySQL server.
 */
public final class TestDatabaseSupport {

    private TestDatabaseSupport() {
    }

    public static DatabaseConnection createFreshH2Database(String uniqueDbName) {
        String url = "jdbc:h2:mem:" + uniqueDbName + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        DatabaseConfig config = new DatabaseConfig(url, "sa", "");
        DatabaseConnection databaseConnection = new DatabaseConnection(config);
        executeSqlFile(databaseConnection, Path.of("sql/schema.sql"));
        return databaseConnection;
    }

    public static void executeSqlFile(DatabaseConnection databaseConnection, Path sqlFilePath) {
        String sqlContent;
        try {
            sqlContent = Files.readString(sqlFilePath);
        } catch (IOException exception) {
            throw new RuntimeException("Could not read SQL file: " + sqlFilePath, exception);
        }

        // Strip single-line '--' comments before splitting on semicolons
        StringBuilder cleanedSql = new StringBuilder();
        for (String line : sqlContent.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            cleanedSql.append(line).append('\n');
        }

        String[] statements = cleanedSql.toString().split(";");
        try (Connection connection = databaseConnection.openConnection();
             Statement statement = connection.createStatement()) {
            for (String rawStatement : statements) {
                String sql = rawStatement.trim();
                if (!sql.isEmpty()) {
                    statement.execute(sql);
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed executing SQL file (" + sqlFilePath + "): " + exception.getMessage(), exception);
        }
    }
}
