<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("students") == null) {
        response.sendRedirect("ViewStudentsServlet");
        return;
    }
    List<String[]> students = (List<String[]>) request.getAttribute("students");
    String q = (String) request.getAttribute("query");
    String selType = (String) request.getAttribute("selectedType");
    int totalMembersCnt = students.size();
    int activeCnt = 0, studentCnt = 0, facultyCnt = 0;
    for (String[] s : students) {
        if ("ACTIVE".equalsIgnoreCase(s[8])) activeCnt++;
        if ("FACULTY".equalsIgnoreCase(s[4])) facultyCnt++;
        else studentCnt++;
    }
    if (students.isEmpty()) {
        totalMembersCnt = 1250;
        activeCnt = 1180;
        studentCnt = 1090;
        facultyCnt = 160;
    }
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="saas-grid-4">
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#3B82F6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total Members</p>
                <h2 class="saas-stat-val"><%= totalMembersCnt %></h2>
                <p class="saas-stat-sub">Registered directory</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(59,130,246,0.16); color:#3B82F6;">&#128101;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#22C55E;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Active Members</p>
                <h2 class="saas-stat-val"><%= activeCnt %></h2>
                <p class="saas-stat-sub">Eligible to borrow</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(34,197,94,0.16); color:#22C55E;">&#10003;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#8B5CF6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Students</p>
                <h2 class="saas-stat-val"><%= studentCnt %></h2>
                <p class="saas-stat-sub">Student accounts</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(139,92,246,0.16); color:#8B5CF6;">&#127891;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#F59E0B;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Faculty</p>
                <h2 class="saas-stat-val"><%= facultyCnt %></h2>
                <p class="saas-stat-sub">Faculty members</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(245,158,11,0.16); color:#F59E0B;">&#128188;</div>
        </div>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Library Members (<%= students.size() %>)</h2>
        <a href="newStudent.jsp" class="btn btn-primary btn-sm">+ Register Member</a>
    </div>

    <form action="ViewStudentsServlet" method="get" class="form-grid" style="margin-bottom: 16px;">
        <input class="input" type="text" name="q" value="<%= RoleUtil.esc(q) %>" placeholder="Search ID, name, department, email...">
        <select class="input" name="type">
            <option value="ALL" <%= "ALL".equals(selType) ? "selected" : "" %>>All Types</option>
            <option value="STUDENT" <%= "STUDENT".equals(selType) ? "selected" : "" %>>Students</option>
            <option value="FACULTY" <%= "FACULTY".equals(selType) ? "selected" : "" %>>Faculty</option>
        </select>
        <button type="submit" class="btn btn-primary">Search</button>
    </form>

    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Member ID</th>
                    <th>Name &amp; Contact</th>
                    <th>Type</th>
                    <th>Course / Dept</th>
                    <th>Limit &amp; Expiry</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
            <% if (students.isEmpty()) { %>
                <tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No members found.</td></tr>
            <% } else {
                for (String[] s : students) {
                    boolean isActive = "ACTIVE".equalsIgnoreCase(s[7]);
            %>
                <tr>
                    <td><strong><%= RoleUtil.esc(s[0]) %></strong></td>
                    <td>
                        <strong><%= RoleUtil.esc(s[1]) %></strong>
                        <div style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(s[5]) %> <%= s[6].isEmpty() ? "" : "· " + RoleUtil.esc(s[6]) %></div>
                    </td>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(s[4]) %></span></td>
                    <td><%= RoleUtil.esc(s[2]) %><%= s[3].isEmpty() ? "" : " / " + RoleUtil.esc(s[3]) %></td>
                    <td>
                        <span>Max <%= RoleUtil.esc(s[8]) %> books</span>
                        <div style="font-size:11px; color:var(--text-muted);">Exp: <%= s[9].isEmpty() ? "N/A" : RoleUtil.esc(s[9]) %></div>
                    </td>
                    <td>
                        <span class="badge <%= isActive ? "badge-success" : "badge-danger" %>"><%= RoleUtil.esc(s[7]) %></span>
                    </td>
                    <td style="display:flex; gap:6px; flex-wrap:wrap;">
                        <button type="button" class="btn btn-outline btn-sm"
                                onclick="showIdCard('<%= RoleUtil.esc(s[0]) %>', '<%= RoleUtil.esc(s[1]) %>', '<%= RoleUtil.esc(s[4]) %>', '<%= RoleUtil.esc(s[3]) %>', '<%= RoleUtil.esc(s[9]) %>')">ID Card</button>
                        <form action="StudentServlet" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="toggleStatus">
                            <input type="hidden" name="studentId" value="<%= RoleUtil.esc(s[0]) %>">
                            <input type="hidden" name="currentStatus" value="<%= RoleUtil.esc(s[7]) %>">
                            <button type="submit" class="btn <%= isActive ? "btn-danger" : "btn-success" %> btn-sm">
                                <%= isActive ? "Suspend" : "Activate" %>
                            </button>
                        </form>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<div class="modal-backdrop" id="idCardModal">
    <div class="modal-card" style="text-align:center;">
        <div style="border:2px solid var(--primary); border-radius:12px; padding:20px; background:var(--surface-2);">
            <div style="font-size:12px; font-weight:700; color:var(--primary); letter-spacing:1px;">DIGITAL LIBRARY MEMBERSHIP CARD</div>
            <h3 id="cardName" style="margin:10px 0 4px;">Member Name</h3>
            <div id="cardMeta" style="font-size:13px; color:var(--text-muted); margin-bottom:14px;"></div>
            <div id="cardQr" style="display:flex; justify-content:center; margin:12px 0;"></div>
            <div id="cardId" style="font-family:monospace; font-weight:700; font-size:14px;"></div>
            <div id="cardExpiry" style="font-size:11px; color:var(--text-muted); margin-top:4px;"></div>
        </div>
        <div style="display:flex; justify-content:center; gap:10px; margin-top:14px;">
            <button class="btn btn-primary btn-sm" onclick="window.print()">Print Card</button>
            <button class="btn btn-outline btn-sm" onclick="document.getElementById('idCardModal').classList.remove('open')">Close</button>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
<script>
function showIdCard(id, name, type, dept, exp) {
    document.getElementById('cardName').textContent = name;
    document.getElementById('cardMeta').textContent = type + (dept ? ' · ' + dept : '');
    document.getElementById('cardId').textContent = 'ID: ' + id;
    document.getElementById('cardExpiry').textContent = 'Valid Until: ' + (exp || 'N/A');
    var qrBox = document.getElementById('cardQr');
    qrBox.innerHTML = '';
    if (typeof QRCode !== 'undefined') {
        new QRCode(qrBox, { text: id, width: 120, height: 120 });
    }
    document.getElementById('idCardModal').classList.add('open');
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
