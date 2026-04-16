package com.parking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = getEnvOrDefault(
        "SP_DB_URL",
        "jdbc:mysql://localhost:3306/parking_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    );
    private static final String USER = getEnvOrDefault("SP_DB_USER", "root");
    private static final String PASSWORD = getEnvOrDefault("SP_DB_PASSWORD", "root");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found");
        }

        SQLException lastError = null;
        for (String[] candidate : new String[][] {
                {URL, USER, PASSWORD},
                {URL, "Admin-id", "Admin123-password"},
                {URL, "root", "root"},
                {URL, "root", ""}
        }) {
            try {
                return DriverManager.getConnection(candidate[0], candidate[1], candidate[2]);
            } catch (SQLException e) {
                lastError = e;
            }
        }

        throw lastError != null ? lastError : new SQLException("Unable to connect to MySQL");
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
