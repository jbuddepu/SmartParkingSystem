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

    int userId = (int) session.getAttribute("user_id");
    String username = (String) session.getAttribute("username");
    String role = (String) session.getAttribute("role");

    ResultSet rs = null;
    Connection con = null;
    try {
        con = DBConnection.getConnection();
        PreparedStatement stmt = con.prepareStatement(
            "SELECT * FROM bookings WHERE user_id = ? ORDER BY date DESC");
        stmt.setInt(1, userId);
        rs = stmt.executeQuery();
    } catch (Exception e) {
        out.println("Database error: " + e.getMessage());
    }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>My Bookings - Smart Parking System</title>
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
        color: #007366;
        text-decoration: none;
        margin-right: 20px;
    }
    .nav-bar a:hover {
        text-decoration: underline;
    }
    .content {
        padding: 30px;
    }
    .page-title {
        font-size: 20px;
        color: #007366;
        margin-bottom: 20px;
    }
    table {
        border-collapse: collapse;
        width: 100%;
        max-width: 700px;
        background-color: white;
        border: 1px solid #ccc;
        border-radius: 6px;
        overflow: hidden;
    }
    thead {
        background-color: #54b038;
        color: white;
    }
    th {
        padding: 12px 16px;
        text-align: left;
        font-size: 14px;
    }
    td {
        padding: 11px 16px;
        font-size: 14px;
        border-bottom: 1px solid #e0e0e0;
        color: #333;
    }
    tr:last-child td {
        border-bottom: none;
    }
    tr:nth-child(even) {
        background-color: #f5fbf6;
    }
    .cancel-btn {
        padding: 6px 12px;
        background-color: #e74c3c;
        color: white;
        border: none;
        border-radius: 4px;
        font-size: 13px;
        cursor: pointer;
    }
    .cancel-btn:hover {
        background-color: #c0392b;
    }
    .no-records {
        background-color: white;
        border: 1px solid #ccc;
        border-radius: 6px;
        padding: 22px 20px;
        max-width: 700px;
        font-size: 14px;
        color: #666;
        text-align: center;
    }
    .msg-error {
        background-color: #fdecea;
        color: #c0392b;
        border: 1px solid #e74c3c;
        padding: 10px 14px;
        border-radius: 4px;
        margin-bottom: 18px;
        font-size: 14px;
        max-width: 700px;
    }
    .msg-success {
        background-color: #eafaf1;
        color: #007366;
        border: 1px solid #007366;
        padding: 10px 14px;
        border-radius: 4px;
        margin-bottom: 18px;
        font-size: 14px;
        max-width: 700px;
    }
    .role-badge {
        display: inline-block;
        background-color: #007366;
        color: white;
        padding: 2px 9px;
        border-radius: 10px;
        font-size: 12px;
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
    <div class="page-title">My Bookings</div>

    <% String error = request.getParameter("error"); %>
    <% String success = request.getParameter("success"); %>
    <% if (error != null) { %>
        <div class="msg-error"><%= error %></div>
    <% } %>
    <% if (success != null) { %>
        <div class="msg-success"><%= success %></div>
    <% } %>
    <%
    boolean hasRecords = false;
    if (rs != null) {
        if (rs.isBeforeFirst()) {
            hasRecords = true;
        }
    }

    if (hasRecords) {
    %>
    <table>
        <thead>
            <tr>
                <th>#</th>
                <th>Role</th>
                <th>Location</th>
                <th>Date</th>
                
            </tr>
        </thead>
        <tbody>
        <%
        int count = 1;
        while (rs.next()) {
        %>
        <tr>
            <td><%= count++ %></td>
            <td><span class="role-badge"><%= rs.getString("role") %></span></td>
            <td><%= rs.getString("location") %></td>
            <td><%= rs.getString("date") %></td>
            
        </tr>
        <% } %>
        </tbody>
    </table>
    <%
    } else {
    %>
    <div class="no-records"></div>
    <% } %>

    <%
    try {
        if (con != null) con.close();
    } catch (Exception e) {}
    %>
</div>

</body>
</html>
