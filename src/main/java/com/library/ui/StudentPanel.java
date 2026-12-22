package com.library.ui;

import com.library.dao.StudentDAO;
import com.library.model.Student;
import com.library.service.RecommendationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Module 3: Student Management + Intelligent Book Recommendation preview.
 */
public class StudentPanel extends JPanel {
    private final StudentDAO studentDAO;
    private final RecommendationService recommendationService;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final DefaultTableModel recModel;

    private final ModernComponents.RoundedTextField idField = new ModernComponents.RoundedTextField(6, "Auto", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField usnField = new ModernComponents.RoundedTextField(12, "e.g. 1DT25CI097", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField nameField = new ModernComponents.RoundedTextField(16, "Full name", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField deptField = new ModernComponents.RoundedTextField(12, "Department", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField emailField = new ModernComponents.RoundedTextField(16, "Email address", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedTextField phoneField = new ModernComponents.RoundedTextField(12, "Phone number", Theme.ADMIN_PRIMARY);

    public StudentPanel(StudentDAO studentDAO, RecommendationService recommendationService, Runnable onDataChanged) {
        this.studentDAO = studentDAO;
        this.recommendationService = recommendationService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        // Form Card
        ModernComponents.RoundedPanel formCard = ModernComponents.createSectionCard("Student Details");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; form.add(label("ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.15; form.add(idField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(label("USN*"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; form.add(usnField, gbc);
        gbc.gridx = 4; gbc.weightx = 0; form.add(label("Name*"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.5; form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(label("Department*"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25; form.add(deptField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(label("Email"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4; form.add(emailField, gbc);
        gbc.gridx = 4; gbc.weightx = 0; form.add(label("Phone"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.35; form.add(phoneField, gbc);

        JPanel btnPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        btnPanel.setOpaque(false);
        ModernComponents.RoundedButton addBtn = ModernComponents.primaryButton("Add Student", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        ModernComponents.RoundedButton updateBtn = ModernComponents.secondaryButton("Update Student");
        ModernComponents.RoundedButton deleteBtn = ModernComponents.dangerButton("Delete");
        ModernComponents.RoundedButton clearBtn = ModernComponents.secondaryButton("Clear");

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6; gbc.weightx = 1;
        form.add(btnPanel, gbc);

        formCard.add(form, BorderLayout.CENTER);
        add(formCard, BorderLayout.NORTH);

        // Split Pane: Students Table (top) + Intelligent Recommendations (bottom)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "USN", "Name", "Department", "Email", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.ADMIN_SOFT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromRow(table.getSelectedRow());
                loadRecommendations(Integer.parseInt(idField.getText().trim()));
            }
        });

        ModernComponents.RoundedPanel studentsCard = ModernComponents.createSectionCard("Registered Students");
        studentsCard.add(ModernComponents.wrapScroll(table), BorderLayout.CENTER);

        recModel = new DefaultTableModel(
                new Object[]{"Barcode", "Title", "Author", "Category", "Recommendation Reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable recTable = new JTable(recModel);
        ModernComponents.styleTable(recTable, Theme.ADMIN_SOFT);

        ModernComponents.RoundedPanel recCard = ModernComponents.createSectionCard("Intelligent Book Recommendations (Selected Student)");
        recCard.add(ModernComponents.wrapScroll(recTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, studentsCard, recCard);
        splitPane.setResizeWeight(0.62);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);
        splitPane.setBackground(Theme.BG_CANVAS);
        add(splitPane, BorderLayout.CENTER);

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
        for (Student s : studentDAO.findAll()) {
            tableModel.addRow(new Object[]{s.getId(), s.getUsn(), s.getName(), s.getDepartment(), s.getEmail(), s.getPhone()});
        }
        recModel.setRowCount(0);
    }

    private void loadRecommendations(int studentId) {
        recModel.setRowCount(0);
        List<RecommendationService.RecommendedBook> recs = recommendationService.recommendForStudent(studentId, 5);
        for (RecommendationService.RecommendedBook r : recs) {
            recModel.addRow(new Object[]{
                    r.book().getBarcode(),
                    r.book().getTitle(),
                    r.book().getAuthor(),
                    r.book().getCategory(),
                    r.reason()
            });
        }
    }

    private void populateFormFromRow(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        usnField.setText(tableModel.getValueAt(row, 1).toString());
        nameField.setText(tableModel.getValueAt(row, 2).toString());
        deptField.setText(tableModel.getValueAt(row, 3).toString());
        emailField.setText(tableModel.getValueAt(row, 4).toString());
        phoneField.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void addStudent() {
        try {
            Student s = readForm(false);
            if (studentDAO.findByUsn(s.getUsn()).isPresent()) {
                JOptionPane.showMessageDialog(this, "A student with USN '" + s.getUsn() + "' already exists.", "Duplicate USN", JOptionPane.WARNING_MESSAGE);
                return;
            }
            studentDAO.add(s);
            clearForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Student added to Excel database.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        if (idField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a student from the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Student s = readForm(true);
            studentDAO.update(s);
            clearForm();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        if (idField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a student from the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected student?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            studentDAO.delete(id);
            clearForm();
            onDataChanged.run();
        }
    }

    private Student readForm(boolean includeId) {
        String usn = usnField.getText().trim();
        String name = nameField.getText().trim();
        String dept = deptField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        if (usn.isEmpty() || name.isEmpty() || dept.isEmpty()) {
            throw new IllegalArgumentException("USN, Name, and Department are required.");
        }
        int id = includeId ? Integer.parseInt(idField.getText().trim()) : 0;
        return new Student(id, usn, name, dept, email, phone);
    }

    private void clearForm() {
        idField.setText("");
        usnField.setText("");
        nameField.setText("");
        deptField.setText("");
        emailField.setText("");
        phoneField.setText("");
        recModel.setRowCount(0);
        table.clearSelection();
    }
}
