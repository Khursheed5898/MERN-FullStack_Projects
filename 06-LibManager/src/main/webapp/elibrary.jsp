<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("resources") == null) {
        response.sendRedirect("ELibraryServlet");
        return;
    }
    List<String[]> resources = (List<String[]>) request.getAttribute("resources");
    String role = RoleUtil.getRole(session);

    int ebookCount = 0;
    int pdfCount = 0;
    int totalDownloads = 0;
    String topTitle = "None";
    int topDownloads = -1;
    for (String[] r : resources) {
        if ("PDF".equalsIgnoreCase(r[4])) pdfCount++;
        else ebookCount++;
        int dl = 0;
        try { dl = Integer.parseInt(r[8]); } catch (Exception ignored) {}
        totalDownloads += dl;
        if (dl > topDownloads) {
            topDownloads = dl;
            topTitle = r[1];
        }
    }
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<!-- E-Library Statistics Cards -->
<div class="saas-grid-4">
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#3B82F6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total eBooks</p>
                <h2 class="saas-stat-val"><%= ebookCount %></h2>
                <p class="saas-stat-sub">Digital eBooks &amp; journals</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(59,130,246,0.16); color:#3B82F6;">&#128214;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#8B5CF6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total PDF Resources</p>
                <h2 class="saas-stat-val"><%= pdfCount %></h2>
                <p class="saas-stat-sub"><%= resources.size() %> total digital items</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(139,92,246,0.16); color:#8B5CF6;">&#128196;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#22C55E;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total Downloads</p>
                <h2 class="saas-stat-val"><%= totalDownloads %></h2>
                <p class="saas-stat-sub">Tracked member downloads</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(34,197,94,0.16); color:#22C55E;">&#11015;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#F59E0B;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Most Viewed Resource</p>
                <h2 class="saas-stat-val" style="font-size:16px; line-height:1.3;"><%= RoleUtil.esc(topTitle) %></h2>
                <p class="saas-stat-sub"><%= Math.max(0, topDownloads) %> downloads</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(245,158,11,0.16); color:#F59E0B;">&#11088;</div>
        </div>
    </div>
</div>

<% if (RoleUtil.canManageBooks(role)) { %>
<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Publish eBook / PDF Resource</h2>
    </div>
    <form action="ELibraryServlet" method="post" class="form-grid">
        <input class="input" type="text" name="title" placeholder="Resource Title *" required>
        <input class="input" type="text" name="author" placeholder="Author">
        <input class="input" type="text" name="category" value="Computer Science" placeholder="Subject / Category">
        <select class="input" name="resourceType">
            <option value="PDF">PDF Document</option>
            <option value="EBOOK">eBook</option>
            <option value="JOURNAL">Research Journal</option>
        </select>
        <input class="input" type="url" name="fileUrl" placeholder="PDF / Resource URL *" required>
        <select class="input" name="accessRole">
            <option value="ALL">All Members</option>
            <option value="FACULTY">Faculty Only</option>
        </select>
        <select class="input" name="allowDownload">
            <option value="1">Allow Download</option>
            <option value="0">View Online Only</option>
        </select>
        <input class="input" type="text" name="description" placeholder="Short description">
        <button type="submit" class="btn btn-primary">Publish Resource</button>
    </form>
</div>
<% } %>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Digital Library Shelf (<%= resources.size() %>)</h2>
        <input class="input" type="text" id="elibSearch" placeholder="Filter by title, author, subject..." style="max-width:280px;" oninput="filterElib()">
    </div>
    <div class="cat-card-grid" id="elibGrid">
        <% if (resources.isEmpty()) { %>
            <p style="color:var(--text-muted);">No digital resources available.</p>
        <% } else { for (String[] r : resources) { %>
        <div class="cat-book-card elib-item" data-search="<%= RoleUtil.esc((r[1] + " " + r[2] + " " + r[3]).toLowerCase()) %>">
            <div class="cat-cover-fallback" style="background:linear-gradient(155deg, #1E293B, #3B82F6);">
                <span style="opacity:0.85; font-size:9px;"><%= RoleUtil.esc(r[3]) %></span>
                <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(r[1]) %></span>
            </div>
            <div class="cat-card-body">
                <span class="cat-type-tag" style="margin-bottom:0;"><%= RoleUtil.esc(r[4]) %> &middot; <%= RoleUtil.esc(r[6]) %></span>
                <div class="cat-book-title"><%= RoleUtil.esc(r[1]) %></div>
                <div class="cat-book-author"><%= RoleUtil.esc(r[2].isEmpty() ? "Library Press" : r[2]) %></div>
                <div><span class="badge badge-info"><%= RoleUtil.esc(r[8]) %> Downloads</span></div>
                <div class="cat-card-actions">
                    <button type="button" class="btn btn-primary btn-sm" onclick="openPdfReader('<%= RoleUtil.esc(r[1]) %>', '<%= RoleUtil.esc(r[5]) %>')">Read Now</button>
                    <% if ("1".equals(r[7])) { %>
                        <a href="ELibraryServlet?trackDownload=<%= RoleUtil.esc(r[0]) %>" target="_blank" class="btn btn-outline btn-sm">Download</a>
                    <% } %>
                </div>
            </div>
        </div>
        <% } } %>
    </div>
</div>

<div class="modal-backdrop" id="pdfModal">
    <div class="modal-card" style="max-width:900px; width:95%; height:85vh; display:flex; flex-direction:column;">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">
            <h3 id="pdfTitle" style="margin:0;">PDF Reader</h3>
            <button class="btn btn-outline btn-sm" onclick="closePdfReader()">Close</button>
        </div>
        <iframe id="pdfFrame" src="" style="flex:1; border:1px solid var(--border); border-radius:8px;"></iframe>
    </div>
</div>

<script>
function filterElib() {
    var q = (document.getElementById('elibSearch').value || '').toLowerCase();
    document.querySelectorAll('.elib-item').forEach(function(el) {
        var hay = el.getAttribute('data-search') || '';
        el.style.display = hay.indexOf(q) >= 0 ? '' : 'none';
    });
}
function openPdfReader(title, url) {
    document.getElementById('pdfTitle').textContent = title;
    document.getElementById('pdfFrame').src = url;
    document.getElementById('pdfModal').classList.add('open');
}
function closePdfReader() {
    document.getElementById('pdfFrame').src = '';
    document.getElementById('pdfModal').classList.remove('open');
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>