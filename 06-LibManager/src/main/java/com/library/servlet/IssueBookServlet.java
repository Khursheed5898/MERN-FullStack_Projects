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

@WebServlet("/IssueBookServlet")
public class IssueBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String staffUser = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        String studentId = param(request, "studentId");
        String studentName = param(request, "studentName");
        String bookId = param(request, "bookId");
        String bookName = param(request, "bookName");
        String barcodeInput = param(request, "barcode");
        String issueDate = param(request, "issueDate");
        String dueDate = param(request, "dueDate");

        if (issueDate.isEmpty()) issueDate = LocalDate.now().toString();
        if (dueDate.isEmpty()) dueDate = LocalDate.now().plusDays(14).toString();

        if (studentId.isEmpty() || (bookId.isEmpty() && barcodeInput.isEmpty())) {
            response.sendRedirect("issueBook.jsp?error=" + enc("Member ID and Book ID (or Barcode) are required."));
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. Verify member exists, is ACTIVE, and check borrowing limit
                int maxBooks = 3;
                try (PreparedStatement mps = con.prepareStatement(
                        "SELECT name, COALESCE(status,'ACTIVE') AS status, COALESCE(max_books,3) AS max_books FROM new_student WHERE studentId = ?")) {
                    mps.setString(1, studentId);
                    try (ResultSet mrs = mps.executeQuery()) {
                        if (!mrs.next()) {
                            con.rollback();
                            response.sendRedirect("issueBook.jsp?error=" + enc("Member ID '" + studentId + "' not found."));
                            return;
                        }
                        if (!"ACTIVE".equalsIgnoreCase(mrs.getString("status"))) {
                            con.rollback();
                            response.sendRedirect("issueBook.jsp?error=" + enc("Member account is SUSPENDED."));
                            return;
                        }
                        if (studentName.isEmpty()) studentName = mrs.getString("name");
                        maxBooks = mrs.getInt("max_books");
                    }
                }

                // Check active loan count
                try (PreparedStatement cntPs = con.prepareStatement("SELECT COUNT(*) FROM issue_book WHERE student_id = ?")) {
                    cntPs.setString(1, studentId);
                    try (ResultSet crs = cntPs.executeQuery()) {
                        if (crs.next() && crs.getInt(1) >= maxBooks) {
                            con.rollback();
                            response.sendRedirect("issueBook.jsp?error=" + enc("Member has reached borrowing limit (" + maxBooks + " books)."));
                            return;
                        }
                    }
                }

                // 2. Resolve book & available physical copy
                Integer copyId = null;
                String copyBarcode = null;
                if (!barcodeInput.isEmpty()) {
                    try (PreparedStatement bps = con.prepareStatement(
                            "SELECT c.copy_id, c.book_id, c.barcode, c.status, b.name FROM book_copies c JOIN new_book b ON c.book_id = b.bookId WHERE c.barcode = ?")) {
                        bps.setString(1, barcodeInput);
                        try (ResultSet brs = bps.executeQuery()) {
                            if (!brs.next() || !"AVAILABLE".equalsIgnoreCase(brs.getString("status"))) {
                                con.rollback();
                                response.sendRedirect("issueBook.jsp?error=" + enc("Scanned barcode is unavailable or not found."));
                                return;
                            }
                            copyId = brs.getInt("copy_id");
                            bookId = brs.getString("book_id");
                            copyBarcode = brs.getString("barcode");
                            if (bookName.isEmpty()) bookName = brs.getString("name");
                        }
                    }
                } else {
                    try (PreparedStatement bps = con.prepareStatement("SELECT name, available_copies FROM new_book WHERE bookId = ?")) {
                        bps.setString(1, bookId);
                        try (ResultSet brs = bps.executeQuery()) {
                            if (!brs.next()) {
                                con.rollback();
                                response.sendRedirect("issueBook.jsp?error=" + enc("Book ID '" + bookId + "' not found."));
                                return;
                            }
                            if (bookName.isEmpty()) bookName = brs.getString("name");
                            if (brs.getInt("available_copies") <= 0) {
                                con.rollback();
                                response.sendRedirect("issueBook.jsp?error=" + enc("All copies of '" + bookName + "' are currently issued."));
                                return;
                            }
                        }
                    }
                    try (PreparedStatement cps = con.prepareStatement(
                            "SELECT copy_id, barcode FROM book_copies WHERE book_id = ? AND status = 'AVAILABLE' LIMIT 1")) {
                        cps.setString(1, bookId);
                        try (ResultSet crs = cps.executeQuery()) {
                            if (crs.next()) {
                                copyId = crs.getInt("copy_id");
                                copyBarcode = crs.getString("barcode");
                            }
                        }
                    }
                }

                // 3. Insert into issue_book
                try (PreparedStatement ips = con.prepareStatement(
                        "INSERT INTO issue_book (student_id, student_name, book_id, book_name, copy_id, barcode, issue_date, due_date, renew_count, issued_by) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, ?)")) {
                    ips.setString(1, studentId);
                    ips.setString(2, studentName);
                    ips.setString(3, bookId);
                    ips.setString(4, bookName);
                    if (copyId != null) ips.setInt(5, copyId); else ips.setNull(5, java.sql.Types.INTEGER);
                    ips.setString(6, copyBarcode);
                    ips.setString(7, issueDate);
                    ips.setString(8, dueDate);
                    ips.setString(9, staffUser);
                    ips.executeUpdate();
                }

                // 4. Update physical copy & book availability
                if (copyId != null) {
                    try (PreparedStatement ups = con.prepareStatement("UPDATE book_copies SET status = 'ISSUED' WHERE copy_id = ?")) {
                        ups.setInt(1, copyId);
                        ups.executeUpdate();
                    }
                }
                try (PreparedStatement ubook = con.prepareStatement(
                        "UPDATE new_book SET available_copies = GREATEST(0, available_copies - 1) WHERE bookId = ?")) {
                    ubook.setString(1, bookId);
                    ubook.executeUpdate();
                }

                // 5. Mark any matching reservation as FULFILLED
                try (PreparedStatement rps = con.prepareStatement(
                        "UPDATE reservations SET status = 'FULFILLED' WHERE member_id = ? AND book_id = ? AND status IN ('WAITING', 'READY')")) {
                    rps.setString(1, studentId);
                    rps.setString(2, bookId);
                    rps.executeUpdate();
                }

                con.commit();
                AuditLogger.log(staffUser, role, "ISSUE_BOOK", "CIRCULATION",
                        "Issued '" + bookName + "' (" + (copyBarcode != null ? copyBarcode : bookId) + ") to " + studentId + " due " + dueDate);
                AuditLogger.notifyMember(studentId, "ISSUE", "Book Issued: " + bookName,
                        "You borrowed '" + bookName + "'. Please return by " + dueDate + ".");
                response.sendRedirect("StatisticsServlet?msg=" + enc("Book issued successfully to " + studentName + " (Due: " + dueDate + ")"));
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } catch (Exception e) {
            response.sendRedirect("issueBook.jsp?error=" + enc("Error issuing book: " + e.getMessage()));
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
