package com.library.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Set;

/**
 * Protects all internal JSPs and Servlets from unauthenticated access and enforces RBAC.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {
    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/",
        "/login.jsp",
        "/register.jsp",
        "/forgotPassword.jsp",
        "/logout.jsp",
        "/LoginServlet",
        "/RegisterServlet",
        "/ForgotPasswordServlet"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(contextPath + "/login.jsp?error=Please+log+in+first");
            return;
        }

        String role = RoleUtil.getRole(session);
        if (!isAuthorized(path, role)) {
            response.sendRedirect(contextPath + "/DashboardServlet?error=Access+denied+for+your+role");
            return;
        }

        // Keep filter fast and non-blocking (avoid DB round-trips on every request)
        request.setAttribute("unreadNotifCount", 0);

        // Prevent browser back-button from showing cached protected pages after logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

    private boolean isAuthorized(String path, String role) {
        if (path.equals("/AuditLogsServlet") || path.equals("/auditLogs.jsp")) {
            return RoleUtil.canViewAuditLogs(role);
        }
        if (path.equals("/InventoryServlet") || path.equals("/inventory.jsp")) {
            return RoleUtil.canManageInventory(role);
        }
        if (path.equals("/newBook.jsp") || path.equals("/AddBookServlet")) {
            return RoleUtil.canManageBooks(role);
        }
        if (path.equals("/newStudent.jsp") || path.equals("/StudentServlet")
                || path.equals("/ViewStudentsServlet") || path.equals("/viewStudents.jsp")) {
            return RoleUtil.canManageMembers(role);
        }
        if (path.equals("/issueBook.jsp") || path.equals("/IssueBookServlet")
                || path.equals("/returnBook.jsp") || path.equals("/ReturnBookServlet")
                || path.equals("/scanner.jsp") || path.equals("/ScanLookupServlet")) {
            return RoleUtil.canCirculate(role);
        }
        return true;
    }

    private boolean isPublicResource(String path) {
        if (PUBLIC_PATHS.contains(path)) {
            return true;
        }
        return path.startsWith("/img/")
                || path.endsWith(".css")
                || path.endsWith(".js")
                || path.endsWith(".png")
                || path.endsWith(".jpg")
                || path.endsWith(".jpeg")
                || path.endsWith(".svg")
                || path.endsWith(".ico");
    }
}
