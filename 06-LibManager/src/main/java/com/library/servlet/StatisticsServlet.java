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

@WebServlet("/StatisticsServlet")
public class StatisticsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Transaction> issueList = new ArrayList<>();
        List<Transaction> returnList = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = con.prepareStatement("SELECT * FROM issue_book ORDER BY id DESC");
                 ResultSet rs1 = ps1.executeQuery()) {
                while (rs1.next()) {
                    Transaction t = new Transaction();
                    t.setStudentId(rs1.getString("student_id"));
                    t.setStudentName(rs1.getString("student_name"));
                    t.setBookId(rs1.getString("book_id"));
                    t.setBookName(rs1.getString("book_name"));
                    t.setIssueDate(rs1.getString("issue_date"));
                    t.setDueDate(rs1.getString("due_date"));
                    issueList.add(t);
                }
            }

            try (PreparedStatement ps2 = con.prepareStatement("SELECT * FROM return_book ORDER BY id DESC LIMIT 100");
                 ResultSet rs2 = ps2.executeQuery()) {
                while (rs2.next()) {
                    Transaction t = new Transaction();
                    t.setStudentId(rs2.getString("student_id"));
                    t.setStudentName(rs2.getString("student_name"));
                    t.setBookId(rs2.getString("book_id"));
                    t.setBookName(rs2.getString("book_name"));
                    t.setDueDate(rs2.getString("due_date"));
                    t.setReturnDate(rs2.getString("return_date"));
                    returnList.add(t);
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("issueList", issueList);
        request.setAttribute("returnList", returnList);
        request.setAttribute("pageTitle", "Reports & Analytics");
        request.setAttribute("activeNav", "stats");
        RequestDispatcher rd = request.getRequestDispatcher("statistics.jsp");
        rd.forward(request, response);
    }
}
