package com.library.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/ForgotPasswordServlet")
public class ForgotPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (username == null || username.trim().isEmpty() || newPassword == null || newPassword.isEmpty()) {
            response.sendRedirect("forgotPassword.jsp?error=" + encode("All fields are required"));
            return;
        }
        username = username.trim();

        if (!newPassword.equals(confirmPassword)) {
            response.sendRedirect("forgotPassword.jsp?error=" + encode("Passwords do not match"));
            return;
        }
        if (newPassword.length() < 4) {
            response.sendRedirect("forgotPassword.jsp?error=" + encode("Password must be at least 4 characters"));
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET password = ? WHERE username = ?")) {
            ps.setString(1, PasswordUtil.hashPassword(newPassword));
            ps.setString(2, username);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                response.sendRedirect("login.jsp?msg=" + encode("Password reset successful! Please log in."));
            } else {
                response.sendRedirect("forgotPassword.jsp?error=" + encode("Username not found"));
            }
        } catch (Exception e) {
            response.sendRedirect("forgotPassword.jsp?error=" + encode("Error: " + e.getMessage()));
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
