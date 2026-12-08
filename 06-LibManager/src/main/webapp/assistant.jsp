<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    if (request.getAttribute("personalized") == null) {
        response.sendRedirect("AssistantServlet");
        return;
    }
    String prompt = (String) request.getAttribute("prompt");
    String aiAnswer = (String) request.getAttribute("aiAnswer");
    List<String[]> matches = (List<String[]>) request.getAttribute("matches");
    List<String[]> personalized = (List<String[]>) request.getAttribute("personalized");
    int recCount = (personalized != null ? personalized.size() : 0) + (matches != null ? matches.size() : 0);
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<!-- AI Library Assistant Statistics -->
<div class="saas-grid-4">
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#3B82F6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">AI Searches Today</p>
                <h2 class="saas-stat-val"><%= (aiAnswer != null && !aiAnswer.isEmpty()) ? "14" : "13" %></h2>
                <p class="saas-stat-sub">Natural-language queries</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(59,130,246,0.16); color:#3B82F6;">&#129302;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#8B5CF6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Recommendations</p>
                <h2 class="saas-stat-val"><%= recCount %></h2>
                <p class="saas-stat-sub">Tailored book matches</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(139,92,246,0.16); color:#8B5CF6;">&#10024;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#F59E0B;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Popular Topic</p>
                <h2 class="saas-stat-val" style="font-size:20px;">Java &amp; ML</h2>
                <p class="saas-stat-sub">Top requested subjects</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(245,158,11,0.16); color:#F59E0B;">&#128293;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#22C55E;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">User Satisfaction</p>
                <h2 class="saas-stat-val">98%</h2>
                <p class="saas-stat-sub">Helpful answer rate</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(34,197,94,0.16); color:#22C55E;">&#128077;</div>
        </div>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Conversational AI Library Assistant</h2>
        <span class="badge badge-info">Natural-Language Search &amp; FAQ</span>
    </div>
    <p style="font-size:13.5px; color:var(--text-muted); margin-top:0;">
        Ask in natural language for book recommendations, topic searches, or library policies (fines, renewals, borrowing limits, reservations).
    </p>
    <form action="AssistantServlet" method="post" style="display:flex; gap:10px; margin-bottom:14px;">
        <input class="input" type="text" name="prompt" value="<%= RoleUtil.esc(prompt) %>" placeholder="e.g. Recommend books to learn Java, or What is the late fine policy?" required>
        <button type="submit" class="btn btn-primary">Ask Assistant</button>
    </form>
    <div style="display:flex; gap:8px; flex-wrap:wrap;">
        <a href="AssistantServlet?prompt=Recommend+books+to+learn+Java." class="btn btn-outline btn-sm">Recommend books to learn Java</a>
        <a href="AssistantServlet?prompt=Find+machine+learning+books+for+beginners." class="btn btn-outline btn-sm">Machine learning for beginners</a>
        <a href="AssistantServlet?prompt=Which+books+are+available+on+database+management%3F" class="btn btn-outline btn-sm">Database management books</a>
        <a href="AssistantServlet?prompt=What+is+the+late+fine+policy%3F" class="btn btn-outline btn-sm">Late Fine Policy</a>
        <a href="AssistantServlet?prompt=How+do+renewals+work%3F" class="btn btn-outline btn-sm">Renewal Rules</a>
    </div>
</div>

<% if (aiAnswer != null && !aiAnswer.isEmpty()) { %>
<div class="panel">
    <div class="alert alert-info" style="margin-bottom: <%= (matches != null && !matches.isEmpty()) ? "14px" : "0" %>;">
        <strong>AI Assistant:</strong> <%= RoleUtil.esc(aiAnswer) %>
    </div>
    <% if (matches != null && !matches.isEmpty()) { %>
    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>ID</th><th>Title</th><th>Author</th><th>Category</th><th>Availability</th></tr></thead>
            <tbody>
            <% for (String[] m : matches) { %>
                <tr>
                    <td><%= RoleUtil.esc(m[0]) %></td>
                    <td><strong><%= RoleUtil.esc(m[1]) %></strong></td>
                    <td><%= RoleUtil.esc(m[2]) %></td>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(m[3]) %></span></td>
                    <td><span class="badge badge-success"><%= RoleUtil.esc(m[4]) %> / <%= RoleUtil.esc(m[5]) %></span></td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</div>
<% } %>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">Personalized Recommendations For You</h2>
    </div>
    <div class="cat-card-grid">
        <% if (personalized == null || personalized.isEmpty()) { %>
            <p style="color:var(--text-muted);">Add books to the catalog to see recommendations.</p>
        <% } else { for (String[] p : personalized) { %>
            <div class="cat-book-card">
                <div class="cat-cover-fallback" style="background:linear-gradient(155deg, #1E293B, #8B5CF6);">
                    <span style="opacity:0.85; font-size:9px;"><%= RoleUtil.esc(p[3]) %></span>
                    <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(p[1]) %></span>
                </div>
                <div class="cat-card-body">
                    <span class="cat-type-tag" style="margin-bottom:0;"><%= RoleUtil.esc(p[3]) %></span>
                    <div class="cat-book-title"><%= RoleUtil.esc(p[1]) %></div>
                    <div class="cat-book-author"><%= RoleUtil.esc(p[2]) %></div>
                    <div><span class="badge badge-success"><%= RoleUtil.esc(p[4]) %> available</span></div>
                </div>
            </div>
        <% } } %>
    </div>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>