package com.dictionary.dataaccess;

import java.io.InputStream;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private DBConnection() {}

    private static Path getDbPath() {
        return Paths.get(System.getProperty("user.home"), "DictionaryApp", "dictionary.db");
    }

    private static void ensureDbExists() throws SQLException {
        try {
            Path dbPath = getDbPath();
            Files.createDirectories(dbPath.getParent());

            if (Files.exists(dbPath)) return;

            try (InputStream in = DBConnection.class.getResourceAsStream("/db/dictionary.db")) {
                if (in == null)
                    throw new SQLException("Bundled DB not found: /db/dictionary.db");

                Files.copy(in, dbPath, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (Exception e) {
            throw new SQLException("Failed to initialize SQLite DB", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        ensureDbExists();
        String url = "jdbc:sqlite:" + getDbPath().toString();
        return DriverManager.getConnection(url); // new connection each time
    }
}