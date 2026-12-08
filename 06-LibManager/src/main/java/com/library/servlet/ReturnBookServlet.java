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
import java.time.temporal.ChronoUnit;

@WebServlet("/ReturnBookServlet")
public class ReturnBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final double FINE_PER_DAY = 5.0;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String staffUser = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        String studentId = param(request, "studentId");
        String bookId = param(request, "bookId");
        String returnDate = param(request, "returnDate");
        String condition = param(request, "conditionOnReturn");
        if (returnDate.isEmpty()) returnDate = LocalDate.now().toString();
        if (condition.isEmpty()) condition = "GOOD";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String checkSql = "SELECT id, student_name, book_name, copy_id, barcode, issue_date, due_date " +
                                  "FROM issue_book WHERE book_id = ? AND student_id = ? LIMIT 1";
                int issueId;
                String studentName;
                String bookName;
                Integer copyId = null;
                String barcode;
                String issueDate;
                String dueDate;

                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setString(1, bookId);
                    check.setString(2, studentId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            response.sendRedirect("returnBook.jsp?error=" + enc("No active loan found for Member " + studentId + " and Book " + bookId));
                            return;
                        }
                        issueId = rs.getInt("id");
                        studentName = rs.getString("student_name");
                        bookName = rs.getString("book_name");
                        int cid = rs.getInt("copy_id");
                        if (!rs.wasNull()) copyId = cid;
                        barcode = rs.getString("barcode");
                        issueDate = rs.getString("issue_date");
                        dueDate = rs.getString("due_date");
                    }
                }

                long overdueDays = 0;
                try {
                    LocalDate due = LocalDate.parse(dueDate);
                    LocalDate ret = LocalDate.parse(returnDate);
                    overdueDays = Math.max(0, ChronoUnit.DAYS.between(due, ret));
                } catch (Exception ignored) {}

                double fineAmount = overdueDays * FINE_PER_DAY;
                if ("DAMAGED".equalsIgnoreCase(condition)) fineAmount += 100.0;
                else if ("LOST".equalsIgnoreCase(condition)) fineAmount += 300.0;

                // Insert return record
                try (PreparedStatement rps = con.prepareStatement(
                        "INSERT INTO return_book (student_id, student_name, book_id, book_name, copy_id, barcode, issue_date, due_date, return_date, fine_amount, condition_on_return, returned_by) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    rps.setString(1, studentId);
                    rps.setString(2, studentName);
                    rps.setString(3, bookId);
                    rps.setString(4, bookName);
                    if (copyId != null) rps.setInt(5, copyId); else rps.setNull(5, java.sql.Types.INTEGER);
                    rps.setString(6, barcode);
                    rps.setString(7, issueDate);
                    rps.setString(8, dueDate);
                    rps.setString(9, returnDate);
                    rps.setDouble(10, fineAmount);
                    rps.setString(11, condition.toUpperCase());
                    rps.setString(12, staffUser);
                    rps.executeUpdate();
                }

                // Remove from active issues
                try (PreparedStatement del = con.prepareStatement("DELETE FROM issue_book WHERE id = ?")) {
                    del.setInt(1, issueId);
                    del.executeUpdate();
                }

                // Restore physical copy & book availability
                boolean restoreAvailable = "GOOD".equalsIgnoreCase(condition) || "FAIR".equalsIgnoreCase(condition);
                if (copyId != null) {
                    try (PreparedStatement ups = con.prepareStatement(
                            "UPDATE book_copies SET status = ?, book_condition = ? WHERE copy_id = ?")) {
                        ups.setString(1, restoreAvailable ? "AVAILABLE" : condition.toUpperCase());
                        ups.setString(2, condition.toUpperCase());
                        ups.setInt(3, copyId);
                        ups.executeUpdate();
                    }
                }
                if (restoreAvailable) {
                    try (PreparedStatement ubook = con.prepareStatement(
                            "UPDATE new_book SET available_copies = LEAST(total_copies, available_copies + 1) WHERE bookId = ?")) {
                        ubook.setString(1, bookId);
                        ubook.executeUpdate();
                    }
                }

                // Create Fine record if applicable
                if (fineAmount > 0) {
                    String reason = (overdueDays > 0 ? "Overdue by " + overdueDays + " day(s)" : "Condition: " + condition);
                    try (PreparedStatement fps = con.prepareStatement(
                            "INSERT INTO fines (member_id, member_name, book_id, book_name, amount, paid_amount, status, reason) " +
                            "VALUES (?, ?, ?, ?, ?, 0, 'UNPAID', ?)")) {
                        fps.setString(1, studentId);
                        fps.setString(2, studentName);
                        fps.setString(3, bookId);
                        fps.setString(4, bookName);
                        fps.setDouble(5, fineAmount);
                        fps.setString(6, reason);
                        fps.executeUpdate();
                    }
                    AuditLogger.notifyMember(studentId, "FINE", "Fine Charged: Rs. " + String.format("%.2f", fineAmount),
                            "Book '" + bookName + "' returned. " + reason + ".");
                }

                // Check reservation queue and promote oldest WAITING reservation
                if (restoreAvailable) {
                    try (PreparedStatement qps = con.prepareStatement(
                            "SELECT id, member_id FROM reservations WHERE book_id = ? AND status = 'WAITING' ORDER BY reserved_at ASC LIMIT 1")) {
                        qps.setString(1, bookId);
                        try (ResultSet qrs = qps.executeQuery()) {
                            if (qrs.next()) {
                                int resId = qrs.getInt("id");
                                String nextMember = qrs.getString("member_id");
                                try (PreparedStatement promote = con.prepareStatement(
                                        "UPDATE reservations SET status = 'READY', expires_at = ? WHERE id = ?")) {
                                    promote.setString(1, LocalDate.now().plusDays(3).toString());
                                    promote.setInt(2, resId);
                                    promote.executeUpdate();
                                }
                                AuditLogger.notifyMember(nextMember, "RESERVATION", "Reserved Book Ready: " + bookName,
                                        "Your reserved book '" + bookName + "' is now available for pickup within 3 days.");
                            }
                        }
                    }
                }

                con.commit();
                AuditLogger.log(staffUser, role, "RETURN_BOOK", "CIRCULATION",
                        "Returned '" + bookName + "' from " + studentId + " | Condition: " + condition + " | Fine: Rs. " + fineAmount);

                String msg = fineAmount > 0
                        ? "Book returned! Fine recorded: Rs. " + String.format("%.2f", fineAmount)
                        : "Book returned successfully with no fine.";
                response.sendRedirect("StatisticsServlet?msg=" + enc(msg));
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } catch (Exception e) {
            response.sendRedirect("returnBook.jsp?error=" + enc("Error returning book: " + e.getMessage()));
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
