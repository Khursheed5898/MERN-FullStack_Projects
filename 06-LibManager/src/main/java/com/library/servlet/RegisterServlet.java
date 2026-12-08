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
import java.sql.ResultSet;
import java.time.LocalDate;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String role = request.getParameter("role");
        String memberId = request.getParameter("memberId");

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            response.sendRedirect("register.jsp?error=" + encode("All required fields must be filled"));
            return;
        }
        username = username.trim();
        if (fullName == null || fullName.trim().isEmpty()) fullName = username;
        else fullName = fullName.trim();

        // Public self-registration allows STUDENT, FACULTY, or LIBRARIAN (for demo/setup); defaults to STUDENT
        if (role == null || role.isBlank()) {
            role = RoleUtil.STUDENT;
        } else {
            role = role.trim().toUpperCase();
            if (!role.equals(RoleUtil.STUDENT) && !role.equals(RoleUtil.FACULTY) && !role.equals(RoleUtil.LIBRARIAN)) {
                role = RoleUtil.STUDENT;
            }
        }

        if (!password.equals(confirmPassword)) {
            response.sendRedirect("register.jsp?error=" + encode("Passwords do not match"));
            return;
        }
        if (password.length() < 4) {
            response.sendRedirect("register.jsp?error=" + encode("Password must be at least 4 characters"));
            return;
        }

        if ((role.equals(RoleUtil.STUDENT) || role.equals(RoleUtil.FACULTY)) && (memberId == null || memberId.isBlank())) {
            memberId = (role.equals(RoleUtil.FACULTY) ? "FAC-" : "STU-") + System.currentTimeMillis() % 100000;
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement check = con.prepareStatement("SELECT username FROM users WHERE username = ?")) {
                check.setString(1, username);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        response.sendRedirect("register.jsp?error=" + encode("Username already exists"));
                        return;
                    }
                }
            }

            try (PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO users (username, password, role, full_name, email, member_id, status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')")) {
                insert.setString(1, username);
                insert.setString(2, PasswordUtil.hashPassword(password));
                insert.setString(3, role);
                insert.setString(4, fullName);
                insert.setString(5, email != null ? email.trim() : "");
                insert.setString(6, memberId != null ? memberId.trim() : null);
                insert.executeUpdate();
            }

            // Auto-create member profile for STUDENT / FACULTY if not already in new_student
            if (memberId != null && !memberId.isBlank() && (role.equals(RoleUtil.STUDENT) || role.equals(RoleUtil.FACULTY))) {
                try (PreparedStatement insMem = con.prepareStatement(
                        "INSERT IGNORE INTO new_student (studentId, name, course, branch, member_type, email, status, max_books, expiry_date) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE', ?, ?)")) {
                    insMem.setString(1, memberId.trim());
                    insMem.setString(2, fullName);
                    insMem.setString(3, role.equals(RoleUtil.FACULTY) ? "Faculty" : "General");
                    insMem.setString(4, "Library");
                    insMem.setString(5, role);
                    insMem.setString(6, email != null ? email.trim() : "");
                    insMem.setInt(7, role.equals(RoleUtil.FACULTY) ? 8 : 3);
                    insMem.setString(8, LocalDate.now().plusYears(1).toString());
                    insMem.executeUpdate();
                }
            }

            AuditLogger.log(username, role, "REGISTER", "USER", "New account registered with role " + role);
            response.sendRedirect("login.jsp?msg=" + encode("Registration successful! Please log in."));
        } catch (Exception e) {
            response.sendRedirect("register.jsp?error=" + encode("Error: " + e.getMessage()));
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
