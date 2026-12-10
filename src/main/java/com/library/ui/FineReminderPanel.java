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
 * Module 6 + Innovation 3: Automated Fine & Reminder Management.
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

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("Automated Fine & Due-Date Reminders (Rs. " + (int) FineCalculator.FINE_PER_DAY + "/day)"));
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summaryLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        top.add(summaryLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton markPaidBtn = new JButton("Mark Fine Paid");
        JButton previewReminderBtn = new JButton("Preview Reminder Message");
        markPaidBtn.addActionListener(e -> markSelectedPaid());
        previewReminderBtn.addActionListener(e -> previewReminder());
        btnPanel.add(previewReminderBtn);
        btnPanel.add(markPaidBtn);
        top.add(btnPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Issue ID", "Alert Type", "Student USN", "Student Name", "Email",
                        "Book Title", "Due Date", "Overdue Days", "Fine (Rs.)", "Fine Paid"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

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
                "Overdue: %d   |   Due Soon (<= %d days): %d   |   Total Pending Fines: Rs. %.2f",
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
