package com.library.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/ScanLookupServlet")
public class ScanLookupServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        if (code != null && !code.isBlank()) {
            code = code.trim();
            try (Connection con = DBConnection.getConnection()) {
                // 1. Check physical copy barcode or bookId
                String sql = "SELECT c.copy_id, c.barcode, c.status AS copy_status, b.bookId, b.name, b.author, b.available_copies " +
                             "FROM new_book b LEFT JOIN book_copies c ON b.bookId = c.book_id " +
                             "WHERE c.barcode = ? OR b.bookId = ? LIMIT 1";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, code);
                    ps.setString(2, code);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            request.setAttribute("scanType", "BOOK");
                            request.setAttribute("bookId", rs.getString("bookId"));
                            request.setAttribute("bookName", rs.getString("name"));
                            request.setAttribute("author", rs.getString("author"));
                            request.setAttribute("barcode", rs.getString("barcode"));
                            request.setAttribute("copyStatus", rs.getString("copy_status"));
                            request.setAttribute("availableCopies", rs.getInt("available_copies"));
                        }
                    }
                }

                // 2. If not a book, check if it's a Member ID
                if (request.getAttribute("scanType") == null) {
                    try (PreparedStatement mps = con.prepareStatement(
                            "SELECT studentId, name, member_type, status FROM new_student WHERE studentId = ?")) {
                        mps.setString(1, code);
                        try (ResultSet mrs = mps.executeQuery()) {
                            if (mrs.next()) {
                                request.setAttribute("scanType", "MEMBER");
                                request.setAttribute("memberId", mrs.getString("studentId"));
                                request.setAttribute("memberName", mrs.getString("name"));
                                request.setAttribute("memberType", mrs.getString("member_type"));
                                request.setAttribute("memberStatus", mrs.getString("status"));
                            }
                        }
                    }
                }

                if (request.getAttribute("scanType") == null) {
                    request.setAttribute("notFound", code);
                }
            } catch (Exception e) {
                request.setAttribute("error", e.getMessage());
            }
        }

        request.setAttribute("scannedCode", code != null ? code : "");
        request.setAttribute("pageTitle", "QR / Barcode Scanner");
        request.setAttribute("activeNav", "scanner");
        RequestDispatcher rd = request.getRequestDispatcher("scanner.jsp");
        rd.forward(request, response);
    }
}
