<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, com.library.servlet.RoleUtil" %>
<%
    String[] book = (String[]) request.getAttribute("editBook");
    List<String[]> copies = (List<String[]>) request.getAttribute("copies");
    if (book == null) {
        response.sendRedirect("ViewBooksServlet");
        return;
    }
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel">
    <div class="panel-header">
        <div>
            <h2 class="panel-title">Physical Copies &amp; Condition &mdash; <%= RoleUtil.esc(book[1]) %></h2>
            <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">
                Book ID: <strong><%= RoleUtil.esc(book[0]) %></strong>
                <% if (!book[4].isEmpty()) { %> &middot; ISBN: <strong><%= RoleUtil.esc(book[4]) %></strong><% } %>
                &middot; Available: <strong><%= RoleUtil.esc(book[8]) %> / <%= RoleUtil.esc(book[7]) %></strong>
            </p>
        </div>
        <div style="display:flex; gap:8px;">
            <form action="ManageBookServlet" method="post" style="display:inline;">
                <input type="hidden" name="action" value="addCopy">
                <input type="hidden" name="bookId" value="<%= RoleUtil.esc(book[0]) %>">
                <button type="submit" class="btn btn-primary btn-sm">+ Add Copy</button>
            </form>
            <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(book[0]) %>" class="btn btn-outline btn-sm">Edit Book</a>
            <a href="ViewBooksServlet" class="btn btn-outline btn-sm">Back to Catalog</a>
        </div>
    </div>

    <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Copy ID</th>
                    <th>Barcode</th>
                    <th>Condition</th>
                    <th>Status</th>
                    <th>Damage / Inspection Notes</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
            <% if (copies == null || copies.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No physical copies recorded yet.</td></tr>
            <% } else {
                for (String[] c : copies) {
                    String formId = "copyForm_" + c[0];
            %>
                <tr>
                    <td>#<%= RoleUtil.esc(c[0]) %></td>
                    <td><code><%= RoleUtil.esc(c[1]) %></code></td>
                    <td>
                        <select class="input" name="condition" form="<%= formId %>" style="min-width:120px;">
                            <option value="GOOD" <%= "GOOD".equals(c[2]) ? "selected" : "" %>>GOOD</option>
                            <option value="FAIR" <%= "FAIR".equals(c[2]) ? "selected" : "" %>>FAIR</option>
                            <option value="DAMAGED" <%= "DAMAGED".equals(c[2]) ? "selected" : "" %>>DAMAGED</option>
                            <option value="POOR" <%= "POOR".equals(c[2]) ? "selected" : "" %>>POOR</option>
                            <option value="LOST" <%= "LOST".equals(c[2]) ? "selected" : "" %>>LOST</option>
                        </select>
                    </td>
                    <td>
                        <select class="input" name="status" form="<%= formId %>" style="min-width:130px;">
                            <option value="AVAILABLE" <%= "AVAILABLE".equals(c[3]) ? "selected" : "" %>>AVAILABLE</option>
                            <option value="ISSUED" <%= "ISSUED".equals(c[3]) ? "selected" : "" %>>ISSUED</option>
                            <option value="MAINTENANCE" <%= "MAINTENANCE".equals(c[3]) ? "selected" : "" %>>MAINTENANCE</option>
                            <option value="LOST" <%= "LOST".equals(c[3]) ? "selected" : "" %>>LOST</option>
                        </select>
                    </td>
                    <td>
                        <input class="input" type="text" name="notes" form="<%= formId %>" value="<%= RoleUtil.esc(c[4]) %>" placeholder="e.g. Torn spine, missing page...">
                    </td>
                    <td style="display:flex; gap:6px; align-items:center;">
                        <form id="<%= formId %>" action="ManageBookServlet" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="updateCopy">
                            <input type="hidden" name="bookId" value="<%= RoleUtil.esc(book[0]) %>">
                            <input type="hidden" name="copyId" value="<%= RoleUtil.esc(c[0]) %>">
                            <button type="submit" class="btn btn-primary btn-sm">Save</button>
                        </form>
                        <button type="button" class="btn btn-outline btn-sm"
                                onclick="showCopyCodes('<%= RoleUtil.esc(c[1]) %>', '<%= RoleUtil.esc(book[1]) %>')">QR / Barcode</button>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>

<div class="modal-backdrop" id="copyCodeModal">
    <div class="modal-card" style="text-align:center;">
        <h3 id="copyModalTitle" style="margin-top:0;">Copy Label</h3>
        <div id="copyQrBox" style="display:flex; justify-content:center; margin:12px 0;"></div>
        <svg id="copyBarcodeSvg" style="max-width:100%; margin:8px auto;"></svg>
        <p id="copyCodeText" style="font-family:monospace; font-size:13px; color:var(--text-muted);"></p>
        <div style="display:flex; justify-content:center; gap:10px; margin-top:14px;">
            <button class="btn btn-primary btn-sm" onclick="window.print()">Print Label</button>
            <button class="btn btn-outline btn-sm" onclick="document.getElementById('copyCodeModal').classList.remove('open')">Close</button>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/jsbarcode@3.11.6/dist/JsBarcode.all.min.js"></script>
<script>
function showCopyCodes(barcode, title) {
    document.getElementById('copyModalTitle').textContent = title;
    document.getElementById('copyCodeText').textContent = barcode;
    var box = document.getElementById('copyQrBox');
    box.innerHTML = '';
    if (typeof QRCode !== 'undefined') {
        new QRCode(box, { text: barcode, width: 140, height: 140 });
    }
    if (typeof JsBarcode !== 'undefined') {
        JsBarcode('#copyBarcodeSvg', barcode, { format: 'CODE128', width: 2, height: 50, displayValue: true });
    }
    document.getElementById('copyCodeModal').classList.add('open');
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>