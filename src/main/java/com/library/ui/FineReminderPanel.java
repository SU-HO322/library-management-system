package com.library.ui;

import com.library.service.FineReminderService;
import com.library.service.LibraryService;
import com.library.util.FineCalculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Module 6: Automated Fine & Reminder Management.
 */
public class FineReminderPanel extends JPanel {
    private final FineReminderService fineReminderService;
    private final LibraryService libraryService;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel summaryLabel = new JLabel();

    public FineReminderPanel(FineReminderService fineReminderService, LibraryService libraryService, Runnable onDataChanged) {
        this.fineReminderService = fineReminderService;
        this.libraryService = libraryService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        ModernComponents.RoundedPanel topCard = ModernComponents.createSectionCard(
                "Automated Fine & Due-Date Reminders (Rs. " + (int) FineCalculator.FINE_PER_DAY + "/day)");
        JPanel topBody = new JPanel(new BorderLayout(10, 6));
        topBody.setOpaque(false);

        summaryLabel.setFont(Theme.FONT_BODY_BOLD);
        summaryLabel.setForeground(Theme.TEXT_PRIMARY);
        topBody.add(summaryLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        ModernComponents.RoundedButton previewReminderBtn = ModernComponents.secondaryButton("Preview Reminder");
        ModernComponents.RoundedButton markPaidBtn =
                ModernComponents.primaryButton("Mark Fine Paid", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        markPaidBtn.addActionListener(e -> markSelectedPaid());
        previewReminderBtn.addActionListener(e -> previewReminder());
        btnPanel.add(previewReminderBtn);
        btnPanel.add(markPaidBtn);
        topBody.add(btnPanel, BorderLayout.EAST);

        topCard.add(topBody, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Issue ID", "Alert Type", "Student USN", "Student Name", "Email",
                        "Book Title", "Due Date", "Overdue Days", "Fine (Rs.)", "Fine Paid"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.ADMIN_SOFT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ModernComponents.RoundedPanel tableCard = ModernComponents.createSectionCard(null);
        tableCard.add(ModernComponents.wrapScroll(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<FineReminderService.ReminderItem> items = fineReminderService.getAllFineAndReminderItems();
        double totalUnpaid = 0.0;
        int overdueCount = 0;
        int dueSoonCount = 0;

        for (FineReminderService.ReminderItem item : items) {
            if ("OVERDUE".equals(item.reminderType())) overdueCount++;
            if ("DUE_SOON".equals(item.reminderType())) dueSoonCount++;
            if (!item.issue().isFinePaid()) {
                totalUnpaid += item.fineAmount();
            }
            tableModel.addRow(new Object[]{
                    item.issue().getId(),
                    item.reminderType(),
                    item.student().getUsn(),
                    item.student().getName(),
                    item.student().getEmail(),
                    item.book().getTitle(),
                    item.issue().getDueDate(),
                    item.overdueDays(),
                    String.format("%.2f", item.fineAmount()),
                    item.issue().isFinePaid() ? "Yes" : "No"
            });
        }

        summaryLabel.setText(String.format(
                "Overdue: %d   •   Due Soon (≤ %d days): %d   •   Pending Fines: Rs. %.2f",
                overdueCount, FineCalculator.REMINDER_DAYS_BEFORE_DUE, dueSoonCount, totalUnpaid));
    }

    private void markSelectedPaid() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record from the table.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String type = tableModel.getValueAt(row, 1).toString();
        if ("OVERDUE".equals(type)) {
            JOptionPane.showMessageDialog(this, "Please return the overdue book in the Issue & Return tab first.", "Book Still Issued", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int issueId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        libraryService.markFinePaid(issueId);
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Fine marked as paid in Excel database.");
    }

    private void previewReminder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a reminder row to preview the message.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String type = tableModel.getValueAt(row, 1).toString();
        String name = tableModel.getValueAt(row, 3).toString();
        String email = tableModel.getValueAt(row, 4).toString();
        String bookTitle = tableModel.getValueAt(row, 5).toString();
        String dueDate = tableModel.getValueAt(row, 6).toString();
        String fine = tableModel.getValueAt(row, 8).toString();

        String msg = String.format(
                "To: %s <%s>\nSubject: Library Reminder (%s)\n\nDear %s,\nThis is an automated reminder regarding '%s' (Due Date: %s).\nCurrent Fine: Rs. %s.\nPlease return/clear dues at the library desk.",
                name, email, type, name, bookTitle, dueDate, fine
        );
        JOptionPane.showMessageDialog(this, msg, "Automated Reminder Preview", JOptionPane.INFORMATION_MESSAGE);
    }
}
