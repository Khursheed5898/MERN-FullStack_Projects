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

@WebServlet("/ViewStudentsServlet")
public class ViewStudentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = request.getParameter("q");
        String typeFilter = request.getParameter("type");
        List<String[]> students = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT studentId, name, COALESCE(course,'') AS course, COALESCE(branch,'') AS branch, " +
            "COALESCE(member_type,'STUDENT') AS member_type, COALESCE(email,'') AS email, " +
            "COALESCE(phone,'') AS phone, COALESCE(status,'ACTIVE') AS status, " +
            "COALESCE(max_books,3) AS max_books, COALESCE(CAST(expiry_date AS CHAR),'') AS expiry_date " +
            "FROM new_student WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) {
            sql.append(" AND (studentId LIKE ? OR name LIKE ? OR course LIKE ? OR branch LIKE ? OR email LIKE ?) ");
            String p = "%" + search.trim() + "%";
            params.add(p); params.add(p); params.add(p); params.add(p); params.add(p);
        }
        if (typeFilter != null && !typeFilter.isBlank() && !"ALL".equalsIgnoreCase(typeFilter)) {
            sql.append(" AND member_type = ? ");
            params.add(typeFilter.trim().toUpperCase());
        }
        sql.append(" ORDER BY name ASC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(new String[] {
                        rs.getString("studentId"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("branch"),
                        rs.getString("member_type"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        String.valueOf(rs.getInt("max_books")),
                        rs.getString("expiry_date")
                    });
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("students", students);
        request.setAttribute("query", hasSearch ? search.trim() : "");
        request.setAttribute("selectedType", typeFilter != null ? typeFilter : "ALL");
        request.setAttribute("pageTitle", "Members Directory");
        request.setAttribute("activeNav", "members");

        RequestDispatcher rd = request.getRequestDispatcher("viewStudents.jsp");
        rd.forward(request, response);
    }
}
