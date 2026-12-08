<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    request.setAttribute("pageTitle", "Register Member");
    request.setAttribute("activeNav", "newMember");
%>
<%@ include file="WEB-INF/includes/layout_header.jspf" %>

<div class="panel" style="max-width: 780px;">
    <div class="panel-header">
        <h2 class="panel-title">Student &amp; Faculty Registration</h2>
        <a href="ViewStudentsServlet" class="btn btn-outline btn-sm">View Members</a>
    </div>
    <form action="StudentServlet" method="post">
        <div class="form-grid">
            <div class="field">
                <label>Member ID *</label>
                <input class="input" type="text" name="studentId" placeholder="e.g. STU-2026-01" required>
            </div>
            <div class="field">
                <label>Full Name *</label>
                <input class="input" type="text" name="name" placeholder="e.g. Aarav Sharma" required>
            </div>
            <div class="field">
                <label>Membership Type</label>
                <select class="input" name="memberType" id="memberTypeSelect" onchange="document.getElementById('maxBooksInput').value = this.value === 'FACULTY' ? 8 : 3;">
                    <option value="STUDENT">Student</option>
                    <option value="FACULTY">Faculty</option>
                </select>
            </div>
            <div class="field">
                <label>Borrowing Limit (Books)</label>
                <input class="input" type="number" name="maxBooks" id="maxBooksInput" min="1" max="20" value="3">
            </div>
            <div class="field">
                <label>Course / Designation</label>
                <input class="input" type="text" name="course" placeholder="e.g. B.Tech / Asst. Professor">
            </div>
            <div class="field">
                <label>Department / Branch</label>
                <input class="input" type="text" name="branch" placeholder="e.g. Computer Science">
            </div>
            <div class="field">
                <label>Email</label>
                <input class="input" type="email" name="email" placeholder="member@college.edu">
            </div>
            <div class="field">
                <label>Phone</label>
                <input class="input" type="text" name="phone" placeholder="+91 9876543210">
            </div>
            <div class="field">
                <label>Membership Expiry Date</label>
                <input class="input" type="date" name="expiryDate">
            </div>
        </div>
        <div style="margin-top: 18px; display:flex; gap:10px;">
            <button type="submit" class="btn btn-primary">Save Member</button>
            <a href="ViewStudentsServlet" class="btn btn-outline">Cancel</a>
        </div>
    </form>
</div>

<%@ include file="WEB-INF/includes/layout_footer.jspf" %>
