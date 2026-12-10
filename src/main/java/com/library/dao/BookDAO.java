package com.library.dao;

import com.library.model.Book;
import com.library.util.ExcelDatabase;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Book CRUD and search backed by the Books Excel sheet.
 */
public class BookDAO {

    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_BOOKS);
            if (sheet == null) return books;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                int id = ExcelDatabase.getIntCell(row, 0);
                if (id <= 0) continue;
                books.add(mapRow(row));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Books sheet", e);
        }
        return books;
    }

    public Optional<Book> findById(int id) {
        return findAll().stream().filter(b -> b.getId() == id).findFirst();
    }

    public Optional<Book> findByBarcode(String barcode) {
        if (barcode == null || barcode.isBlank()) return Optional.empty();
        String target = barcode.trim();
        return findAll().stream()
                .filter(b -> b.getBarcode().equalsIgnoreCase(target))
                .findFirst();
    }

    public List<Book> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim().toLowerCase();
        List<Book> results = new ArrayList<>();
        for (Book b : findAll()) {
            if (b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q)
                    || b.getCategory().toLowerCase().contains(q)
                    || b.getBarcode().toLowerCase().contains(q)) {
                results.add(b);
            }
        }
        return results;
    }

    public Book add(Book book) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_BOOKS);
            int nextId = ExcelDatabase.getNextId(sheet);
            book.setId(nextId);

            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            writeRow(row, book);
            ExcelDatabase.saveWorkbook(wb);
            return book;
        } catch (IOException e) {
            throw new RuntimeException("Error adding book to Excel", e);
        }
    }

    public void update(Book book) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_BOOKS);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && ExcelDatabase.getIntCell(row, 0) == book.getId()) {
                    writeRow(row, book);
                    ExcelDatabase.saveWorkbook(wb);
                    return;
                }
            }
            throw new IllegalArgumentException("Book ID not found: " + book.getId());
        } catch (IOException e) {
            throw new RuntimeException("Error updating book in Excel", e);
        }
    }

    public void delete(int bookId) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_BOOKS);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && ExcelDatabase.getIntCell(row, 0) == bookId) {
                    int lastRow = sheet.getLastRowNum();
                    if (i < lastRow) {
                        sheet.shiftRows(i + 1, lastRow, -1);
                    } else {
                        sheet.removeRow(row);
                    }
                    ExcelDatabase.saveWorkbook(wb);
                    return;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error deleting book from Excel", e);
        }
    }

    private Book mapRow(Row row) {
        return new Book(
                ExcelDatabase.getIntCell(row, 0),
                ExcelDatabase.getStringCell(row, 1),
                ExcelDatabase.getStringCell(row, 2),
                ExcelDatabase.getStringCell(row, 3),
                ExcelDatabase.getStringCell(row, 4),
                ExcelDatabase.getIntCell(row, 5),
                ExcelDatabase.getIntCell(row, 6)
        );
    }

    private void writeRow(Row row, Book book) {
        row.createCell(0).setCellValue(book.getId());
        row.createCell(1).setCellValue(book.getBarcode());
        row.createCell(2).setCellValue(book.getTitle());
        row.createCell(3).setCellValue(book.getAuthor());
        row.createCell(4).setCellValue(book.getCategory());
        row.createCell(5).setCellValue(book.getTotalCopies());
        row.createCell(6).setCellValue(book.getAvailableCopies());
    }
}
