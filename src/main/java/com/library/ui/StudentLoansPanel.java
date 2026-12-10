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

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 248, 252));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("My Active Loans & Fines Summary"),
                new EmptyBorder(6, 10, 6, 10)
        ));
        fineSummaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        top.add(fineSummaryLabel, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        activeTableModel = new DefaultTableModel(
                new Object[]{"Barcode", "Book Title", "Issue Date", "Due Date", "Timeline / Status", "Accrued Fine (Rs.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable activeTable = new JTable(activeTableModel);
        activeTable.setRowHeight(26);
        activeTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel activePanel = new JPanel(new BorderLayout());
        activePanel.setBorder(BorderFactory.createTitledBorder("Currently Borrowed Books"));
        activePanel.add(new JScrollPane(activeTable), BorderLayout.CENTER);

        unpaidTableModel = new DefaultTableModel(
                new Object[]{"Book Title", "Due Date", "Return Date", "Pending Fine (Rs.)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable unpaidTable = new JTable(unpaidTableModel);
        unpaidTable.setRowHeight(24);
        unpaidTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel unpaidPanel = new JPanel(new BorderLayout());
        unpaidPanel.setBorder(BorderFactory.createTitledBorder("Unpaid Fines from Returned Books (Pay at Library Desk)"));
        unpaidPanel.add(new JScrollPane(unpaidTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, activePanel, unpaidPanel);
        split.setResizeWeight(0.65);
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
        fineSummaryLabel.setForeground(totalFines > 0 ? new Color(175, 45, 45) : new Color(21, 105, 50));
        fineSummaryLabel.setText(String.format(
                "Active Borrowed Books: %d   |   Accrued Overdue Fine: Rs. %.2f   |   Unpaid Past Fines: Rs. %.2f   |   Total Due: Rs. %.2f",
                activeCount, liveFineTotal, unpaidReturnedTotal, totalFines));
    }
}
