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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/AuditLogsServlet")
public class AuditLogsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        List<String[]> logs = new ArrayList<>();

        String sql = "SELECT id, username, COALESCE(user_role,'') AS user_role, action, COALESCE(entity,'') AS entity, COALESCE(details,'') AS details, created_at FROM audit_logs ";
        boolean hasQ = q != null && !q.isBlank();
        if (hasQ) {
            sql += "WHERE username LIKE ? OR action LIKE ? OR entity LIKE ? OR details LIKE ? ";
        }
        sql += "ORDER BY id DESC LIMIT 100";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (hasQ) {
                String pat = "%" + q.trim() + "%";
                ps.setString(1, pat); ps.setString(2, pat); ps.setString(3, pat); ps.setString(4, pat);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("username"),
                        rs.getString("user_role"),
                        rs.getString("action"),
                        rs.getString("entity"),
                        rs.getString("details"),
                        String.valueOf(rs.getTimestamp("created_at"))
                    });
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("logs", logs);
        request.setAttribute("query", hasQ ? q.trim() : "");
        request.setAttribute("pageTitle", "Security Audit Logs");
        request.setAttribute("activeNav", "audit");
        RequestDispatcher rd = request.getRequestDispatcher("auditLogs.jsp");
        rd.forward(request, response);
    }
}
