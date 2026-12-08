package com.library.servlet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized MySQL database connection helper for LMS1.
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/kanha?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=10000&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "My@SK#747";

    public static Connection getConnection() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
