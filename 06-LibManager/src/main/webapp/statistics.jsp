<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, java.time.LocalDate, com.library.servlet.Transaction, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("issueList") == null) {
        response.sendRedirect("StatisticsServlet");
        return;
    }
    List<Transaction> issueList = (List<Transaction>) request.getAttribute("issueList");
    List<Transaction> returnList = (List<Transaction>) request.getAttribute("returnList");
    String today = LocalDate.now().toString();
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Export Reports (Excel / CSV / Print PDF)</h2>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
            <a href="ExportReportServlet?type=circulation" class="btn btn-primary btn-sm">Export Circulation CSV</a>
            <a href="ExportReportServlet?type=inventory" class="btn btn-outline btn-sm">Export Inventory CSV</a>
            <a href="ExportReportServlet?type=fines" class="btn btn-outline btn-sm">Export Fines CSV</a>
            <button onclick="window.print()" class="btn btn-outline btn-sm">Print / Save PDF</button>
        </div>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Currently Issued Books (<%= issueList.size() %>)</h2>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Member ID</th>
                    <th>Member Name</th>
                    <th>Book ID</th>
                    <th>Book Title</th>
                    <th>Issue Date</th>
                    <th>Due Date</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
            <% if (issueList.isEmpty()) { %>
                <tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No active issued books.</td></tr>
            <% } else {
                for (Transaction t : issueList) {
                    boolean overdue = t.getDueDate() != null && t.getDueDate().compareTo(today) < 0;
            %>
                <tr>
                    <td><%= RoleUtil.esc(t.getStudentId()) %></td>
                    <td><%= RoleUtil.esc(t.getStudentName()) %></td>
                    <td><%= RoleUtil.esc(t.getBookId()) %></td>
                    <td><strong><%= RoleUtil.esc(t.getBookName()) %></strong></td>
                    <td><%= RoleUtil.esc(t.getIssueDate()) %></td>
                    <td><%= RoleUtil.esc(t.getDueDate()) %></td>
                    <td><span class="badge <%= overdue ? "badge-danger" : "badge-info" %>"><%= overdue ? "OVERDUE" : "ISSUED" %></span></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Recent Returned Books (<%= returnList.size() %>)</h2>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Member ID</th>
                    <th>Member Name</th>
                    <th>Book ID</th>
                    <th>Book Title</th>
                    <th>Due Date</th>
                    <th>Return Date</th>
                </tr>
            </thead>
            <tbody>
            <% if (returnList.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No returned books recorded.</td></tr>
            <% } else {
                for (Transaction t : returnList) { %>
                <tr>
                    <td><%= RoleUtil.esc(t.getStudentId()) %></td>
                    <td><%= RoleUtil.esc(t.getStudentName()) %></td>
                    <td><%= RoleUtil.esc(t.getBookId()) %></td>
                    <td><strong><%= RoleUtil.esc(t.getBookName()) %></strong></td>
                    <td><%= RoleUtil.esc(t.getDueDate()) %></td>
                    <td><%= RoleUtil.esc(t.getReturnDate()) %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
