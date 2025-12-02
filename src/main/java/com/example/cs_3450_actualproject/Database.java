package com.example.cs_3450_actualproject;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String DB_RESOURCE_NAME = "school.db";

    /**
     * Returns a JDBC connection to the bundled SQLite database.
     * The database file is in src/main/resources/com/example/cs_3450_actualproject/school.db
     */
    public static Connection getConnection() throws SQLException {
        try {
            URL dbUrl = Database.class.getResource(DB_RESOURCE_NAME);
            if (dbUrl == null) {
                throw new SQLException("Could not find database resource: " + DB_RESOURCE_NAME);
            }

            String dbPath = Paths.get(dbUrl.toURI()).toString();
            String jdbcUrl = "jdbc:sqlite:" + dbPath;

            return DriverManager.getConnection(jdbcUrl);
        } catch (URISyntaxException e) {
            throw new SQLException("Failed to resolve database path", e);
        }
    }
}
