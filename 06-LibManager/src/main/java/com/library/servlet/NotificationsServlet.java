package com.library.servlet;

import jakarta.servlet.RequestDispatcher;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/NotificationsServlet")
public class NotificationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String role = RoleUtil.getRole(session);
        String memberId = session != null ? (String) session.getAttribute("memberId") : "";

        List<String[]> notifications = new ArrayList<>();
        String sql = RoleUtil.isStaff(role)
            ? "SELECT id, COALESCE(member_id,'ALL') AS member_id, notif_type, title, message, is_read, created_at FROM notifications ORDER BY id DESC LIMIT 50"
            : "SELECT id, COALESCE(member_id,'ALL') AS member_id, notif_type, title, message, is_read, created_at FROM notifications WHERE member_id = ? OR member_id = 'ALL' OR member_id IS NULL ORDER BY id DESC LIMIT 50";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!RoleUtil.isStaff(role)) ps.setString(1, memberId != null ? memberId : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("member_id"),
                        rs.getString("notif_type"),
                        rs.getString("title"),
                        rs.getString("message"),
                        String.valueOf(rs.getInt("is_read")),
                        String.valueOf(rs.getTimestamp("created_at"))
                    });
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("notifications", notifications);
        request.setAttribute("pageTitle", "Notifications Center");
        request.setAttribute("activeNav", "notifications");
        RequestDispatcher rd = request.getRequestDispatcher("notifications.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String role = RoleUtil.getRole(session);
        String memberId = session != null ? (String) session.getAttribute("memberId") : "";
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("markAllRead".equals(action)) {
                String sql = RoleUtil.isStaff(role)
                    ? "UPDATE notifications SET is_read = 1"
                    : "UPDATE notifications SET is_read = 1 WHERE member_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    if (!RoleUtil.isStaff(role)) ps.setString(1, memberId != null ? memberId : "");
                    ps.executeUpdate();
                }
                response.sendRedirect("NotificationsServlet?msg=" + URLEncoder.encode("All notifications marked as read.", StandardCharsets.UTF_8));
                return;
            }

            if ("sendOverdueReminders".equals(action) && RoleUtil.isStaff(role)) {
                String today = LocalDate.now().toString();
                int count = 0;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT student_id, book_name, due_date FROM issue_book WHERE due_date < ?")) {
                    ps.setString(1, today);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            AuditLogger.notifyMember(rs.getString("student_id"), "OVERDUE",
                                "Overdue Book Reminder: " + rs.getString("book_name"),
                                "Your borrowed book was due on " + rs.getString("due_date") + ". Please return it promptly to avoid additional fines.");
                            count++;
                        }
                    }
                }
                response.sendRedirect("NotificationsServlet?msg=" + URLEncoder.encode("Sent " + count + " overdue reminder(s).", StandardCharsets.UTF_8));
                return;
            }
        } catch (Exception e) {
            response.sendRedirect("NotificationsServlet?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
        }
    }
}
