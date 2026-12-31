// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Ye class database.properties file se URL, username aur password padhti hai.
 *
 * Kyun banayi:
 * Password kabhi bhi Java code ke andar hardcode nahi karna chahiye.
 * Agar kal password ya server badle, to sirf database.properties edit karo -
 * Java code recompile karne ki bhi zaroorat nahi padegi.
 */
public class DatabaseConfig {

    private static final String DEFAULT_CONFIG_FILE = "database.properties";

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public DatabaseConfig(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    /**
     * Project root se database.properties load karta hai.
     * Agar file na mile ya koi zaroori key khaali ho, to saaf Hinglish error deta hai.
     */
    public static DatabaseConfig loadFromDefaultFile() {
        return loadFromFile(Path.of(DEFAULT_CONFIG_FILE));
    }

    public static DatabaseConfig loadFromFile(Path configPath) {
        if (!Files.exists(configPath)) {
            throw new DatabaseException(
                    "Config file '" + configPath.getFileName() + "' nahi mili!",
                    "Pehle 'database.properties.example' ko copy karke 'database.properties' banao aur usme apna MySQL username/password bharo."
            );
        }

        Properties properties = new Properties();
        // try-with-resources: file stream kaam khatam hote hi apne aap band ho jayega.
        try (InputStream inputStream = Files.newInputStream(configPath)) {
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new DatabaseException(
                    "Config file '" + configPath.getFileName() + "' padhne me dikkat aayi.",
                    "Check karo ki file readable hai aur koi dusra program use lock to nahi kar raha.",
                    exception
            );
        }

        String url = requireProperty(properties, "db.url", configPath.getFileName().toString());
        String username = requireProperty(properties, "db.username", configPath.getFileName().toString());
        String password = properties.getProperty("db.password");

        if (password == null) {
            throw new DatabaseException(
                    "Config file me 'db.password' key missing hai.",
                    "database.properties me 'db.password=apna_password' line add karo."
            );
        }

        return new DatabaseConfig(url, username, password);
    }

    private static String requireProperty(Properties properties, String key, String fileName) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new DatabaseException(
                    "Config file '" + fileName + "' me '" + key + "' khaali ya missing hai.",
                    "database.properties.example file dekho aur '" + key + "' ki sahi value bharo."
            );
        }
        return value.trim();
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
