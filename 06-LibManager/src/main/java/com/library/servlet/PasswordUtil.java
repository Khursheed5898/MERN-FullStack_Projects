package com.library.servlet;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Password hashing utility using SHA-256 so passwords are never stored in plain text.
 */
public class PasswordUtil {
    public static String hashPassword(String plainText) {
        if (plainText == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Supports both SHA-256 hashed passwords and legacy plain-text rows.
     */
    public static boolean matches(String plainInput, String storedValue) {
        if (plainInput == null || storedValue == null) {
            return false;
        }
        return hashPassword(plainInput).equals(storedValue) || plainInput.equals(storedValue);
    }
}
