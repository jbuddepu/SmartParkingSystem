<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("user_id") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Select Role - Smart Parking System</title>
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
        padding: 15px 30px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .header h1 {
        margin: 0;
        font-size: 20px;
    }
    .header a {
        color: #d7f2d8;
        text-decoration: none;
        font-size: 13px;
    }
    .header a:hover {
        text-decoration: underline;
    }
    .container {
        width: 400px;
        margin: 70px auto;
        background-color: white;
        border: 1px solid #ccc;
        border-radius: 6px;
        padding: 35px;
        text-align: center;
    }
    .container h2 {
        color: #007366;
        margin-top: 0;
        margin-bottom: 8px;
    }
    .container p {
        color: #555;
        font-size: 14px;
        margin-bottom: 28px;
    }
    .role-btn {
        display: block;
        width: 100%;
        padding: 14px;
        margin-bottom: 16px;
        font-size: 16px;
        border: none;
        border-radius: 5px;
        cursor: pointer;
        text-decoration: none;
        box-sizing: border-box;
    }
    .btn-student {
        background-color: #007366;
        color: white;
    }
    .btn-student:hover {
        background-color: #007366;
    }
    .btn-teacher {
        background-color: #007366;
        color: white;
    }
    .btn-teacher:hover {
        background-color: #007366;
    }
    .welcome-text {
        font-size: 15px;
        color: #333;
        margin-bottom: 22px;
    }
</style>
</head>
<body>
<div class="header">
    <h1>Smart Parking Slot Booking System</h1>
    <a href="login.jsp">Logout</a>
</div>
<div class="container">
    <h2>Select Your Role</h2>
    <p class="welcome-text">Welcome, <strong><%= session.getAttribute("username") %></strong></p>
    <p>Please select your role to continue to the dashboard.</p>
    <form action="SetRoleServlet" method="post">
        <input type="hidden" name="role" value="Student" />
        <input type="submit" class="role-btn btn-student" value="Student" />
    </form>

    <form action="SetRoleServlet" method="post">
        <input type="hidden" name="role" value="Teacher" />
        <input type="submit" class="role-btn btn-teacher" value="Teacher" />
    </form>
</div>

</body>
</html>
