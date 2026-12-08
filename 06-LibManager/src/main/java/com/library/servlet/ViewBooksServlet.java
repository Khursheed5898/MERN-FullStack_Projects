package com.library.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/ViewBooksServlet")
public class ViewBooksServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "";

        String search = trim(request.getParameter("q"));
        String advTitle = trim(request.getParameter("advTitle"));
        String advAuthor = trim(request.getParameter("advAuthor"));
        String advIsbn = trim(request.getParameter("advIsbn"));
        String advPublisher = trim(request.getParameter("advPublisher"));
        String category = trim(request.getParameter("category"));
        String publisher = trim(request.getParameter("publisher"));
        String availability = trim(request.getParameter("availability"));
        String sort = trim(request.getParameter("sort"));
        String viewMode = trim(request.getParameter("view"));
        if (viewMode.isEmpty()) viewMode = "grid";

        int pageSize = 15;
        try {
            int ps = Integer.parseInt(request.getParameter("pageSize"));
            if (ps == 10 || ps == 15 || ps == 24) pageSize = ps;
        } catch (Exception ignored) {
        }

        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(request.getParameter("page")));
        } catch (Exception ignored) {
        }

        List<String[]> books = new ArrayList<>();
        List<String[]> similarBooks = new ArrayList<>();
        Map<String, Integer> categoryFacets = new LinkedHashMap<>();
        Map<String, Integer> publisherFacets = new LinkedHashMap<>();
        Set<String> wishlistIds = new HashSet<>();
        int totalCount = 0;
        int availCount = 0;
        int outCount = 0;

        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (!search.isEmpty()) {
            where.append(" AND (b.bookId LIKE ? OR b.name LIKE ? OR b.author LIKE ? OR b.isbn LIKE ? OR b.publisher LIKE ? OR b.category LIKE ?) ");
            String p = "%" + search + "%";
            params.add(p); params.add(p); params.add(p); params.add(p); params.add(p); params.add(p);
        }
        if (!advTitle.isEmpty()) {
            where.append(" AND b.name LIKE ? ");
            params.add("%" + advTitle + "%");
        }
        if (!advAuthor.isEmpty()) {
            where.append(" AND b.author LIKE ? ");
            params.add("%" + advAuthor + "%");
        }
        if (!advIsbn.isEmpty()) {
            where.append(" AND b.isbn LIKE ? ");
            params.add("%" + advIsbn + "%");
        }
        if (!advPublisher.isEmpty()) {
            where.append(" AND b.publisher LIKE ? ");
            params.add("%" + advPublisher + "%");
        }
        if (!category.isEmpty() && !"ALL".equalsIgnoreCase(category)) {
            where.append(" AND COALESCE(NULLIF(b.category,''), 'General') = ? ");
            params.add(category);
        }
        if (!publisher.isEmpty() && !"ALL".equalsIgnoreCase(publisher)) {
            where.append(" AND COALESCE(NULLIF(b.publisher,''), 'Library Press') = ? ");
            params.add(publisher);
        }
        if ("AVAILABLE".equalsIgnoreCase(availability)) {
            where.append(" AND b.available_copies > 0 ");
        } else if ("OUT".equalsIgnoreCase(availability)) {
            where.append(" AND b.available_copies <= 0 ");
        } else if ("WISHLIST".equalsIgnoreCase(availability) && !username.isEmpty()) {
            where.append(" AND EXISTS (SELECT 1 FROM wishlist w WHERE w.book_id = b.bookId AND w.username = ?) ");
            params.add(username);
        }

        String orderBy = " ORDER BY b.name ASC ";
        if ("newest".equalsIgnoreCase(sort)) orderBy = " ORDER BY b.created_at DESC ";
        else if ("id".equalsIgnoreCase(sort)) orderBy = " ORDER BY b.bookId ASC ";
        else if ("popular".equalsIgnoreCase(sort)) orderBy = " ORDER BY borrow_cnt DESC, b.name ASC ";

        try (Connection con = DBConnection.getConnection()) {
            ensureWishlistTable(con);

            // Load user's wishlist
            if (!username.isEmpty()) {
                try (PreparedStatement wps = con.prepareStatement("SELECT book_id FROM wishlist WHERE username = ?")) {
                    wps.setString(1, username);
                    try (ResultSet wrs = wps.executeQuery()) {
                        while (wrs.next()) {
                            wishlistIds.add(wrs.getString(1));
                        }
                    }
                }
            }

            // Category facets with counts
            try (PreparedStatement cps = con.prepareStatement(
                    "SELECT COALESCE(NULLIF(category,''), 'General') AS cat, COUNT(*) AS cnt " +
                    "FROM new_book GROUP BY cat ORDER BY cnt DESC, cat ASC");
                 ResultSet crs = cps.executeQuery()) {
                while (crs.next()) {
                    categoryFacets.put(crs.getString("cat"), crs.getInt("cnt"));
                }
            }

            // Publisher facets with counts
            try (PreparedStatement pps = con.prepareStatement(
                    "SELECT COALESCE(NULLIF(publisher,''), 'Library Press') AS pub, COUNT(*) AS cnt " +
                    "FROM new_book GROUP BY pub ORDER BY cnt DESC, pub ASC LIMIT 8");
                 ResultSet prs = pps.executeQuery()) {
                while (prs.next()) {
                    publisherFacets.put(prs.getString("pub"), prs.getInt("cnt"));
                }
            }

            // Availability facet counts
            try (PreparedStatement aps = con.prepareStatement(
                    "SELECT SUM(CASE WHEN available_copies > 0 THEN 1 ELSE 0 END) AS av, " +
                    "SUM(CASE WHEN available_copies <= 0 THEN 1 ELSE 0 END) AS out_cnt FROM new_book");
                 ResultSet ars = aps.executeQuery()) {
                if (ars.next()) {
                    availCount = ars.getInt("av");
                    outCount = ars.getInt("out_cnt");
                }
            }

            // Total count for pagination
            try (PreparedStatement countPs = con.prepareStatement("SELECT COUNT(*) FROM new_book b" + where)) {
                for (int i = 0; i < params.size(); i++) {
                    countPs.setObject(i + 1, params.get(i));
                }
                try (ResultSet crs = countPs.executeQuery()) {
                    if (crs.next()) totalCount = crs.getInt(1);
                }
            }

            int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / pageSize));
            if (page > totalPages) page = totalPages;
            int offset = (page - 1) * pageSize;

            String sql = "SELECT b.bookId, b.name, COALESCE(b.author, '') AS author, COALESCE(b.isbn, '') AS isbn, " +
                         "COALESCE(NULLIF(b.category,''), 'General') AS category, COALESCE(NULLIF(b.publisher,''), 'Library Press') AS publisher, " +
                         "COALESCE(b.price, '') AS price, b.total_copies, b.available_copies, COALESCE(b.shelf_location, 'A-01') AS shelf, " +
                         "COALESCE(b.cover_url, '') AS cover_url, " +
                         "(SELECT COUNT(*) FROM book_copies c WHERE c.book_id = b.bookId AND c.book_condition IN ('DAMAGED','POOR','LOST')) AS damaged_cnt, " +
                         "(SELECT COUNT(*) FROM issue_book i WHERE i.book_id = b.bookId) + (SELECT COUNT(*) FROM return_book r WHERE r.book_id = b.bookId) AS borrow_cnt, " +
                         "COALESCE(b.description, '') AS description " +
                         "FROM new_book b" + where + orderBy + " LIMIT ? OFFSET ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                int idx = 1;
                for (Object param : params) {
                    ps.setObject(idx++, param);
                }
                ps.setInt(idx++, pageSize);
                ps.setInt(idx, offset);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        books.add(new String[] {
                            rs.getString("bookId"),
                            rs.getString("name"),
                            rs.getString("author"),
                            rs.getString("isbn"),
                            rs.getString("category"),
                            rs.getString("publisher"),
                            rs.getString("price"),
                            String.valueOf(rs.getInt("total_copies")),
                            String.valueOf(rs.getInt("available_copies")),
                            rs.getString("shelf"),
                            rs.getString("cover_url"),
                            String.valueOf(rs.getInt("damaged_cnt")),
                            rs.getString("description")
                        });
                    }
                }
            }

            // Similar book recommendations based on top result (or selected category)
            String seedBookId = !books.isEmpty() ? books.get(0)[0] : "";
            String seedCat = !books.isEmpty() ? books.get(0)[4] : (!category.isEmpty() && !"ALL".equalsIgnoreCase(category) ? category : "");
            String seedAuthor = !books.isEmpty() ? books.get(0)[2] : "";

            String simSql = "SELECT bookId, name, COALESCE(author,'') AS author, COALESCE(NULLIF(category,''),'General') AS category, " +
                            "COALESCE(NULLIF(publisher,''),'Library Press') AS publisher, available_copies, total_copies, COALESCE(cover_url,'') AS cover_url " +
                            "FROM new_book WHERE bookId <> ? AND (category = ? OR author = ?) " +
                            "ORDER BY (category = ?) DESC, available_copies DESC LIMIT 5";
            try (PreparedStatement sps = con.prepareStatement(simSql)) {
                sps.setString(1, seedBookId);
                sps.setString(2, seedCat);
                sps.setString(3, seedAuthor);
                sps.setString(4, seedCat);
                try (ResultSet srs = sps.executeQuery()) {
                    while (srs.next()) {
                        similarBooks.add(new String[] {
                            srs.getString("bookId"),
                            srs.getString("name"),
                            srs.getString("author"),
                            srs.getString("category"),
                            srs.getString("publisher"),
                            String.valueOf(srs.getInt("available_copies")),
                            String.valueOf(srs.getInt("total_copies")),
                            srs.getString("cover_url")
                        });
                    }
                }
            }
            if (similarBooks.isEmpty()) {
                try (PreparedStatement fps = con.prepareStatement(
                        "SELECT bookId, name, COALESCE(author,'') AS author, COALESCE(NULLIF(category,''),'General') AS category, " +
                        "COALESCE(NULLIF(publisher,''),'Library Press') AS publisher, available_copies, total_copies, COALESCE(cover_url,'') AS cover_url " +
                        "FROM new_book WHERE bookId <> ? ORDER BY created_at DESC LIMIT 5")) {
                    fps.setString(1, seedBookId);
                    try (ResultSet frs = fps.executeQuery()) {
                        while (frs.next()) {
                            similarBooks.add(new String[] {
                                frs.getString("bookId"),
                                frs.getString("name"),
                                frs.getString("author"),
                                frs.getString("category"),
                                frs.getString("publisher"),
                                String.valueOf(frs.getInt("available_copies")),
                                String.valueOf(frs.getInt("total_copies")),
                                frs.getString("cover_url")
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / pageSize));
        request.setAttribute("books", books);
        request.setAttribute("similarBooks", similarBooks);
        request.setAttribute("categories", new ArrayList<>(categoryFacets.keySet()));
        request.setAttribute("categoryFacets", categoryFacets);
        request.setAttribute("publisherFacets", publisherFacets);
        request.setAttribute("wishlistIds", wishlistIds);
        request.setAttribute("availCount", availCount);
        request.setAttribute("outCount", outCount);
        request.setAttribute("query", search);
        request.setAttribute("advTitle", advTitle);
        request.setAttribute("advAuthor", advAuthor);
        request.setAttribute("advIsbn", advIsbn);
        request.setAttribute("advPublisher", advPublisher);
        request.setAttribute("selectedCategory", category);
        request.setAttribute("selectedPublisher", publisher);
        request.setAttribute("selectedAvailability", availability);
        request.setAttribute("selectedSort", sort);
        request.setAttribute("viewMode", viewMode);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", totalCount);

        request.setAttribute("pageTitle", "Smart Library Search");
        request.setAttribute("activeNav", "books");

        RequestDispatcher rd = request.getRequestDispatcher("viewBooks.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "";
        String action = trim(request.getParameter("action"));
        String bookId = trim(request.getParameter("bookId"));

        if ("toggleWishlist".equalsIgnoreCase(action) && !username.isEmpty() && !bookId.isEmpty()) {
            boolean added = false;
            try (Connection con = DBConnection.getConnection()) {
                ensureWishlistTable(con);
                boolean exists = false;
                try (PreparedStatement chk = con.prepareStatement(
                        "SELECT 1 FROM wishlist WHERE username = ? AND book_id = ?")) {
                    chk.setString(1, username);
                    chk.setString(2, bookId);
                    try (ResultSet rs = chk.executeQuery()) {
                        exists = rs.next();
                    }
                }
                if (exists) {
                    try (PreparedStatement del = con.prepareStatement(
                            "DELETE FROM wishlist WHERE username = ? AND book_id = ?")) {
                        del.setString(1, username);
                        del.setString(2, bookId);
                        del.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ins = con.prepareStatement(
                            "INSERT IGNORE INTO wishlist (username, book_id) VALUES (?, ?)")) {
                        ins.setString(1, username);
                        ins.setString(2, bookId);
                        ins.executeUpdate();
                    }
                    added = true;
                }
            } catch (Exception ignored) {
            }

            if ("1".equals(request.getParameter("ajax"))) {
                response.setContentType("application/json");
                response.getWriter().write("{\"wishlisted\":" + added + "}");
                return;
            }
            String ref = request.getHeader("Referer");
            response.sendRedirect(ref != null && !ref.isEmpty() ? ref : "ViewBooksServlet");
            return;
        }
        doGet(request, response);
    }

    private void ensureWishlistTable(Connection con) {
        try (Statement st = con.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS wishlist (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL, " +
                "book_id VARCHAR(50) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE KEY uq_wish (username, book_id))"
            );
        } catch (Exception ignored) {
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}