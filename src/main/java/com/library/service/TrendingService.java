package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.UpvoteDAO;
import com.library.model.Book;
import com.library.model.BookUpvote;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Computes trending scores and dynamic popularity categories for books based on upvotes.
 * Recent upvotes receive higher weight so newly popular books surface over stale ones.
 */
public class TrendingService {

    public enum PopularityCategory {
        TRENDING("🔥 Trending"),
        POPULAR("📈 Popular"),
        LESS_POPULAR("📉 Less Popular");

        private final String label;

        PopularityCategory(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static class BookTrendingInfo {
        private final Book book;
        private final int totalUpvotes;
        private final int recentUpvotes;
        private final double trendingScore;
        private final PopularityCategory category;

        public BookTrendingInfo(Book book, int totalUpvotes, int recentUpvotes,
                                double trendingScore, PopularityCategory category) {
            this.book = book;
            this.totalUpvotes = totalUpvotes;
            this.recentUpvotes = recentUpvotes;
            this.trendingScore = trendingScore;
            this.category = category;
        }

        public Book getBook() { return book; }
        public int getTotalUpvotes() { return totalUpvotes; }
        public int getRecentUpvotes() { return recentUpvotes; }
        public double getTrendingScore() { return trendingScore; }
        public PopularityCategory getCategory() { return category; }
    }

    private static final int RECENT_WINDOW_DAYS = 7;

    private final BookDAO bookDAO;
    private final UpvoteDAO upvoteDAO;

    public TrendingService(BookDAO bookDAO, UpvoteDAO upvoteDAO) {
        this.bookDAO = bookDAO;
        this.upvoteDAO = upvoteDAO;
    }

    public List<BookTrendingInfo> getRankedBooks() {
        List<Book> books = bookDAO.findAll();
        List<BookUpvote> allUpvotes = upvoteDAO.findAll();
        LocalDateTime now = LocalDateTime.now();

        Map<Integer, List<BookUpvote>> upvotesByBook = new HashMap<>();
        for (BookUpvote u : allUpvotes) {
            upvotesByBook.computeIfAbsent(u.getBookId(), k -> new ArrayList<>()).add(u);
        }

        List<BookTrendingInfo> results = new ArrayList<>();
        for (Book book : books) {
            List<BookUpvote> bookUpvotes = upvotesByBook.getOrDefault(book.getId(), Collections.emptyList());
            int total = bookUpvotes.size();
            int recent = 0;
            double recencyScore = 0.0;

            for (BookUpvote u : bookUpvotes) {
                long daysOld = Math.max(0, Duration.between(u.getCreatedAt(), now).toDays());
                if (daysOld <= RECENT_WINDOW_DAYS) {
                    recent++;
                }
                recencyScore += 1.0 / (1.0 + daysOld * 0.25);
            }

            double trendingScore = recencyScore + (total * 0.5);
            PopularityCategory category = classify(total, recent, trendingScore);
            results.add(new BookTrendingInfo(book, total, recent, trendingScore, category));
        }

        results.sort(Comparator
                .comparingDouble(BookTrendingInfo::getTrendingScore).reversed()
                .thenComparing(Comparator.comparingInt(BookTrendingInfo::getTotalUpvotes).reversed())
                .thenComparing(info -> info.getBook().getTitle(), String.CASE_INSENSITIVE_ORDER));

        return results;
    }

    public Map<Integer, BookTrendingInfo> getTrendingInfoMap() {
        Map<Integer, BookTrendingInfo> map = new HashMap<>();
        for (BookTrendingInfo info : getRankedBooks()) {
            map.put(info.getBook().getId(), info);
        }
        return map;
    }

    private PopularityCategory classify(int totalUpvotes, int recentUpvotes, double trendingScore) {
        if (recentUpvotes >= 2 || trendingScore >= 2.5) {
            return PopularityCategory.TRENDING;
        }
        if (totalUpvotes >= 2 || trendingScore >= 1.2) {
            return PopularityCategory.POPULAR;
        }
        return PopularityCategory.LESS_POPULAR;
    }
}
