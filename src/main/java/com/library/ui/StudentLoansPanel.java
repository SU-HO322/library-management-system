package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.util.FineCalculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Displays ONLY the logged-in student's currently borrowed books, due dates, and fines.
 */
public class StudentLoansPanel extends JPanel {
    private final Student student;
    private final IssueDAO issueDAO;
    private final BookDAO bookDAO;

    private final DefaultTableModel activeTableModel;
    private final DefaultTableModel unpaidTableModel;
    private final JLabel fineSummaryLabel = new JLabel();

    public StudentLoansPanel(Student student, IssueDAO issueDAO, BookDAO bookDAO) {
        this.student = student;
        this.issueDAO = issueDAO;
        this.bookDAO = bookDAO;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        ModernComponents.RoundedPanel topCard = ModernComponents.createSectionCard("Active Loans & Fines Summary");
        fineSummaryLabel.setFont(Theme.FONT_BODY_BOLD);
        topCard.add(fineSummaryLabel, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        activeTableModel = new DefaultTableModel(
                new Object[]{"Barcode", "Book Title", "Issue Date", "Due Date", "Timeline / Status", "Accrued Fine (Rs.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable activeTable = new JTable(activeTableModel);
        ModernComponents.styleTable(activeTable, Theme.STUDENT_SOFT);

        ModernComponents.RoundedPanel activeCard = ModernComponents.createSectionCard("Currently Borrowed Books");
        activeCard.add(ModernComponents.wrapScroll(activeTable), BorderLayout.CENTER);

        unpaidTableModel = new DefaultTableModel(
                new Object[]{"Book Title", "Due Date", "Return Date", "Pending Fine (Rs.)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable unpaidTable = new JTable(unpaidTableModel);
        ModernComponents.styleTable(unpaidTable, Theme.STUDENT_SOFT);

        ModernComponents.RoundedPanel unpaidCard = ModernComponents.createSectionCard("Unpaid Fines (Pay at Library Desk)");
        unpaidCard.add(ModernComponents.wrapScroll(unpaidTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, activeCard, unpaidCard);
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setBackground(Theme.BG_CANVAS);
        add(split, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        activeTableModel.setRowCount(0);
        unpaidTableModel.setRowCount(0);

        LocalDate today = LocalDate.now();
        Map<Integer, Book> bookMap = bookDAO.findAll().stream()
                .collect(Collectors.toMap(Book::getId, b -> b));
        List<IssueRecord> myIssues = issueDAO.findByStudentId(student.getId());

        double liveFineTotal = 0.0;
        double unpaidReturnedTotal = 0.0;
        int activeCount = 0;

        for (IssueRecord r : myIssues) {
            Book b = bookMap.get(r.getBookId());
            String barcode = b != null ? b.getBarcode() : "-";
            String title = b != null ? b.getTitle() : "Book #" + r.getBookId();

            if (IssueRecord.STATUS_ISSUED.equalsIgnoreCase(r.getStatus())) {
                activeCount++;
                long overdueDays = FineCalculator.getOverdueDays(r.getDueDate(), today);
                double fine = FineCalculator.calculateFine(r.getDueDate(), today);
                liveFineTotal += fine;

                String timeline;
                if (overdueDays > 0) {
                    timeline = "OVERDUE by " + overdueDays + " day(s)";
                } else {
                    long daysLeft = ChronoUnit.DAYS.between(today, r.getDueDate());
                    timeline = daysLeft <= FineCalculator.REMINDER_DAYS_BEFORE_DUE
                            ? "Due Soon (" + daysLeft + " day(s) left)"
                            : "On Time (" + daysLeft + " day(s) left)";
                }

                activeTableModel.addRow(new Object[]{
                        barcode, title, r.getIssueDate(), r.getDueDate(), timeline, String.format("%.2f", fine)
                });
            } else if (!r.isFinePaid() && r.getFineAmount() > 0) {
                unpaidReturnedTotal += r.getFineAmount();
                unpaidTableModel.addRow(new Object[]{
                        title, r.getDueDate(), r.getReturnDate(), String.format("%.2f", r.getFineAmount()), "Unpaid"
                });
            }
        }

        double totalFines = liveFineTotal + unpaidReturnedTotal;
        fineSummaryLabel.setForeground(totalFines > 0 ? Theme.DANGER : Theme.SUCCESS);
        fineSummaryLabel.setText(String.format(
                "Active Borrowed: %d   •   Accrued Overdue Fine: Rs. %.2f   •   Unpaid Past Fines: Rs. %.2f   •   Total Due: Rs. %.2f",
                activeCount, liveFineTotal, unpaidReturnedTotal, totalFines));
    }
}
