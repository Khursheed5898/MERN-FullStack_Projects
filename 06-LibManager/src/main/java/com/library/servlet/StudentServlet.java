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
import java.time.LocalDate;

@WebServlet("/StudentServlet")
public class StudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        String action = param(request, "action");
        if ("toggleStatus".equals(action)) {
            String id = param(request, "studentId");
            String nextStatus = "SUSPENDED".equalsIgnoreCase(param(request, "currentStatus")) ? "ACTIVE" : "SUSPENDED";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE new_student SET status = ? WHERE studentId = ?")) {
                ps.setString(1, nextStatus);
                ps.setString(2, id);
                ps.executeUpdate();
                AuditLogger.log(username, role, "MEMBER_STATUS", "MEMBER", "Set member " + id + " status to " + nextStatus);
                response.sendRedirect("ViewStudentsServlet?msg=" + enc("Member " + id + " is now " + nextStatus));
            } catch (Exception e) {
                response.sendRedirect("ViewStudentsServlet?error=" + enc(e.getMessage()));
            }
            return;
        }

        String studentId = param(request, "studentId");
        String name = param(request, "name");
        String course = param(request, "course");
        String branch = param(request, "branch");
        String memberType = param(request, "memberType");
        String email = param(request, "email");
        String phone = param(request, "phone");
        String expiry = param(request, "expiryDate");

        if (studentId.isEmpty() || name.isEmpty()) {
            response.sendRedirect("newStudent.jsp?error=" + enc("Member ID and Full Name are required"));
            return;
        }
        if (memberType.isEmpty()) memberType = "STUDENT";
        int maxBooks = "FACULTY".equalsIgnoreCase(memberType) ? 8 : 3;
        try {
            String mb = param(request, "maxBooks");
            if (!mb.isEmpty()) maxBooks = Math.max(1, Integer.parseInt(mb));
        } catch (NumberFormatException ignored) {}
        if (expiry.isEmpty()) expiry = LocalDate.now().plusYears(1).toString();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO new_student (studentId, name, course, branch, member_type, email, phone, status, max_books, expiry_date) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', ?, ?) " +
                 "ON DUPLICATE KEY UPDATE name=VALUES(name), course=VALUES(course), branch=VALUES(branch), " +
                 "member_type=VALUES(member_type), email=VALUES(email), phone=VALUES(phone), max_books=VALUES(max_books), expiry_date=VALUES(expiry_date)")) {
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setString(3, course);
            ps.setString(4, branch);
            ps.setString(5, memberType.toUpperCase());
            ps.setString(6, email);
            ps.setString(7, phone);
            ps.setInt(8, maxBooks);
            ps.setString(9, expiry);
            ps.executeUpdate();

            AuditLogger.log(username, role, "SAVE_MEMBER", "MEMBER", "Registered/Updated member " + studentId + " (" + memberType + ")");
            response.sendRedirect("ViewStudentsServlet?msg=" + enc("Member " + name + " saved successfully."));
        } catch (Exception e) {
            response.sendRedirect("newStudent.jsp?error=" + enc("Error: " + e.getMessage()));
        }
    }

    private String param(HttpServletRequest req, String key) {
        String v = req.getParameter(key);
        return v == null ? "" : v.trim();
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
