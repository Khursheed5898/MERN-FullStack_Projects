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

@WebServlet("/FinesServlet")
public class FinesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String role = RoleUtil.getRole(session);
        String memberId = session != null ? (String) session.getAttribute("memberId") : "";

        List<String[]> fines = new ArrayList<>();
        List<String[]> payments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            String fSql = RoleUtil.isStaff(role)
                ? "SELECT id, member_id, COALESCE(member_name,'') AS member_name, COALESCE(book_id,'') AS book_id, COALESCE(book_name,'') AS book_name, amount, paid_amount, status, COALESCE(reason,'') AS reason, created_at FROM fines ORDER BY id DESC"
                : "SELECT id, member_id, COALESCE(member_name,'') AS member_name, COALESCE(book_id,'') AS book_id, COALESCE(book_name,'') AS book_name, amount, paid_amount, status, COALESCE(reason,'') AS reason, created_at FROM fines WHERE member_id = ? ORDER BY id DESC";

            try (PreparedStatement ps = con.prepareStatement(fSql)) {
                if (!RoleUtil.isStaff(role)) ps.setString(1, memberId != null ? memberId : "");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double amt = rs.getDouble("amount");
                        double paid = rs.getDouble("paid_amount");
                        fines.add(new String[] {
                            String.valueOf(rs.getInt("id")),
                            rs.getString("member_id"),
                            rs.getString("member_name"),
                            rs.getString("book_id"),
                            rs.getString("book_name"),
                            String.format("%.2f", amt),
                            String.format("%.2f", paid),
                            String.format("%.2f", Math.max(0, amt - paid)),
                            rs.getString("status"),
                            rs.getString("reason"),
                            String.valueOf(rs.getTimestamp("created_at"))
                        });
                    }
                }
            }

            String pSql = RoleUtil.isStaff(role)
                ? "SELECT receipt_no, member_id, amount, payment_method, COALESCE(collected_by,'') AS collected_by, paid_at FROM payments ORDER BY id DESC LIMIT 30"
                : "SELECT receipt_no, member_id, amount, payment_method, COALESCE(collected_by,'') AS collected_by, paid_at FROM payments WHERE member_id = ? ORDER BY id DESC LIMIT 30";
            try (PreparedStatement ps = con.prepareStatement(pSql)) {
                if (!RoleUtil.isStaff(role)) ps.setString(1, memberId != null ? memberId : "");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        payments.add(new String[] {
                            rs.getString("receipt_no"),
                            rs.getString("member_id"),
                            String.format("%.2f", rs.getDouble("amount")),
                            rs.getString("payment_method"),
                            rs.getString("collected_by"),
                            String.valueOf(rs.getTimestamp("paid_at"))
                        });
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("fines", fines);
        request.setAttribute("payments", payments);
        request.setAttribute("pageTitle", "Fines & Payments");
        request.setAttribute("activeNav", "fines");

        RequestDispatcher rd = request.getRequestDispatcher("fines.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String staffUser = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);

        if (!RoleUtil.canManageFines(role)) {
            response.sendRedirect("FinesServlet?error=" + enc("Only Admin, Librarian, or Accountant can record payments."));
            return;
        }

        String action = request.getParameter("action");
        int fineId = 0;
        try { fineId = Integer.parseInt(request.getParameter("fineId")); } catch (Exception ignored) {}

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if ("waive".equals(action)) {
                    if (!RoleUtil.canWaiveFines(role)) {
                        con.rollback();
                        response.sendRedirect("FinesServlet?error=" + enc("Only Super Admin or Accountant can waive fines."));
                        return;
                    }
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE fines SET status = 'WAIVED', waived_by = ? WHERE id = ?")) {
                        ps.setString(1, staffUser);
                        ps.setInt(2, fineId);
                        ps.executeUpdate();
                    }
                    con.commit();
                    AuditLogger.log(staffUser, role, "WAIVE_FINE", "FINES", "Waived fine #" + fineId);
                    response.sendRedirect("FinesServlet?msg=" + enc("Fine #" + fineId + " waived."));
                    return;
                }

                // Pay (partial or full)
                double payAmount = Double.parseDouble(request.getParameter("payAmount"));
                String method = request.getParameter("paymentMethod");
                if (method == null || method.isBlank()) method = "CASH";

                String memberId;
                double totalAmt;
                double paidAmt;
                try (PreparedStatement sel = con.prepareStatement("SELECT member_id, amount, paid_amount FROM fines WHERE id = ?")) {
                    sel.setInt(1, fineId);
                    try (ResultSet rs = sel.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            response.sendRedirect("FinesServlet?error=" + enc("Fine record not found."));
                            return;
                        }
                        memberId = rs.getString("member_id");
                        totalAmt = rs.getDouble("amount");
                        paidAmt = rs.getDouble("paid_amount");
                    }
                }

                double remaining = Math.max(0, totalAmt - paidAmt);
                double applied = Math.min(remaining, Math.max(0.01, payAmount));
                double newPaid = paidAmt + applied;
                String newStatus = (newPaid + 0.001 >= totalAmt) ? "PAID" : "PARTIAL";

                try (PreparedStatement upd = con.prepareStatement("UPDATE fines SET paid_amount = ?, status = ? WHERE id = ?")) {
                    upd.setDouble(1, newPaid);
                    upd.setString(2, newStatus);
                    upd.setInt(3, fineId);
                    upd.executeUpdate();
                }

                String receiptNo = "RCP-" + System.currentTimeMillis() % 1000000;
                try (PreparedStatement ins = con.prepareStatement(
                        "INSERT INTO payments (fine_id, member_id, amount, payment_method, receipt_no, collected_by) VALUES (?, ?, ?, ?, ?, ?)")) {
                    ins.setInt(1, fineId);
                    ins.setString(2, memberId);
                    ins.setDouble(3, applied);
                    ins.setString(4, method);
                    ins.setString(5, receiptNo);
                    ins.setString(6, staffUser);
                    ins.executeUpdate();
                }

                con.commit();
                AuditLogger.log(staffUser, role, "PAY_FINE", "FINES",
                        "Collected Rs. " + applied + " for fine #" + fineId + " (Receipt: " + receiptNo + ")");
                AuditLogger.notifyMember(memberId, "PAYMENT", "Payment Receipt " + receiptNo,
                        "Payment of Rs. " + String.format("%.2f", applied) + " received via " + method + ".");
                response.sendRedirect("FinesServlet?msg=" + enc("Payment recorded! Receipt: " + receiptNo));
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } catch (Exception e) {
            response.sendRedirect("FinesServlet?error=" + enc("Payment error: " + e.getMessage()));
        }
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
