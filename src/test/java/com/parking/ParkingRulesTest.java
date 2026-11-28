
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

    @Test
    @DisplayName("Unit Test: BookingRules domain logic correctly isolates business invariants")
    public void testBookingRulesDomainLogic() {
        // Teacher vehicle limit: 5
        assertEquals(5, BookingRules.getMaxSlotsForRole("Teacher"));
        assertTrue(BookingRules.canBookSlot("Teacher", 4));
        assertFalse(BookingRules.canBookSlot("Teacher", 5));
        assertFalse(BookingRules.canBookSlot("Teacher", 6));

        // Student vehicle limit: 20
        assertEquals(20, BookingRules.getMaxSlotsForRole("Student"));
        assertTrue(BookingRules.canBookSlot("Student", 19));
        assertFalse(BookingRules.canBookSlot("Student", 20));

        // Location role eligibility
        assertTrue(BookingRules.isEligibleLocationForRole("Teacher", "ICT Back Side"));
        assertFalse(BookingRules.isEligibleLocationForRole("Teacher", "Gitam Bhavan"));
        assertTrue(BookingRules.isEligibleLocationForRole("Student", "Gitam Bhavan"));
        assertTrue(BookingRules.isEligibleLocationForRole("Student", "Mother Teresa Park"));
        assertFalse(BookingRules.isEligibleLocationForRole("Student", "ICT Back Side"));

        // Single active booking limit per user
        assertTrue(BookingRules.canUserBook(0));
        assertFalse(BookingRules.canUserBook(1));
    }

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
    @DisplayName("Integration Test: Database slot quota enforcement for Teachers")
    public void testTeacherCarSlotLimitDatabase() throws SQLException {
        int maxTeacherSlots = BookingRules.MAX_TEACHER_CAR_SLOTS;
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

                boolean canBook = BookingRules.canBookSlot(role, count);
                assertFalse(canBook, "6th teacher booking must be rejected because slot limit (5) is reached");
            }
        }
    }
}
