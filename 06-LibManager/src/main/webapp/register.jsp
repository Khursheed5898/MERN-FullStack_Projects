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
    <title>Register - LibManager Pro</title>
    <link rel="stylesheet" href="style.css?v=20261209-02">
</head>
<body class="auth-body">
    <div class="login-box">
        <h2>Create Account</h2>
        <p class="auth-sub">Join LibManager Pro Library Portal</p>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-danger" style="text-align:left;"><%= esc(error) %></div>
        <% } %>
        <form action="RegisterServlet" method="post">
            <input type="text" name="fullName" placeholder="Full Name" required>
            <input type="email" name="email" placeholder="Email Address" required>
            <input type="text" name="username" placeholder="Username" required>
            <select name="role" required>
                <option value="STUDENT">Student Member</option>
                <option value="FACULTY">Faculty Member</option>
                <option value="LIBRARIAN">Librarian (Staff)</option>
            </select>
            <input type="text" name="memberId" placeholder="Student/Faculty ID (optional)">
            <input type="password" name="password" placeholder="Password (min 4 chars)" required>
            <input type="password" name="confirmPassword" placeholder="Confirm Password" required>
            <button type="submit">Register</button>
        </form>
        <p style="margin-top:16px; font-size:13px; color:#94a3b8;">Already have an account? <a href="login.jsp">Sign In</a></p>
    </div>
</body>
</html>
