package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.service.RecommendationService;
import com.library.util.ExcelDatabase;
import com.library.util.FineCalculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Modern Student Dashboard strictly scoped to the logged-in student's records and read-only catalogue browsing.
 */
public class StudentDashboardFrame extends JFrame {
    private static final Color HEADER_TEAL = new Color(18, 110, 95);

    private final Student student;
    private final BookDAO bookDAO = new BookDAO();
    private final IssueDAO issueDAO = new IssueDAO();

    private final StudentBrowsePanel browsePanel;
    private final StudentRecommendationsPanel recommendationsPanel;
    private final StudentLoansPanel loansPanel;
    private final StudentHistoryPanel historyPanel;

    private final JLabel borrowedValue = new JLabel("0");
    private final JLabel alertValue = new JLabel("0");
    private final JLabel fineValue = new JLabel("Rs. 0.00");
    private final JLabel completedValue = new JLabel("0");
    private final JLabel reminderBanner = new JLabel();

    public StudentDashboardFrame(Student student) {
        this.student = student;
        setTitle("Library Management System - Student Dashboard (" + student.getName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setLocationRelativeTo(null);

        RecommendationService recommendationService = new RecommendationService(bookDAO, issueDAO);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(244, 247, 252));

        // Top Header + Reminder Banner + KPI Cards
        JPanel northWrapper = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_TEAL);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Student Library Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);
        JLabel studentBadge = new JLabel(student.getName() + " (" + student.getUsn() + " | " + student.getDepartment() + ")  •  Excel DB: " + ExcelDatabase.DB_FILE_PATH);
        studentBadge.setForeground(new Color(225, 245, 240));
        studentBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> refreshAll());

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });

        rightHeader.add(studentBadge);
        rightHeader.add(refreshBtn);
        rightHeader.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        reminderBanner.setOpaque(true);
        reminderBanner.setBorder(new EmptyBorder(7, 18, 7, 18));
        reminderBanner.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setBackground(new Color(244, 247, 252));
        kpiRow.setBorder(new EmptyBorder(12, 14, 6, 14));
        kpiRow.add(createKpiCard("Currently Borrowed", borrowedValue, new Color(25, 95, 175)));
        kpiRow.add(createKpiCard("Due Soon / Overdue", alertValue, new Color(195, 110, 15)));
        kpiRow.add(createKpiCard("Total Pending Fines", fineValue, new Color(180, 45, 55)));
        kpiRow.add(createKpiCard("Books Returned", completedValue, new Color(18, 128, 108)));

        JPanel topBannerStack = new JPanel(new BorderLayout());
        topBannerStack.add(header, BorderLayout.NORTH);
        topBannerStack.add(reminderBanner, BorderLayout.SOUTH);

        northWrapper.add(topBannerStack, BorderLayout.NORTH);
        northWrapper.add(kpiRow, BorderLayout.SOUTH);
        root.add(northWrapper, BorderLayout.NORTH);

        // Tabs
        browsePanel = new StudentBrowsePanel(bookDAO);
        recommendationsPanel = new StudentRecommendationsPanel(student, recommendationService);
        loansPanel = new StudentLoansPanel(student, issueDAO, bookDAO);
        historyPanel = new StudentHistoryPanel(student, issueDAO, bookDAO);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(6, 12, 12, 12));
        tabs.addTab("Browse & Search Books", browsePanel);
        tabs.addTab("Recommended For You", recommendationsPanel);
        tabs.addTab("My Borrowed Books & Fines", loansPanel);
        tabs.addTab("Borrowing History", historyPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        updateSummaryAndAlerts();
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 228, 238), 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        title.setForeground(new Color(95, 105, 120));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshAll() {
        browsePanel.refresh();
        recommendationsPanel.refresh();
        loansPanel.refresh();
        historyPanel.refresh();
        updateSummaryAndAlerts();
    }

    private void updateSummaryAndAlerts() {
        LocalDate today = LocalDate.now();
        List<IssueRecord> myIssues = issueDAO.findByStudentId(student.getId());

        int borrowed = 0;
        int overdue = 0;
        int dueSoon = 0;
        int returned = 0;
        double totalFine = 0.0;

        for (IssueRecord r : myIssues) {
            if (IssueRecord.STATUS_ISSUED.equalsIgnoreCase(r.getStatus())) {
                borrowed++;
                long overdueDays = FineCalculator.getOverdueDays(r.getDueDate(), today);
                if (overdueDays > 0) {
                    overdue++;
                    totalFine += FineCalculator.calculateFine(r.getDueDate(), today);
                } else if (FineCalculator.isDueSoon(r.getDueDate(), today)) {
                    dueSoon++;
                }
            } else {
                returned++;
                if (!r.isFinePaid() && r.getFineAmount() > 0) {
                    totalFine += r.getFineAmount();
                }
            }
        }

        borrowedValue.setText(String.valueOf(borrowed));
        alertValue.setText(String.valueOf(overdue + dueSoon));
        fineValue.setText(String.format("Rs. %.2f", totalFine));
        completedValue.setText(String.valueOf(returned));

        if (overdue > 0 || dueSoon > 0) {
            reminderBanner.setBackground(new Color(255, 243, 205));
            reminderBanner.setForeground(new Color(133, 100, 4));
            reminderBanner.setText(String.format(
                    "Personal Reminder: You have %d overdue book(s) and %d book(s) due soon. Total pending fine: Rs. %.2f.",
                    overdue, dueSoon, totalFine));
        } else if (totalFine > 0) {
            reminderBanner.setBackground(new Color(248, 215, 218));
            reminderBanner.setForeground(new Color(114, 28, 36));
            reminderBanner.setText(String.format(
                    "Fine Notice: You have Rs. %.2f in unpaid library fines. Please settle at the library desk.", totalFine));
        } else {
            reminderBanner.setBackground(new Color(212, 237, 218));
            reminderBanner.setForeground(new Color(21, 87, 36));
            reminderBanner.setText("Status: All your borrowed books are on schedule with Rs. 0.00 pending fines.");
        }
    }
}
