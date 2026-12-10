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
    private final JTextField searchField = new JTextField(28);
    private final DefaultTableModel tableModel;

    public SearchPanel(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBorder(BorderFactory.createTitledBorder("Search Books (Title, Author, Category, or Barcode)"));
        top.add(new JLabel("Search Query:"));
        top.add(searchField);
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> searchField.setText(""));
        top.add(clearBtn);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { performSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { performSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { performSearch(); }
        });

        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Barcode", "Title", "Author", "Category", "Total", "Available", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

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
    }
}
