package com.library.dao;

import com.library.model.BookUpvote;
import com.library.util.ExcelDatabase;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Data Access Object for Book Upvotes backed by the Upvotes Excel sheet.
 * Enforces one upvote per user per book and supports toggle (add/remove).
 */
public class UpvoteDAO {

    public List<BookUpvote> findAll() {
        List<BookUpvote> upvotes = new ArrayList<>();
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_UPVOTES);
            if (sheet == null) return upvotes;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                int id = ExcelDatabase.getIntCell(row, 0);
                if (id <= 0) continue;
                upvotes.add(mapRow(row));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Upvotes sheet", e);
        }
        return upvotes;
    }

    public boolean hasUserUpvoted(int bookId, String userKey) {
        if (bookId <= 0 || userKey == null || userKey.isBlank()) return false;
        String target = userKey.trim();
        return findAll().stream()
                .anyMatch(u -> u.getBookId() == bookId && u.getUserKey().equalsIgnoreCase(target));
    }

    public Set<Integer> getUpvotedBookIdsByUser(String userKey) {
        Set<Integer> ids = new HashSet<>();
        if (userKey == null || userKey.isBlank()) return ids;
        String target = userKey.trim();
        for (BookUpvote u : findAll()) {
            if (u.getUserKey().equalsIgnoreCase(target)) {
                ids.add(u.getBookId());
            }
        }
        return ids;
    }

    public Map<Integer, Integer> getUpvoteCountsByBook() {
        Map<Integer, Integer> counts = new HashMap<>();
        for (BookUpvote u : findAll()) {
            counts.merge(u.getBookId(), 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Toggles an upvote for the given book and authenticated user.
     *
     * @return true if upvote was added, false if existing upvote was removed.
     */
    public synchronized boolean toggleUpvote(int bookId, String userKey) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book ID: " + bookId);
        }
        if (userKey == null || userKey.isBlank()) {
            throw new IllegalArgumentException("Authenticated user is required to upvote.");
        }
        String normalizedUser = userKey.trim();

        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_UPVOTES);
            if (sheet == null) {
                throw new IllegalStateException("Upvotes sheet is missing from database.");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                int rowBookId = ExcelDatabase.getIntCell(row, 1);
                String rowUser = ExcelDatabase.getStringCell(row, 2);
                if (rowBookId == bookId && rowUser.equalsIgnoreCase(normalizedUser)) {
                    int lastRow = sheet.getLastRowNum();
                    if (i < lastRow) {
                        sheet.shiftRows(i + 1, lastRow, -1);
                    } else {
                        sheet.removeRow(row);
                    }
                    ExcelDatabase.saveWorkbook(wb);
                    return false;
                }
            }

            int nextId = ExcelDatabase.getNextId(sheet);
            Row newRow = sheet.createRow(sheet.getLastRowNum() + 1);
            newRow.createCell(0).setCellValue(nextId);
            newRow.createCell(1).setCellValue(bookId);
            newRow.createCell(2).setCellValue(normalizedUser);
            newRow.createCell(3).setCellValue(LocalDateTime.now().toString());
            ExcelDatabase.saveWorkbook(wb);
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Error toggling upvote in Excel", e);
        }
    }

    private BookUpvote mapRow(Row row) {
        int id = ExcelDatabase.getIntCell(row, 0);
        int bookId = ExcelDatabase.getIntCell(row, 1);
        String userKey = ExcelDatabase.getStringCell(row, 2);
        String dateStr = ExcelDatabase.getStringCell(row, 3);
        LocalDateTime createdAt;
        try {
            createdAt = dateStr.isBlank() ? LocalDateTime.now() : LocalDateTime.parse(dateStr);
        } catch (Exception e) {
            createdAt = LocalDateTime.now();
        }
        return new BookUpvote(id, bookId, userKey, createdAt);
    }
}
