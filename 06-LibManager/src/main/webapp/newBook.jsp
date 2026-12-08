<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.library.servlet.RoleUtil" %>
<%
    String[] eb = (String[]) request.getAttribute("editBook");
    boolean isEdit = eb != null;
    request.setAttribute("pageTitle", isEdit ? "Update Book" : "Add New Book");
    request.setAttribute("activeNav", "newBook");

    String bId = isEdit ? eb[0] : "";
    String bName = isEdit ? eb[1] : "";
    String bPub = isEdit ? eb[2] : "";
    String bPrice = isEdit ? eb[3] : "";
    String bIsbn = isEdit ? eb[4] : "";
    String bAuth = isEdit ? eb[5] : "";
    String bCat = isEdit ? eb[6] : "Computer Science";
    String bCopies = isEdit ? eb[7] : "3";
    String bShelf = isEdit ? eb[9] : "A-01";
    String bCover = isEdit ? eb[10] : "";
    String bDesc = isEdit ? eb[11] : "";
    String[] stdCats = {"Computer Science", "Engineering", "Mathematics", "Science", "Literature", "Fiction", "History", "Business", "General"};
    boolean inStd = false;
    for (String c : stdCats) { if (c.equalsIgnoreCase(bCat)) { inStd = true; break; } }
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel" style="max-width: 880px;">
    <div class="panel-header">
        <h2 class="panel-title"><%= isEdit ? "Update Book Details &amp; Copies" : "Catalog New Book &amp; Generate Physical Copies" %></h2>
        <div style="display:flex; gap:8px;">
            <% if (isEdit) { %>
                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(bId) %>&view=copies" class="btn btn-outline btn-sm">Manage Copies &amp; Condition</a>
            <% } %>
            <a href="ViewBooksServlet" class="btn btn-outline btn-sm">Back to Catalog</a>
        </div>
    </div>

    <form action="AddBookServlet" method="post" enctype="multipart/form-data">
        <input type="hidden" name="isEdit" value="<%= isEdit ? "1" : "0" %>">
        <div class="form-grid">
            <div class="field">
                <label>Book ID *</label>
                <input class="input" type="text" name="bookId" value="<%= RoleUtil.esc(bId) %>"
                       placeholder="e.g. BK-101" <%= isEdit ? "readonly" : "required" %>>
            </div>

            <div class="field">
                <label>ISBN (Auto-Identify)</label>
                <div style="display:flex; gap:6px;">
                    <input class="input" type="text" id="isbnInput" name="isbn" value="<%= RoleUtil.esc(bIsbn) %>" placeholder="e.g. 9780134685991">
                    <button type="button" class="btn btn-outline btn-sm" onclick="lookupIsbn()" style="white-space:nowrap;">Lookup ISBN</button>
                </div>
            </div>

            <div class="field">
                <label>Book Title *</label>
                <input class="input" type="text" id="titleInput" name="name" value="<%= RoleUtil.esc(bName) %>" placeholder="e.g. Effective Java" required>
            </div>

            <div class="field">
                <label>Author</label>
                <input class="input" type="text" id="authorInput" name="author" value="<%= RoleUtil.esc(bAuth) %>" placeholder="e.g. Joshua Bloch">
            </div>

            <div class="field">
                <label>Category</label>
                <select class="input" name="category">
                    <% for (String c : stdCats) { %>
                        <option value="<%= c %>" <%= c.equalsIgnoreCase(bCat) ? "selected" : "" %>><%= c %></option>
                    <% } %>
                </select>
            </div>

            <div class="field">
                <label>Or Custom Category</label>
                <input class="input" type="text" name="customCategory" value="<%= !inStd ? RoleUtil.esc(bCat) : "" %>" placeholder="e.g. AI &amp; Robotics">
            </div>

            <div class="field">
                <label>Publisher</label>
                <input class="input" type="text" id="publisherInput" name="publisher" value="<%= RoleUtil.esc(bPub) %>" placeholder="e.g. Addison-Wesley">
            </div>

            <div class="field">
                <label>Price (Rs.)</label>
                <input class="input" type="text" name="price" value="<%= RoleUtil.esc(bPrice) %>" placeholder="e.g. 650">
            </div>

            <div class="field">
                <label>Total Physical Copies *</label>
                <input class="input" type="number" name="totalCopies" min="1" max="200" value="<%= RoleUtil.esc(bCopies) %>" required>
            </div>

            <div class="field">
                <label>Shelf Location</label>
                <input class="input" type="text" name="shelfLocation" value="<%= RoleUtil.esc(bShelf) %>" placeholder="e.g. CS-Row-3">
            </div>

            <div class="field">
                <label>Upload Cover Image</label>
                <input class="input" type="file" name="coverFile" accept="image/*" onchange="previewCoverFile(this)">
            </div>

            <div class="field">
                <label>Or Cover Image URL</label>
                <input class="input" type="text" id="coverUrlInput" name="coverUrl" value="<%= RoleUtil.esc(bCover) %>" placeholder="https://...">
            </div>
        </div>

        <div id="coverPreviewWrap" style="margin-top:12px; display:<%= bCover.isEmpty() ? "none" : "flex" %>; align-items:center; gap:12px;">
            <img id="coverPreviewImg" src="<%= RoleUtil.esc(bCover) %>" alt="Cover preview"
                 style="width:64px; height:88px; object-fit:cover; border-radius:8px; border:1px solid var(--border);">
            <span id="isbnStatus" style="font-size:12px; color:var(--text-muted);">Current cover image</span>
        </div>

        <div class="field" style="margin-top: 14px;">
            <label>Description / Summary</label>
            <textarea class="input" id="descInput" name="description" rows="3" placeholder="Brief summary or syllabus relevance..."><%= RoleUtil.esc(bDesc) %></textarea>
        </div>

        <div style="margin-top: 18px; display: flex; gap: 10px;">
            <button type="submit" class="btn btn-primary"><%= isEdit ? "Update Book" : "Save Book &amp; Generate Barcodes" %></button>
            <a href="ViewBooksServlet" class="btn btn-outline">Cancel</a>
        </div>
    </form>
</div>

<script>
function previewCoverFile(input) {
    if (input.files && input.files[0]) {
        var reader = new FileReader();
        reader.onload = function(e) {
            document.getElementById('coverPreviewImg').src = e.target.result;
            document.getElementById('coverPreviewWrap').style.display = 'flex';
            document.getElementById('isbnStatus').textContent = 'Selected local cover image';
        };
        reader.readAsDataURL(input.files[0]);
    }
}

function lookupIsbn() {
    var isbn = (document.getElementById('isbnInput').value || '').replace(/[^0-9Xx]/g, '');
    if (!isbn) {
        alert('Please enter an ISBN first.');
        return;
    }
    var statusEl = document.getElementById('isbnStatus');
    document.getElementById('coverPreviewWrap').style.display = 'flex';
    statusEl.textContent = 'Looking up ISBN ' + isbn + '...';

    fetch('https://openlibrary.org/api/books?bibkeys=ISBN:' + encodeURIComponent(isbn) + '&format=json&jscmd=data')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var info = data['ISBN:' + isbn];
            if (!info) {
                statusEl.textContent = 'No match found on Open Library for ISBN ' + isbn + '.';
                return;
            }
            if (info.title) document.getElementById('titleInput').value = info.title;
            if (info.authors && info.authors.length > 0) {
                document.getElementById('authorInput').value = info.authors.map(function(a) { return a.name; }).join(', ');
            }
            if (info.publishers && info.publishers.length > 0) {
                document.getElementById('publisherInput').value = info.publishers[0].name;
            }
            if (info.cover && (info.cover.medium || info.cover.small)) {
                var imgUrl = info.cover.medium || info.cover.small;
                document.getElementById('coverUrlInput').value = imgUrl;
                document.getElementById('coverPreviewImg').src = imgUrl;
            }
            statusEl.textContent = 'Metadata loaded from ISBN ' + isbn + '.';
        })
        .catch(function() {
            statusEl.textContent = 'Could not reach Open Library API (offline or blocked).';
        });
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>