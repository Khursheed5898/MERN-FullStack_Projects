package com.library.servlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Seeds 28 real books (4 per category across 7 categories) + 20 free open-access PDFs.
 */
public class BookCatalogSeeder {

    private static final String[][] BOOKS = {
        // --- Computer Science (4) ---
        {"CS-001", "Clean Code", "Robert C. Martin", "9780132350884", "Prentice Hall", "Computer Science", "550", "4", "CS-A1"},
        {"CS-002", "Effective Java", "Joshua Bloch", "9780134685991", "Addison-Wesley", "Computer Science", "650", "5", "CS-A1"},
        {"CS-003", "Introduction to Algorithms", "Thomas H. Cormen", "9780262046305", "MIT Press", "Computer Science", "950", "4", "CS-A2"},
        {"CS-004", "Design Patterns", "Erich Gamma", "9780201633610", "Addison-Wesley", "Computer Science", "720", "3", "CS-A2"},

        // --- Engineering (4) ---
        {"EN-001", "Engineering Mechanics: Statics", "R. C. Hibbeler", "9780133918922", "Pearson", "Engineering", "780", "4", "EN-A1"},
        {"EN-002", "Fluid Mechanics", "Frank M. White", "9780073398273", "McGraw-Hill", "Engineering", "820", "3", "EN-A1"},
        {"EN-003", "Thermodynamics: An Engineering Approach", "Yunus A. Cengel", "9781259822674", "McGraw-Hill", "Engineering", "850", "4", "EN-A2"},
        {"EN-004", "Digital Design", "M. Morris Mano", "9780134549897", "Pearson", "Engineering", "720", "4", "EN-C2"},

        // --- Mathematics (4) ---
        {"MA-001", "Calculus", "Michael Spivak", "9780914098911", "Publish or Perish", "Mathematics", "680", "4", "MA-A1"},
        {"MA-002", "Linear Algebra Done Right", "Sheldon Axler", "9783319110790", "Springer", "Mathematics", "620", "4", "MA-A1"},
        {"MA-003", "Introduction to Linear Algebra", "Gilbert Strang", "9780980232776", "Wellesley-Cambridge", "Mathematics", "710", "5", "MA-A2"},
        {"MA-004", "Discrete Mathematics and Its Applications", "Kenneth H. Rosen", "9781259676512", "McGraw-Hill", "Mathematics", "780", "5", "MA-A2"},

        // --- Science (4) ---
        {"SC-001", "A Brief History of Time", "Stephen Hawking", "9780553380163", "Bantam Books", "Science", "420", "5", "SC-A1"},
        {"SC-002", "Cosmos", "Carl Sagan", "9780345539434", "Ballantine Books", "Science", "480", "4", "SC-A1"},
        {"SC-003", "The Selfish Gene", "Richard Dawkins", "9780198788607", "Oxford University Press", "Science", "450", "4", "SC-A2"},
        {"SC-004", "Astrophysics for People in a Hurry", "Neil deGrasse Tyson", "9780393609394", "W. W. Norton", "Science", "380", "5", "SC-B3"},

        // --- Literature (4) ---
        {"LT-001", "Pride and Prejudice", "Jane Austen", "9780141439518", "Penguin Classics", "Literature", "290", "5", "LT-A1"},
        {"LT-002", "1984", "George Orwell", "9780451524935", "Signet Classics", "Literature", "320", "6", "LT-A1"},
        {"LT-003", "To Kill a Mockingbird", "Harper Lee", "9780060935467", "Harper Perennial", "Literature", "350", "5", "LT-A2"},
        {"LT-004", "The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "Scribner", "Literature", "310", "5", "LT-A2"},

        // --- History (4) ---
        {"HS-001", "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "9780062316097", "Harper", "History", "520", "5", "HS-A1"},
        {"HS-002", "Guns, Germs, and Steel", "Jared Diamond", "9780393354324", "W. W. Norton", "History", "540", "4", "HS-A1"},
        {"HS-003", "The Silk Roads", "Peter Frankopan", "9781101912379", "Vintage", "History", "510", "4", "HS-A2"},
        {"HS-004", "The Discovery of India", "Jawaharlal Nehru", "9780143031031", "Penguin Books", "History", "450", "5", "HS-B2"},

        // --- Business (4) ---
        {"BS-001", "Zero to One", "Peter Thiel", "9780804139298", "Crown Business", "Business", "450", "5", "BS-A1"},
        {"BS-002", "The Lean Startup", "Eric Ries", "9780307887894", "Crown Business", "Business", "480", "5", "BS-A1"},
        {"BS-003", "Thinking, Fast and Slow", "Daniel Kahneman", "9780374533557", "Farrar Straus Giroux", "Business", "530", "5", "BS-A2"},
        {"BS-004", "Atomic Habits", "James Clear", "9780735211292", "Avery", "Business", "490", "6", "BS-B1"}
    };

    private static final String[][] FREE_PDFS = {
        {"Think Java: How to Think Like a Computer Scientist", "Allen B. Downey", "Computer Science", "https://greenteapress.com/thinkjava6/thinkjava6.pdf", "Free open-access Java programming textbook."},
        {"Think Python 2e", "Allen B. Downey", "Computer Science", "https://greenteapress.com/thinkpython2/thinkpython2.pdf", "Free introduction to Python programming."},
        {"Introduction to Algorithms Study Guide", "Thomas H. Cormen et al.", "Computer Science", "https://arxiv.org/pdf/2106.09685.pdf", "Open-access algorithms and data structures reference."},
        {"Eloquent JavaScript (Free Edition)", "Marijn Haverbeke", "Computer Science", "https://eloquentjavascript.net/Eloquent_JavaScript.pdf", "Modern introduction to JavaScript programming."},
        {"Pro Git (2nd Edition)", "Scott Chacon & Ben Straub", "Computer Science", "https://git-scm.com/book/en/v2", "Complete open-source guide to Git version control."},
        {"Linear Algebra", "Jim Hefferon", "Mathematics", "https://joshua.smcvt.edu/linearalgebra/book.pdf", "Free university-level Linear Algebra textbook."},
        {"Calculus Volume 1 (OpenStax)", "Gilbert Strang", "Mathematics", "https://openstax.org/details/books/calculus-volume-1", "Free peer-reviewed Calculus textbook."},
        {"Book of Proof (3rd Edition)", "Richard Hammack", "Mathematics", "https://www.people.vcu.edu/~rhammack/BookOfProof/Main.pdf", "Free introduction to mathematical proofs."},
        {"Introduction to Probability", "Charles M. Grinstead", "Mathematics", "https://math.dartmouth.edu/~prob/prob/prob.pdf", "Open-access probability textbook."},
        {"College Physics 2e (OpenStax)", "Paul Peter Urone", "Science", "https://openstax.org/details/books/college-physics-2e", "Free introductory physics textbook."},
        {"Chemistry 2e (OpenStax)", "Paul Flowers", "Science", "https://openstax.org/details/books/chemistry-2e", "Free general chemistry resource."},
        {"Biology 2e (OpenStax)", "Mary Ann Clark", "Science", "https://openstax.org/details/books/biology-2e", "Free peer-reviewed biology textbook."},
        {"Astronomy 2e (OpenStax)", "Andrew Fraknoi", "Science", "https://openstax.org/details/books/astronomy-2e", "Open-access astronomy textbook."},
        {"University Physics Volume 1", "Samuel J. Ling", "Engineering", "https://openstax.org/details/books/university-physics-volume-1", "Calculus-based mechanics and thermodynamics."},
        {"Engineering Statics (Open Textbook)", "Daniel W. Baker", "Engineering", "https://engineeringstatics.org/", "Free interactive engineering statics textbook."},
        {"Pride and Prejudice (Public Domain)", "Jane Austen", "Literature", "https://www.gutenberg.org/ebooks/1342", "Free classic novel from Project Gutenberg."},
        {"Frankenstein (Public Domain)", "Mary Shelley", "Literature", "https://www.gutenberg.org/ebooks/84", "Free classic literature from Project Gutenberg."},
        {"The Odyssey (Public Domain)", "Homer", "Literature", "https://www.gutenberg.org/ebooks/1727", "Free epic poem from Project Gutenberg."},
        {"World History Volume 1 (OpenStax)", "Ann Kordas", "History", "https://openstax.org/details/books/world-history-volume-1", "Free peer-reviewed world history textbook."},
        {"Principles of Management (OpenStax)", "David S. Bright", "Business", "https://openstax.org/details/books/principles-management", "Free business & management textbook."}
    };

    public static void seedAll(Connection con) throws SQLException {
        String bookSql = "INSERT INTO new_book " +
                "(bookId, name, author, isbn, publisher, category, price, total_copies, available_copies, shelf_location, cover_url, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE cover_url = VALUES(cover_url)";
        try (PreparedStatement ps = con.prepareStatement(bookSql)) {
            for (String[] b : BOOKS) {
                int copies = Integer.parseInt(b[7]);
                String cover = "https://covers.openlibrary.org/b/isbn/" + b[3] + "-M.jpg?default=false";
                String desc = b[1] + " by " + b[2] + " (" + b[5] + ", " + b[4] + ").";
                ps.setString(1, b[0]);
                ps.setString(2, b[1]);
                ps.setString(3, b[2]);
                ps.setString(4, b[3]);
                ps.setString(5, b[4]);
                ps.setString(6, b[5]);
                ps.setString(7, b[6]);
                ps.setInt(8, copies);
                ps.setInt(9, copies);
                ps.setString(10, b[8]);
                ps.setString(11, cover);
                ps.setString(12, desc);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // Ensure physical copies exist for seeded books
        try (PreparedStatement cp = con.prepareStatement(
                "INSERT IGNORE INTO book_copies (book_id, barcode, book_condition, status) VALUES (?, ?, 'GOOD', 'AVAILABLE')")) {
            for (String[] b : BOOKS) {
                int copies = Integer.parseInt(b[7]);
                for (int i = 1; i <= copies; i++) {
                    cp.setString(1, b[0]);
                    cp.setString(2, "LIB-" + b[0] + "-" + String.format("%03d", i));
                    cp.addBatch();
                }
            }
            cp.executeBatch();
        }

        // Seed 20 free open-access PDFs/eBooks only when digital_resources is empty
        int existingDigital = 0;
        try (PreparedStatement chk = con.prepareStatement("SELECT COUNT(*) FROM digital_resources");
             ResultSet rs = chk.executeQuery()) {
            if (rs.next()) existingDigital = rs.getInt(1);
        }
        if (existingDigital == 0) {
            try (PreparedStatement dps = con.prepareStatement(
                    "INSERT INTO digital_resources (title, author, category, resource_type, file_url, access_role, allow_download, description, uploaded_by) " +
                    "VALUES (?, ?, ?, 'PDF', ?, 'ALL', 1, ?, 'admin')")) {
                for (String[] d : FREE_PDFS) {
                    dps.setString(1, d[0]);
                    dps.setString(2, d[1]);
                    dps.setString(3, d[2]);
                    dps.setString(4, d[3]);
                    dps.setString(5, d[4]);
                    dps.addBatch();
                }
                dps.executeBatch();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            // Trim previously seeded extra books so only the 28 real books remain
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM book_copies WHERE book_id REGEXP '^(CS|EN|MA|SC|LT|HS|BS)-(00[5-9]|01[0-9]|020)$'");
                st.executeUpdate("DELETE FROM new_book WHERE bookId REGEXP '^(CS|EN|MA|SC|LT|HS|BS)-(00[5-9]|01[0-9]|020)$'");
            }
            seedAll(con);
            System.out.println("Trimmed & seeded " + BOOKS.length + " real books.");
        }
    }
}