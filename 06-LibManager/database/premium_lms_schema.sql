-- ============================================================================
-- Premium Library Management System (LibManager) - MySQL 8.0+ Schema
-- Target database: kanha (backward compatible with existing tables)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS kanha;
USE kanha;

-- 1. Users & RBAC
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN',
    full_name VARCHAR(150) NULL,
    email VARCHAR(150) NULL,
    member_id VARCHAR(50) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Books (Title-level catalog)
CREATE TABLE IF NOT EXISTS new_book (
    bookId VARCHAR(50) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    publisher VARCHAR(255) NULL,
    price VARCHAR(50) NULL,
    isbn VARCHAR(40) NULL,
    author VARCHAR(200) NULL,
    category VARCHAR(100) DEFAULT 'General',
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    shelf_location VARCHAR(50) DEFAULT 'A-01',
    cover_url VARCHAR(500) NULL,
    description TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Physical Book Copies (Barcode / QR & condition per copy)
CREATE TABLE IF NOT EXISTS book_copies (
    copy_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id VARCHAR(50) NOT NULL,
    barcode VARCHAR(80) NOT NULL UNIQUE,
    book_condition VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_copy_book (book_id),
    INDEX idx_copy_status (status)
);

-- 4. Members (Students & Faculty)
CREATE TABLE IF NOT EXISTS new_student (
    studentId VARCHAR(50) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    course VARCHAR(100) NULL,
    branch VARCHAR(100) NULL,
    member_type VARCHAR(30) NOT NULL DEFAULT 'STUDENT',
    email VARCHAR(150) NULL,
    phone VARCHAR(30) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    max_books INT NOT NULL DEFAULT 3,
    expiry_date DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Active & Historical Book Circulation
CREATE TABLE IF NOT EXISTS issue_book (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL,
    student_name VARCHAR(200) NULL,
    book_id VARCHAR(50) NOT NULL,
    book_name VARCHAR(255) NULL,
    copy_id INT NULL,
    barcode VARCHAR(80) NULL,
    issue_date VARCHAR(30) NOT NULL,
    due_date VARCHAR(30) NOT NULL,
    renew_count INT NOT NULL DEFAULT 0,
    issued_by VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_issue_student (student_id),
    INDEX idx_issue_book (book_id)
);

CREATE TABLE IF NOT EXISTS return_book (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL,
    student_name VARCHAR(200) NULL,
    book_id VARCHAR(50) NOT NULL,
    book_name VARCHAR(255) NULL,
    copy_id INT NULL,
    barcode VARCHAR(80) NULL,
    issue_date VARCHAR(30) NULL,
    due_date VARCHAR(30) NULL,
    return_date VARCHAR(30) NOT NULL,
    fine_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    condition_on_return VARCHAR(30) DEFAULT 'GOOD',
    returned_by VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_return_student (student_id),
    INDEX idx_return_book (book_id)
);

-- 6. Reservations Queue
CREATE TABLE IF NOT EXISTS reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(50) NOT NULL,
    member_name VARCHAR(200) NULL,
    book_id VARCHAR(50) NOT NULL,
    book_name VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'WAITING',
    reserved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at DATE NULL,
    INDEX idx_res_book (book_id),
    INDEX idx_res_member (member_id)
);

-- 7. Fines & Payments
CREATE TABLE IF NOT EXISTS fines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(50) NOT NULL,
    member_name VARCHAR(200) NULL,
    book_id VARCHAR(50) NULL,
    book_name VARCHAR(255) NULL,
    amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    reason VARCHAR(255) NULL,
    waived_by VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_fines_member (member_id),
    INDEX idx_fines_status (status)
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fine_id INT NOT NULL,
    member_id VARCHAR(50) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL DEFAULT 'CASH',
    receipt_no VARCHAR(60) NOT NULL UNIQUE,
    collected_by VARCHAR(100) NULL,
    paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_pay_fine (fine_id)
);

-- 8. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    target_username VARCHAR(100) NULL,
    member_id VARCHAR(50) NULL,
    notif_type VARCHAR(40) NOT NULL DEFAULT 'INFO',
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 9. Inventory & Acquisition
CREATE TABLE IF NOT EXISTS suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(150) NULL,
    email VARCHAR(150) NULL,
    phone VARCHAR(40) NULL,
    address VARCHAR(300) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS purchases (
    id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_id INT NULL,
    supplier_name VARCHAR(200) NULL,
    book_id VARCHAR(50) NULL,
    book_title VARCHAR(255) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'ORDERED',
    ordered_by VARCHAR(100) NULL,
    ordered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 10. E-Library / Digital Resources
CREATE TABLE IF NOT EXISTS digital_resources (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(200) NULL,
    category VARCHAR(100) DEFAULT 'General',
    resource_type VARCHAR(30) DEFAULT 'PDF',
    file_url VARCHAR(500) NOT NULL,
    access_role VARCHAR(30) DEFAULT 'ALL',
    allow_download TINYINT(1) NOT NULL DEFAULT 1,
    downloads INT NOT NULL DEFAULT 0,
    description TEXT NULL,
    uploaded_by VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 11. Security & Activity Audit Logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    user_role VARCHAR(30) NULL,
    action VARCHAR(80) NOT NULL,
    entity VARCHAR(80) NULL,
    details TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_user (username),
    INDEX idx_audit_time (created_at)
);
