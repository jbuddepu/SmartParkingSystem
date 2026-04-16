<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*, com.parking.DBConnection" %>
<%
    if (session.getAttribute("user_id") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    if (session.getAttribute("role") == null) {
        response.sendRedirect("role.jsp");
        return;
    }

    String role = (String) session.getAttribute("role");
    String username = (String) session.getAttribute("username");

    String[] locations;
    if (role.equals("Teacher")) {
        locations = new String[]{"ICT Back Side"};
    } else {
        locations = new String[]{"Mother Teresa Park"};
    }

    int maxSlots = 25;
    int maxBookings;
    if (role.equals("Teacher")) {
        maxBookings = 5;
    } else {
        maxBookings = 20;
    }

    int totalBooked = 0;
    Integer userBookingId = null;
    String userBookingLocation = null;
    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement stmt = con.prepareStatement(
            "SELECT COUNT(*) FROM bookings WHERE role = ?");
        stmt.setString(1, role);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            totalBooked = rs.getInt(1);
        }
        PreparedStatement userStmt = con.prepareStatement(
            "SELECT id, location FROM bookings WHERE user_id = ? LIMIT 1");
        userStmt.setInt(1, (int) session.getAttribute("user_id"));
        ResultSet userRs = userStmt.executeQuery();
        if (userRs.next()) {
            userBookingId = userRs.getInt("id");
            userBookingLocation = userRs.getString("location");
        }
        con.close();
    } catch (Exception e) {
        out.println("Database error: " + e.getMessage());
    }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Dashboard - Smart Parking System</title>
<style>
    body {
        font-family: Arial, sans-serif;
        background-color: #f1f7f2;
        margin: 0;
        padding: 0;
    }
    .header {
        background-color: #007366;
        color: white;
        padding: 14px 30px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .header h1 {
        margin: 0;
        font-size: 19px;
    }
    .header-right {
        font-size: 13px;
        color: #d7f2d8;
    }
    .header-right a {
        color: #d7f2d8;
        text-decoration: none;
        margin-left: 14px;
    }
    .header-right a:hover {
        text-decoration: underline;
    }
    .nav-bar {
        background-color: #e7f0e8;
        padding: 10px 30px;
        border-bottom: 1px solid #ccc;
        font-size: 14px;
    }
    .nav-bar a {
        color: #45a728;
        text-decoration: none;
        margin-right: 20px;
    }
    .nav-bar a:hover {
        text-decoration: underline;
    }
    .content {
        padding: 30px;
    }
    .role-tag {
        display: inline-block;
        background-color: #007366;
        color: white;
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
        margin-left: 8px;
        vertical-align: middle;
    }
    .page-title {
        font-size: 20px;
        color: #007366;
        margin-bottom: 22px;
    }
    .location-card {
        background-color: white;
        border: 1px solid #ccc;
        border-radius: 6px;
        padding: 22px 26px;
        margin-bottom: 22px;
        max-width: 480px;
    }
    .location-card h3 {
        margin-top: 0;
        color: #007366;
        font-size: 17px;
        margin-bottom: 12px;
    }
    .slot-info {
        font-size: 14px;
        color: #444;
        margin-bottom: 6px;
    }
    .slot-info span {
        font-weight: bold;
        color: #007366;
    }
    .slot-bar-bg {
        background-color: #dfeadf;
        border-radius: 4px;
        height: 12px;
        margin: 10px 0 16px 0;
        overflow: hidden;
    }
    .slot-bar-fill {
        height: 12px;
        border-radius: 4px;
        background-color: #007366;
    }
    .slot-bar-fill.full {
        background-color: #e74c3c;
    }
    .slot-bar-fill.near {
        background-color: #f39c12;
    }
    .book-form input[type="date"] {
        padding: 7px 10px;
        border: 1px solid #aaa;
        border-radius: 4px;
        font-size: 14px;
        margin-right: 8px;
    }
    .book-form input[type="submit"] {
        padding: 8px 18px;
        background-color: #007366;
        color: white;
        border: none;
        border-radius: 4px;
        font-size: 14px;
        cursor: pointer;
    }
    .book-form .cancel-btn {
        background-color: red;
    }
    .book-form .cancel-btn:hover {
        background-color: darkred;
    }
    .book-form input[type="submit"]:hover {
        background-color: #007366;
    }
    .book-form input[type="submit"]:disabled {
        background-color: #aaa;
        cursor: not-allowed;
    }
    .no-slot-msg {
        color: #c0392b;
        font-size: 13px;
        margin-top: 6px;
    }
    .msg-error {
        background-color: #fdecea;
        color: #c0392b;
        border: 1px solid #e74c3c;
        padding: 10px 14px;
        border-radius: 4px;
        margin-bottom: 18px;
        font-size: 14px;
        max-width: 480px;
    }
    .msg-success {
        background-color: #eafaf1;
        color: #007366;
        border: 1px solid #007366;
        padding: 10px 14px;
        border-radius: 4px;
        margin-bottom: 18px;
        font-size: 14px;
        max-width: 480px;
    }
    .vehicle-type {
        font-size: 13px;
        color: #666;
        margin-bottom: 12px;
    }
</style>
</head>
<body>
<div class="header">
    <h1>Smart Parking Slot Booking System</h1>
    <div class="header-right">
        Logged in as: <strong><%= username %></strong>
        <a href="login.jsp">Logout</a>
    </div>
</div>
<div class="nav-bar">
    <a href="dashboard.jsp">Dashboard</a>
    <a href="viewBooking.jsp">My Bookings</a>
</div>
<div class="content">
    <div class="page-title">
        <%= role %> Dashboard
        <span class="role-tag"><%= role %></span>
    </div>

    <% String error = request.getParameter("error"); %>
    <% String success = request.getParameter("success"); %>
    <% if (error != null) { %>
        <div class="msg-error"><%= error %></div>
    <% } %>
    <% if (success != null) { %>
        <div class="msg-success"><%= success %></div>
    <% } %>
    <%
    for (int i = 0; i < locations.length; i++) {
        int booked = totalBooked;
        int available = maxBookings - totalBooked;
        int barPercent = (totalBooked * 100) / maxBookings;
        String barClass = "slot-bar-fill";
        if (available == 0) {
            barClass += " full";
        } else if (available <= 3) {
            barClass += " near";
        }
        String vehicleType = role.equals("Teacher") ? "Cars" : "Bikes";
    %>
    <div class="location-card">
        <h3><%= locations[i] %></h3>
        <div class="vehicle-type">Vehicle Type: <%= vehicleType %></div>
        <div class="slot-info">Total Slots: <span><%= maxBookings %></span></div>
        <div class="slot-info">Booked: <span><%= booked %></span> &nbsp;|&nbsp; Available: <span><%= available %></span></div>
        <div class="slot-bar-bg">
            <div class="<%= barClass %>" style="width:<%= barPercent %>%"></div>
        </div>
        <% if (available > 0) { %>
        <form class="book-form" action="BookingServlet" method="post">
            <input type="hidden" name="location" value="<%= locations[i] %>" />
            <input type="submit" value="Book Slot" />
        </form>
        <% if (userBookingId != null && locations[i].equals(userBookingLocation)) { %>
        <form class="book-form" action="CancelBookingServlet" method="post" style="margin-top:10px;">
            <input type="hidden" name="booking_id" value="<%= userBookingId %>" />
            <input type="submit" class="cancel-btn" value="Cancel Slot" />
        </form>
        <% } %>
        <% } else { %>
        <div class="no-slot-msg">No slots available at this location.</div>
        <% } %>
    </div>
    <% } %>

</div>

</body>
</html>
