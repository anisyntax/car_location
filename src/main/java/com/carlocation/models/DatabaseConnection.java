package com.carlocation.models;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:carlocation.db";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        return connection;
    }

    public static void initializeDatabase() {
        String createCars = """
            CREATE TABLE IF NOT EXISTS cars (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                brand       TEXT    NOT NULL,
                model       TEXT    NOT NULL,
                year        INTEGER,
                plate       TEXT    UNIQUE NOT NULL,
                daily_rate  REAL    DEFAULT 0,
                image_path  TEXT,
                status      TEXT    DEFAULT 'available'
            )
            """;
        String createRentals = """
            CREATE TABLE IF NOT EXISTS rentals (
                id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                car_id              INTEGER NOT NULL,
                client_cin          TEXT    NOT NULL,
                permis_id           TEXT    NOT NULL,
                payment_method      TEXT    NOT NULL,
                start_date          TEXT    NOT NULL,
                end_date            TEXT    NOT NULL,
                actual_return_date  TEXT,
                FOREIGN KEY (car_id) REFERENCES cars(id)
            )
            """;
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createCars);
            stmt.execute(createRentals);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
