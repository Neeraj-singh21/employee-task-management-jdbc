// Author: Neeraj Singh

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.sql.SQLException;

/**
 * Translates technical SQLExceptions into plain English messages and a
 * sensible first thing to check. Keeping this in one place avoids duplicating
 * SQLState and vendor error code checks across every repository.
 */
public final class DatabaseErrorTranslator {

    private DatabaseErrorTranslator() {
    }

    public static DatabaseException translate(String actionDescription, SQLException sqlException) {
        String sqlState = sqlException.getSQLState() == null ? "" : sqlException.getSQLState();
        int errorCode = sqlException.getErrorCode();
        String rawMessage = sqlException.getMessage() == null ? "" : sqlException.getMessage();
        String lowerMessage = rawMessage.toLowerCase();

        // Missing JDBC driver
        if ("08001".equals(sqlState) && lowerMessage.contains("no suitable driver")) {
            return new DatabaseException(
                    actionDescription + " failed: JDBC driver not found.",
                    "Make sure mysql-connector-j is in pom.xml and rebuild with 'mvn clean package'.",
                    sqlException
            );
        }

        // Database server unreachable or wrong port
        if (sqlState.startsWith("08")
                || lowerMessage.contains("communications link failure")
                || lowerMessage.contains("connection refused")
                || lowerMessage.contains("could not connect")) {
            return new DatabaseException(
                    actionDescription + " failed: could not connect to the database server.",
                    "Check whether MySQL is running ('docker compose ps' or your local MySQL service) and verify port 3306 in database.properties.",
                    sqlException
            );
        }

        // Bad username or password (MySQL 1045)
        if (errorCode == 1045 || "28000".equals(sqlState) || lowerMessage.contains("access denied")) {
            return new DatabaseException(
                    actionDescription + " failed: invalid database username or password.",
                    "Verify db.username and db.password in database.properties against docker-compose.yml or your local MySQL user.",
                    sqlException
            );
        }

        // Database does not exist (MySQL 1049)
        if (errorCode == 1049 || lowerMessage.contains("unknown database")) {
            return new DatabaseException(
                    actionDescription + " failed: database not found.",
                    "Create the database (CREATE DATABASE task_manager_db;) and verify the database name in db.url.",
                    sqlException
            );
        }

        // Table missing (MySQL 1146, H2 42102/42104)
        if (errorCode == 1146
                || "42S02".equals(sqlState)
                || lowerMessage.contains("doesn't exist")
                || lowerMessage.contains("table") && lowerMessage.contains("not found")) {
            return new DatabaseException(
                    actionDescription + " failed: required table is missing in the database.",
                    "Run sql/schema.sql to create the 'employees' and 'tasks' tables. (Docker users: 'docker compose down -v' then 'docker compose up -d'.)",
                    sqlException
            );
        }

        // Duplicate unique value (MySQL 1062, SQLState 23505)
        if (errorCode == 1062
                || "23505".equals(sqlState)
                || lowerMessage.contains("duplicate entry")
                || lowerMessage.contains("unique index or primary key violation")) {
            return new DatabaseException(
                    actionDescription + " failed: that value already exists (duplicate email).",
                    "Each employee must have a unique email address. Try a different email.",
                    sqlException
            );
        }

        // Foreign key violation (MySQL 1451 / 1452)
        if (errorCode == 1451
                || errorCode == 1452
                || "23503".equals(sqlState)
                || "23506".equals(sqlState)
                || lowerMessage.contains("foreign key constraint")) {
            return new DatabaseException(
                    actionDescription + " failed: blocked by a foreign key constraint.",
                    "Either the referenced employee ID does not exist, or the employee still has assigned tasks. Reassign tasks before deleting.",
                    sqlException
            );
        }

        // Fallback for unexpected SQL errors
        return new DatabaseException(
                actionDescription + " failed: unexpected database error (code: " + errorCode + ", state: " + sqlState + ").",
                "Details: " + rawMessage + " (see MASTERCLASS.md Chapter 9 for troubleshooting).",
                sqlException
        );
    }
}
