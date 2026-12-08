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

@WebServlet("/ELibraryServlet")
public class ELibraryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String trackId = request.getParameter("trackDownload");
        if (trackId != null && !trackId.isBlank()) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT file_url, allow_download FROM digital_resources WHERE id = ?")) {
                ps.setInt(1, Integer.parseInt(trackId));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String url = rs.getString("file_url");
                        try (PreparedStatement ups = con.prepareStatement("UPDATE digital_resources SET downloads = downloads + 1 WHERE id = ?")) {
                            ups.setInt(1, Integer.parseInt(trackId));
                            ups.executeUpdate();
                        }
                        response.sendRedirect(url);
                        return;
                    }
                }
            } catch (Exception ignored) {}
        }

        List<String[]> resources = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id, title, COALESCE(author,'') AS author, COALESCE(category,'General') AS category, resource_type, file_url, access_role, allow_download, downloads, COALESCE(description,'') AS description FROM digital_resources ORDER BY id DESC LIMIT 20");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resources.add(new String[] {
                    String.valueOf(rs.getInt("id")),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getString("resource_type"),
                    rs.getString("file_url"),
                    rs.getString("access_role"),
                    String.valueOf(rs.getInt("allow_download")),
                    String.valueOf(rs.getInt("downloads")),
                    rs.getString("description")
                });
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("resources", resources);
        request.setAttribute("pageTitle", "E-Library & Digital Resources");
        request.setAttribute("activeNav", "elibrary");
        RequestDispatcher rd = request.getRequestDispatcher("elibrary.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        if (!RoleUtil.canManageBooks(role)) {
            response.sendRedirect("ELibraryServlet?error=" + URLEncoder.encode("Only Admin/Librarian can publish digital resources.", StandardCharsets.UTF_8));
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO digital_resources (title, author, category, resource_type, file_url, access_role, allow_download, description, uploaded_by) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, request.getParameter("title"));
            ps.setString(2, request.getParameter("author"));
            ps.setString(3, request.getParameter("category"));
            ps.setString(4, request.getParameter("resourceType"));
            ps.setString(5, request.getParameter("fileUrl"));
            ps.setString(6, request.getParameter("accessRole"));
            ps.setInt(7, "1".equals(request.getParameter("allowDownload")) ? 1 : 0);
            ps.setString(8, request.getParameter("description"));
            ps.setString(9, username);
            ps.executeUpdate();

            AuditLogger.log(username, role, "ADD_EBOOK", "ELIBRARY", "Added digital resource: " + request.getParameter("title"));
            response.sendRedirect("ELibraryServlet?msg=" + URLEncoder.encode("Digital resource published.", StandardCharsets.UTF_8));
        } catch (Exception e) {
            response.sendRedirect("ELibraryServlet?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
        }
    }
}
