package com.library.servlet;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Automatically ensures all Premium LMS tables, columns, and default seed data exist
 * in the MySQL database on application startup.
 */
@WebListener
public class SchemaInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection con = DBConnection.getConnection()) {
            createCoreTables(con);
            upgradeExistingColumns(con);
            seedDefaultAccountsAndData(con);
        } catch (Exception e) {
            System.err.println("[LibManager] SchemaInitializer warning: " + e.getMessage());
        }
    }

    private void createCoreTables(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN', " +
                "full_name VARCHAR(150) NULL, " +
                "email VARCHAR(150) NULL, " +
                "member_id VARCHAR(50) NULL, " +
                "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS new_book (" +
                "bookId VARCHAR(50) PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "publisher VARCHAR(255) NULL, " +
                "price VARCHAR(50) NULL, " +
                "isbn VARCHAR(40) NULL, " +
                "author VARCHAR(200) NULL, " +
                "category VARCHAR(100) DEFAULT 'General', " +
                "total_copies INT NOT NULL DEFAULT 1, " +
                "available_copies INT NOT NULL DEFAULT 1, " +
                "shelf_location VARCHAR(50) DEFAULT 'A-01', " +
                "cover_url VARCHAR(500) NULL, " +
                "description TEXT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS book_copies (" +
                "copy_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "book_id VARCHAR(50) NOT NULL, " +
                "barcode VARCHAR(80) NOT NULL UNIQUE, " +
                "book_condition VARCHAR(30) NOT NULL DEFAULT 'GOOD', " +
                "status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE', " +
                "notes VARCHAR(255) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS new_student (" +
                "studentId VARCHAR(50) PRIMARY KEY, " +
                "name VARCHAR(200) NOT NULL, " +
                "course VARCHAR(100) NULL, " +
                "branch VARCHAR(100) NULL, " +
                "member_type VARCHAR(30) NOT NULL DEFAULT 'STUDENT', " +
                "email VARCHAR(150) NULL, " +
                "phone VARCHAR(30) NULL, " +
                "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', " +
                "max_books INT NOT NULL DEFAULT 3, " +
                "expiry_date DATE NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS issue_book (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id VARCHAR(50) NOT NULL, " +
                "student_name VARCHAR(200) NULL, " +
                "book_id VARCHAR(50) NOT NULL, " +
                "book_name VARCHAR(255) NULL, " +
                "copy_id INT NULL, " +
                "barcode VARCHAR(80) NULL, " +
                "issue_date VARCHAR(30) NOT NULL, " +
                "due_date VARCHAR(30) NOT NULL, " +
                "renew_count INT NOT NULL DEFAULT 0, " +
                "issued_by VARCHAR(100) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS return_book (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id VARCHAR(50) NOT NULL, " +
                "student_name VARCHAR(200) NULL, " +
                "book_id VARCHAR(50) NOT NULL, " +
                "book_name VARCHAR(255) NULL, " +
                "copy_id INT NULL, " +
                "barcode VARCHAR(80) NULL, " +
                "issue_date VARCHAR(30) NULL, " +
                "due_date VARCHAR(30) NULL, " +
                "return_date VARCHAR(30) NOT NULL, " +
                "fine_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00, " +
                "condition_on_return VARCHAR(30) DEFAULT 'GOOD', " +
                "returned_by VARCHAR(100) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS reservations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "member_id VARCHAR(50) NOT NULL, " +
                "member_name VARCHAR(200) NULL, " +
                "book_id VARCHAR(50) NOT NULL, " +
                "book_name VARCHAR(255) NULL, " +
                "status VARCHAR(30) NOT NULL DEFAULT 'WAITING', " +
                "reserved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "expires_at DATE NULL)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fines (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "member_id VARCHAR(50) NOT NULL, " +
                "member_name VARCHAR(200) NULL, " +
                "book_id VARCHAR(50) NULL, " +
                "book_name VARCHAR(255) NULL, " +
                "amount DECIMAL(10,2) NOT NULL DEFAULT 0.00, " +
                "paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00, " +
                "status VARCHAR(20) NOT NULL DEFAULT 'UNPAID', " +
                "reason VARCHAR(255) NULL, " +
                "waived_by VARCHAR(100) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS payments (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "fine_id INT NOT NULL, " +
                "member_id VARCHAR(50) NOT NULL, " +
                "amount DECIMAL(10,2) NOT NULL, " +
                "payment_method VARCHAR(40) NOT NULL DEFAULT 'CASH', " +
                "receipt_no VARCHAR(60) NOT NULL UNIQUE, " +
                "collected_by VARCHAR(100) NULL, " +
                "paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS notifications (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "target_username VARCHAR(100) NULL, " +
                "member_id VARCHAR(50) NULL, " +
                "notif_type VARCHAR(40) NOT NULL DEFAULT 'INFO', " +
                "title VARCHAR(200) NOT NULL, " +
                "message TEXT NOT NULL, " +
                "is_read TINYINT(1) NOT NULL DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS suppliers (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(200) NOT NULL, " +
                "contact_person VARCHAR(150) NULL, " +
                "email VARCHAR(150) NULL, " +
                "phone VARCHAR(40) NULL, " +
                "address VARCHAR(300) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS purchases (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "supplier_id INT NULL, " +
                "supplier_name VARCHAR(200) NULL, " +
                "book_id VARCHAR(50) NULL, " +
                "book_title VARCHAR(255) NOT NULL, " +
                "quantity INT NOT NULL DEFAULT 1, " +
                "unit_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00, " +
                "total_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00, " +
                "status VARCHAR(30) NOT NULL DEFAULT 'ORDERED', " +
                "ordered_by VARCHAR(100) NULL, " +
                "ordered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS digital_resources (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "author VARCHAR(200) NULL, " +
                "category VARCHAR(100) DEFAULT 'General', " +
                "resource_type VARCHAR(30) DEFAULT 'PDF', " +
                "file_url VARCHAR(500) NOT NULL, " +
                "access_role VARCHAR(30) DEFAULT 'ALL', " +
                "allow_download TINYINT(1) NOT NULL DEFAULT 1, " +
                "downloads INT NOT NULL DEFAULT 0, " +
                "description TEXT NULL, " +
                "uploaded_by VARCHAR(100) NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS audit_logs (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL, " +
                "user_role VARCHAR(30) NULL, " +
                "action VARCHAR(80) NOT NULL, " +
                "entity VARCHAR(80) NULL, " +
                "details TEXT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );
        }
    }

    private void upgradeExistingColumns(Connection con) throws SQLException {
        // Users
        addColumnIfMissing(con, "users", "role", "VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN'");
        addColumnIfMissing(con, "users", "full_name", "VARCHAR(150) NULL");
        addColumnIfMissing(con, "users", "email", "VARCHAR(150) NULL");
        addColumnIfMissing(con, "users", "member_id", "VARCHAR(50) NULL");
        addColumnIfMissing(con, "users", "status", "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
        addColumnIfMissing(con, "users", "created_at", "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");

        // Books
        addColumnIfMissing(con, "new_book", "isbn", "VARCHAR(40) NULL");
        addColumnIfMissing(con, "new_book", "author", "VARCHAR(200) NULL");
        addColumnIfMissing(con, "new_book", "category", "VARCHAR(100) DEFAULT 'General'");
        addColumnIfMissing(con, "new_book", "total_copies", "INT NOT NULL DEFAULT 1");
        addColumnIfMissing(con, "new_book", "available_copies", "INT NOT NULL DEFAULT 1");
        addColumnIfMissing(con, "new_book", "shelf_location", "VARCHAR(50) DEFAULT 'A-01'");
        addColumnIfMissing(con, "new_book", "cover_url", "VARCHAR(500) NULL");
        addColumnIfMissing(con, "new_book", "description", "TEXT NULL");

        // Members
        addColumnIfMissing(con, "new_student", "member_type", "VARCHAR(30) NOT NULL DEFAULT 'STUDENT'");
        addColumnIfMissing(con, "new_student", "email", "VARCHAR(150) NULL");
        addColumnIfMissing(con, "new_student", "phone", "VARCHAR(30) NULL");
        addColumnIfMissing(con, "new_student", "status", "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
        addColumnIfMissing(con, "new_student", "max_books", "INT NOT NULL DEFAULT 3");
        addColumnIfMissing(con, "new_student", "expiry_date", "DATE NULL");

        // Issue & Return
        addColumnIfMissing(con, "issue_book", "copy_id", "INT NULL");
        addColumnIfMissing(con, "issue_book", "barcode", "VARCHAR(80) NULL");
        addColumnIfMissing(con, "issue_book", "renew_count", "INT NOT NULL DEFAULT 0");
        addColumnIfMissing(con, "issue_book", "issued_by", "VARCHAR(100) NULL");

        addColumnIfMissing(con, "return_book", "copy_id", "INT NULL");
        addColumnIfMissing(con, "return_book", "barcode", "VARCHAR(80) NULL");
        addColumnIfMissing(con, "return_book", "issue_date", "VARCHAR(30) NULL");
        addColumnIfMissing(con, "return_book", "fine_amount", "DECIMAL(10,2) NOT NULL DEFAULT 0.00");
        addColumnIfMissing(con, "return_book", "condition_on_return", "VARCHAR(30) DEFAULT 'GOOD'");
        addColumnIfMissing(con, "return_book", "returned_by", "VARCHAR(100) NULL");
    }

    private void addColumnIfMissing(Connection con, String table, String column, String definition) throws SQLException {
        DatabaseMetaData meta = con.getMetaData();
        try (ResultSet rs = meta.getColumns(con.getCatalog(), null, table, column)) {
            if (!rs.next()) {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
                }
            }
        }
    }

    private void seedDefaultAccountsAndData(Connection con) throws SQLException {
        // Ensure at least one SUPER_ADMIN exists (admin / admin123) if username 'admin' does not exist
        try (PreparedStatement check = con.prepareStatement("SELECT username FROM users WHERE username = 'admin'");
             ResultSet rs = check.executeQuery()) {
            if (!rs.next()) {
                try (PreparedStatement ins = con.prepareStatement(
                        "INSERT INTO users (username, password, role, full_name, email, status) VALUES (?, ?, ?, ?, ?, 'ACTIVE')")) {
                    ins.setString(1, "admin");
                    ins.setString(2, PasswordUtil.hashPassword("admin123"));
                    ins.setString(3, "SUPER_ADMIN");
                    ins.setString(4, "System Administrator");
                    ins.setString(5, "admin@libmanager.edu");
                    ins.executeUpdate();
                }
            }
        }

        // Backfill book_copies for any existing new_book rows that have no copies yet
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT bookId, total_copies FROM new_book WHERE bookId NOT IN (SELECT DISTINCT book_id FROM book_copies)");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String bookId = rs.getString("bookId");
                int copies = Math.max(1, rs.getInt("total_copies"));
                for (int i = 1; i <= copies; i++) {
                    String barcode = "LIB-" + bookId + "-" + String.format("%03d", i);
                    try (PreparedStatement ins = con.prepareStatement(
                            "INSERT IGNORE INTO book_copies (book_id, barcode, book_condition, status) VALUES (?, ?, 'GOOD', 'AVAILABLE')")) {
                        ins.setString(1, bookId);
                        ins.setString(2, barcode);
                        ins.executeUpdate();
                    }
                }
            }
        }

        // Remove duplicate starter seed if BookCatalogSeeder already populated 20+ items
        try (PreparedStatement cleanDup = con.prepareStatement(
                "DELETE FROM digital_resources WHERE title = 'Introduction to Algorithms (Study Guide)' " +
                "AND (SELECT c FROM (SELECT COUNT(*) AS c FROM digital_resources) AS t) > 20")) {
            cleanDup.executeUpdate();
        }

        BookCatalogSeeder.seedAll(con);
    }
}
