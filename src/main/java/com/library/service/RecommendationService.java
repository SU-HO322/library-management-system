package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.model.Book;
import com.library.model.IssueRecord;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Innovation 2: Intelligent Book Recommendation Service.
 * Recommends available books to a student based on their borrowing history
 * (preferred categories and authors), falling back to overall popular titles.
 */
public class RecommendationService {
    private final BookDAO bookDAO;
    private final IssueDAO issueDAO;

    public RecommendationService(BookDAO bookDAO, IssueDAO issueDAO) {
        this.bookDAO = bookDAO;
        this.issueDAO = issueDAO;
    }

    public record RecommendedBook(Book book, String reason) {}

    public List<RecommendedBook> recommendForStudent(int studentId, int limit) {
        List<Book> allBooks = bookDAO.findAll();
        Map<Integer, Book> bookById = allBooks.stream()
                .collect(Collectors.toMap(Book::getId, b -> b));

        List<IssueRecord> allIssues = issueDAO.findAll();
        List<IssueRecord> studentHistory = allIssues.stream()
                .filter(r -> r.getStudentId() == studentId)
                .toList();

        Set<Integer> borrowedBookIds = studentHistory.stream()
                .map(IssueRecord::getBookId)
                .collect(Collectors.toSet());

        Map<String, Integer> categoryFreq = new HashMap<>();
        Map<String, Integer> authorFreq = new HashMap<>();
        for (IssueRecord r : studentHistory) {
            Book b = bookById.get(r.getBookId());
            if (b != null) {
                categoryFreq.merge(b.getCategory().toLowerCase(), 1, Integer::sum);
                authorFreq.merge(b.getAuthor().toLowerCase(), 1, Integer::sum);
            }
        }

        // Global popularity count across all students
        Map<Integer, Long> popularity = allIssues.stream()
                .collect(Collectors.groupingBy(IssueRecord::getBookId, Collectors.counting()));

        List<RecommendedBook> scored = new ArrayList<>();
        for (Book candidate : allBooks) {
            if (candidate.getAvailableCopies() <= 0 || borrowedBookIds.contains(candidate.getId())) {
                continue;
            }
            int catScore = categoryFreq.getOrDefault(candidate.getCategory().toLowerCase(), 0);
            int authScore = authorFreq.getOrDefault(candidate.getAuthor().toLowerCase(), 0);
            long popScore = popularity.getOrDefault(candidate.getId(), 0L);

            if (catScore > 0 || authScore > 0) {
                String reason = authScore > 0
                        ? "Matches author you borrowed (" + candidate.getAuthor() + ")"
                        : "Based on your interest in " + candidate.getCategory();
                scored.add(new RecommendedBook(candidate, reason));
            } else if (studentHistory.isEmpty() || scored.size() < limit) {
                String reason = popScore > 0
                        ? "Popular among students (" + popScore + " borrows)"
                        : "Available in " + candidate.getCategory();
                scored.add(new RecommendedBook(candidate, reason));
            }
        }

        scored.sort((a, b) -> {
            int scoreA = categoryFreq.getOrDefault(a.book().getCategory().toLowerCase(), 0) * 10
                    + authorFreq.getOrDefault(a.book().getAuthor().toLowerCase(), 0) * 15
                    + popularity.getOrDefault(a.book().getId(), 0L).intValue();
            int scoreB = categoryFreq.getOrDefault(b.book().getCategory().toLowerCase(), 0) * 10
                    + authorFreq.getOrDefault(b.book().getAuthor().toLowerCase(), 0) * 15
                    + popularity.getOrDefault(b.book().getId(), 0L).intValue();
            return Integer.compare(scoreB, scoreA);
        });

        return scored.stream().limit(limit).toList();
    }
}
