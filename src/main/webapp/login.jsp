<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Login - Smart Parking System</title>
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
        text-align: center;
    }
    .header h1 {
        margin: 0;
        font-size: 22px;
    }
    .header p {
        margin: 4px 0 0 0;
        font-size: 13px;
        color: #d7f2d8;
    }
    .container {
        width: 360px;
        margin: 60px auto;
        background-color: white;
        border: 1px solid #ccc;
        border-radius: 6px;
        padding: 30px;
    }
    .container h2 {
        text-align: center;
        color: #007366;
        margin-top: 0;
        margin-bottom: 20px;
        font-size: 20px;
    }
    label {
        display: block;
        margin-bottom: 5px;
        font-size: 14px;
        color: #333;
    }
    input[type="text"], input[type="password"] {
        width: 100%;
        padding: 9px;
        margin-bottom: 16px;
        border: 1px solid #aaa;
        border-radius: 4px;
        box-sizing: border-box;
        font-size: 14px;
    }
    input[type="submit"] {
        width: 100%;
        padding: 10px;
        background-color: #007366;
        color: white;
        border: none;
        border-radius: 4px;
        font-size: 15px;
        cursor: pointer;
    }
    input[type="submit"]:hover {
        background-color: #007366;
    }
    .msg-error {
        background-color: #fdecea;
        color: #c0392b;
        border: 1px solid #e74c3c;
        padding: 8px 12px;
        border-radius: 4px;
        margin-bottom: 14px;
        font-size: 13px;
        text-align: center;
    }
    .msg-success {
        background-color: #eafaf1;
        color: #007366;
        border: 1px solid #007366;
        padding: 8px 12px;
        border-radius: 4px;
        margin-bottom: 14px;
        font-size: 13px;
        text-align: center;
    }
    .bottom-link {
        text-align: center;
        margin-top: 14px;
        font-size: 13px;
    }
    .bottom-link a {
        color: #007366;
        text-decoration: none;
    }
    .bottom-link a:hover {
        text-decoration: underline;
    }
</style>
</head>
<body>
<div class="header">
    <h1>Smart Parking Slot Booking System</h1>
    <p>University Parking Management</p>
</div>
<div class="container">
    <h2>User Login</h2>
    <% String error = request.getParameter("error"); %>
    <% String success = request.getParameter("success"); %>
    <% if (error != null) { %>
        <div class="msg-error"><%= error %></div>
    <% } %>
    <% if (success != null) { %>
        <div class="msg-success"><%= success %></div>
    <% } %>
    <form action="LoginServlet" method="post">
        <label>Username</label>
        <input type="text" name="username" required />
        <label>Password</label>
        <input type="password" name="password" required />
        <input type="submit" value="Login" />
    </form>

    <div class="bottom-link">
        Don't have an account? <a href="register.jsp">Register here</a>
    </div>
</div>

</body>
</html>
