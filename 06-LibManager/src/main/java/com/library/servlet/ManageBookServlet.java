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

@WebServlet("/ManageBookServlet")
public class ManageBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String bookId = trim(request.getParameter("bookId"));
        String view = trim(request.getParameter("view"));
        if (bookId.isEmpty()) {
            response.sendRedirect("ViewBooksServlet");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT bookId, name, COALESCE(publisher,'') AS publisher, COALESCE(price,'') AS price, " +
                    "COALESCE(isbn,'') AS isbn, COALESCE(author,'') AS author, COALESCE(category,'General') AS category, " +
                    "total_copies, available_copies, COALESCE(shelf_location,'A-01') AS shelf, " +
                    "COALESCE(cover_url,'') AS cover_url, COALESCE(description,'') AS description " +
                    "FROM new_book WHERE bookId = ?")) {
                ps.setString(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        response.sendRedirect("ViewBooksServlet?error=" + enc("Book not found: " + bookId));
                        return;
                    }
                    request.setAttribute("editBook", new String[] {
                        rs.getString("bookId"),
                        rs.getString("name"),
                        rs.getString("publisher"),
                        rs.getString("price"),
                        rs.getString("isbn"),
                        rs.getString("author"),
                        rs.getString("category"),
                        String.valueOf(rs.getInt("total_copies")),
                        String.valueOf(rs.getInt("available_copies")),
                        rs.getString("shelf"),
                        rs.getString("cover_url"),
                        rs.getString("description")
                    });
                }
            }

            if ("copies".equalsIgnoreCase(view)) {
                List<String[]> copies = new ArrayList<>();
                try (PreparedStatement cps = con.prepareStatement(
                        "SELECT copy_id, barcode, book_condition, status, COALESCE(notes,'') AS notes " +
                        "FROM book_copies WHERE book_id = ? ORDER BY copy_id ASC")) {
                    cps.setString(1, bookId);
                    try (ResultSet crs = cps.executeQuery()) {
                        while (crs.next()) {
                            copies.add(new String[] {
                                String.valueOf(crs.getInt("copy_id")),
                                crs.getString("barcode"),
                                crs.getString("book_condition"),
                                crs.getString("status"),
                                crs.getString("notes")
                            });
                        }
                    }
                }
                request.setAttribute("copies", copies);
                request.setAttribute("pageTitle", "Book Copies & Condition");
                request.setAttribute("activeNav", "books");
                RequestDispatcher rd = request.getRequestDispatcher("bookCopies.jsp");
                rd.forward(request, response);
                return;
            }
        } catch (Exception e) {
            response.sendRedirect("ViewBooksServlet?error=" + enc("Error loading book: " + e.getMessage()));
            return;
        }

        RequestDispatcher rd = request.getRequestDispatcher("newBook.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);
        if (!RoleUtil.canManageBooks(role)) {
            response.sendRedirect("ViewBooksServlet?error=" + enc("Access denied"));
            return;
        }

        String action = trim(request.getParameter("action"));
        String bookId = trim(request.getParameter("bookId"));

        try (Connection con = DBConnection.getConnection()) {
            if ("deleteBook".equalsIgnoreCase(action)) {
                // Prevent deleting if currently issued
                try (PreparedStatement chk = con.prepareStatement("SELECT COUNT(*) FROM issue_book WHERE book_id = ?")) {
                    chk.setString(1, bookId);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            response.sendRedirect("ViewBooksServlet?error=" + enc("Cannot delete book with active issued copies."));
                            return;
                        }
                    }
                }
                try (PreparedStatement d1 = con.prepareStatement("DELETE FROM book_copies WHERE book_id = ?")) {
                    d1.setString(1, bookId);
                    d1.executeUpdate();
                }
                try (PreparedStatement d2 = con.prepareStatement("DELETE FROM new_book WHERE bookId = ?")) {
                    d2.setString(1, bookId);
                    d2.executeUpdate();
                }
                AuditLogger.log(username, role, "DELETE_BOOK", "BOOK", "Deleted book " + bookId);
                response.sendRedirect("ViewBooksServlet?msg=" + enc("Book " + bookId + " deleted."));
                return;
            }

            if ("updateCopy".equalsIgnoreCase(action)) {
                int copyId = Integer.parseInt(trim(request.getParameter("copyId")));
                String condition = trim(request.getParameter("condition"));
                String status = trim(request.getParameter("status"));
                String notes = trim(request.getParameter("notes"));
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE book_copies SET book_condition = ?, status = ?, notes = ? WHERE copy_id = ?")) {
                    ps.setString(1, condition);
                    ps.setString(2, status);
                    ps.setString(3, notes);
                    ps.setInt(4, copyId);
                    ps.executeUpdate();
                }
                syncBookCopyCounts(con, bookId);
                AuditLogger.log(username, role, "UPDATE_COPY", "BOOK", "Updated copy #" + copyId + " (" + condition + ", " + status + ")");
                response.sendRedirect("ManageBookServlet?bookId=" + enc(bookId) + "&view=copies&msg=" + enc("Copy condition & status updated."));
                return;
            }

            if ("addCopy".equalsIgnoreCase(action)) {
                int nextNum = 1;
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM book_copies WHERE book_id = ?")) {
                    ps.setString(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) nextNum = rs.getInt(1) + 1;
                    }
                }
                String barcode = "LIB-" + bookId + "-" + String.format("%03d", nextNum);
                try (PreparedStatement ins = con.prepareStatement(
                        "INSERT IGNORE INTO book_copies (book_id, barcode, book_condition, status, notes) VALUES (?, ?, 'GOOD', 'AVAILABLE', '')")) {
                    ins.setString(1, bookId);
                    ins.setString(2, barcode);
                    ins.executeUpdate();
                }
                syncBookCopyCounts(con, bookId);
                AuditLogger.log(username, role, "ADD_COPY", "BOOK", "Added physical copy " + barcode);
                response.sendRedirect("ManageBookServlet?bookId=" + enc(bookId) + "&view=copies&msg=" + enc("Added copy " + barcode));
                return;
            }
        } catch (Exception e) {
            response.sendRedirect("ViewBooksServlet?error=" + enc("Operation failed: " + e.getMessage()));
            return;
        }

        response.sendRedirect("ViewBooksServlet");
    }

    private void syncBookCopyCounts(Connection con, String bookId) throws Exception {
        int total = 0;
        int avail = 0;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*), SUM(CASE WHEN status = 'AVAILABLE' AND book_condition NOT IN ('DAMAGED','LOST') THEN 1 ELSE 0 END) " +
                "FROM book_copies WHERE book_id = ?")) {
            ps.setString(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                    avail = rs.getInt(2);
                }
            }
        }
        if (total > 0) {
            try (PreparedStatement up = con.prepareStatement(
                    "UPDATE new_book SET total_copies = ?, available_copies = ? WHERE bookId = ?")) {
                up.setInt(1, total);
                up.setInt(2, avail);
                up.setString(3, bookId);
                up.executeUpdate();
            }
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}