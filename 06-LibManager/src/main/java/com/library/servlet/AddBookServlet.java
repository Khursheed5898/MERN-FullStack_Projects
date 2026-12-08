package com.library.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

@WebServlet("/AddBookServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 10 * 1024 * 1024
)
public class AddBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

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

        String bookId = param(request, "bookId");
        String name = param(request, "name");
        String author = param(request, "author");
        String isbn = param(request, "isbn");
        String category = param(request, "category");
        String customCategory = param(request, "customCategory");
        if (!customCategory.isEmpty()) category = customCategory;
        String publisher = param(request, "publisher");
        String price = param(request, "price");
        String shelf = param(request, "shelfLocation");
        String coverUrl = param(request, "coverUrl");
        String description = param(request, "description");
        boolean isEdit = "1".equals(param(request, "isEdit"));

        int copies = 1;
        try {
            copies = Math.max(1, Integer.parseInt(param(request, "totalCopies")));
        } catch (NumberFormatException ignored) {
        }

        if (bookId.isEmpty() || name.isEmpty()) {
            response.sendRedirect("newBook.jsp?error=" + enc("Book ID and Title are required"));
            return;
        }
        if (category.isEmpty()) category = "General";
        if (shelf.isEmpty()) shelf = "A-01";

        // Handle uploaded cover image file if provided
        try {
            Part filePart = request.getPart("coverFile");
            if (filePart != null && filePart.getSize() > 0 && filePart.getSubmittedFileName() != null
                    && !filePart.getSubmittedFileName().isBlank()) {
                String submitted = Path.of(filePart.getSubmittedFileName()).getFileName().toString();
                String ext = ".jpg";
                int dot = submitted.lastIndexOf('.');
                if (dot >= 0) {
                    String candidate = submitted.substring(dot).toLowerCase();
                    if (candidate.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                        ext = candidate;
                    }
                }
                String uploadRelDir = "uploads/covers";
                String realUploadDir = getServletContext().getRealPath("/" + uploadRelDir);
                if (realUploadDir != null) {
                    File dir = new File(realUploadDir);
                    if (!dir.exists()) dir.mkdirs();
                    String safeName = bookId.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
                    Path target = Path.of(realUploadDir, safeName);
                    try (InputStream in = filePart.getInputStream()) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                    coverUrl = uploadRelDir + "/" + safeName;
                }
            }
        } catch (Exception ignored) {
            // Fallback to provided coverUrl if multipart upload fails
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int existingTotal = 0;
                int existingAvail = 0;
                String existingCover = "";
                boolean exists = false;
                try (PreparedStatement chk = con.prepareStatement(
                        "SELECT total_copies, available_copies, COALESCE(cover_url,'') FROM new_book WHERE bookId = ?")) {
                    chk.setString(1, bookId);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next()) {
                            exists = true;
                            existingTotal = rs.getInt(1);
                            existingAvail = rs.getInt(2);
                            existingCover = rs.getString(3);
                        }
                    }
                }
                if (coverUrl.isEmpty() && exists) {
                    coverUrl = existingCover;
                }

                int newAvail = copies;
                if (exists) {
                    int delta = copies - existingTotal;
                    newAvail = Math.max(0, existingAvail + delta);
                }

                String sql = "INSERT INTO new_book (bookId, name, publisher, price, isbn, author, category, total_copies, available_copies, shelf_location, cover_url, description) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE name=VALUES(name), publisher=VALUES(publisher), price=VALUES(price), isbn=VALUES(isbn), " +
                             "author=VALUES(author), category=VALUES(category), total_copies=VALUES(total_copies), available_copies=VALUES(available_copies), " +
                             "shelf_location=VALUES(shelf_location), cover_url=VALUES(cover_url), description=VALUES(description)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, bookId);
                    ps.setString(2, name);
                    ps.setString(3, publisher);
                    ps.setString(4, price);
                    ps.setString(5, isbn);
                    ps.setString(6, author);
                    ps.setString(7, category);
                    ps.setInt(8, copies);
                    ps.setInt(9, newAvail);
                    ps.setString(10, shelf);
                    ps.setString(11, coverUrl);
                    ps.setString(12, description);
                    ps.executeUpdate();
                }

                // Ensure physical copy barcodes exist up to requested total_copies
                for (int i = 1; i <= copies; i++) {
                    String barcode = "LIB-" + bookId + "-" + String.format("%03d", i);
                    try (PreparedStatement cps = con.prepareStatement(
                            "INSERT IGNORE INTO book_copies (book_id, barcode, book_condition, status) VALUES (?, ?, 'GOOD', 'AVAILABLE')")) {
                        cps.setString(1, bookId);
                        cps.setString(2, barcode);
                        cps.executeUpdate();
                    }
                }

                con.commit();
                String action = (isEdit || exists) ? "UPDATE_BOOK" : "ADD_BOOK";
                AuditLogger.log(username, role, action, "BOOK", "Saved book " + bookId + " (" + name + ") with " + copies + " copy/copies");
                response.sendRedirect("ViewBooksServlet?msg=" + enc((exists ? "Book updated" : "Book added") + " with " + copies + " physical copy/copies."));
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } catch (Exception e) {
            response.sendRedirect("newBook.jsp?error=" + enc("Error saving book: " + e.getMessage()));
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