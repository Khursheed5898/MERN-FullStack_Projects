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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/ReservationsServlet")
public class ReservationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String role = RoleUtil.getRole(session);
        String memberId = session != null ? (String) session.getAttribute("memberId") : "";

        List<String[]> list = new ArrayList<>();
        String sql = RoleUtil.isStaff(role)
            ? "SELECT id, member_id, COALESCE(member_name,'') AS member_name, book_id, COALESCE(book_name,'') AS book_name, status, reserved_at, COALESCE(CAST(expires_at AS CHAR),'') AS expires_at FROM reservations ORDER BY id DESC"
            : "SELECT id, member_id, COALESCE(member_name,'') AS member_name, book_id, COALESCE(book_name,'') AS book_name, status, reserved_at, COALESCE(CAST(expires_at AS CHAR),'') AS expires_at FROM reservations WHERE member_id = ? ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!RoleUtil.isStaff(role)) ps.setString(1, memberId != null ? memberId : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("member_id"),
                        rs.getString("member_name"),
                        rs.getString("book_id"),
                        rs.getString("book_name"),
                        rs.getString("status"),
                        String.valueOf(rs.getTimestamp("reserved_at")),
                        rs.getString("expires_at")
                    });
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("reservations", list);
        request.setAttribute("pageTitle", "Book Reservations");
        request.setAttribute("activeNav", "reservations");
        RequestDispatcher rd = request.getRequestDispatcher("reservations.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);
        String sessionMemberId = session != null ? (String) session.getAttribute("memberId") : "";

        String action = request.getParameter("action");
        if ("cancel".equals(action)) {
            int resId = 0;
            try { resId = Integer.parseInt(request.getParameter("resId")); } catch (Exception ignored) {}
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE reservations SET status = 'CANCELLED' WHERE id = ?")) {
                ps.setInt(1, resId);
                ps.executeUpdate();
                AuditLogger.log(username, role, "CANCEL_RESERVATION", "RESERVATION", "Cancelled reservation #" + resId);
                response.sendRedirect("ReservationsServlet?msg=" + enc("Reservation cancelled."));
            } catch (Exception e) {
                response.sendRedirect("ReservationsServlet?error=" + enc(e.getMessage()));
            }
            return;
        }

        String memberId = request.getParameter("memberId");
        if (memberId == null || memberId.isBlank()) memberId = sessionMemberId;
        if (memberId == null || memberId.isBlank()) memberId = username;
        String bookId = request.getParameter("bookId");
        String bookName = request.getParameter("bookName");

        try (Connection con = DBConnection.getConnection()) {
            String memberName = memberId;
            try (PreparedStatement mps = con.prepareStatement("SELECT name FROM new_student WHERE studentId = ?")) {
                mps.setString(1, memberId);
                try (ResultSet mrs = mps.executeQuery()) {
                    if (mrs.next()) memberName = mrs.getString("name");
                }
            }
            if (bookName == null || bookName.isBlank()) {
                try (PreparedStatement bps = con.prepareStatement("SELECT name FROM new_book WHERE bookId = ?")) {
                    bps.setString(1, bookId);
                    try (ResultSet brs = bps.executeQuery()) {
                        if (brs.next()) bookName = brs.getString("name");
                    }
                }
            }

            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO reservations (member_id, member_name, book_id, book_name, status) VALUES (?, ?, ?, ?, 'WAITING')")) {
                ins.setString(1, memberId);
                ins.setString(2, memberName);
                ins.setString(3, bookId);
                ins.setString(4, bookName != null ? bookName : bookId);
                ins.executeUpdate();
            }

            AuditLogger.log(username, role, "CREATE_RESERVATION", "RESERVATION", "Reserved book " + bookId + " for " + memberId);
            response.sendRedirect("ReservationsServlet?msg=" + enc("Book reserved! You will be notified when a copy is returned."));
        } catch (Exception e) {
            response.sendRedirect("ReservationsServlet?error=" + enc("Reservation error: " + e.getMessage()));
        }
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
