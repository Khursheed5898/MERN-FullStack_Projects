<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%!
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    if (session != null && session.getAttribute("username") != null) {
        response.sendRedirect("DashboardServlet");
        return;
    }
    String error = request.getParameter("error");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In - Library Manager 2026</title>
    <link rel="stylesheet" href="style.css?v=20261209-02">
</head>
<body class="auth-body">
    <div class="login-box">
        <h2>Library Manager 2026</h2>
        <p class="auth-sub">Digital Library Management Platform</p>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-danger" style="text-align:left;"><%= esc(error) %></div>
        <% } %>
        <% if (msg != null && !msg.isEmpty()) { %>
            <div class="alert alert-success" style="text-align:left;"><%= esc(msg) %></div>
        <% } %>
        <form action="LoginServlet" method="post">
            <input type="text" name="a" placeholder="Username" required>
            <input type="password" name="b" placeholder="Password" required>
            <button type="submit">Sign In</button>
        </form>
        <p style="margin-top:16px;"><a href="forgotPassword.jsp">Forgot password?</a></p>
        <p style="font-size:13px; color:#94a3b8;">New user? <a href="register.jsp">Create an account</a></p>
        <p style="font-size:11px; color:#64748b; margin-top:14px;">Default Admin: <code>admin</code> / <code>admin123</code></p>
    </div>
</body>
</html>
