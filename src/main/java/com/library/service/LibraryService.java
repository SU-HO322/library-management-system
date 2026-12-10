package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.StudentDAO;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.util.FineCalculator;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Core circulation service for issuing and returning books.
 */
public class LibraryService {
    private final BookDAO bookDAO;
    private final StudentDAO studentDAO;
    private final IssueDAO issueDAO;

    public LibraryService(BookDAO bookDAO, StudentDAO studentDAO, IssueDAO issueDAO) {
        this.bookDAO = bookDAO;
        this.studentDAO = studentDAO;
        this.issueDAO = issueDAO;
    }

    public IssueRecord issueBook(int bookId, int studentId) {
        Book book = bookDAO.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));
        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available for '" + book.getTitle() + "'.");
        }

        boolean alreadyIssued = issueDAO.findActiveIssues().stream()
                .anyMatch(r -> r.getBookId() == book.getId() && r.getStudentId() == student.getId());
        if (alreadyIssued) {
            throw new IllegalStateException(student.getName() + " already has an active copy of '" + book.getTitle() + "'.");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(FineCalculator.DEFAULT_LOAN_DAYS);

        IssueRecord record = new IssueRecord(
                0,
                book.getId(),
                student.getId(),
                today,
                dueDate,
                null,
                IssueRecord.STATUS_ISSUED,
                0.0,
                false
        );

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookDAO.update(book);
        return issueDAO.add(record);
    }

    public IssueRecord returnBook(int issueId) {
        IssueRecord record = issueDAO.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found."));

        if (IssueRecord.STATUS_RETURNED.equalsIgnoreCase(record.getStatus())) {
            throw new IllegalStateException("This book has already been returned.");
        }

        LocalDate today = LocalDate.now();
        double fine = FineCalculator.calculateFine(record.getDueDate(), today);

        record.setReturnDate(today);
        record.setStatus(IssueRecord.STATUS_RETURNED);
        record.setFineAmount(fine);
        record.setFinePaid(fine == 0.0);
        issueDAO.update(record);

        Optional<Book> bookOpt = bookDAO.findById(record.getBookId());
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
            bookDAO.update(book);
        }
        return record;
    }

    public void markFinePaid(int issueId) {
        IssueRecord record = issueDAO.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found."));
        record.setFinePaid(true);
        issueDAO.update(record);
    }
}
