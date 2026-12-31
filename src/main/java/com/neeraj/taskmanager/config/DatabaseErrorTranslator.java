// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.sql.SQLException;

/**
 * Ye class database ki technical SQLException ko beginner ke samajhne layak
 * simple Hinglish message aur pehle check karne wale step me badalti hai.
 *
 * Kyun alag class banayi:
 * Single Responsibility Principle - error samajhne ka logic ek hi jagah rahe
 * taaki har repository me duplicate if-else na likhna pade.
 */
public final class DatabaseErrorTranslator {

    private DatabaseErrorTranslator() {
        // Utility class hai, iska object banane ki zaroorat nahi.
    }

    /**
     * SQLException ke SQLState, vendor error code aur message ke base par
     * sabse zyada aane wali database galtiyon ko pakadta hai.
     */
    public static DatabaseException translate(String actionDescription, SQLException sqlException) {
        String sqlState = sqlException.getSQLState() == null ? "" : sqlException.getSQLState();
        int errorCode = sqlException.getErrorCode();
        String rawMessage = sqlException.getMessage() == null ? "" : sqlException.getMessage();
        String lowerMessage = rawMessage.toLowerCase();

        // 1. Driver nahi mila (No suitable driver / ClassNotFound)
        if ("08001".equals(sqlState) && lowerMessage.contains("no suitable driver")) {
            return new DatabaseException(
                    actionDescription + " fail hua: JDBC Driver nahi mila.",
                    "Check karo ki pom.xml me mysql-connector-j dependency hai aur Maven se project build kiya gaya hai (mvn clean package).",
                    sqlException
            );
        }

        // 2. Database server band hai ya network/port galat hai
        if (sqlState.startsWith("08")
                || lowerMessage.contains("communications link failure")
                || lowerMessage.contains("connection refused")
                || lowerMessage.contains("could not connect")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Database server se connection nahi ban paya.",
                    "Pehle check karo ki MySQL chal raha hai ya nahi ('docker compose ps' ya local MySQL service). Saath hi database.properties me port 3306 aur URL check karo.",
                    sqlException
            );
        }

        // 3. Username ya password galat hai (MySQL error 1045)
        if (errorCode == 1045 || "28000".equals(sqlState) || lowerMessage.contains("access denied")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Database username ya password galat hai.",
                    "database.properties file kholo aur db.username / db.password ko docker-compose.yml ya apne local MySQL user se match karo.",
                    sqlException
            );
        }

        // 4. Database exist nahi karta (MySQL error 1049)
        if (errorCode == 1049 || lowerMessage.contains("unknown database")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Database nahi mila.",
                    "Check karo ki 'task_manager_db' database bana hai ya nahi (CREATE DATABASE task_manager_db;) aur db.url me naam sahi likha hai.",
                    sqlException
            );
        }

        // 5. Table nahi bana hai (MySQL error 1146, H2 error 42102/42104)
        if (errorCode == 1146
                || "42S02".equals(sqlState)
                || lowerMessage.contains("doesn't exist")
                || lowerMessage.contains("table") && lowerMessage.contains("not found")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Zaroori table database me nahi mila.",
                    "sql/schema.sql file database par chalao taaki 'employees' aur 'tasks' tables ban jayein. (Docker users: 'docker compose down -v' phir 'docker compose up -d'.) ",
                    sqlException
            );
        }

        // 6. Duplicate unique value (jaise same email dobara save karna - MySQL 1062, SQLState 23000/23505)
        if (errorCode == 1062
                || "23505".equals(sqlState)
                || lowerMessage.contains("duplicate entry")
                || lowerMessage.contains("unique index or primary key violation")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Ye value pehle se database me maujood hai (duplicate email).",
                    "Ek email sirf ek employee ka ho sakta hai. Dusra unique email use karo.",
                    sqlException
            );
        }

        // 7. Foreign key error (jaise task hote hue employee delete karna, ya galat employee_id - MySQL 1451/1452)
        if (errorCode == 1451
                || errorCode == 1452
                || "23503".equals(sqlState)
                || "23506".equals(sqlState)
                || lowerMessage.contains("foreign key constraint")) {
            return new DatabaseException(
                    actionDescription + " fail hua: Foreign Key rule ne ye kaam rok diya.",
                    "Ya to aap galat employee ID de rahe ho, ya jis employee ko delete kar rahe ho uske naam par abhi tasks maujood hain. Pehle tasks transfer karo.",
                    sqlException
            );
        }

        // 8. Koi bhi doosri unexpected SQL galti
        return new DatabaseException(
                actionDescription + " fail hua: Database me ek unexpected error aaya (Code: " + errorCode + ", State: " + sqlState + ").",
                "Technical detail: " + rawMessage + " — MASTERCLASS.md ka Chapter 9 dekho.",
                sqlException
        );
    }
}
