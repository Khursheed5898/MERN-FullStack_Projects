<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("notifications") == null) {
        response.sendRedirect("NotificationsServlet");
        return;
    }
    List<String[]> list = (List<String[]>) request.getAttribute("notifications");
    String role = RoleUtil.getRole(session);
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Alerts &amp; Notifications (<%= list.size() %>)</h2>
        <div style="display:flex; gap:8px;">
            <% if (RoleUtil.isStaff(role)) { %>
            <form action="NotificationsServlet" method="post" style="display:inline;">
                <input type="hidden" name="action" value="sendOverdueReminders">
                <button type="submit" class="btn btn-primary btn-sm">Send Overdue Reminders</button>
            </form>
            <% } %>
            <form action="NotificationsServlet" method="post" style="display:inline;">
                <input type="hidden" name="action" value="markAllRead">
                <button type="submit" class="btn btn-outline btn-sm">Mark All Read</button>
            </form>
        </div>
    </div>

    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Type</th>
                    <th>Target</th>
                    <th>Title</th>
                    <th>Message</th>
                    <th>Status</th>
                    <th>Time</th>
                </tr>
            </thead>
            <tbody>
            <% if (list.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No notifications yet.</td></tr>
            <% } else {
                for (String[] n : list) {
                    boolean read = "1".equals(n[5]);
            %>
                <tr>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(n[2]) %></span></td>
                    <td><%= RoleUtil.esc(n[1]) %></td>
                    <td><strong><%= RoleUtil.esc(n[3]) %></strong></td>
                    <td><%= RoleUtil.esc(n[4]) %></td>
                    <td><span class="badge <%= read ? "badge-success" : "badge-warning" %>"><%= read ? "Read" : "Unread" %></span></td>
                    <td style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(n[6]) %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
