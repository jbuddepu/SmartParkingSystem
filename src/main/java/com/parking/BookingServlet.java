
package com.parking;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class BookingServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (int) session.getAttribute("user_id");
        String role = (String) session.getAttribute("role");
        String location = request.getParameter("location");
        LocalDate selectedDate = LocalDate.now().plusDays(1);

        if (!BookingRules.isEligibleLocationForRole(role, location)) {
            response.sendRedirect("dashboard.jsp?error=Invalid location for role " + role);
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement userCountStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM bookings WHERE user_id = ?");
            userCountStmt.setInt(1, userId);
            ResultSet userRs = userCountStmt.executeQuery();
            userRs.next();
            int userCount = userRs.getInt(1);
            if (!BookingRules.canUserBook(userCount)) {
                con.close();
                response.sendRedirect("dashboard.jsp?error=You already booked a slot");
                return;
            }

            PreparedStatement countStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM bookings WHERE role = ? AND location = ?");
            countStmt.setString(1, role);
            countStmt.setString(2, location);
            ResultSet rs = countStmt.executeQuery();
            rs.next();
            int currentCount = rs.getInt(1);

            if (!BookingRules.canBookSlot(role, currentCount)) {
                con.close();
                response.sendRedirect("dashboard.jsp?error=No slots available for this location");
                return;
            }

            PreparedStatement insertStmt = con.prepareStatement(
                "INSERT INTO bookings (user_id, role, location, date) VALUES (?, ?, ?, ?)");
            insertStmt.setInt(1, userId);
            insertStmt.setString(2, role);
            insertStmt.setString(3, location);
            insertStmt.setDate(4, Date.valueOf(selectedDate));
            insertStmt.executeUpdate();
            con.close();

            response.sendRedirect("dashboard.jsp?success=Slot booked successfully");

        } catch (Exception e) {
            response.sendRedirect("dashboard.jsp?error=Something went wrong");
        }
    }
}
