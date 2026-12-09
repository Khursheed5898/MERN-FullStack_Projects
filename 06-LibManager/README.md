# LibManager — Enterprise Library Management System

A full-stack **Java Web Application** built with **Jakarta EE (Servlets & JSP)**, **JDBC**, and **MySQL**, designed to manage end-to-end library operations—from physical barcode/copy tracking and circulation to fines, reservations, supplier acquisitions, e-library resources, and audit logging.

> **For Reviewers / Interviewers:** This project demonstrates classic MVC-style server-side Java web architecture without heavy framework abstraction—highlighting direct mastery of Jakarta Servlets, JSP, JDBC connection management, SQL schema design, session-based authentication/RBAC filters, and transactional workflows.

---

## UI Showcase & Demo (For HR & Interviewers)

### Admin & Librarian Dashboard (Night Mode)
![Admin & Librarian Dashboard — Night Mode](src/main/webapp/img/img3.png)

### Smart Book Catalog & Search (Day Mode)
![Smart Book Catalog — Day Mode](src/main/webapp/img/img4.png)

### Video Walkthroughs (`LibManager1` & `LibManager2`)
* **`LibManager1.mp4`** — Full end-to-end walkthrough (Login, Dashboard Analytics, Book Catalog, Circulation & QR/Barcode Scan) *(add YouTube / Google Drive / GitHub Release link here)*
* **`LibManager2.mp4`** — Additional feature walkthrough (Reservations, Fines & Payments, Inventory, E-Library & Day/Night Theme) *(add YouTube / Google Drive / GitHub Release link here)*

---

## Key Features

### 1. Authentication & Role-Based Access Control (RBAC)
* Session-based login, registration, and password recovery (`LoginServlet`, `RegisterServlet`, `ForgotPasswordServlet`).
* Route protection via `AuthFilter` and role-checking utilities (`RoleUtil`, `PasswordUtil`).
* Supports distinct roles (e.g., `LIBRARIAN`, members) with account status tracking.

### 2. Book Catalog & Physical Copy Tracking
* Title-level catalog management (`AddBookServlet`, `ManageBookServlet`, `ViewBooksServlet`) with ISBN, author, category, shelf location, and copy counts.
* Copy-level physical tracking (`book_copies` table & `bookCopies.jsp`) with unique **barcodes**, copy status (`AVAILABLE`, etc.), and condition tracking.
* Automatic schema initialization and catalog seeding (`SchemaInitializer`, `BookCatalogSeeder`).

### 3. Circulation, Renewals & Reservations
* **Issue, Return & Renew** workflows (`IssueBookServlet`, `ReturnBookServlet`, `RenewBookServlet`) tracking due dates, renewal counts, and condition on return.
* **Reservations Queue** (`ReservationsServlet`, `reservations.jsp`) for waitlisted titles with expiration dates.
* **Barcode/ID Scanner Lookup** (`ScanLookupServlet`, `scanner.jsp`) for fast desk check-in/check-out.

### 4. Fines, Payments & Notifications
* Automated/tracked overdue and damage fines (`FinesServlet`, `fines.jsp`) with partial payments, waivers, and unique payment receipt numbers (`payments` table).
* In-app user/member notifications (`NotificationsServlet`, `notifications.jsp`).

### 5. Inventory, Suppliers & E-Library
* **Acquisitions & Suppliers** (`InventoryServlet`, `inventory.jsp`) to manage book suppliers and purchase orders (`suppliers`, `purchases`).
* **Digital E-Library** (`ELibraryServlet`, `elibrary.jsp`) for PDF/digital resources with role-based access control and download tracking.

### 6. Analytics, Reporting, Audit Logs & Assistant
* **Dashboard & Statistics** (`DashboardServlet`, `StatisticsServlet`, `statistics.jsp`) for real-time operational metrics.
* **Report Exports** (`ExportReportServlet`) for downloadable library reports.
* **Security & Activity Audit Logs** (`AuditLogger`, `AuditLogsServlet`, `auditLogs.jsp`) recording user actions across entities.
* **Built-in Library Assistant** (`AssistantServlet`, `assistant.jsp`) for quick operational help.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 21 |
| **Web / Backend** | Jakarta EE (Servlet 5.0, `jakarta.servlet.*`), JSP, JSPF includes |
| **Database** | MySQL 8.0+ (`mysql-connector-java-8.0.30`) via JDBC |
| **Application Server** | Apache Tomcat v10.1 |
| **IDE / Build** | Eclipse Dynamic Web Project (`jst.web` 5.0) |
| **Frontend** | Server-rendered JSP, HTML5, CSS3 (`style.css`) |

---

## Project Structure

![Eclipse Project Structure](src/main/webapp/img/img5.png)

```text
06-LibManager/
├── database/
│   └── premium_lms_schema.sql      # Complete MySQL 8.0+ schema (13 tables)
├── src/main/
│   ├── java/com/library/servlet/   # Servlets, AuthFilter, DBConnection, Utilities
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── includes/           # Shared header/footer JSP fragments
│       │   ├── lib/                # MySQL JDBC driver
│       │   └── web.xml             # Jakarta EE 5.0 deployment descriptor
│       ├── img/                    # Static image assets
│       ├── *.jsp                   # UI views (dashboard, circulation, inventory, etc.)
│       └── style.css               # Application stylesheet
├── .settings/                      # Eclipse project & facet configuration
├── .classpath
└── .project
```

---

## Database Schema Overview

Defined in [`database/premium_lms_schema.sql`](database/premium_lms_schema.sql) (database: `kanha`):

* **Core:** `users`, `new_book`, `book_copies`, `new_student`
* **Circulation:** `issue_book`, `return_book`, `reservations`
* **Finance:** `fines`, `payments`
* **Operations & Content:** `notifications`, `suppliers`, `purchases`, `digital_resources`, `audit_logs`

---

## Running Locally (Eclipse + Tomcat 10.1 + MySQL)

1. **Database Setup:**
   * Ensure MySQL 8.0+ is running locally on port `3306`.
   * Run `database/premium_lms_schema.sql` in MySQL Workbench or CLI to create the `kanha` database and tables.
   * Verify/update credentials in `src/main/java/com/library/servlet/DBConnection.java`.
2. **Import into Eclipse:**
   * Open Eclipse IDE for Enterprise Java and Web Developers.
   * **File → Import → General → Existing Projects into Workspace** → select `06-LibManager`.
3. **Configure Server:**
   * Add **Apache Tomcat v10.1** (with **Java 21**) in the **Servers** view.
   * Right-click project → **Run As → Run on Server**.
4. **Access the App:**
   * Open `http://localhost:8080/06-LibManager/` (defaults to `login.jsp`).

---

## Deployment Note

This project is structured as a standard Jakarta EE WAR application targeting Apache Tomcat 10.1. To deploy to cloud platforms like **Render** or **Koyeb**, package it as a `.war` inside a `tomcat:10.1-jdk21` Docker container and point `DBConnection.java` to a managed MySQL instance via environment variables.
