package com.library.ui;

import com.library.model.Student;
import com.library.service.RecommendationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Displays personalized book recommendations for the logged-in student.
 */
public class StudentRecommendationsPanel extends JPanel {
    private final Student student;
    private final RecommendationService recommendationService;
    private final DefaultTableModel tableModel;
    private final JLabel infoLabel = new JLabel();

    public StudentRecommendationsPanel(Student student, RecommendationService recommendationService) {
        this.student = student;
        this.recommendationService = recommendationService;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 248, 252));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Intelligent Book Recommendations"),
                new EmptyBorder(6, 10, 6, 10)
        ));
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel.setForeground(new Color(40, 60, 95));
        top.add(infoLabel, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Barcode", "Book Title", "Author", "Category", "Available Copies", "Why Recommended"}, 0) {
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
        List<RecommendationService.RecommendedBook> recs = recommendationService.recommendForStudent(student.getId(), 10);
        for (RecommendationService.RecommendedBook r : recs) {
            tableModel.addRow(new Object[]{
                    r.book().getBarcode(),
                    r.book().getTitle(),
                    r.book().getAuthor(),
                    r.book().getCategory(),
                    r.book().getAvailableCopies(),
                    r.reason()
            });
        }

        if (recs.isEmpty()) {
            infoLabel.setText("No unread available books left to recommend right now.");
        } else {
            infoLabel.setText("Personalized picks for " + student.getName()
                    + " based on your borrowing history (categories, authors, and popular available books).");
        }
    }
}
