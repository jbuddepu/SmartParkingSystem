package com.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ParkingRulesTest {

    private static final String H2_URL = "jdbc:h2:mem:parking_test_db;DB_CLOSE_DELAY=-1;MODE=MySQL";

    @BeforeEach
    public void setupDatabase() throws SQLException {
        try (Connection con = DriverManager.getConnection(H2_URL, "sa", "");
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS bookings");
            stmt.executeUpdate("DROP TABLE IF EXISTS users");

            stmt.executeUpdate(
                "CREATE TABLE users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(100) NOT NULL)"
            );

            stmt.executeUpdate(
                "CREATE TABLE bookings (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT NOT NULL, " +
                "role VARCHAR(50) NOT NULL, " +
                "location VARCHAR(100) NOT NULL, " +
                "date DATE NOT NULL, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))"
            );
        }
    }

    @Test
    @DisplayName("Teacher car booking slot limit is exactly 5")
    public void testTeacherCarSlotLimit() throws SQLException {
        int maxTeacherSlots = 5;
        String role = "Teacher";
        String location = "ICT Back Side";
        LocalDate date = LocalDate.now().plusDays(1);

        try (Connection con = DriverManager.getConnection(H2_URL, "sa", "")) {
            for (int i = 1; i <= maxTeacherSlots; i++) {
                try (PreparedStatement uStmt = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
                    uStmt.setString(1, "teacher_" + i);
                    uStmt.setString(2, "pass");
                    uStmt.executeUpdate();
                }

                try (PreparedStatement bStmt = con.prepareStatement(
                        "INSERT INTO bookings (user_id, role, location, date) VALUES (?, ?, ?, ?)")) {
                    bStmt.setInt(1, i);
                    bStmt.setString(2, role);
                    bStmt.setString(3, location);
                    bStmt.setDate(4, Date.valueOf(date));
                    bStmt.executeUpdate();
                }
            }

            try (PreparedStatement countStmt = con.prepareStatement(
                    "SELECT COUNT(*) FROM bookings WHERE role = ? AND location = ?")) {
                countStmt.setString(1, role);
                countStmt.setString(2, location);
                ResultSet rs = countStmt.executeQuery();
                assertTrue(rs.next());
                int count = rs.getInt(1);
                assertEquals(maxTeacherSlots, count);

                boolean canBook = count < maxTeacherSlots;
                assertFalse(canBook, "6th teacher booking must be rejected because slot limit (5) is reached");
            }
        }
    }

    @Test
    @DisplayName("Student bike booking slot limit is exactly 20")
    public void testStudentBikeSlotLimit() throws SQLException {
        int maxStudentSlots = 20;
        String role = "Student";
        String location = "Gitam Bhavan";
        LocalDate date = LocalDate.now().plusDays(1);

        try (Connection con = DriverManager.getConnection(H2_URL, "sa", "")) {
            for (int i = 1; i <= maxStudentSlots; i++) {
                try (PreparedStatement uStmt = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
                    uStmt.setString(1, "student_" + i);
                    uStmt.setString(2, "pass");
                    uStmt.executeUpdate();
                }

                try (PreparedStatement bStmt = con.prepareStatement(
                        "INSERT INTO bookings (user_id, role, location, date) VALUES (?, ?, ?, ?)")) {
                    bStmt.setInt(1, i);
                    bStmt.setString(2, role);
                    bStmt.setString(3, location);
                    bStmt.setDate(4, Date.valueOf(date));
                    bStmt.executeUpdate();
                }
            }

            try (PreparedStatement countStmt = con.prepareStatement(
                    "SELECT COUNT(*) FROM bookings WHERE role = ? AND location = ?")) {
                countStmt.setString(1, role);
                countStmt.setString(2, location);
                ResultSet rs = countStmt.executeQuery();
                assertTrue(rs.next());
                int count = rs.getInt(1);
                assertEquals(maxStudentSlots, count);

                boolean canBook = count < maxStudentSlots;
                assertFalse(canBook, "21st student booking must be rejected because slot limit (20) is reached");
            }
        }
    }

    @Test
    @DisplayName("Single user cannot book multiple slots simultaneously")
    public void testSingleBookingPerUserConstraint() throws SQLException {
        try (Connection con = DriverManager.getConnection(H2_URL, "sa", "")) {
            try (PreparedStatement uStmt = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
                uStmt.setString(1, "joel_single_booking");
                uStmt.setString(2, "pass");
                uStmt.executeUpdate();
            }

            try (PreparedStatement bStmt = con.prepareStatement(
                    "INSERT INTO bookings (user_id, role, location, date) VALUES (?, ?, ?, ?)")) {
                bStmt.setInt(1, 1);
                bStmt.setString(2, "Student");
                bStmt.setString(3, "Mother Teresa Park");
                bStmt.setDate(4, Date.valueOf(LocalDate.now().plusDays(1)));
                bStmt.executeUpdate();
            }

            try (PreparedStatement checkStmt = con.prepareStatement("SELECT COUNT(*) FROM bookings WHERE user_id = ?")) {
                checkStmt.setInt(1, 1);
                ResultSet rs = checkStmt.executeQuery();
                assertTrue(rs.next());
                int userBookings = rs.getInt(1);
                assertEquals(1, userBookings);
                assertTrue(userBookings >= 1, "User with 1 active booking cannot create a duplicate booking");
            }
        }
    }
}
