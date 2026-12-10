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

    private final JTextField idField = new JTextField(6);
    private final JTextField usnField = new JTextField(12);
    private final JTextField nameField = new JTextField(16);
    private final JTextField deptField = new JTextField(12);
    private final JTextField emailField = new JTextField(16);
    private final JTextField phoneField = new JTextField(12);

    public StudentPanel(StudentDAO studentDAO, RecommendationService recommendationService, Runnable onDataChanged) {
        this.studentDAO = studentDAO;
        this.recommendationService = recommendationService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Form Panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        idField.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; form.add(idField, gbc);
        gbc.gridx = 2; form.add(new JLabel("USN:*"), gbc);
        gbc.gridx = 3; form.add(usnField, gbc);
        gbc.gridx = 4; form.add(new JLabel("Name:*"), gbc);
        gbc.gridx = 5; form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Department:*"), gbc);
        gbc.gridx = 1; form.add(deptField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; form.add(emailField, gbc);
        gbc.gridx = 4; form.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 5; form.add(phoneField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn = new JButton("Add Student");
        JButton updateBtn = new JButton("Update Student");
        JButton deleteBtn = new JButton("Delete Student");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(btnPanel, gbc);

        add(form, BorderLayout.NORTH);

        // Split Pane: Students Table (top) + Intelligent Recommendations (bottom)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "USN", "Name", "Department", "Email", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromRow(table.getSelectedRow());
                loadRecommendations(Integer.parseInt(idField.getText().trim()));
            }
        });

        recModel = new DefaultTableModel(
                new Object[]{"Barcode", "Title", "Author", "Category", "Recommendation Reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable recTable = new JTable(recModel);
        recTable.setRowHeight(22);

        JPanel recPanel = new JPanel(new BorderLayout());
        recPanel.setBorder(BorderFactory.createTitledBorder("Intelligent Book Recommendations (for Selected Student)"));
        recPanel.add(new JScrollPane(recTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), recPanel);
        splitPane.setResizeWeight(0.62);
        add(splitPane, BorderLayout.CENTER);

        refresh();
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
