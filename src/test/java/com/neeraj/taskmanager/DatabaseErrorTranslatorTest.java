// Author: Neeraj Singh

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseErrorTranslator;
import com.neeraj.taskmanager.exception.DatabaseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that common SQLExceptions map to clear messages and actionable tips.
 */
class DatabaseErrorTranslatorTest {

    @Test
    @DisplayName("1. Translates connection refused into a clear message")
    void shouldTranslateConnectionRefused() {
        SQLException raw = new SQLException("Communications link failure", "08S01", 0);
        DatabaseException translated = DatabaseErrorTranslator.translate("Database connect", raw);

        assertTrue(translated.getMessage().contains("could not connect"));
        assertTrue(translated.getTroubleshootingTip().contains("MySQL"));
    }

    @Test
    @DisplayName("2. Translates bad credentials (1045) with a database.properties tip")
    void shouldTranslateAccessDenied() {
        SQLException raw = new SQLException("Access denied for user 'task_user'@'localhost'", "28000", 1045);
        DatabaseException translated = DatabaseErrorTranslator.translate("Login", raw);

        assertTrue(translated.getMessage().contains("invalid database username or password"));
        assertTrue(translated.getTroubleshootingTip().contains("database.properties"));
    }

    @Test
    @DisplayName("3. Translates missing table (1146) with a schema.sql tip")
    void shouldTranslateMissingTable() {
        SQLException raw = new SQLException("Table 'task_manager_db.employees' doesn't exist", "42S02", 1146);
        DatabaseException translated = DatabaseErrorTranslator.translate("Loading employees", raw);

        assertTrue(translated.getMessage().contains("required table is missing"));
        assertTrue(translated.getTroubleshootingTip().contains("schema.sql"));
    }
}
