package com.library.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String uid = request.getParameter("a");
        String password = request.getParameter("b");

        if (uid == null || uid.trim().isEmpty() || password == null || password.isEmpty()) {
            response.sendRedirect("login.jsp?error=" + encode("Username and password are required"));
            return;
        }
        uid = uid.trim();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT password, role, full_name, member_id, status FROM users WHERE username = ?")) {

            ps.setString(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.matches(password, rs.getString("password"))) {
                    String status = rs.getString("status");
                    if ("SUSPENDED".equalsIgnoreCase(status)) {
                        response.sendRedirect("login.jsp?error=" + encode("Account is suspended. Contact administrator."));
                        return;
                    }
                    String role = rs.getString("role");
                    if (role == null || role.isBlank()) role = RoleUtil.LIBRARIAN;
                    String fullName = rs.getString("full_name");
                    if (fullName == null || fullName.isBlank()) fullName = uid;
                    String memberId = rs.getString("member_id");

                    HttpSession session = request.getSession(true);
                    session.setAttribute("username", uid);
                    session.setAttribute("role", role.toUpperCase());
                    session.setAttribute("fullName", fullName);
                    session.setAttribute("memberId", memberId != null ? memberId : "");
                    session.setMaxInactiveInterval(45 * 60);

                    AuditLogger.log(uid, role.toUpperCase(), "LOGIN", "USER", "User logged in");
                    response.sendRedirect("DashboardServlet");
                } else {
                    AuditLogger.log(uid, "UNKNOWN", "LOGIN_FAILED", "USER", "Invalid credentials attempt");
                    response.sendRedirect("login.jsp?error=" + encode("Invalid username or password"));
                }
            }
        } catch (Exception e) {
            response.sendRedirect("login.jsp?error=" + encode("Database error: " + e.getMessage()));
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
