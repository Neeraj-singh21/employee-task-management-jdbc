// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * Tests ke liye helper class.
 * Har test ko bilkul fresh H2 in-memory database (MySQL mode me) deti hai
 * aur wahi asli 'sql/schema.sql' file chalati hai jo production MySQL me chalti hai!
 *
 * Iska faayda: bina MySQL install ya start kiye saare JUnit 5 tests tez aur reliable chalte hain.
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
            throw new RuntimeException("Test SQL file padh nahi paye: " + sqlFilePath, exception);
        }

        // Single-line '--' comments hata kar ';' par split karte hain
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
            throw new RuntimeException("Test SQL execute karte waqt error (" + sqlFilePath + "): " + exception.getMessage(), exception);
        }
    }
}
