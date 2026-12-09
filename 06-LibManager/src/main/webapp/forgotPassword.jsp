<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%!
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String error = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reset Password - LibManager Pro</title>
    <link rel="stylesheet" href="style.css?v=20261209-02">
</head>
<body class="auth-body">
    <div class="login-box">
        <h2>Reset Password</h2>
        <p class="auth-sub">Enter your username and a new password</p>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-danger" style="text-align:left;"><%= esc(error) %></div>
        <% } %>
        <form action="ForgotPasswordServlet" method="post">
            <input type="text" name="username" placeholder="Username" required>
            <input type="password" name="newPassword" placeholder="New Password (min 4 chars)" required>
            <input type="password" name="confirmPassword" placeholder="Confirm New Password" required>
            <button type="submit">Update Password</button>
        </form>
        <p style="margin-top:16px;"><a href="login.jsp">Back to Sign In</a></p>
    </div>
</body>
</html>
