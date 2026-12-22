package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Module 2: Book Management (Add, Update, Delete, View).
 */
public class BookPanel extends JPanel {
    private final BookDAO bookDAO;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final ModernComponents.RoundedTextField idField = new ModernComponents.RoundedTextField(6, "Auto", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField barcodeField = new ModernComponents.RoundedTextField(12, "e.g. BK1011", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField titleField = new ModernComponents.RoundedTextField(18, "Book title", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField authorField = new ModernComponents.RoundedTextField(15, "Author name", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField categoryField = new ModernComponents.RoundedTextField(14, "Category", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField totalCopiesField = new ModernComponents.RoundedTextField(6, "0", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField availableCopiesField = new ModernComponents.RoundedTextField(6, "0", Theme.ADMIN_PRIMARY);

    public BookPanel(BookDAO bookDAO, Runnable onDataChanged) {
        this.bookDAO = bookDAO;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        // Form Card
        ModernComponents.RoundedPanel formCard = ModernComponents.createSectionCard("Book Details");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; form.add(label("ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; form.add(idField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(label("Barcode*"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4; form.add(barcodeField, gbc);
        gbc.gridx = 4; gbc.weightx = 0; form.add(label("Category*"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.4; form.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(label("Title*"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.6; form.add(titleField, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 4; gbc.weightx = 0; form.add(label("Author*"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.4; form.add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; form.add(label("Total Copies*"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; form.add(totalCopiesField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(label("Available*"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4; form.add(availableCopiesField, gbc);

        JPanel btnPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        btnPanel.setOpaque(false);
        ModernComponents.RoundedButton addBtn = ModernComponents.primaryButton("Add Book", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        ModernComponents.RoundedButton updateBtn = ModernComponents.secondaryButton("Update Book");
        ModernComponents.RoundedButton deleteBtn = ModernComponents.dangerButton("Delete");
        ModernComponents.RoundedButton clearBtn = ModernComponents.secondaryButton("Clear");

        addBtn.addActionListener(e -> addBook());
        updateBtn.addActionListener(e -> updateBook());
        deleteBtn.addActionListener(e -> deleteBook());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        gbc.gridx = 4; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 0.4;
        form.add(btnPanel, gbc);

        formCard.add(form, BorderLayout.CENTER);
        add(formCard, BorderLayout.NORTH);

        // Table Card
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Barcode", "Title", "Author", "Category", "Total", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.ADMIN_SOFT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromRow(table.getSelectedRow());
            }
        });

        ModernComponents.RoundedPanel tableCard = ModernComponents.createSectionCard("Catalogue Inventory");
        tableCard.add(ModernComponents.wrapScroll(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
        refresh();
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Book> books = bookDAO.findAll();
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getBarcode(), b.getTitle(), b.getAuthor(),
                    b.getCategory(), b.getTotalCopies(), b.getAvailableCopies()
            });
        }
    }

    private void populateFormFromRow(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        barcodeField.setText(tableModel.getValueAt(row, 1).toString());
        titleField.setText(tableModel.getValueAt(row, 2).toString());
        authorField.setText(tableModel.getValueAt(row, 3).toString());
        categoryField.setText(tableModel.getValueAt(row, 4).toString());
        totalCopiesField.setText(tableModel.getValueAt(row, 5).toString());
        availableCopiesField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void addBook() {
        try {
            Book b = readForm(false);
            if (bookDAO.findByBarcode(b.getBarcode()).isPresent()) {
                JOptionPane.showMessageDialog(this, "A book with barcode '" + b.getBarcode() + "' already exists.", "Duplicate Barcode", JOptionPane.WARNING_MESSAGE);
                return;
            }
            bookDAO.add(b);
            clearForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Book added to Excel database.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        if (idField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Book b = readForm(true);
            bookDAO.update(b);
            clearForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Book updated successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook() {
        if (idField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected book?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            bookDAO.delete(id);
            clearForm();
            onDataChanged.run();
        }
    }

    private Book readForm(boolean includeId) {
        String barcode = barcodeField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();
        if (barcode.isEmpty() || title.isEmpty() || author.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Barcode, Title, Author, and Category are required.");
        }
        int total = Integer.parseInt(totalCopiesField.getText().trim());
        int available = availableCopiesField.getText().trim().isEmpty()
                ? total
                : Integer.parseInt(availableCopiesField.getText().trim());
        if (total < 0 || available < 0 || available > total) {
            throw new IllegalArgumentException("Available copies must be between 0 and Total copies.");
        }
        int id = includeId ? Integer.parseInt(idField.getText().trim()) : 0;
        return new Book(id, barcode, title, author, category, total, available);
    }

    private void clearForm() {
        idField.setText("");
        barcodeField.setText("");
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        totalCopiesField.setText("");
        availableCopiesField.setText("");
        table.clearSelection();
    }
}
