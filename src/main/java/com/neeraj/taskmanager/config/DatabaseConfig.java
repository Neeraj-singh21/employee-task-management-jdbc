// Author: Neeraj Singh

package com.neeraj.taskmanager.config;

import com.neeraj.taskmanager.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads JDBC URL, username, and password from database.properties.
 * Keeping credentials outside Java source code avoids hardcoding secrets
 * and lets you switch environments without recompiling.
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

    public static DatabaseConfig loadFromDefaultFile() {
        return loadFromFile(Path.of(DEFAULT_CONFIG_FILE));
    }

    public static DatabaseConfig loadFromFile(Path configPath) {
        if (!Files.exists(configPath)) {
            throw new DatabaseException(
                    "Config file '" + configPath.getFileName() + "' was not found.",
                    "Copy 'database.properties.example' to 'database.properties' and enter your MySQL username and password."
            );
        }

        Properties properties = new Properties();
        // try-with-resources ensures the stream closes even if loading fails
        try (InputStream inputStream = Files.newInputStream(configPath)) {
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new DatabaseException(
                    "Could not read config file '" + configPath.getFileName() + "'.",
                    "Check file permissions and make sure no other program is locking the file.",
                    exception
            );
        }

        String url = requireProperty(properties, "db.url", configPath.getFileName().toString());
        String username = requireProperty(properties, "db.username", configPath.getFileName().toString());
        String password = properties.getProperty("db.password");

        if (password == null) {
            throw new DatabaseException(
                    "Config file is missing the 'db.password' key.",
                    "Add 'db.password=your_password' (or leave it blank for passwordless setups) in database.properties."
            );
        }

        return new DatabaseConfig(url, username, password);
    }

    private static String requireProperty(Properties properties, String key, String fileName) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new DatabaseException(
                    "Config file '" + fileName + "' is missing a value for '" + key + "'.",
                    "Check database.properties.example and fill in '" + key + "'."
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
