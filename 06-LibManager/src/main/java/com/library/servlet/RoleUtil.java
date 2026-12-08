package com.library.servlet;

import jakarta.servlet.http.HttpSession;
import java.util.Set;

/**
 * Role-Based Access Control (RBAC) and HTML escaping helpers.
 */
public class RoleUtil {
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String LIBRARIAN = "LIBRARIAN";
    public static final String ASSISTANT = "ASSISTANT";
    public static final String ACCOUNTANT = "ACCOUNTANT";
    public static final String FACULTY = "FACULTY";
    public static final String STUDENT = "STUDENT";

    private static final Set<String> STAFF_ROLES = Set.of(SUPER_ADMIN, LIBRARIAN, ASSISTANT, ACCOUNTANT);

    public static String getRole(HttpSession session) {
        if (session == null) return "";
        Object r = session.getAttribute("role");
        return r == null ? LIBRARIAN : r.toString().toUpperCase();
    }

    public static boolean isStaff(String role) {
        return STAFF_ROLES.contains(role);
    }

    public static boolean canManageBooks(String role) {
        return SUPER_ADMIN.equals(role) || LIBRARIAN.equals(role);
    }

    public static boolean canManageMembers(String role) {
        return SUPER_ADMIN.equals(role) || LIBRARIAN.equals(role) || ASSISTANT.equals(role);
    }

    public static boolean canCirculate(String role) {
        return SUPER_ADMIN.equals(role) || LIBRARIAN.equals(role) || ASSISTANT.equals(role);
    }

    public static boolean canManageFines(String role) {
        return SUPER_ADMIN.equals(role) || LIBRARIAN.equals(role) || ACCOUNTANT.equals(role);
    }

    public static boolean canWaiveFines(String role) {
        return SUPER_ADMIN.equals(role) || ACCOUNTANT.equals(role);
    }

    public static boolean canManageInventory(String role) {
        return SUPER_ADMIN.equals(role) || LIBRARIAN.equals(role);
    }

    public static boolean canViewAuditLogs(String role) {
        return SUPER_ADMIN.equals(role);
    }

    public static String esc(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
