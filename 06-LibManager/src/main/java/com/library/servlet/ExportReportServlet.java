package com.library.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/ExportReportServlet")
public class ExportReportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = request.getParameter("type");
        if (type == null || type.isBlank()) type = "circulation";

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"lms_" + type + "_report.csv\"");

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection()) {
            if ("inventory".equalsIgnoreCase(type)) {
                out.println("BookID,Title,Author,ISBN,Category,Publisher,Price,TotalCopies,AvailableCopies,Shelf");
                try (PreparedStatement ps = con.prepareStatement("SELECT bookId, name, author, isbn, category, publisher, price, total_copies, available_copies, shelf_location FROM new_book");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.printf("%s,%s,%s,%s,%s,%s,%s,%d,%d,%s%n",
                            csv(rs.getString(1)), csv(rs.getString(2)), csv(rs.getString(3)), csv(rs.getString(4)),
                            csv(rs.getString(5)), csv(rs.getString(6)), csv(rs.getString(7)),
                            rs.getInt(8), rs.getInt(9), csv(rs.getString(10)));
                    }
                }
            } else if ("fines".equalsIgnoreCase(type)) {
                out.println("FineID,MemberID,MemberName,BookName,Amount,PaidAmount,Status,Reason");
                try (PreparedStatement ps = con.prepareStatement("SELECT id, member_id, member_name, book_name, amount, paid_amount, status, reason FROM fines");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.printf("%d,%s,%s,%s,%.2f,%.2f,%s,%s%n",
                            rs.getInt(1), csv(rs.getString(2)), csv(rs.getString(3)), csv(rs.getString(4)),
                            rs.getDouble(5), rs.getDouble(6), csv(rs.getString(7)), csv(rs.getString(8)));
                    }
                }
            } else {
                out.println("Type,MemberID,MemberName,BookID,BookName,IssueOrDueDate,DueOrReturnDate");
                try (PreparedStatement ps = con.prepareStatement("SELECT student_id, student_name, book_id, book_name, issue_date, due_date FROM issue_book");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.printf("ISSUED,%s,%s,%s,%s,%s,%s%n",
                            csv(rs.getString(1)), csv(rs.getString(2)), csv(rs.getString(3)),
                            csv(rs.getString(4)), csv(rs.getString(5)), csv(rs.getString(6)));
                    }
                }
                try (PreparedStatement ps = con.prepareStatement("SELECT student_id, student_name, book_id, book_name, due_date, return_date FROM return_book");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.printf("RETURNED,%s,%s,%s,%s,%s,%s%n",
                            csv(rs.getString(1)), csv(rs.getString(2)), csv(rs.getString(3)),
                            csv(rs.getString(4)), csv(rs.getString(5)), csv(rs.getString(6)));
                    }
                }
            }
        } catch (Exception e) {
            response.getWriter().println("Error: " + e.getMessage());
        }
    }

    private String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
