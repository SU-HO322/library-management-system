package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.StudentDAO;
import com.library.model.Admin;
import com.library.service.FineReminderService;
import com.library.service.LibraryService;
import com.library.service.RecommendationService;
import com.library.util.ExcelDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Main application dashboard hosting all 6 modules and automated reminder banner.
 */
public class DashboardFrame extends JFrame {
    private final BookPanel bookPanel;
    private final StudentPanel studentPanel;
    private final IssueReturnPanel issueReturnPanel;
    private final SearchPanel searchPanel;
    private final FineReminderPanel fineReminderPanel;

    private final FineReminderService fineReminderService;
    private final JLabel alertBanner = new JLabel();

    public DashboardFrame(Admin admin) {
        setTitle("Library Management System - Dashboard (" + admin.getFullName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);

        BookDAO bookDAO = new BookDAO();
        StudentDAO studentDAO = new StudentDAO();
        IssueDAO issueDAO = new IssueDAO();

        LibraryService libraryService = new LibraryService(bookDAO, studentDAO, issueDAO);
        RecommendationService recommendationService = new RecommendationService(bookDAO, issueDAO);
        this.fineReminderService = new FineReminderService(issueDAO, bookDAO, studentDAO);

        JPanel root = new JPanel(new BorderLayout());

        // Top Header + Automated Reminder Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 60, 115));
        headerPanel.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("Library Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);
        JLabel adminLabel = new JLabel("Admin: " + admin.getFullName() + "  |  Excel DB: " + ExcelDatabase.DB_FILE_PATH);
        adminLabel.setForeground(new Color(220, 232, 248));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });
        rightHeader.add(adminLabel);
        rightHeader.add(logoutBtn);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        alertBanner.setOpaque(true);
        alertBanner.setBorder(new EmptyBorder(6, 16, 6, 16));
        alertBanner.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.add(headerPanel, BorderLayout.NORTH);
        northContainer.add(alertBanner, BorderLayout.SOUTH);
        root.add(northContainer, BorderLayout.NORTH);

        // Tabs for Modules 2-6
        Runnable refreshAll = this::refreshAllPanels;

        bookPanel = new BookPanel(bookDAO, refreshAll);
        studentPanel = new StudentPanel(studentDAO, recommendationService, refreshAll);
        issueReturnPanel = new IssueReturnPanel(bookDAO, studentDAO, issueDAO, libraryService, recommendationService, refreshAll);
        searchPanel = new SearchPanel(bookDAO);
        fineReminderPanel = new FineReminderPanel(fineReminderService, libraryService, refreshAll);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Issue & Return (Barcode)", issueReturnPanel);
        tabs.addTab("Book Management", bookPanel);
        tabs.addTab("Student Management", studentPanel);
        tabs.addTab("Book Search", searchPanel);
        tabs.addTab("Fines & Reminders", fineReminderPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        updateAlertBanner();
    }

    private void refreshAllPanels() {
        bookPanel.refresh();
        studentPanel.refresh();
        issueReturnPanel.refresh();
        searchPanel.refresh();
        fineReminderPanel.refresh();
        updateAlertBanner();
    }

    private void updateAlertBanner() {
        List<FineReminderService.ReminderItem> alerts = fineReminderService.getActiveAlerts();
        long overdue = alerts.stream().filter(a -> "OVERDUE".equals(a.reminderType())).count();
        long dueSoon = alerts.stream().filter(a -> "DUE_SOON".equals(a.reminderType())).count();

        if (overdue > 0 || dueSoon > 0) {
            alertBanner.setBackground(new Color(255, 243, 205));
            alertBanner.setForeground(new Color(133, 100, 4));
            alertBanner.setText("Automated Reminder: " + overdue + " overdue book(s) and " + dueSoon
                    + " book(s) due soon. Check the 'Fines & Reminders' tab.");
        } else {
            alertBanner.setBackground(new Color(212, 237, 218));
            alertBanner.setForeground(new Color(21, 87, 36));
            alertBanner.setText("Automated Reminder: All active loans are on schedule.");
        }
    }
}
