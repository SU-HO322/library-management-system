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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Displays ONLY the logged-in student's complete borrowing history.
 */
public class StudentHistoryPanel extends JPanel {
    private final Student student;
    private final IssueDAO issueDAO;
    private final BookDAO bookDAO;
    private final DefaultTableModel tableModel;
    private final JLabel summaryLabel = new JLabel();

    public StudentHistoryPanel(Student student, IssueDAO issueDAO, BookDAO bookDAO) {
        this.student = student;
        this.issueDAO = issueDAO;
        this.bookDAO = bookDAO;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 248, 252));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("My Borrowing History"),
                new EmptyBorder(6, 10, 6, 10)
        ));
        summaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(summaryLabel, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Issue ID", "Barcode", "Book Title", "Category", "Issue Date", "Due Date", "Return Date", "Status", "Fine (Rs.)", "Fine Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        Map<Integer, Book> bookMap = bookDAO.findAll().stream()
                .collect(Collectors.toMap(Book::getId, b -> b));
        List<IssueRecord> myHistory = issueDAO.findByStudentId(student.getId());

        int returnedCount = 0;
        for (int i = myHistory.size() - 1; i >= 0; i--) {
            IssueRecord r = myHistory.get(i);
            Book b = bookMap.get(r.getBookId());
            boolean isActive = IssueRecord.STATUS_ISSUED.equalsIgnoreCase(r.getStatus());
            if (!isActive) returnedCount++;

            double fine = isActive
                    ? FineCalculator.calculateFine(r.getDueDate(), today)
                    : r.getFineAmount();
            String fineStatus = fine <= 0.0
                    ? "No Fine"
                    : (r.isFinePaid() ? "Paid" : "Unpaid");

            tableModel.addRow(new Object[]{
                    r.getId(),
                    b != null ? b.getBarcode() : "-",
                    b != null ? b.getTitle() : "Book #" + r.getBookId(),
                    b != null ? b.getCategory() : "-",
                    r.getIssueDate(),
                    r.getDueDate(),
                    r.getReturnDate() == null ? "-" : r.getReturnDate(),
                    r.getStatus(),
                    String.format("%.2f", fine),
                    fineStatus
            });
        }

        summaryLabel.setText("Total Transactions: " + myHistory.size()
                + "   |   Returned Books: " + returnedCount
                + "   |   Currently Active: " + (myHistory.size() - returnedCount));
    }
}
