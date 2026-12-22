package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.UpvoteDAO;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.service.RecommendationService;
import com.library.service.TrendingService;
import com.library.util.ExcelDatabase;
import com.library.util.FineCalculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Modern Student Dashboard strictly scoped to the logged-in student's records, catalogue discovery, and upvoting.
 */
public class StudentDashboardFrame extends JFrame {
    private final Student student;
    private final BookDAO bookDAO = new BookDAO();
    private final IssueDAO issueDAO = new IssueDAO();

    private final StudentBrowsePanel browsePanel;
    private final StudentTrendingPanel trendingPanel;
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
        setSize(1180, 760);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);

        UpvoteDAO upvoteDAO = new UpvoteDAO();
        TrendingService trendingService = new TrendingService(bookDAO, upvoteDAO);
        RecommendationService recommendationService = new RecommendationService(bookDAO, issueDAO);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_CANVAS);

        // Top Header + Reminder Banner + KPI Cards
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Theme.STUDENT_PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Student Library Portal");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);
        JLabel studentBadge = new JLabel(student.getName() + " (" + student.getUsn() + " • " + student.getDepartment() + ")");
        studentBadge.setForeground(new Color(204, 251, 241));
        studentBadge.setFont(Theme.FONT_SMALL);
        studentBadge.setToolTipText("Excel DB: " + ExcelDatabase.DB_FILE_PATH);

        ModernComponents.RoundedButton refreshBtn = ModernComponents.headerOutlineButton("Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.addActionListener(e -> refreshAll());

        ModernComponents.RoundedButton logoutBtn = ModernComponents.headerOutlineButton("Logout");
        logoutBtn.setFont(Theme.FONT_SMALL_BOLD);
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
        reminderBanner.setBorder(new EmptyBorder(8, 20, 8, 20));
        reminderBanner.setFont(Theme.FONT_SMALL_BOLD);

        // KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setBackground(Theme.BG_CANVAS);
        kpiRow.setBorder(new EmptyBorder(14, 18, 4, 18));
        kpiRow.add(createKpiCard("Currently Borrowed", borrowedValue, Theme.ADMIN_PRIMARY));
        kpiRow.add(createKpiCard("Due Soon / Overdue", alertValue, Theme.WARNING));
        kpiRow.add(createKpiCard("Pending Fines", fineValue, Theme.DANGER));
        kpiRow.add(createKpiCard("Books Returned", completedValue, Theme.STUDENT_PRIMARY));

        JPanel topBannerStack = new JPanel(new BorderLayout());
        topBannerStack.add(header, BorderLayout.NORTH);
        topBannerStack.add(reminderBanner, BorderLayout.SOUTH);

        northWrapper.add(topBannerStack, BorderLayout.NORTH);
        northWrapper.add(kpiRow, BorderLayout.SOUTH);
        root.add(northWrapper, BorderLayout.NORTH);

        // Tabs
        Runnable syncUpvotes = this::refreshUpvotePanels;
        browsePanel = new StudentBrowsePanel(bookDAO, student, upvoteDAO, trendingService, syncUpvotes);
        trendingPanel = new StudentTrendingPanel(student, upvoteDAO, trendingService, syncUpvotes);
        recommendationsPanel = new StudentRecommendationsPanel(student, recommendationService, upvoteDAO, trendingService, syncUpvotes);
        loansPanel = new StudentLoansPanel(student, issueDAO, bookDAO);
        historyPanel = new StudentHistoryPanel(student, issueDAO, bookDAO);

        JTabbedPane tabs = new JTabbedPane();
        ModernComponents.styleTabbedPane(tabs, Theme.STUDENT_PRIMARY, Theme.STUDENT_SOFT);
        tabs.setBorder(new EmptyBorder(8, 16, 16, 16));
        tabs.addTab("Browse Books", browsePanel);
        tabs.addTab("🔥 Trending Books", trendingPanel);
        tabs.addTab("Recommended", recommendationsPanel);
        tabs.addTab("My Loans & Fines", loansPanel);
        tabs.addTab("History", historyPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        updateSummaryAndAlerts();
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(
                new BorderLayout(0, 4), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel(label);
        title.setFont(Theme.FONT_SMALL);
        title.setForeground(Theme.TEXT_SECONDARY);

        valueLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 21));
        valueLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshAll() {
        browsePanel.refresh();
        trendingPanel.refresh();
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
            reminderBanner.setBackground(Theme.WARNING_BG);
            reminderBanner.setForeground(Theme.WARNING);
            reminderBanner.setText(String.format(
                    "Personal Reminder: %d overdue book(s) and %d book(s) due soon. Pending fine: Rs. %.2f.",
                    overdue, dueSoon, totalFine));
        } else if (totalFine > 0) {
            reminderBanner.setBackground(Theme.DANGER_BG);
            reminderBanner.setForeground(Theme.DANGER);
            reminderBanner.setText(String.format(
                    "Fine Notice: Rs. %.2f in unpaid library fines. Please settle at the library desk.", totalFine));
        } else {
            reminderBanner.setBackground(Theme.SUCCESS_BG);
            reminderBanner.setForeground(Theme.SUCCESS);
            reminderBanner.setText("Status: All your borrowed books are on schedule with Rs. 0.00 pending fines.");
        }
    }

    private void refreshUpvotePanels() {
        browsePanel.refresh();
        trendingPanel.refresh();
        recommendationsPanel.refresh();
    }
}
