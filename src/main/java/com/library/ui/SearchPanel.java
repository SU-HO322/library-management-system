package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Module 5: Book Search (live filter by title, author, category, or barcode).
 */
public class SearchPanel extends JPanel {
    private final BookDAO bookDAO;
    private final ModernComponents.RoundedTextField searchField =
            new ModernComponents.RoundedTextField(28, "Search by title, author, category, or barcode...", Theme.ADMIN_PRIMARY);
    private final DefaultTableModel tableModel;
    private final JLabel countLabel = new JLabel();

    public SearchPanel(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        ModernComponents.RoundedPanel topCard = ModernComponents.createSectionCard("Search Books");
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 4));
        bar.setOpaque(false);

        bar.add(searchField);
        ModernComponents.RoundedButton clearBtn = ModernComponents.secondaryButton("Clear");
        clearBtn.setFont(Theme.FONT_SMALL_BOLD);
        clearBtn.addActionListener(e -> searchField.setText(""));
        bar.add(clearBtn);

        countLabel.setFont(Theme.FONT_SMALL);
        countLabel.setForeground(Theme.TEXT_MUTED);
        bar.add(countLabel);

        topCard.add(bar, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { performSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { performSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { performSearch(); }
        });

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Barcode", "Title", "Author", "Category", "Total", "Available", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.ADMIN_SOFT);

        ModernComponents.RoundedPanel tableCard = ModernComponents.createSectionCard(null);
        tableCard.add(ModernComponents.wrapScroll(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        performSearch();
    }

    private void performSearch() {
        tableModel.setRowCount(0);
        List<Book> results = bookDAO.search(searchField.getText());
        for (Book b : results) {
            String status = b.getAvailableCopies() > 0 ? "Available" : "Out of Stock";
            tableModel.addRow(new Object[]{
                    b.getId(), b.getBarcode(), b.getTitle(), b.getAuthor(),
                    b.getCategory(), b.getTotalCopies(), b.getAvailableCopies(), status
            });
        }
        countLabel.setText(results.size() + " result(s)");
    }
}
