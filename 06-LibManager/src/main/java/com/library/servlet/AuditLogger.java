package com.library.servlet;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Writes security and operational events to the audit_logs table and creates in-app notifications.
 */
public class AuditLogger {

    public static void log(String username, String role, String action, String entity, String details) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO audit_logs (username, user_role, action, entity, details) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, username != null ? username : "SYSTEM");
            ps.setString(2, role != null ? role : "");
            ps.setString(3, action);
            ps.setString(4, entity);
            ps.setString(5, details);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[AuditLogger] " + e.getMessage());
        }
    }

    public static void notifyMember(String memberId, String type, String title, String message) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO notifications (member_id, notif_type, title, message) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, memberId);
            ps.setString(2, type);
            ps.setString(3, title);
            ps.setString(4, message);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[AuditLogger.notifyMember] " + e.getMessage());
        }
    }
}
