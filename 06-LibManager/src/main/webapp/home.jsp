<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%!
    private static String jsonArrStrings(Collection<String> items) {
        StringBuilder sb = new StringBuilder("[");
        if (items != null) {
            int i = 0;
            for (String s : items) {
                if (i++ > 0) sb.append(",");
                String clean = s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
                sb.append("\"").append(clean).append("\"");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static String jsonArrInts(Collection<Integer> items) {
        StringBuilder sb = new StringBuilder("[");
        if (items != null) {
            int i = 0;
            for (Integer v : items) {
                if (i++ > 0) sb.append(",");
                sb.append(v != null ? v : 0);
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static String jsonArrDoubles(Collection<Double> items) {
        StringBuilder sb = new StringBuilder("[");
        if (items != null) {
            int i = 0;
            for (Double v : items) {
                if (i++ > 0) sb.append(",");
                sb.append(v != null ? String.format(java.util.Locale.US, "%.2f", v) : "0");
            }
        }
        sb.append("]");
        return sb.toString();
    }
%>
<%
    if (request.getAttribute("totalBooks") == null) {
        response.sendRedirect("DashboardServlet");
        return;
    }
    String role = RoleUtil.getRole(session);
    String fullName = (String) session.getAttribute("fullName");
    if (fullName == null || fullName.isEmpty()) fullName = (String) session.getAttribute("username");

    List<String[]> popularBooks = (List<String[]>) request.getAttribute("popularBooks");
    List<String[]> recentActivities = (List<String[]>) request.getAttribute("recentActivities");
    List<String[]> myLoans = (List<String[]>) request.getAttribute("myLoans");
    List<String[]> overdueItems = (List<String[]>) request.getAttribute("overdueItems");
    List<String[]> topAuthors = (List<String[]>) request.getAttribute("topAuthors");

    Map<String, Integer> monthlyStats = (Map<String, Integer>) request.getAttribute("monthlyStats");
    Map<String, Integer> checkInStats = (Map<String, Integer>) request.getAttribute("checkInStats");
    Map<String, Integer> categoryStats = (Map<String, Integer>) request.getAttribute("categoryStats");
    Map<String, Double> revenueStats = (Map<String, Double>) request.getAttribute("revenueStats");

    int totalBooks = (Integer) request.getAttribute("totalBooks");
    int totalCopies = (Integer) request.getAttribute("totalCopies");
    int availableCopies = (Integer) request.getAttribute("availableCopies");
    int issuedCount = (Integer) request.getAttribute("issuedCount");
    int reservedCount = (Integer) request.getAttribute("reservedCount");
    int damagedCount = (Integer) request.getAttribute("damagedCount");
    int totalMembers = (Integer) request.getAttribute("totalMembers");
    int overdueCount = (Integer) request.getAttribute("overdueCount");
    int returnedCount = (Integer) request.getAttribute("returnedCount");

    int catTotal = 0;
    if (categoryStats != null) {
        for (Integer c : categoryStats.values()) catTotal += c;
    }
    if (catTotal == 0) catTotal = 1;
    String[] catColors = { "#38bdf8", "#34d399", "#fbbf24", "#a78bfa" };
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<% if (!RoleUtil.isStaff(role)) { %>
<div class="kpi-grid">
    <div class="kpi-card">
        <span class="kpi-label">Book Titles</span>
        <span class="kpi-value"><%= totalBooks %></span>
        <span class="kpi-sub"><%= totalCopies %> total physical copies</span>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Active Loans</span>
        <span class="kpi-value"><%= issuedCount %></span>
        <span class="kpi-sub"><%= returnedCount %> total returned</span>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Overdue Books</span>
        <span class="kpi-value" style="color: var(--danger);"><%= overdueCount %></span>
        <span class="kpi-sub">Past due date</span>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Fines Collected</span>
        <span class="kpi-value" style="color: var(--success);">Rs. <%= request.getAttribute("finesCollected") %></span>
        <span class="kpi-sub">Pending: Rs. <%= request.getAttribute("unpaidFines") %></span>
    </div>
</div>

<div class="panel">
    <div class="panel-header">
        <h2 class="panel-title">My Active Borrowed Books</h2>
        <a href="ViewBooksServlet" class="btn btn-primary btn-sm">Browse Catalog</a>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Book ID</th>
                    <th>Title</th>
                    <th>Issue Date</th>
                    <th>Due Date</th>
                    <th>Renewals</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
            <% if (myLoans == null || myLoans.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color: var(--text-muted);">You have no books currently issued.</td></tr>
            <% } else {
                for (String[] row : myLoans) { %>
                <tr>
                    <td><%= RoleUtil.esc(row[1]) %></td>
                    <td><strong><%= RoleUtil.esc(row[2]) %></strong></td>
                    <td><%= RoleUtil.esc(row[3]) %></td>
                    <td><%= RoleUtil.esc(row[4]) %></td>
                    <td><span class="badge badge-info"><%= RoleUtil.esc(row[5]) %> / 2</span></td>
                    <td>
                        <form action="RenewBookServlet" method="post" style="display:inline;">
                            <input type="hidden" name="issueId" value="<%= RoleUtil.esc(row[0]) %>">
                            <button type="submit" class="btn btn-outline btn-sm">Renew (+7d)</button>
                        </form>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<% } else { %>

<div class="bk-overview-head">
    <div>
        <h2>Overview</h2>
        <p>Good day, <%= RoleUtil.esc(fullName) %> &mdash; Real-time library circulation, revenue &amp; inventory analytics</p>
    </div>
    <div class="bk-head-actions">
        <a href="issueBook.jsp" class="btn btn-outline btn-sm">Issue Book</a>
        <a href="newStudent.jsp" class="bk-btn-teal">+ Add Member</a>
    </div>
</div>

<div class="bk-grid">
    <!-- Row 1 Left: 2x2 KPI Cards -->
    <div class="bk-col-4">
        <div class="bk-kpi-grid">
            <div class="bk-kpi bk-kpi-highlight bk-anim-card" style="animation-delay: 40ms;">
                <div class="bk-kpi-top">
                    <span class="bk-kpi-ico bk-ico-float">&#128218;</span>
                    <span>Total Books</span>
                </div>
                <div class="bk-spark-row">
                    <div class="bk-kpi-val" data-count="<%= totalBooks > 0 ? totalBooks : totalCopies %>"><%= String.format("%,d", totalBooks > 0 ? totalBooks : totalCopies) %></div>
                    <svg class="bk-spark-svg" viewBox="0 0 68 26">
                        <path class="bk-spark-path" stroke="#38bdf8" d="M2 20 L14 15 L26 18 L38 9 L52 12 L66 4"/>
                    </svg>
                </div>
                <div class="bk-kpi-foot">
                    <span><%= String.format("%,d", totalCopies) %> copies</span>
                    <span class="bk-trend-up">+120 / mo</span>
                </div>
            </div>

            <div class="bk-kpi bk-anim-card" style="animation-delay: 100ms;">
                <div class="bk-kpi-top">
                    <span class="bk-kpi-ico bk-ico-float">&#128101;</span>
                    <span><span class="bk-live-dot"></span>Active Members</span>
                </div>
                <div class="bk-spark-row">
                    <div class="bk-kpi-val" data-count="<%= totalMembers %>" data-suffix="+"><%= String.format("%,d", totalMembers) %>+</div>
                    <svg class="bk-spark-svg" viewBox="0 0 68 26">
                        <path class="bk-spark-path" stroke="#34d399" d="M2 22 L16 17 L28 19 L42 11 L54 13 L66 5"/>
                    </svg>
                </div>
                <div class="bk-kpi-foot">
                    <span>This month</span>
                    <span class="bk-trend-up">+3.7%</span>
                </div>
            </div>

            <div class="bk-kpi bk-anim-card" style="animation-delay: 160ms;">
                <div class="bk-kpi-top">
                    <span class="bk-kpi-ico bk-ico-float">&#128214;</span>
                    <span>Issued &amp; Returned</span>
                </div>
                <div class="bk-spark-row">
                    <div class="bk-kpi-val" data-count="<%= issuedCount %>"><%= String.format("%,d", issuedCount) %></div>
                    <svg class="bk-spark-svg" viewBox="0 0 68 26">
                        <path class="bk-spark-path" stroke="#fbbf24" d="M2 18 L15 21 L28 12 L42 15 L55 7 L66 10"/>
                    </svg>
                </div>
                <div class="bk-kpi-foot">
                    <span><%= String.format("%,d", returnedCount) %> returned</span>
                    <span class="bk-trend-up">+25%</span>
                </div>
            </div>

            <div class="bk-kpi bk-anim-card" style="animation-delay: 220ms;">
                <div class="bk-kpi-top">
                    <span class="bk-kpi-ico bk-ico-float">&#9200;</span>
                    <span><span class="bk-warn-dot"></span>Overdue &amp; Fines</span>
                </div>
                <div class="bk-spark-row">
                    <div class="bk-kpi-val" data-count="<%= overdueCount %>"><%= overdueCount %></div>
                    <svg class="bk-spark-svg" viewBox="0 0 68 26">
                        <path class="bk-spark-path" stroke="#f87171" d="M2 8 L16 13 L28 10 L42 18 L54 14 L66 21"/>
                    </svg>
                </div>
                <div class="bk-kpi-foot">
                    <span>Fines: Rs. <%= request.getAttribute("finesCollected") %></span>
                    <span class="bk-trend-down">Pending: <%= request.getAttribute("unpaidFines") %></span>
                </div>
            </div>
        </div>
    </div>

    <!-- Row 1 Center: Most Borrowed Categories Donut -->
    <div class="bk-col-4 bk-card bk-anim-card" data-chart="categoryDonutChart" style="animation-delay: 260ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Most Borrowed Categories</h3>
            <span class="bk-pill">This week</span>
        </div>
        <div class="bk-donut-wrap">
            <div class="bk-donut-box">
                <canvas id="categoryDonutChart"
                        data-labels="<%= RoleUtil.esc(jsonArrStrings(categoryStats != null ? categoryStats.keySet() : null)) %>"
                        data-values="<%= jsonArrInts(categoryStats != null ? categoryStats.values() : null) %>"></canvas>
                <div class="bk-donut-center">
                    <strong>Categories</strong>
                    <span><%= catTotal %> items</span>
                </div>
            </div>
            <div class="bk-cat-list">
                <% if (categoryStats != null) {
                    int idx = 0;
                    for (Map.Entry<String, Integer> ce : categoryStats.entrySet()) {
                        int pct = Math.round((ce.getValue() * 100.0f) / catTotal);
                        String clr = catColors[idx % catColors.length];
                        idx++;
                %>
                <div class="bk-cat-item">
                    <div class="bk-cat-left">
                        <span class="bk-dot" style="background:<%= clr %>;"></span>
                        <div>
                            <strong style="display:block; font-size:12px; color:<%= clr %>;"><%= RoleUtil.esc(ce.getKey()) %></strong>
                            <span style="font-size:10.5px; color:var(--text-muted);"><%= ce.getValue() %> Books</span>
                        </div>
                    </div>
                    <span class="bk-cat-pct" style="color:<%= clr %>; border-color:<%= clr %>44;"><%= pct %>%</span>
                </div>
                <% } } %>
            </div>
        </div>
    </div>

    <!-- Row 1 Right: Top Borrowed Books -->
    <div class="bk-col-4 bk-card bk-anim-card" style="animation-delay: 320ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Top Borrowed Books</h3>
            <a href="ViewBooksServlet" class="bk-pill" style="text-decoration:none;">View All</a>
        </div>
        <% if (popularBooks != null && !popularBooks.isEmpty()) {
            String[] top = popularBooks.get(0);
        %>
        <div class="bk-book-feature">
            <div class="bk-book-cover" style="align-items:center; justify-content:space-between; text-align:center;">
                <span style="font-size:10.5px; opacity:0.92;"><%= RoleUtil.esc(top.length > 4 ? top[4] : "General") %></span>
                <span style="font-size:24px;">&#128214;</span>
                <span style="opacity:0.9; font-weight:700; font-size:11px;">#1 Pick</span>
            </div>
            <div class="bk-book-meta">
                <h4><%= RoleUtil.esc(top[1]) %></h4>
                <div class="bk-book-author"><%= RoleUtil.esc(top[2]) %></div>
                <div class="bk-book-stats">
                    <span>Borrowed: <strong><%= RoleUtil.esc(top[3]) %></strong></span>
                    <span>Available: <strong><%= RoleUtil.esc(top.length > 5 ? top[5] : "1") %></strong></span>
                </div>
            </div>
        </div>
        <div class="bk-book-mini-list">
            <% for (int i = 1; i < Math.min(3, popularBooks.size()); i++) {
                String[] pb = popularBooks.get(i);
                int pctW = i == 1 ? 76 : 58;
                String barClr = i == 1 ? "#38bdf8" : "#34d399";
            %>
            <div class="bk-book-mini" style="flex-direction:column; gap:4px;">
                <div style="display:flex; justify-content:space-between; width:100%;">
                    <span><strong><%= RoleUtil.esc(pb[1]) %></strong> &middot; <%= RoleUtil.esc(pb[2]) %></span>
                    <span style="color:<%= barClr %>; font-weight:700;"><%= RoleUtil.esc(pb[3]) %> loans</span>
                </div>
                <div class="bk-mini-bar-track">
                    <div class="bk-mini-bar-fill" style="width:<%= pctW %>%; background:<%= barClr %>;"></div>
                </div>
            </div>
            <% } %>
        </div>
        <% } %>
    </div>

    <!-- Row 2 Left: Revenue Breakdown (Slow-Mo Stepped Gradient Bars) -->
    <div class="bk-col-5 bk-card bk-anim-card" data-chart="revenueChart" style="animation-delay: 380ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Revenue &amp; Fines Breakdown</h3>
            <span class="bk-pill">Slow-Mo Live</span>
        </div>
        <div class="bk-rev-total">
            <span>Total &rarr;</span>
            <strong>Rs. <%= request.getAttribute("totalRevenue") %></strong>
            <span class="bk-rev-badge">Fines: Rs. <%= request.getAttribute("finesCollected") %></span>
        </div>
        <div class="bk-chart-box">
            <canvas id="revenueChart"
                    data-labels="<%= RoleUtil.esc(jsonArrStrings(revenueStats != null ? revenueStats.keySet() : null)) %>"
                    data-values="<%= jsonArrDoubles(revenueStats != null ? revenueStats.values() : null) %>"></canvas>
        </div>
    </div>

    <!-- Row 2 Center: Monthly Borrowing vs Check-Ins Trend -->
    <div class="bk-col-4 bk-card bk-anim-card" data-chart="borrowingChart" style="animation-delay: 440ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Check-Ins vs Borrowing Trend</h3>
            <span class="bk-pill">Monthly</span>
        </div>
        <div class="bk-chart-box tall">
            <canvas id="borrowingChart"
                    data-labels="<%= RoleUtil.esc(jsonArrStrings(monthlyStats != null ? monthlyStats.keySet() : null)) %>"
                    data-borrowed="<%= jsonArrInts(monthlyStats != null ? monthlyStats.values() : null) %>"
                    data-checkins="<%= jsonArrInts(checkInStats != null ? checkInStats.values() : null) %>"></canvas>
        </div>
    </div>

    <!-- Row 2 Right: Top Authors -->
    <div class="bk-col-3 bk-card bk-anim-card" style="animation-delay: 500ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Top Authors</h3>
            <span class="bk-pill">This Week</span>
        </div>
        <div class="bk-author-list">
            <% if (topAuthors != null) {
                String[] medals = { "&#129351;", "&#129352;", "&#129353;" };
                String[] authClrs = { "#38bdf8", "#34d399", "#fbbf24" };
                int[] authPcts = { 92, 82, 68 };
                int aIdx = 0;
                for (String[] au : topAuthors) {
                    String initials = au[0] != null && !au[0].isEmpty() ? au[0].substring(0, 1).toUpperCase() : "A";
                    String aClr = authClrs[aIdx % authClrs.length];
                    int aPct = authPcts[aIdx % authPcts.length];
            %>
            <div class="bk-author-row" style="flex-direction:column; align-items:stretch; gap:6px;">
                <div style="display:flex; align-items:center; justify-content:space-between;">
                    <div class="bk-author-left">
                        <div class="bk-avatar" style="background:linear-gradient(135deg, <%= aClr %>, #1e293b);"><%= initials %></div>
                        <div>
                            <strong style="display:block; font-size:12.5px;"><%= RoleUtil.esc(au[0]) %></strong>
                            <span style="font-size:11px; color:var(--text-muted);"><%= RoleUtil.esc(au[1]) %> Books &middot; <%= RoleUtil.esc(au[2]) %> Borrows</span>
                        </div>
                    </div>
                    <span class="bk-medal"><%= medals[aIdx % medals.length] %></span>
                </div>
                <div class="bk-mini-bar-track">
                    <div class="bk-mini-bar-fill" style="width:<%= aPct %>%; background:<%= aClr %>;"></div>
                </div>
            </div>
            <% aIdx++; } } %>
        </div>
    </div>

    <!-- Row 3 Left: Overdue Items Summary -->
    <div class="bk-col-5 bk-card bk-anim-card" style="animation-delay: 560ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Overdue Items Summary</h3>
            <a href="FinesServlet" class="bk-pill" style="text-decoration:none;">Manage Fines</a>
        </div>
        <div class="table-wrap">
            <table class="data-table" style="font-size:12.5px;">
                <thead>
                    <tr>
                        <th>Borrower</th>
                        <th>Book Info</th>
                        <th style="white-space:nowrap;">Days O/D</th>
                        <th style="white-space:nowrap;">Fine</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <% if (overdueItems != null) {
                    for (String[] od : overdueItems) { %>
                    <tr>
                        <td style="padding:8px 8px;">
                            <strong style="display:block; font-size:12.5px; white-space:nowrap;"><%= RoleUtil.esc(od[1]) %></strong>
                            <span style="font-size:11px; color:var(--text-muted); white-space:nowrap;">ID: <%= RoleUtil.esc(od[0]) %></span>
                        </td>
                        <td style="padding:8px 8px;">
                            <strong style="display:block; font-size:12.5px;"><%= RoleUtil.esc(od[3]) %></strong>
                            <span style="font-size:11px; color:var(--text-muted);"><%= RoleUtil.esc(od[2]) %></span>
                        </td>
                        <td style="padding:8px 8px; white-space:nowrap;"><span class="badge badge-danger" style="white-space:nowrap;"><%= RoleUtil.esc(od[4]) %></span></td>
                        <td style="padding:8px 8px; white-space:nowrap;"><strong>Rs. <%= RoleUtil.esc(od[5]) %></strong></td>
                        <td style="padding:8px 8px; white-space:nowrap;"><a href="NotificationsServlet" class="btn btn-outline btn-sm">Notify</a></td>
                    </tr>
                <% } } %>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Row 3 Center: Stock Overview (Inventory Analytics Gauge) -->
    <div class="bk-col-4 bk-card bk-anim-card" data-chart="stockGaugeChart" style="animation-delay: 620ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title">Stock Overview</h3>
            <span class="bk-pill">Inventory</span>
        </div>
        <div class="bk-gauge-wrap">
            <div class="bk-gauge-canvas-box">
                <canvas id="stockGaugeChart"
                        data-values="<%= jsonArrInts(Arrays.asList(availableCopies, issuedCount, reservedCount, damagedCount)) %>"></canvas>
            </div>
            <div class="bk-gauge-center">
                <strong data-count="<%= totalCopies %>"><%= String.format("%,d", totalCopies) %></strong>
                <span>Total Books</span>
            </div>
        </div>
        <div class="bk-stock-grid">
            <div class="bk-stock-item">
                <span style="color:#38bdf8; font-weight:600;">Available Books</span>
                <strong><%= String.format("%,d", availableCopies) %> copies</strong>
            </div>
            <div class="bk-stock-item issued">
                <span style="color:#34d399; font-weight:600;">Issued Books</span>
                <strong><%= String.format("%,d", issuedCount) %> copies</strong>
            </div>
            <div class="bk-stock-item reserved">
                <span style="color:#fbbf24; font-weight:600;">Reserved</span>
                <strong><%= String.format("%,d", reservedCount) %> copies</strong>
            </div>
            <div class="bk-stock-item damaged">
                <span style="color:#f87171; font-weight:600;">Damaged</span>
                <strong><%= String.format("%,d", damagedCount) %> copies</strong>
            </div>
        </div>
    </div>

    <!-- Row 3 Right: Recent Activities -->
    <div class="bk-col-3 bk-card bk-anim-card" style="animation-delay: 680ms;">
        <div class="bk-card-head">
            <h3 class="bk-card-title"><span class="bk-live-dot"></span>Recent Activities</h3>
            <% if (RoleUtil.canViewAuditLogs(role)) { %>
                <a href="AuditLogsServlet" class="bk-pill" style="text-decoration:none;">Logs</a>
            <% } %>
        </div>
        <div class="bk-activity-list">
            <% if (recentActivities != null) {
                int actIdx = 0;
                for (String[] act : recentActivities) {
                    if (actIdx >= 4) break;
                    boolean highlight = (actIdx == 1);
                    String icon = act[1] != null && act[1].contains("RETURN") ? "&#8617;" :
                                  (act[1] != null && act[1].contains("MEMBER") ? "&#128100;" : "&#128214;");
                    actIdx++;
            %>
            <div class="bk-activity-item">
                <div class="bk-act-icon <%= highlight ? "teal" : "" %>"><%= icon %></div>
                <div class="bk-act-body">
                    <strong><%= RoleUtil.esc(act[1].replace("_", " ")) %></strong>
                    <p><%= RoleUtil.esc(act[3]) %></p>
                    <span><%= RoleUtil.esc(act[4]) %></span>
                </div>
            </div>
            <% } } %>
        </div>
    </div>
</div>
<% } %>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
(function() {
    if (typeof Chart === 'undefined') return;
    var isGlass = (document.documentElement.getAttribute('data-theme') || 'glass') === 'glass';
    var tickColor = isGlass ? '#9fb2c7' : '#64748b';
    var gridColor = isGlass ? 'rgba(186,230,253,0.1)' : 'rgba(148,163,184,0.16)';
    var ringBorder = isGlass ? 'rgba(18, 25, 34, 0.85)' : '#ffffff';

    // 1. Slow-Motion Revenue Breakdown Bar Chart (distinct color per field + matching tick colors)
    var revEl = document.getElementById('revenueChart');
    if (revEl) {
        var revLabels = JSON.parse(revEl.getAttribute('data-labels') || '[]');
        var revValues = JSON.parse(revEl.getAttribute('data-values') || '[]');
        var revPalette = ['#38bdf8', '#34d399', '#fbbf24', '#a78bfa'];
        var revCtx = revEl.getContext('2d');
        var revGrads = revPalette.map(function(hex) {
            var g = revCtx.createLinearGradient(0, 0, 0, 210);
            g.addColorStop(0, hex);
            g.addColorStop(1, hex + '44');
            return g;
        });

        new Chart(revCtx, {
            type: 'bar',
            data: {
                labels: revLabels,
                datasets: [{
                    label: 'Revenue (Rs.)',
                    data: revValues,
                    backgroundColor: revValues.map(function(_, idx) {
                        return revGrads[idx % revGrads.length];
                    }),
                    borderColor: revValues.map(function(_, idx) {
                        return revPalette[idx % revPalette.length];
                    }),
                    borderWidth: 1.5,
                    borderRadius: { topLeft: 8, topRight: 8 },
                    borderSkipped: false,
                    barPercentage: 0.72
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: 2400,
                    easing: 'easeOutQuart',
                    delay: function(context) {
                        return context.type === 'data' && context.mode === 'default'
                            ? context.dataIndex * 260
                            : 0;
                    }
                },
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        backgroundColor: 'rgba(15, 23, 35, 0.92)',
                        titleColor: '#e2e8f0',
                        padding: 10,
                        cornerRadius: 8
                    }
                },
                scales: {
                    x: {
                        grid: { display: false },
                        ticks: {
                            color: function(ctx) {
                                return revPalette[ctx.index % revPalette.length];
                            },
                            font: { weight: '600' }
                        }
                    },
                    y: { beginAtZero: true, grid: { color: gridColor }, ticks: { color: tickColor } }
                }
            }
        });
    }

    // 2. Check-Ins vs Borrowing Trend Dual Line Chart (slow-mo draw + distinct per-month & series colors)
    var trendEl = document.getElementById('borrowingChart');
    if (trendEl) {
        var tLabels = JSON.parse(trendEl.getAttribute('data-labels') || '[]');
        var tBorrowed = JSON.parse(trendEl.getAttribute('data-borrowed') || '[]');
        var tCheckIns = JSON.parse(trendEl.getAttribute('data-checkins') || '[]');
        var monthPalette = ['#38bdf8', '#34d399', '#fbbf24', '#a78bfa', '#f472b6', '#22d3ee'];
        new Chart(trendEl, {
            type: 'line',
            data: {
                labels: tLabels,
                datasets: [
                    {
                        label: 'Borrowed',
                        data: tBorrowed,
                        borderColor: '#38bdf8',
                        backgroundColor: 'rgba(56, 189, 248, 0.14)',
                        tension: 0.38,
                        fill: true,
                        pointRadius: 5,
                        pointBackgroundColor: monthPalette,
                        pointBorderColor: '#ffffff',
                        pointBorderWidth: 1.5
                    },
                    {
                        label: 'Check-Ins',
                        data: tCheckIns,
                        borderColor: '#34d399',
                        backgroundColor: 'rgba(52, 211, 153, 0.08)',
                        borderDash: [5, 4],
                        tension: 0.38,
                        fill: false,
                        pointRadius: 5,
                        pointBackgroundColor: monthPalette,
                        pointBorderColor: '#ffffff',
                        pointBorderWidth: 1.5
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: 2200,
                    easing: 'easeOutCubic'
                },
                plugins: {
                    legend: {
                        position: 'top',
                        align: 'start',
                        labels: { boxWidth: 10, usePointStyle: true, color: tickColor }
                    }
                },
                scales: {
                    x: {
                        grid: { display: false },
                        ticks: {
                            color: function(ctx) {
                                return monthPalette[ctx.index % monthPalette.length];
                            },
                            font: { weight: '600' }
                        }
                    },
                    y: { beginAtZero: true, ticks: { precision: 0, color: tickColor }, grid: { color: gridColor } }
                }
            }
        });
    }

    // 3. Most Borrowed Categories Donut Chart (slow-mo sweep)
    var catEl = document.getElementById('categoryDonutChart');
    if (catEl) {
        var cLabels = JSON.parse(catEl.getAttribute('data-labels') || '[]');
        var cValues = JSON.parse(catEl.getAttribute('data-values') || '[]');
        new Chart(catEl, {
            type: 'doughnut',
            data: {
                labels: cLabels,
                datasets: [{
                    data: cValues,
                    backgroundColor: ['#38bdf8', '#34d399', '#fbbf24', '#a78bfa'],
                    borderWidth: 2,
                    borderColor: ringBorder
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                cutout: '68%',
                animation: {
                    duration: 2200,
                    easing: 'easeOutQuart'
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }

    // 4. Stock Overview Semi-Circular Gauge (slow-mo sweep)
    var stockEl = document.getElementById('stockGaugeChart');
    if (stockEl) {
        var sValues = JSON.parse(stockEl.getAttribute('data-values') || '[1,0,0,0]');
        new Chart(stockEl, {
            type: 'doughnut',
            data: {
                labels: ['Available', 'Issued', 'Reserved', 'Damaged'],
                datasets: [{
                    data: sValues,
                    backgroundColor: ['#38bdf8', '#34d399', '#fbbf24', '#f87171'],
                    borderWidth: 2,
                    borderColor: ringBorder
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                rotation: -90,
                circumference: 180,
                cutout: '76%',
                animation: {
                    duration: 2400,
                    easing: 'easeOutQuart'
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }
    // 5. Animated Count-Up & Touch/Click Card Replay
    function animateCount(el) {
        var target = parseInt(el.getAttribute('data-count'), 10);
        if (isNaN(target) || target <= 0) return;
        var suffix = el.getAttribute('data-suffix') || '';
        var start = 0;
        var duration = 1100;
        var t0 = performance.now();
        function step(now) {
            var p = Math.min(1, (now - t0) / duration);
            var eased = 1 - Math.pow(1 - p, 3);
            var val = Math.round(start + (target - start) * eased);
            el.textContent = val.toLocaleString() + suffix;
            if (p < 1) requestAnimationFrame(step);
        }
        requestAnimationFrame(step);
    }

    document.querySelectorAll('[data-count]').forEach(animateCount);

    document.querySelectorAll('.bk-anim-card').forEach(function(card) {
        card.addEventListener('click', function(e) {
            if (e.target.closest('a, button')) return;
            card.classList.remove('bk-touched');
            void card.offsetWidth;
            card.classList.add('bk-touched');

            // Replay SVG sparklines & mini bars inside card
            card.querySelectorAll('.bk-spark-path, .bk-mini-bar-fill').forEach(function(el) {
                el.style.animation = 'none';
                void el.offsetWidth;
                el.style.animation = '';
            });

            // Replay count-up numbers inside card
            card.querySelectorAll('[data-count]').forEach(animateCount);

            // Replay Chart.js animation if card hosts a chart
            var chartId = card.getAttribute('data-chart');
            if (chartId && typeof Chart !== 'undefined') {
                var ch = Chart.getChart(chartId);
                if (ch) {
                    ch.reset();
                    ch.update();
                }
            }
        });
    });
})();
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>