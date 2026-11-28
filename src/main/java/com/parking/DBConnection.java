
package com.parking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = getEnvOrDefault(
        "SP_DB_URL",
        "jdbc:mysql://localhost:3306/parking_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    );
    private static final String USER = getEnvOrDefault("SP_DB_USER", "root");
    private static final String PASSWORD = getEnvOrDefault("SP_DB_PASSWORD", "root");

    public static Connection getConnection() throws SQLException {
        if (isH2Url(URL)) {
            loadH2Driver();
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            ensureSchema(con);
            return con;
        }

        loadMySqlDriver();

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

        throw lastError != null ? lastError : new SQLException("Unable to connect to database");
    }

    private static void loadMySqlDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                Class.forName("org.mariadb.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                throw new SQLException("MySQL or MariaDB driver not found");
            }
        }
    }

    private static void loadH2Driver() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("H2 driver not found");
        }
    }

    private static boolean isH2Url(String url) {
        return url != null && url.startsWith("jdbc:h2:");
    }

    private static void ensureSchema(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(100) NOT NULL)"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS bookings (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT NOT NULL, " +
                "role VARCHAR(50) NOT NULL, " +
                "location VARCHAR(100) NOT NULL, " +
                "date DATE NOT NULL, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))"
            );
        }
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
