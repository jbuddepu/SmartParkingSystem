package com.parking;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class CancelBookingServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (int) session.getAttribute("user_id");
        int bookingId = Integer.parseInt(request.getParameter("booking_id"));

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement stmt = con.prepareStatement(
                "DELETE FROM bookings WHERE id = ? AND user_id = ?");
            stmt.setInt(1, bookingId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            con.close();

            response.sendRedirect("viewBooking.jsp?success=Booking cancelled successfully");

        } catch (Exception e) {
            response.sendRedirect("viewBooking.jsp?error=Something went wrong");
        }
    }
}
