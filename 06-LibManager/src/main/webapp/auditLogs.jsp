<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("logs") == null) {
        response.sendRedirect("AuditLogsServlet");
        return;
    }
    List<String[]> logs = (List<String[]>) request.getAttribute("logs");
    String q = (String) request.getAttribute("query");
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Security &amp; Activity Audit Trail (Latest <%= logs.size() %>)</h2>
        <form action="AuditLogsServlet" method="get" style="display:flex; gap:8px;">
            <input class="input" type="text" name="q" value="<%= RoleUtil.esc(q) %>" placeholder="Filter user, action, details...">
            <button type="submit" class="btn btn-primary btn-sm">Filter</button>
        </form>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr><th>#</th><th>User</th><th>Role</th><th>Action</th><th>Entity</th><th>Details</th><th>Timestamp</th></tr>
            </thead>
            <tbody>
            <% if (logs.isEmpty()) { %>
                <tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No audit records found.</td></tr>
            <% } else { for (String[] l : logs) { %>
                <tr>
                    <td>#<%= RoleUtil.esc(l[0]) %></td>
                    <td><strong><%= RoleUtil.esc(l[1]) %></strong></td>
                    <td><span class="role-tag"><%= RoleUtil.esc(l[2]) %></span></td>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(l[3]) %></span></td>
                    <td><%= RoleUtil.esc(l[4]) %></td>
                    <td><%= RoleUtil.esc(l[5]) %></td>
                    <td style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(l[6]) %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
