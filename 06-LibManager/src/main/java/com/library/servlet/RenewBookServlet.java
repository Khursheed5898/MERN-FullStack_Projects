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
import java.time.LocalDate;

@WebServlet("/RenewBookServlet")
public class RenewBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        int issueId = 0;
        try {
            issueId = Integer.parseInt(request.getParameter("issueId"));
        } catch (Exception ignored) {}

        if (issueId <= 0) {
            response.sendRedirect("DashboardServlet?error=" + enc("Invalid loan ID."));
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT book_id, book_name, student_id, due_date, renew_count FROM issue_book WHERE id = ?")) {
                ps.setInt(1, issueId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        response.sendRedirect("DashboardServlet?error=" + enc("Active loan not found."));
                        return;
                    }
                    String bookId = rs.getString("book_id");
                    String bookName = rs.getString("book_name");
                    String studentId = rs.getString("student_id");
                    String dueDateStr = rs.getString("due_date");
                    int renewCount = rs.getInt("renew_count");

                    if (renewCount >= 2) {
                        response.sendRedirect("DashboardServlet?error=" + enc("Maximum renewal limit (2) reached for this book."));
                        return;
                    }

                    // Block renewal if another member has a WAITING reservation
                    try (PreparedStatement rps = con.prepareStatement(
                            "SELECT COUNT(*) FROM reservations WHERE book_id = ? AND status = 'WAITING'")) {
                        rps.setString(1, bookId);
                        try (ResultSet rrs = rps.executeQuery()) {
                            if (rrs.next() && rrs.getInt(1) > 0) {
                                response.sendRedirect("DashboardServlet?error=" + enc("Cannot renew: another member has reserved this book."));
                                return;
                            }
                        }
                    }

                    LocalDate newDue = LocalDate.parse(dueDateStr).plusDays(7);
                    try (PreparedStatement ups = con.prepareStatement(
                            "UPDATE issue_book SET due_date = ?, renew_count = renew_count + 1 WHERE id = ?")) {
                        ups.setString(1, newDue.toString());
                        ups.setInt(2, issueId);
                        ups.executeUpdate();
                    }

                    AuditLogger.log(username, role, "RENEW_BOOK", "CIRCULATION",
                            "Renewed '" + bookName + "' for " + studentId + " until " + newDue);
                    response.sendRedirect("DashboardServlet?msg=" + enc("Book renewed! New due date: " + newDue));
                }
            }
        } catch (Exception e) {
            response.sendRedirect("DashboardServlet?error=" + enc("Renewal failed: " + e.getMessage()));
        }
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
