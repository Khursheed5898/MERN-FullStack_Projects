<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.library.servlet.RoleUtil" %>
<%
    request.setAttribute("pageTitle", "QR / Barcode Scanner");
    request.setAttribute("activeNav", "scanner");
    String scannedCode = request.getAttribute("scannedCode") != null ? (String) request.getAttribute("scannedCode") : "";
    String scanType = (String) request.getAttribute("scanType");
    String notFound = (String) request.getAttribute("notFound");
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<style>
.scan-frame {
    position: relative;
    border: 2px dashed rgba(59, 130, 246, 0.45);
    border-radius: 14px;
    padding: 18px;
    background: rgba(15, 23, 42, 0.55);
    margin-bottom: 14px;
    overflow: hidden;
}
.scan-line {
    position: absolute;
    left: 0;
    right: 0;
    height: 2px;
    background: linear-gradient(90deg, transparent, #3B82F6, #22C55E, transparent);
    animation: scanSweep 2.4s ease-in-out infinite;
    pointer-events: none;
}
@keyframes scanSweep {
    0%, 100% { top: 8%; opacity: 0.4; }
    50%      { top: 90%; opacity: 1; }
}
</style>

<div class="grid-2">
    <div class="panel">
        <div class="panel-header">
            <h2 class="panel-title">Barcode / QR Scanner</h2>
            <span class="badge badge-info">USB / Camera Ready</span>
        </div>
        <div class="scan-frame">
            <div class="scan-line"></div>
            <p style="font-size:13px; color:var(--text-muted); margin-top:0;">
                Use a USB barcode scanner, type a Book ID / Copy Barcode (e.g. <code>LIB-BK-101-001</code>) or Member ID, or start your camera.
            </p>
            <form action="ScanLookupServlet" method="get" style="display:flex; gap:8px;">
                <input class="input" type="text" id="scanInput" name="code" value="<%= RoleUtil.esc(scannedCode) %>" placeholder="Scan or enter code / ISBN..." autofocus required>
                <button type="submit" class="btn btn-primary">Lookup</button>
            </form>
        </div>
        <button type="button" class="btn btn-outline btn-sm" onclick="startCameraScanner()">Start Camera QR Scanner</button>
        <div id="reader" style="margin-top:14px; max-width:360px;"></div>
    </div>

    <div class="panel">
        <div class="panel-header">
            <h2 class="panel-title">Scan Result &amp; Instant Action</h2>
        </div>
        <% if (notFound != null) { %>
            <div class="alert alert-danger">No book, barcode, or member matched <strong><%= RoleUtil.esc(notFound) %></strong>.</div>
        <% } else if ("BOOK".equals(scanType)) {
            String bId = (String) request.getAttribute("bookId");
            String bName = (String) request.getAttribute("bookName");
            String bCode = (String) request.getAttribute("barcode");
            int avail = (Integer) request.getAttribute("availableCopies");
        %>
            <div class="alert alert-info">
                <strong>Book Found:</strong> <%= RoleUtil.esc(bName) %> (<%= RoleUtil.esc(bId) %>)<br>
                <span>Barcode: <code><%= RoleUtil.esc(bCode) %></code> &middot; Available Copies: <strong><%= avail %></strong></span>
            </div>
            <div style="display:flex; gap:10px; flex-wrap:wrap;">
                <a href="issueBook.jsp?bookId=<%= RoleUtil.esc(bId) %>&bookName=<%= java.net.URLEncoder.encode(bName, "UTF-8") %>&barcode=<%= RoleUtil.esc(bCode != null ? bCode : "") %>" class="btn btn-primary">Issue This Book</a>
                <a href="returnBook.jsp?bookId=<%= RoleUtil.esc(bId) %>" class="btn btn-success">Return This Book</a>
                <a href="ManageBookServlet?bookId=<%= RoleUtil.esc(bId) %>&view=copies" class="btn btn-outline">Inspect Copies</a>
            </div>
        <% } else if ("MEMBER".equals(scanType)) { %>
            <div class="alert alert-success">
                <strong>Member Found:</strong> <%= RoleUtil.esc((String) request.getAttribute("memberName")) %>
                (<%= RoleUtil.esc((String) request.getAttribute("memberId")) %>)<br>
                <span>Type: <%= RoleUtil.esc((String) request.getAttribute("memberType")) %> &middot; Status: <%= RoleUtil.esc((String) request.getAttribute("memberStatus")) %></span>
            </div>
            <a href="ViewStudentsServlet?q=<%= RoleUtil.esc((String) request.getAttribute("memberId")) %>" class="btn btn-primary">Open Member Profile</a>
        <% } else { %>
            <p style="color:var(--text-muted); font-size:13.5px;">Scan a code on the left to see instant Issue / Return / Profile actions.</p>
        <% } %>
    </div>
</div>

<script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"></script>
<script>
function startCameraScanner() {
    if (typeof Html5Qrcode === 'undefined') {
        alert('Camera scanner library could not be loaded. Use manual/USB input.');
        return;
    }
    var qr = new Html5Qrcode("reader");
    qr.start({ facingMode: "environment" }, { fps: 10, qrbox: 220 }, function(decodedText) {
        qr.stop();
        document.getElementById('scanInput').value = decodedText;
        window.location.href = 'ScanLookupServlet?code=' + encodeURIComponent(decodedText);
    });
}
</script>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>