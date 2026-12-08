package com.library.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/AssistantServlet")
public class AssistantServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleAssistant(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleAssistant(request, response);
    }

    private void handleAssistant(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String memberId = session != null ? (String) session.getAttribute("memberId") : "";
        String prompt = request.getParameter("prompt");
        if (prompt == null) prompt = "";
        prompt = prompt.trim();

        String aiAnswer = "";
        List<String[]> matches = new ArrayList<>();
        List<String[]> personalized = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            if (!prompt.isEmpty()) {
                String lower = prompt.toLowerCase();
                if (lower.contains("fine") || lower.contains("late") || lower.contains("penalty")) {
                    aiAnswer = "Library Fine Policy: Overdue books incur a late fee of Rs. 5.00 per day after the due date. " +
                               "Damaged books incur Rs. 100.00 and lost books Rs. 300.00. You can pay or view receipts under Fines & Payments.";
                } else if (lower.contains("renew") || lower.contains("extend")) {
                    aiAnswer = "Renewal Policy: You can renew an active loan up to 2 times (+7 days each) from your Dashboard, " +
                               "provided no other member has a waiting reservation for that title.";
                } else if (lower.contains("limit") || lower.contains("how many") || lower.contains("borrow")) {
                    aiAnswer = "Borrowing Limits: Students can borrow up to 3 books for 14 days. Faculty members can borrow up to 8 books. " +
                               "If a book is currently out of stock, you can place a Reservation to be notified as soon as it is returned.";
                } else if (lower.contains("reserve") || lower.contains("hold") || lower.contains("queue")) {
                    aiAnswer = "Reservation Policy: Unavailable books can be reserved from the Smart Book Catalog. " +
                               "When a copy is returned, the next member in the queue is notified and the copy is held for 3 days.";
                }

                // Natural-language keyword search across books
                String[] tokens = lower.replaceAll("[^a-z0-9 ]", " ").split("\\s+");
                StringBuilder sql = new StringBuilder(
                    "SELECT bookId, name, COALESCE(author,'') AS author, COALESCE(category,'General') AS category, available_copies, total_copies " +
                    "FROM new_book WHERE 1=0 ");
                List<String> kw = new ArrayList<>();
                for (String t : tokens) {
                    if (t.length() >= 3 && !isStopWord(t)) {
                        kw.add(t);
                    }
                }
                if (!kw.isEmpty()) {
                    for (int i = 0; i < kw.size(); i++) {
                        sql.append(" OR LOWER(name) LIKE ? OR LOWER(COALESCE(author,'')) LIKE ? OR LOWER(COALESCE(category,'')) LIKE ? OR LOWER(COALESCE(description,'')) LIKE ? ");
                    }
                    sql.append(" LIMIT 8");
                    try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                        int idx = 1;
                        for (String k : kw) {
                            String pat = "%" + k + "%";
                            ps.setString(idx++, pat);
                            ps.setString(idx++, pat);
                            ps.setString(idx++, pat);
                            ps.setString(idx++, pat);
                        }
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                matches.add(new String[] {
                                    rs.getString("bookId"),
                                    rs.getString("name"),
                                    rs.getString("author"),
                                    rs.getString("category"),
                                    String.valueOf(rs.getInt("available_copies")),
                                    String.valueOf(rs.getInt("total_copies"))
                                });
                            }
                        }
                    }
                }

                if (aiAnswer.isEmpty()) {
                    aiAnswer = matches.isEmpty()
                        ? "I couldn't find exact catalog matches for \"" + prompt + "\". Try searching by topic (e.g. Java, Algorithms, Database) or ask about library rules."
                        : "I found " + matches.size() + " relevant book(s) in our catalog matching your request:";
                }
            }

            // Personalized recommendations based on reading history or most popular
            String recSql = "SELECT DISTINCT b.bookId, b.name, COALESCE(b.author,'') AS author, COALESCE(b.category,'General') AS category, b.available_copies " +
                            "FROM new_book b WHERE b.available_copies > 0 ";
            if (memberId != null && !memberId.isBlank()) {
                recSql += "AND b.category IN (SELECT DISTINCT nb.category FROM return_book rb JOIN new_book nb ON rb.book_id = nb.bookId WHERE rb.student_id = ?) ";
            }
            recSql += "ORDER BY b.created_at DESC LIMIT 4";
            try (PreparedStatement rps = con.prepareStatement(recSql)) {
                if (memberId != null && !memberId.isBlank()) rps.setString(1, memberId);
                try (ResultSet rrs = rps.executeQuery()) {
                    while (rrs.next()) {
                        personalized.add(new String[] {
                            rrs.getString("bookId"),
                            rrs.getString("name"),
                            rrs.getString("author"),
                            rrs.getString("category"),
                            String.valueOf(rrs.getInt("available_copies"))
                        });
                    }
                }
            }
            if (personalized.isEmpty()) {
                try (PreparedStatement fallback = con.prepareStatement(
                        "SELECT bookId, name, COALESCE(author,'') AS author, COALESCE(category,'General') AS category, available_copies FROM new_book WHERE available_copies > 0 LIMIT 4");
                     ResultSet rs = fallback.executeQuery()) {
                    while (rs.next()) {
                        personalized.add(new String[] {
                            rs.getString("bookId"),
                            rs.getString("name"),
                            rs.getString("author"),
                            rs.getString("category"),
                            String.valueOf(rs.getInt("available_copies"))
                        });
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("prompt", prompt);
        request.setAttribute("aiAnswer", aiAnswer);
        request.setAttribute("matches", matches);
        request.setAttribute("personalized", personalized);
        request.setAttribute("pageTitle", "AI Library Assistant");
        request.setAttribute("activeNav", "assistant");

        RequestDispatcher rd = request.getRequestDispatcher("assistant.jsp");
        rd.forward(request, response);
    }

    private boolean isStopWord(String w) {
        return w.equals("the") || w.equals("and") || w.equals("for") || w.equals("books")
                || w.equals("book") || w.equals("about") || w.equals("what") || w.equals("find")
                || w.equals("recommend") || w.equals("with") || w.equals("are");
    }
}
