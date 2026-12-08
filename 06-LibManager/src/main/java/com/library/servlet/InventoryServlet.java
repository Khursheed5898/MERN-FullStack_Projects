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

@WebServlet("/InventoryServlet")
public class InventoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String[]> suppliers = new ArrayList<>();
        List<String[]> purchases = new ArrayList<>();
        List<String[]> lowStock = new ArrayList<>();
        double inventoryValuation = 0;

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT id, name, COALESCE(contact_person,'') AS cp, COALESCE(email,'') AS email, COALESCE(phone,'') AS phone FROM suppliers ORDER BY id DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("cp"),
                        rs.getString("email"),
                        rs.getString("phone")
                    });
                }
            }

            try (PreparedStatement ps = con.prepareStatement("SELECT id, COALESCE(supplier_name,'') AS sname, COALESCE(book_id,'') AS bid, book_title, quantity, unit_cost, total_cost, status, ordered_at FROM purchases ORDER BY id DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    purchases.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("sname"),
                        rs.getString("bid"),
                        rs.getString("book_title"),
                        String.valueOf(rs.getInt("quantity")),
                        String.format("%.2f", rs.getDouble("unit_cost")),
                        String.format("%.2f", rs.getDouble("total_cost")),
                        rs.getString("status"),
                        String.valueOf(rs.getTimestamp("ordered_at"))
                    });
                }
            }

            try (PreparedStatement ps = con.prepareStatement("SELECT bookId, name, total_copies, available_copies, COALESCE(price,'0') AS price FROM new_book ORDER BY available_copies ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int avail = rs.getInt("available_copies");
                    int total = rs.getInt("total_copies");
                    double p = 0;
                    try { p = Double.parseDouble(rs.getString("price").replaceAll("[^0-9.]", "")); } catch (Exception ignored) {}
                    inventoryValuation += p * total;
                    if (avail <= 1) {
                        lowStock.add(new String[] {
                            rs.getString("bookId"),
                            rs.getString("name"),
                            String.valueOf(avail),
                            String.valueOf(total)
                        });
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("suppliers", suppliers);
        request.setAttribute("purchases", purchases);
        request.setAttribute("lowStock", lowStock);
        request.setAttribute("inventoryValuation", String.format("%.2f", inventoryValuation));
        request.setAttribute("pageTitle", "Inventory & Acquisition");
        request.setAttribute("activeNav", "inventory");

        RequestDispatcher rd = request.getRequestDispatcher("inventory.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session != null ? (String) session.getAttribute("username") : "SYSTEM";
        String role = RoleUtil.getRole(session);
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("addSupplier".equals(action)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO suppliers (name, contact_person, email, phone) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, request.getParameter("name"));
                    ps.setString(2, request.getParameter("contactPerson"));
                    ps.setString(3, request.getParameter("email"));
                    ps.setString(4, request.getParameter("phone"));
                    ps.executeUpdate();
                }
                AuditLogger.log(username, role, "ADD_SUPPLIER", "INVENTORY", "Added supplier: " + request.getParameter("name"));
                response.sendRedirect("InventoryServlet?msg=" + enc("Supplier added."));
                return;
            }

            if ("addPurchase".equals(action)) {
                int qty = Math.max(1, Integer.parseInt(request.getParameter("quantity")));
                double unitCost = Double.parseDouble(request.getParameter("unitCost"));
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO purchases (supplier_name, book_id, book_title, quantity, unit_cost, total_cost, status, ordered_by) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'ORDERED', ?)")) {
                    ps.setString(1, request.getParameter("supplierName"));
                    ps.setString(2, request.getParameter("bookId"));
                    ps.setString(3, request.getParameter("bookTitle"));
                    ps.setInt(4, qty);
                    ps.setDouble(5, unitCost);
                    ps.setDouble(6, qty * unitCost);
                    ps.setString(7, username);
                    ps.executeUpdate();
                }
                AuditLogger.log(username, role, "CREATE_PO", "INVENTORY", "Ordered " + qty + "x " + request.getParameter("bookTitle"));
                response.sendRedirect("InventoryServlet?msg=" + enc("Purchase order created."));
                return;
            }

            if ("receivePurchase".equals(action)) {
                int poId = Integer.parseInt(request.getParameter("poId"));
                con.setAutoCommit(false);
                try {
                    String bookId = "";
                    int qty = 0;
                    try (PreparedStatement sel = con.prepareStatement("SELECT book_id, quantity, status FROM purchases WHERE id = ?")) {
                        sel.setInt(1, poId);
                        try (ResultSet rs = sel.executeQuery()) {
                            if (rs.next() && !"RECEIVED".equalsIgnoreCase(rs.getString("status"))) {
                                bookId = rs.getString("book_id");
                                qty = rs.getInt("quantity");
                            }
                        }
                    }
                    try (PreparedStatement upd = con.prepareStatement("UPDATE purchases SET status = 'RECEIVED' WHERE id = ?")) {
                        upd.setInt(1, poId);
                        upd.executeUpdate();
                    }
                    if (bookId != null && !bookId.isBlank() && qty > 0) {
                        try (PreparedStatement ubook = con.prepareStatement(
                                "UPDATE new_book SET total_copies = total_copies + ?, available_copies = available_copies + ? WHERE bookId = ?")) {
                            ubook.setInt(1, qty);
                            ubook.setInt(2, qty);
                            ubook.setString(3, bookId);
                            ubook.executeUpdate();
                        }
                    }
                    con.commit();
                    AuditLogger.log(username, role, "RECEIVE_PO", "INVENTORY", "Received PO #" + poId);
                    response.sendRedirect("InventoryServlet?msg=" + enc("Purchase order marked as RECEIVED and stock updated."));
                } catch (Exception ex) {
                    con.rollback();
                    throw ex;
                }
            }
        } catch (Exception e) {
            response.sendRedirect("InventoryServlet?error=" + enc(e.getMessage()));
        }
    }

    private String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
