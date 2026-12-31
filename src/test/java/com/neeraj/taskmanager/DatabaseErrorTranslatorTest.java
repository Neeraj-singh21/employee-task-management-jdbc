// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseErrorTranslator;
import com.neeraj.taskmanager.exception.DatabaseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DatabaseErrorTranslator ke tests: verify karta hai ki beginner ko technical SQL errors
 * ki jagah simple Hinglish message aur pehla check karne wala tip mile.
 */
class DatabaseErrorTranslatorTest {

    @Test
    @DisplayName("1. Connection refused error ko Hinglish message me badalta hai")
    void shouldTranslateConnectionRefused() {
        SQLException raw = new SQLException("Communications link failure", "08S01", 0);
        DatabaseException translated = DatabaseErrorTranslator.translate("Database connect", raw);

        assertTrue(translated.getMessage().contains("connection nahi ban paya"));
        assertTrue(translated.getTroubleshootingTip().contains("MySQL"));
    }

    @Test
    @DisplayName("2. Galat password (1045) ko saaf Hinglish message me badalta hai")
    void shouldTranslateAccessDenied() {
        SQLException raw = new SQLException("Access denied for user 'task_user'@'localhost'", "28000", 1045);
        DatabaseException translated = DatabaseErrorTranslator.translate("Login", raw);

        assertTrue(translated.getMessage().contains("username ya password galat"));
        assertTrue(translated.getTroubleshootingTip().contains("database.properties"));
    }

    @Test
    @DisplayName("3. Table missing (1146) ko schema.sql tip ke saath badalta hai")
    void shouldTranslateMissingTable() {
        SQLException raw = new SQLException("Table 'task_manager_db.employees' doesn't exist", "42S02", 1146);
        DatabaseException translated = DatabaseErrorTranslator.translate("Employees laana", raw);

        assertTrue(translated.getMessage().contains("table database me nahi mila"));
        assertTrue(translated.getTroubleshootingTip().contains("schema.sql"));
    }
}
