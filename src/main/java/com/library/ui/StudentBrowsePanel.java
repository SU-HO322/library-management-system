package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Read-only book catalogue browser and search panel for students.
 */
public class StudentBrowsePanel extends JPanel {
    private final BookDAO bookDAO;
    private final JTextField searchField = new JTextField(24);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JCheckBox availableOnlyCheck = new JCheckBox("Available Only", true);
    private final DefaultTableModel tableModel;
    private final JLabel countLabel = new JLabel();

    public StudentBrowsePanel(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 248, 252));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Filter bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder("Browse & Search Library Catalogue"));

        filterPanel.add(new JLabel("Search (Title / Author / Barcode):"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilter);
        availableOnlyCheck.setOpaque(false);
        filterPanel.add(availableOnlyCheck);

        JButton clearBtn = new JButton("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            availableOnlyCheck.setSelected(true);
            applyFilters();
        });
        filterPanel.add(clearBtn);
        filterPanel.add(countLabel);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        categoryFilter.addActionListener(e -> applyFilters());
        availableOnlyCheck.addActionListener(e -> applyFilters());

        add(filterPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Barcode", "Title", "Author", "Category", "Available Copies", "Status"}, 0) {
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
        String selectedCat = categoryFilter.getSelectedItem() != null
                ? categoryFilter.getSelectedItem().toString()
                : "All Categories";

        Set<String> categories = new LinkedHashSet<>();
        categories.add("All Categories");
        for (Book b : bookDAO.findAll()) {
            if (!b.getCategory().isBlank()) {
                categories.add(b.getCategory());
            }
        }

        // Temporarily detach action listener while repopulating
        var listeners = categoryFilter.getActionListeners();
        for (var l : listeners) categoryFilter.removeActionListener(l);
        categoryFilter.removeAllItems();
        for (String c : categories) categoryFilter.addItem(c);
        categoryFilter.setSelectedItem(categories.contains(selectedCat) ? selectedCat : "All Categories");
        for (var l : listeners) categoryFilter.addActionListener(l);

        applyFilters();
    }

    private void applyFilters() {
        tableModel.setRowCount(0);
        String query = searchField.getText();
        String category = categoryFilter.getSelectedItem() == null
                ? "All Categories"
                : categoryFilter.getSelectedItem().toString();
        boolean onlyAvail = availableOnlyCheck.isSelected();

        List<Book> matches = bookDAO.search(query);
        int shown = 0;
        for (Book b : matches) {
            if (!"All Categories".equals(category) && !b.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (onlyAvail && b.getAvailableCopies() <= 0) {
                continue;
            }
            String status = b.getAvailableCopies() > 0 ? "Available" : "Checked Out";
            tableModel.addRow(new Object[]{
                    b.getBarcode(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategory(),
                    b.getAvailableCopies() + " / " + b.getTotalCopies(),
                    status
            });
            shown++;
        }
        countLabel.setText("Showing " + shown + " book(s)");
    }
}
