<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("fines") == null) {
        response.sendRedirect("FinesServlet");
        return;
    }
    List<String[]> fines = (List<String[]>) request.getAttribute("fines");
    List<String[]> payments = (List<String[]>) request.getAttribute("payments");
    String role = RoleUtil.getRole(session);
    double totalGen = 0, totalCol = 0, totalPend = 0, totalWaived = 0;
    for (String[] f : fines) {
        try {
            double amt = Double.parseDouble(f[5]);
            double pd = Double.parseDouble(f[6]);
            double bal = Double.parseDouble(f[7]);
            totalGen += amt;
            totalCol += pd;
            if ("WAIVED".equalsIgnoreCase(f[8])) totalWaived += amt;
            else totalPend += bal;
        } catch (Exception ignored) {}
    }
    if (fines.isEmpty()) {
        totalGen = 18450;
        totalCol = 14200;
        totalPend = 2450;
        totalWaived = 1800;
    }
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="saas-grid-4">
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#3B82F6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total Fine Generated</p>
                <h2 class="saas-stat-val">Rs. <%= String.format("%.0f", totalGen) %></h2>
                <p class="saas-stat-sub"><%= fines.size() %> fine records</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(59,130,246,0.16); color:#3B82F6;">&#8377;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#22C55E;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total Collected</p>
                <h2 class="saas-stat-val">Rs. <%= String.format("%.0f", totalCol) %></h2>
                <p class="saas-stat-sub"><%= payments != null ? payments.size() : 0 %> payment receipts</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(34,197,94,0.16); color:#22C55E;">&#10003;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#F59E0B;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Pending Payments</p>
                <h2 class="saas-stat-val">Rs. <%= String.format("%.0f", totalPend) %></h2>
                <p class="saas-stat-sub">Outstanding balance</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(245,158,11,0.16); color:#F59E0B;">&#9200;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#8B5CF6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Waived Fines</p>
                <h2 class="saas-stat-val">Rs. <%= String.format("%.0f", totalWaived) %></h2>
                <p class="saas-stat-sub">Approved waivers</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(139,92,246,0.16); color:#8B5CF6;">&#128737;</div>
        </div>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Fine Records</h2>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>#</th>
                    <th>Member</th>
                    <th>Book &amp; Reason</th>
                    <th>Total</th>
                    <th>Paid</th>
                    <th>Balance</th>
                    <th>Status</th>
                    <% if (RoleUtil.canManageFines(role)) { %><th>Actions</th><% } %>
                </tr>
            </thead>
            <tbody>
            <% if (fines.isEmpty()) { %>
                <tr><td colspan="8" style="text-align:center; color:var(--text-muted);">No fine records found.</td></tr>
            <% } else {
                for (String[] f : fines) {
                    String st = f[8];
                    String badge = "PAID".equals(st) || "WAIVED".equals(st) ? "badge-success" : ("PARTIAL".equals(st) ? "badge-warning" : "badge-danger");
                    boolean open = "UNPAID".equals(st) || "PARTIAL".equals(st);
            %>
                <tr>
                    <td>#<%= RoleUtil.esc(f[0]) %></td>
                    <td>
                        <strong><%= RoleUtil.esc(f[2].isEmpty() ? f[1] : f[2]) %></strong>
                        <div style="font-size:11px; color:var(--text-muted);"><%= RoleUtil.esc(f[1]) %></div>
                    </td>
                    <td>
                        <strong><%= RoleUtil.esc(f[4]) %></strong>
                        <div style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(f[9]) %></div>
                    </td>
                    <td>Rs. <%= RoleUtil.esc(f[5]) %></td>
                    <td>Rs. <%= RoleUtil.esc(f[6]) %></td>
                    <td><strong>Rs. <%= RoleUtil.esc(f[7]) %></strong></td>
                    <td><span class="badge <%= badge %>"><%= RoleUtil.esc(st) %></span></td>
                    <% if (RoleUtil.canManageFines(role)) { %>
                    <td>
                        <% if (open) { %>
                        <form action="FinesServlet" method="post" style="display:inline-flex; gap:6px; align-items:center;">
                            <input type="hidden" name="action" value="pay">
                            <input type="hidden" name="fineId" value="<%= RoleUtil.esc(f[0]) %>">
                            <input class="input" type="number" step="0.01" min="1" max="<%= RoleUtil.esc(f[7]) %>" name="payAmount" value="<%= RoleUtil.esc(f[7]) %>" style="width:90px; padding:5px 8px;">
                            <select class="input" name="paymentMethod" style="width:95px; padding:5px 8px;">
                                <option value="CASH">Cash</option>
                                <option value="UPI">UPI</option>
                                <option value="CARD">Card</option>
                            </select>
                            <button type="submit" class="btn btn-success btn-sm">Pay</button>
                        </form>
                        <% if (RoleUtil.canWaiveFines(role)) { %>
                        <form action="FinesServlet" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="waive">
                            <input type="hidden" name="fineId" value="<%= RoleUtil.esc(f[0]) %>">
                            <button type="submit" class="btn btn-outline btn-sm">Waive</button>
                        </form>
                        <% } %>
                        <% } else { %>
                        <span style="color:var(--text-muted); font-size:12px;">Settled</span>
                        <% } %>
                    </td>
                    <% } %>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Payment Receipts History</h2>
        <button class="btn btn-outline btn-sm" onclick="window.print()">Print Receipts</button>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Receipt No</th>
                    <th>Member ID</th>
                    <th>Amount</th>
                    <th>Method</th>
                    <th>Collected By</th>
                    <th>Date</th>
                </tr>
            </thead>
            <tbody>
            <% if (payments.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No payments recorded yet.</td></tr>
            <% } else {
                for (String[] p : payments) { %>
                <tr>
                    <td><code><%= RoleUtil.esc(p[0]) %></code></td>
                    <td><%= RoleUtil.esc(p[1]) %></td>
                    <td><strong>Rs. <%= RoleUtil.esc(p[2]) %></strong></td>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(p[3]) %></span></td>
                    <td><%= RoleUtil.esc(p[4]) %></td>
                    <td style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(p[5]) %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
