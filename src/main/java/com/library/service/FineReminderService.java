package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.StudentDAO;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.util.FineCalculator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Innovation 3: Automated Fine & Reminder System.
 * Calculates live overdue fines and generates due-soon / overdue reminders.
 */
public class FineReminderService {
    private final IssueDAO issueDAO;
    private final BookDAO bookDAO;
    private final StudentDAO studentDAO;

    public FineReminderService(IssueDAO issueDAO, BookDAO bookDAO, StudentDAO studentDAO) {
        this.issueDAO = issueDAO;
        this.bookDAO = bookDAO;
        this.studentDAO = studentDAO;
    }

    public record ReminderItem(
            IssueRecord issue,
            Book book,
            Student student,
            long overdueDays,
            double fineAmount,
            String reminderType // "OVERDUE", "DUE_SOON", "UNPAID_FINE"
    ) {}

    public List<ReminderItem> getAllFineAndReminderItems() {
        LocalDate today = LocalDate.now();
        Map<Integer, Book> books = bookDAO.findAll().stream()
                .collect(Collectors.toMap(Book::getId, b -> b));
        Map<Integer, Student> students = studentDAO.findAll().stream()
                .collect(Collectors.toMap(Student::getId, s -> s));

        List<ReminderItem> items = new ArrayList<>();
        for (IssueRecord issue : issueDAO.findAll()) {
            Book book = books.get(issue.getBookId());
            Student student = students.get(issue.getStudentId());
            if (book == null || student == null) continue;

            if (IssueRecord.STATUS_ISSUED.equalsIgnoreCase(issue.getStatus())) {
                long overdueDays = FineCalculator.getOverdueDays(issue.getDueDate(), today);
                if (overdueDays > 0) {
                    double fine = FineCalculator.calculateFine(issue.getDueDate(), today);
                    items.add(new ReminderItem(issue, book, student, overdueDays, fine, "OVERDUE"));
                } else if (FineCalculator.isDueSoon(issue.getDueDate(), today)) {
                    items.add(new ReminderItem(issue, book, student, 0, 0.0, "DUE_SOON"));
                }
            } else if (!issue.isFinePaid() && issue.getFineAmount() > 0) {
                long overdueDays = FineCalculator.getOverdueDays(issue.getDueDate(), issue.getReturnDate());
                items.add(new ReminderItem(issue, book, student, overdueDays, issue.getFineAmount(), "UNPAID_FINE"));
            }
        }
        return items;
    }

    public List<ReminderItem> getActiveAlerts() {
        return getAllFineAndReminderItems().stream()
                .filter(i -> "OVERDUE".equals(i.reminderType()) || "DUE_SOON".equals(i.reminderType()))
                .toList();
    }
}
