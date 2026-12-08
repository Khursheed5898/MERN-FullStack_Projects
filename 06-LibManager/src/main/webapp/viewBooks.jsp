<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, java.net.URLEncoder, com.library.servlet.RoleUtil" %>
<%!
    private static String uenc(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }
%>
<%
    if (request.getAttribute("books") == null) {
        response.sendRedirect("ViewBooksServlet");
        return;
    }
    List<String[]> books = (List<String[]>) request.getAttribute("books");
    List<String[]> similarBooks = (List<String[]>) request.getAttribute("similarBooks");
    Map<String, Integer> categoryFacets = (Map<String, Integer>) request.getAttribute("categoryFacets");
    Map<String, Integer> publisherFacets = (Map<String, Integer>) request.getAttribute("publisherFacets");
    Set<String> wishlistIds = (Set<String>) request.getAttribute("wishlistIds");
    if (wishlistIds == null) wishlistIds = Collections.emptySet();

    String q = (String) request.getAttribute("query");
    String advTitle = (String) request.getAttribute("advTitle");
    String advAuthor = (String) request.getAttribute("advAuthor");
    String advIsbn = (String) request.getAttribute("advIsbn");
    String advPublisher = (String) request.getAttribute("advPublisher");
    String selCat = (String) request.getAttribute("selectedCategory");
    String selPub = (String) request.getAttribute("selectedPublisher");
    String selAvail = (String) request.getAttribute("selectedAvailability");
    String selSort = (String) request.getAttribute("selectedSort");
    String viewMode = (String) request.getAttribute("viewMode");
    int pageSize = (Integer) request.getAttribute("pageSize");
    int curPage = (Integer) request.getAttribute("currentPage");
    int totalPages = (Integer) request.getAttribute("totalPages");
    int totalCount = (Integer) request.getAttribute("totalCount");
    int availCount = (Integer) request.getAttribute("availCount");
    int outCount = (Integer) request.getAttribute("outCount");
    String role = RoleUtil.getRole(session);

    boolean hasAdv = (advTitle != null && !advTitle.isEmpty())
                  || (advAuthor != null && !advAuthor.isEmpty())
                  || (advIsbn != null && !advIsbn.isEmpty())
                  || (advPublisher != null && !advPublisher.isEmpty());

    String baseParams = "q=" + uenc(q)
            + "&advTitle=" + uenc(advTitle)
            + "&advAuthor=" + uenc(advAuthor)
            + "&advIsbn=" + uenc(advIsbn)
            + "&advPublisher=" + uenc(advPublisher)
            + "&sort=" + uenc(selSort)
            + "&view=" + uenc(viewMode)
            + "&pageSize=" + pageSize;
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<!-- Smart Book Catalog Top Statistics -->
<div class="saas-grid-4">
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#3B82F6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Total Books</p>
                <h2 class="saas-stat-val"><%= availCount + outCount %></h2>
                <p class="saas-stat-sub">Registered catalog titles</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(59,130,246,0.16); color:#3B82F6;">&#128218;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#8B5CF6;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Matching Results</p>
                <h2 class="saas-stat-val"><%= totalCount %></h2>
                <p class="saas-stat-sub">Filtered in current view</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(139,92,246,0.16); color:#8B5CF6;">&#128269;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#22C55E;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Available Books</p>
                <h2 class="saas-stat-val"><%= availCount %></h2>
                <p class="saas-stat-sub"><%= outCount %> titles currently out</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(34,197,94,0.16); color:#22C55E;">&#10003;</div>
        </div>
    </div>
    <div class="saas-stat-card">
        <div class="saas-stat-glow" style="background:#F59E0B;"></div>
        <div class="saas-stat-inner">
            <div>
                <p class="saas-stat-title">Categories</p>
                <h2 class="saas-stat-val"><%= categoryFacets != null ? categoryFacets.size() : 0 %></h2>
                <p class="saas-stat-sub"><%= wishlistIds.size() %> saved in wishlist</p>
            </div>
            <div class="saas-stat-icon" style="background:rgba(245,158,11,0.16); color:#F59E0B;">&#127991;</div>
        </div>
    </div>
</div>

<!-- Top Search & Advanced Search Bar -->
<div class="cat-search-hero">
    <form action="ViewBooksServlet" method="get" id="catalogSearchForm">
        <input type="hidden" name="category" value="<%= RoleUtil.esc(selCat) %>">
        <input type="hidden" name="publisher" value="<%= RoleUtil.esc(selPub) %>">
        <input type="hidden" name="availability" value="<%= RoleUtil.esc(selAvail) %>">
        <input type="hidden" name="sort" value="<%= RoleUtil.esc(selSort) %>">
        <input type="hidden" name="view" value="<%= RoleUtil.esc(viewMode) %>">
        <input type="hidden" name="pageSize" value="<%= pageSize %>">

        <div class="cat-search-row">
            <input class="cat-search-input" type="text" name="q" value="<%= RoleUtil.esc(q) %>"
                   placeholder="Search for books by title, author, ISBN, category, or publisher...">
            <button type="submit" class="cat-search-btn">Search</button>
        </div>

        <div class="cat-search-links">
            <div style="display:flex; gap:14px; align-items:center;">
                <a href="javascript:void(0)" onclick="document.getElementById('advSearchBox').classList.toggle('open')"
                   style="color:var(--primary); font-weight:600; text-decoration:none;">&#9881; Advanced Search</a>
                <a href="ViewBooksServlet" style="color:var(--text-muted); text-decoration:none;">Reset Filters</a>
            </div>
            <div style="display:flex; gap:8px; align-items:center;">
                <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=WISHLIST"
                   class="btn btn-outline btn-sm">&#9829; My Wishlist (<%= wishlistIds.size() %>)</a>
                <% if (RoleUtil.canManageBooks(role)) { %>
                    <a href="newBook.jsp" class="btn btn-primary btn-sm">+ Add Book</a>
                <% } %>
            </div>
        </div>

        <div id="advSearchBox" class="cat-adv-box <%= hasAdv ? "open" : "" %>">
            <div class="form-grid">
                <div class="field">
                    <label>Exact / Partial Title</label>
                    <input class="input" type="text" name="advTitle" value="<%= RoleUtil.esc(advTitle) %>" placeholder="e.g. Clean Code">
                </div>
                <div class="field">
                    <label>Author Name</label>
                    <input class="input" type="text" name="advAuthor" value="<%= RoleUtil.esc(advAuthor) %>" placeholder="e.g. Robert Martin">
                </div>
                <div class="field">
                    <label>ISBN</label>
                    <input class="input" type="text" name="advIsbn" value="<%= RoleUtil.esc(advIsbn) %>" placeholder="e.g. 9780132350884">
                </div>
                <div class="field">
                    <label>Publisher</label>
                    <input class="input" type="text" name="advPublisher" value="<%= RoleUtil.esc(advPublisher) %>" placeholder="e.g. Prentice Hall">
                </div>
            </div>
        </div>
    </form>
</div>

<div class="cat-layout">
    <!-- Left Facet Sidebar -->
    <aside class="cat-facets">
        <div class="cat-facet-group">
            <h4 class="cat-facet-title">Availability</h4>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>"
               class="cat-facet-link <%= (selAvail == null || selAvail.isEmpty()) ? "active" : "" %>">
                <span>All Books</span>
                <span class="cat-facet-count"><%= availCount + outCount %></span>
            </a>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=AVAILABLE"
               class="cat-facet-link <%= "AVAILABLE".equalsIgnoreCase(selAvail) ? "active" : "" %>">
                <span>On Shelf (Available)</span>
                <span class="cat-facet-count"><%= availCount %></span>
            </a>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=OUT"
               class="cat-facet-link <%= "OUT".equalsIgnoreCase(selAvail) ? "active" : "" %>">
                <span>All Copies Issued</span>
                <span class="cat-facet-count"><%= outCount %></span>
            </a>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=WISHLIST"
               class="cat-facet-link <%= "WISHLIST".equalsIgnoreCase(selAvail) ? "active" : "" %>">
                <span>&#9829; Favorites / Wishlist</span>
                <span class="cat-facet-count"><%= wishlistIds.size() %></span>
            </a>
        </div>

        <div class="cat-facet-group">
            <h4 class="cat-facet-title">Category</h4>
            <a href="ViewBooksServlet?<%= baseParams %>&category=ALL&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>"
               class="cat-facet-link <%= (selCat == null || selCat.isEmpty() || "ALL".equalsIgnoreCase(selCat)) ? "active" : "" %>">
                <span>All Categories</span>
                <span class="cat-facet-count"><%= availCount + outCount %></span>
            </a>
            <% if (categoryFacets != null) {
                for (Map.Entry<String, Integer> ce : categoryFacets.entrySet()) {
                    boolean active = ce.getKey().equalsIgnoreCase(selCat);
            %>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(ce.getKey()) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>"
               class="cat-facet-link <%= active ? "active" : "" %>">
                <span><%= RoleUtil.esc(ce.getKey()) %></span>
                <span class="cat-facet-count"><%= ce.getValue() %></span>
            </a>
            <% } } %>
        </div>

        <div class="cat-facet-group">
            <h4 class="cat-facet-title">Publisher</h4>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=ALL&availability=<%= uenc(selAvail) %>"
               class="cat-facet-link <%= (selPub == null || selPub.isEmpty() || "ALL".equalsIgnoreCase(selPub)) ? "active" : "" %>">
                <span>All Publishers</span>
            </a>
            <% if (publisherFacets != null) {
                for (Map.Entry<String, Integer> pe : publisherFacets.entrySet()) {
                    boolean active = pe.getKey().equalsIgnoreCase(selPub);
            %>
            <a href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(pe.getKey()) %>&availability=<%= uenc(selAvail) %>"
               class="cat-facet-link <%= active ? "active" : "" %>">
                <span style="overflow:hidden; text-overflow:ellipsis; white-space:nowrap; max-width:155px;"><%= RoleUtil.esc(pe.getKey()) %></span>
                <span class="cat-facet-count"><%= pe.getValue() %></span>
            </a>
            <% } } %>
        </div>
    </aside>

    <!-- Main Results Column -->
    <div>
        <div class="cat-toolbar">
            <div style="display:flex; align-items:center; gap:10px; flex-wrap:wrap;">
                <div style="display:flex; gap:4px;">
                    <a href="ViewBooksServlet?q=<%= uenc(q) %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&sort=<%= uenc(selSort) %>&pageSize=<%= pageSize %>&view=grid"
                       class="btn <%= "grid".equals(viewMode) ? "btn-primary" : "btn-outline" %> btn-sm">Grid</a>
                    <a href="ViewBooksServlet?q=<%= uenc(q) %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&sort=<%= uenc(selSort) %>&pageSize=<%= pageSize %>&view=table"
                       class="btn <%= "table".equals(viewMode) ? "btn-primary" : "btn-outline" %> btn-sm">Table</a>
                </div>
                <span class="badge badge-info"><%= totalCount %> results found</span>
                <select class="input" style="width:auto; padding:5px 8px; font-size:12px;"
                        onchange="location.href='ViewBooksServlet?q=<%= uenc(q) %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&sort=<%= uenc(selSort) %>&view=<%= uenc(viewMode) %>&pageSize=' + this.value">
                    <option value="10" <%= pageSize == 10 ? "selected" : "" %>>Show 10 / page</option>
                    <option value="15" <%= pageSize == 15 ? "selected" : "" %>>Show 15 / page</option>
                    <option value="24" <%= pageSize == 24 ? "selected" : "" %>>Show 24 / page</option>
                </select>
            </div>

            <div class="cat-pagination">
                <% if (curPage > 1) { %>
                    <a class="cat-page-btn" href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&page=<%= curPage - 1 %>">&lt;</a>
                <% } %>
                <% for (int p = 1; p <= totalPages; p++) { %>
                    <a class="cat-page-btn <%= p == curPage ? "active" : "" %>"
                       href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&page=<%= p %>"><%= p %></a>
                <% } %>
                <% if (curPage < totalPages) { %>
                    <a class="cat-page-btn" href="ViewBooksServlet?<%= baseParams %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&page=<%= curPage + 1 %>">&gt;</a>
                <% } %>
            </div>

            <div style="display:flex; align-items:center; gap:6px;">
                <span style="font-size:12px; color:var(--text-muted);">Sort by</span>
                <select class="input" style="width:auto; padding:5px 10px; font-size:12px;"
                        onchange="location.href='ViewBooksServlet?q=<%= uenc(q) %>&category=<%= uenc(selCat) %>&publisher=<%= uenc(selPub) %>&availability=<%= uenc(selAvail) %>&view=<%= uenc(viewMode) %>&pageSize=<%= pageSize %>&sort=' + this.value">
                    <option value="name" <%= (selSort == null || selSort.isEmpty() || "name".equals(selSort)) ? "selected" : "" %>>Title A-Z</option>
                    <option value="newest" <%= "newest".equals(selSort) ? "selected" : "" %>>Recently added</option>
                    <option value="popular" <%= "popular".equals(selSort) ? "selected" : "" %>>Most borrowed</option>
                    <option value="id" <%= "id".equals(selSort) ? "selected" : "" %>>Book ID</option>
                </select>
            </div>
        </div>

        <% if (books.isEmpty()) { %>
            <div class="panel" style="text-align:center; padding:40px;">
                <p style="color:var(--text-muted); margin:0 0 12px;">No books match your search or filter criteria.</p>
                <a href="ViewBooksServlet" class="btn btn-primary btn-sm">Clear All Filters</a>
            </div>
        <% } else if ("table".equals(viewMode)) { %>
            <div class="panel">
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID / ISBN</th>
                                <th>Title &amp; Author</th>
                                <th>Category</th>
                                <th>Shelf</th>
                                <th>Copies</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% for (String[] b : books) {
                            int avail = Integer.parseInt(b[8]);
                            int total = Integer.parseInt(b[7]);
                            String cover = b.length > 10 ? b[10] : "";
                            int dmg = b.length > 11 ? Integer.parseInt(b[11]) : 0;
                            boolean wished = wishlistIds.contains(b[0]);
                        %>
                            <tr>
                                <td>
                                    <strong><%= RoleUtil.esc(b[0]) %></strong>
                                    <% if (!b[3].isEmpty()) { %><div style="font-size:11px; color:var(--text-muted);">ISBN: <%= RoleUtil.esc(b[3]) %></div><% } %>
                                </td>
                                <td>
                                    <div style="display:flex; align-items:center; gap:10px;">
                                        <% if (!cover.isEmpty()) { %>
                                            <img src="<%= RoleUtil.esc(cover) %>" alt="Cover" style="width:36px; height:50px; object-fit:cover; border-radius:6px; border:1px solid var(--border); flex-shrink:0;">
                                        <% } %>
                                        <div>
                                            <strong><%= RoleUtil.esc(b[1]) %></strong>
                                            <div style="font-size:12px; color:var(--text-muted);"><%= RoleUtil.esc(b[2]) %> &middot; <%= RoleUtil.esc(b[5]) %></div>
                                        </div>
                                    </div>
                                </td>
                                <td><span class="badge badge-info"><%= RoleUtil.esc(b[4]) %></span></td>
                                <td><%= RoleUtil.esc(b[9]) %></td>
                                <td>
                                    <span class="badge <%= avail > 0 ? "badge-success" : "badge-danger" %>"><%= avail %> / <%= total %> Available</span>
                                    <% if (dmg > 0) { %><div style="margin-top:4px;"><span class="badge badge-warning"><%= dmg %> Damaged</span></div><% } %>
                                </td>
                                <td style="display:flex; gap:6px; flex-wrap:wrap;">
                                    <button type="button" class="btn btn-outline btn-sm" onclick="toggleWish(this, '<%= RoleUtil.esc(b[0]) %>')"><%= wished ? "&#9829; Saved" : "&#9825; Save" %></button>
                                    <button type="button" class="btn btn-outline btn-sm" onclick="showBookQr('<%= RoleUtil.esc(b[0]) %>', '<%= RoleUtil.esc(b[1]) %>')">QR / Barcode</button>
                                    <% if (RoleUtil.canManageBooks(role)) { %>
                                        <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(b[0]) %>&view=copies" class="btn btn-outline btn-sm">Copies</a>
                                        <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(b[0]) %>" class="btn btn-outline btn-sm">Edit</a>
                                        <form action="ManageBookServlet" method="post" style="display:inline;" onsubmit="return confirm('Delete book <%= RoleUtil.esc(b[0]) %>?');">
                                            <input type="hidden" name="action" value="deleteBook">
                                            <input type="hidden" name="bookId" value="<%= RoleUtil.esc(b[0]) %>">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    <% } %>
                                    <% if (avail <= 0) { %>
                                        <form action="ReservationsServlet" method="post" style="display:inline;">
                                            <input type="hidden" name="action" value="reserve">
                                            <input type="hidden" name="bookId" value="<%= RoleUtil.esc(b[0]) %>">
                                            <input type="hidden" name="bookName" value="<%= RoleUtil.esc(b[1]) %>">
                                            <button type="submit" class="btn btn-primary btn-sm">Reserve</button>
                                        </form>
                                    <% } else if (RoleUtil.canCirculate(role)) { %>
                                        <a href="issueBook.jsp?bookId=<%= RoleUtil.esc(b[0]) %>&bookName=<%= uenc(b[1]) %>" class="btn btn-success btn-sm">Issue</a>
                                    <% } %>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% } else { %>
            <!-- CERN-Style Book Card Grid (Scrollable while Category Sidebar stays static) -->
            <div class="cat-books-scroll">
            <div class="cat-card-grid">
                <% for (String[] b : books) {
                    int avail = Integer.parseInt(b[8]);
                    int total = Integer.parseInt(b[7]);
                    String cover = b.length > 10 ? b[10] : "";
                    int dmg = b.length > 11 ? Integer.parseInt(b[11]) : 0;
                    boolean wished = wishlistIds.contains(b[0]);
                %>
                <div class="cat-book-card">
                    <button type="button" class="cat-wish-btn <%= wished ? "active" : "" %>"
                            title="Add to Wishlist / Favorites"
                            onclick="toggleWish(this, '<%= RoleUtil.esc(b[0]) %>')">&#9829;</button>

                    <% if (!cover.isEmpty()) { %>
                        <img src="<%= RoleUtil.esc(cover) %>" alt="<%= RoleUtil.esc(b[1]) %>" class="cat-cover-img"
                             onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                        <div class="cat-cover-fallback" style="display:none;">
                            <span style="opacity:0.8; font-size:9px;"><%= RoleUtil.esc(b[4]) %></span>
                            <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(b[1]) %></span>
                        </div>
                    <% } else { %>
                        <div class="cat-cover-fallback">
                            <span style="opacity:0.8; font-size:9px;"><%= RoleUtil.esc(b[4]) %></span>
                            <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(b[1]) %></span>
                        </div>
                    <% } %>

                    <div class="cat-card-body">
                        <span class="cat-type-tag" style="margin-bottom:0;"><%= RoleUtil.esc(b[0]) %> &middot; <%= RoleUtil.esc(b[4]) %></span>
                        <div class="cat-book-title" style="cursor:pointer;"
                             onclick="showBookDetails('<%= RoleUtil.esc(b[0]) %>', '<%= RoleUtil.esc(b[1]) %>', '<%= RoleUtil.esc(b[2]) %>', '<%= RoleUtil.esc(b[3]) %>', '<%= RoleUtil.esc(b[4]) %>', '<%= RoleUtil.esc(b[5]) %>', '<%= avail %> / <%= total %>', '<%= RoleUtil.esc(b[9]) %>')"><%= RoleUtil.esc(b[1]) %></div>
                        <div class="cat-book-author"><%= RoleUtil.esc(b[2].isEmpty() ? "Unknown Author" : b[2]) %></div>
                        <div class="cat-book-pub"><%= RoleUtil.esc(b[5]) %></div>
                        <div style="display:flex; gap:4px; flex-wrap:wrap; align-items:center;">
                            <span class="badge <%= avail > 0 ? "badge-success" : "badge-danger" %>"><%= avail %>/<%= total %> On Shelf</span>
                            <% if (dmg > 0) { %><span class="badge badge-warning"><%= dmg %> Damaged</span><% } %>
                        </div>
                        <div class="cat-card-actions">
                            <button type="button" class="btn btn-outline btn-sm" onclick="showBookQr('<%= RoleUtil.esc(b[0]) %>', '<%= RoleUtil.esc(b[1]) %>')">QR</button>
                            <% if (RoleUtil.canManageBooks(role)) { %>
                                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(b[0]) %>&view=copies" class="btn btn-outline btn-sm">Copies</a>
                                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(b[0]) %>" class="btn btn-outline btn-sm">Edit</a>
                            <% } %>
                            <% if (avail <= 0) { %>
                                <form action="ReservationsServlet" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="reserve">
                                    <input type="hidden" name="bookId" value="<%= RoleUtil.esc(b[0]) %>">
                                    <input type="hidden" name="bookName" value="<%= RoleUtil.esc(b[1]) %>">
                                    <button type="submit" class="btn btn-primary btn-sm">Reserve</button>
                                </form>
                            <% } else if (RoleUtil.canCirculate(role)) { %>
                                <a href="issueBook.jsp?bookId=<%= RoleUtil.esc(b[0]) %>&bookName=<%= uenc(b[1]) %>" class="btn btn-success btn-sm">Issue</a>
                            <% } %>
                        </div>
                    </div>
                </div>
                <% } %>
            </div>
            </div>
        <% } %>

        <!-- Similar Book Recommendations -->
        <% if (similarBooks != null && !similarBooks.isEmpty()) { %>
        <div class="panel" style="margin-top: 20px;">
            <div class="panel-header">
                <h3 class="panel-title">Similar Book Recommendations</h3>
                <span style="font-size:12px; color:var(--text-muted);">Based on matching category &amp; author</span>
            </div>
            <div class="cat-card-grid">
                <% for (String[] sb : similarBooks) {
                    int sAvail = Integer.parseInt(sb[5]);
                    int sTotal = Integer.parseInt(sb[6]);
                    String sCover = sb[7];
                    boolean sWished = wishlistIds.contains(sb[0]);
                %>
                <div class="cat-book-card">
                    <button type="button" class="cat-wish-btn <%= sWished ? "active" : "" %>"
                            title="Add to Wishlist / Favorites"
                            onclick="toggleWish(this, '<%= RoleUtil.esc(sb[0]) %>')">&#9829;</button>

                    <% if (sCover != null && !sCover.isEmpty()) { %>
                        <img src="<%= RoleUtil.esc(sCover) %>" alt="<%= RoleUtil.esc(sb[1]) %>" class="cat-cover-img"
                             onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                        <div class="cat-cover-fallback" style="display:none;">
                            <span style="opacity:0.8; font-size:9px;"><%= RoleUtil.esc(sb[3]) %></span>
                            <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(sb[1]) %></span>
                        </div>
                    <% } else { %>
                        <div class="cat-cover-fallback">
                            <span style="opacity:0.8; font-size:9px;"><%= RoleUtil.esc(sb[3]) %></span>
                            <span style="line-height:1.2; font-size:10px;"><%= RoleUtil.esc(sb[1]) %></span>
                        </div>
                    <% } %>

                    <div class="cat-card-body">
                        <span class="cat-type-tag" style="margin-bottom:0;"><%= RoleUtil.esc(sb[0]) %> &middot; <%= RoleUtil.esc(sb[3]) %></span>
                        <div class="cat-book-title" style="cursor:pointer;"
                             onclick="showBookDetails('<%= RoleUtil.esc(sb[0]) %>', '<%= RoleUtil.esc(sb[1]) %>', '<%= RoleUtil.esc(sb[2]) %>', '', '<%= RoleUtil.esc(sb[3]) %>', '<%= RoleUtil.esc(sb[4]) %>', '<%= sAvail %> / <%= sTotal %>', 'A-01')"><%= RoleUtil.esc(sb[1]) %></div>
                        <div class="cat-book-author"><%= RoleUtil.esc(sb[2].isEmpty() ? "Unknown Author" : sb[2]) %></div>
                        <div class="cat-book-pub"><%= RoleUtil.esc(sb[4]) %></div>
                        <div style="display:flex; gap:4px; flex-wrap:wrap; align-items:center;">
                            <span class="badge <%= sAvail > 0 ? "badge-success" : "badge-danger" %>"><%= sAvail %>/<%= sTotal %> On Shelf</span>
                        </div>
                        <div class="cat-card-actions">
                            <button type="button" class="btn btn-outline btn-sm" onclick="showBookQr('<%= RoleUtil.esc(sb[0]) %>', '<%= RoleUtil.esc(sb[1]) %>')">QR</button>
                            <% if (RoleUtil.canManageBooks(role)) { %>
                                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(sb[0]) %>&view=copies" class="btn btn-outline btn-sm">Copies</a>
                                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(sb[0]) %>" class="btn btn-outline btn-sm">Edit</a>
                            <% } %>
                            <% if (sAvail <= 0) { %>
                                <form action="ReservationsServlet" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="reserve">
                                    <input type="hidden" name="bookId" value="<%= RoleUtil.esc(sb[0]) %>">
                                    <input type="hidden" name="bookName" value="<%= RoleUtil.esc(sb[1]) %>">
                                    <button type="submit" class="btn btn-primary btn-sm">Reserve</button>
                                </form>
                            <% } else if (RoleUtil.canCirculate(role)) { %>
                                <a href="issueBook.jsp?bookId=<%= RoleUtil.esc(sb[0]) %>&bookName=<%= uenc(sb[1]) %>" class="btn btn-success btn-sm">Issue</a>
                            <% } %>
                        </div>
                    </div>
                </div>
                <% } %>
            </div>
        </div>
        <% } %>
    </div>
</div>

<div class="modal-backdrop" id="bookDetailModal">
    <div class="modal-card">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
            <h3 id="bdTitle" style="margin:0;">Book Details</h3>
            <button class="btn btn-outline btn-sm" onclick="document.getElementById('bookDetailModal').classList.remove('open')">Close</button>
        </div>
        <div style="display:grid; gap:8px; font-size:13.5px; color:var(--text-muted);">
            <div><strong>Book ID:</strong> <span id="bdId" style="color:var(--text);"></span></div>
            <div><strong>Author:</strong> <span id="bdAuthor" style="color:var(--text);"></span></div>
            <div><strong>ISBN:</strong> <span id="bdIsbn" style="color:var(--text);"></span></div>
            <div><strong>Category:</strong> <span id="bdCat" style="color:var(--text);"></span></div>
            <div><strong>Publisher:</strong> <span id="bdPub" style="color:var(--text);"></span></div>
            <div><strong>Availability:</strong> <span id="bdAvail" style="color:var(--success); font-weight:700;"></span></div>
            <div><strong>Shelf Location:</strong> <span id="bdShelf" style="color:var(--text);"></span></div>
        </div>
    </div>
</div>

<div class="modal-backdrop" id="qrModal">
    <div class="modal-card" style="text-align:center;">
        <h3 id="qrBookTitle" style="margin-top:0;">Book QR &amp; Barcode Label</h3>
        <div id="qrCanvas" style="display:flex; justify-content:center; margin:14px 0;"></div>
        <svg id="bookBarcodeSvg" style="max-width:100%; margin:6px auto;"></svg>
        <p id="qrBarcodeText" style="font-family:monospace; font-size:13px; color:var(--text-muted);"></p>
        <div style="display:flex; justify-content:center; gap:10px; margin-top:14px;">
            <button class="btn btn-primary btn-sm" onclick="window.print()">Print Label</button>
            <button class="btn btn-outline btn-sm" onclick="document.getElementById('qrModal').classList.remove('open')">Close</button>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/jsbarcode@3.11.6/dist/JsBarcode.all.min.js"></script>
<script>
function showBookDetails(id, title, author, isbn, cat, pub, avail, shelf) {
    document.getElementById('bdId').textContent = id;
    document.getElementById('bdTitle').textContent = title;
    document.getElementById('bdAuthor').textContent = author || 'N/A';
    document.getElementById('bdIsbn').textContent = isbn || 'N/A';
    document.getElementById('bdCat').textContent = cat || 'General';
    document.getElementById('bdPub').textContent = pub || 'Library Press';
    document.getElementById('bdAvail').textContent = avail + ' copies available';
    document.getElementById('bdShelf').textContent = shelf || 'A-01';
    document.getElementById('bookDetailModal').classList.add('open');
}

function showBookQr(bookId, title) {
    document.getElementById('qrBookTitle').textContent = title;
    var code = 'LIB-' + bookId + '-001';
    document.getElementById('qrBarcodeText').textContent = 'Book ID: ' + bookId + ' | Primary Barcode: ' + code;
    var box = document.getElementById('qrCanvas');
    box.innerHTML = '';
    if (typeof QRCode !== 'undefined') {
        new QRCode(box, { text: bookId, width: 150, height: 150 });
    } else {
        box.textContent = bookId;
    }
    if (typeof JsBarcode !== 'undefined') {
        JsBarcode('#bookBarcodeSvg', code, { format: 'CODE128', width: 2, height: 48, displayValue: true });
    }
    document.getElementById('qrModal').classList.add('open');
}

function toggleWish(btn, bookId) {
    fetch('ViewBooksServlet', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: 'action=toggleWishlist&ajax=1&bookId=' + encodeURIComponent(bookId)
    })
    .then(function(r) { return r.json(); })
    .then(function(data) {
        if (btn.classList.contains('cat-wish-btn')) {
            btn.classList.toggle('active', !!data.wishlisted);
        } else {
            btn.innerHTML = data.wishlisted ? '&#9829; Saved' : '&#9825; Save';
        }
    });
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>