package com.mycompany.oop.core.finals.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Purpose: Utility class that loads database credentials from {@code db.properties} or
 * environment variables and provides JDBC {@link Connection} instances.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private static credential fields and private {@code loadConfiguration()} helper
 *   prevent direct external access to raw credentials or loading logic.
 * - Abstraction: Hides property-file/environment-variable resolution and {@code DriverManager}
 *   setup behind a single {@code getConnection()} entry point.
 */
public class DatabaseConnection { // Utility class managing JDBC database connections

    private static String url; // [OOP: Encapsulation] Stores the JDBC connection URL privately
    private static String username; // [OOP: Encapsulation] Stores the database username privately
    private static String password; // [OOP: Encapsulation] Stores the database password privately

    static { // Static initializer block executed once when the class is loaded
        loadConfiguration(); // Loads database credentials on class initialization
    }

    private static void loadConfiguration() { // [OOP: Encapsulation] Private helper that loads DB settings from file or env vars
        Properties props = new Properties(); // Creates a Properties container for reading db.properties

        File propFile = new File("db.properties"); // References the optional local db.properties file
        if (propFile.exists()) { // Checks if db.properties exists in the working directory
            try (InputStream in = new FileInputStream(propFile)) { // Opens file stream with try-with-resources
                props.load(in); // Parses key-value pairs from db.properties
            } catch (Exception ignored) { // Ignores file-read errors and falls back to environment variables
            }
        }

        url = props.getProperty("db.url", System.getenv("OOP_DB_URL")); // Resolves JDBC URL from properties or OOP_DB_URL env var
        username = props.getProperty("db.user", System.getenv("OOP_DB_USER")); // Resolves DB user from properties or OOP_DB_USER env var
        password = props.getProperty("db.password", System.getenv("OOP_DB_PASSWORD")); // Resolves DB password from properties or OOP_DB_PASSWORD env var
    }

    public static Connection getConnection() throws SQLException { // [OOP: Abstraction] Provides an active JDBC Connection to callers
        if (url == null || username == null || password == null) { // Checks if any credential is still unset
            loadConfiguration(); // Retries loading configuration
        }

        if (url == null || username == null || password == null) { // Verifies all required credentials are present
            throw new IllegalStateException( // Throws an explicit error when credentials are missing
                "Database credentials are not configured. Please create a 'db.properties' file or set OOP_DB_URL, OOP_DB_USER, OOP_DB_PASSWORD." // Error message guiding configuration
            );
        }

        return DriverManager.getConnection(url, username, password); // Opens and returns a JDBC Connection
    }
}
