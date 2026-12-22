package com.library.model;

import java.time.LocalDateTime;

/**
 * Represents a user's upvote on a book.
 */
public class BookUpvote {
    private int id;
    private int bookId;
    private String userKey;
    private LocalDateTime createdAt;

    public BookUpvote() {}

    public BookUpvote(int id, int bookId, String userKey, LocalDateTime createdAt) {
        this.id = id;
        this.bookId = bookId;
        this.userKey = userKey;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getUserKey() { return userKey; }
    public void setUserKey(String userKey) { this.userKey = userKey; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
