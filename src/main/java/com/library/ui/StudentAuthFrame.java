package com.library.ui;

import com.library.dao.StudentDAO;
import com.library.model.Student;
import com.library.util.ExcelDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

/**
 * Separate Student Login and Registration screen backed by the shared Students Excel sheet.
 */
public class StudentAuthFrame extends JFrame {
    private final StudentDAO studentDAO = new StudentDAO();

    // Login fields
    private final ModernComponents.RoundedTextField loginIdentifierField =
            new ModernComponents.RoundedTextField(20, "USN or Email", Theme.STUDENT_PRIMARY);
    private final ModernComponents.RoundedPasswordField loginPasswordField =
            new ModernComponents.RoundedPasswordField(20, Theme.STUDENT_PRIMARY);

    // Registration fields
    private final ModernComponents.RoundedTextField regUsnField =
            new ModernComponents.RoundedTextField(18, "e.g. 1DT25CI097", Theme.STUDENT_PRIMARY);
    private final ModernComponents.RoundedTextField regNameField =
            new ModernComponents.RoundedTextField(18, "Full name", Theme.STUDENT_PRIMARY);
    private final JComboBox<String> regDeptCombo = new JComboBox<>(new String[]{
            "CSE-AIML", "CSE", "ISE", "ECE", "EEE", "ME", "Civil"
    });
    private final ModernComponents.RoundedTextField regEmailField =
            new ModernComponents.RoundedTextField(18, "student@college.edu", Theme.STUDENT_PRIMARY);
    private final ModernComponents.RoundedTextField regPhoneField =
            new ModernComponents.RoundedTextField(18, "10-digit number", Theme.STUDENT_PRIMARY);
    private final ModernComponents.RoundedPasswordField regPasswordField =
            new ModernComponents.RoundedPasswordField(18, Theme.STUDENT_PRIMARY);
    private final ModernComponents.RoundedPasswordField regConfirmField =
            new ModernComponents.RoundedPasswordField(18, Theme.STUDENT_PRIMARY);

    public StudentAuthFrame() {
        setTitle("Library Management System - Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 540);
        setMinimumSize(new Dimension(460, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG_CANVAS);
        root.setBorder(new EmptyBorder(18, 24, 16, 24));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleGroup = new JPanel(new BorderLayout(0, 2));
        titleGroup.setOpaque(false);
        JLabel header = new JLabel("Student Portal");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.STUDENT_PRIMARY);
        JLabel subtitle = new JLabel("Sign in or create a student library account");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        titleGroup.add(header, BorderLayout.NORTH);
        titleGroup.add(subtitle, BorderLayout.SOUTH);

        ModernComponents.RoundedButton backBtn = ModernComponents.secondaryButton("← Back to Roles");
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });
        headerPanel.add(titleGroup, BorderLayout.WEST);
        headerPanel.add(backBtn, BorderLayout.EAST);
        root.add(headerPanel, BorderLayout.NORTH);

        // Card wrapping tabbed pane
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(
                new BorderLayout(), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        card.setBorder(new EmptyBorder(12, 16, 16, 16));

        JTabbedPane tabs = new JTabbedPane();
        ModernComponents.styleTabbedPane(tabs, Theme.STUDENT_PRIMARY, Theme.STUDENT_SOFT);
        tabs.addTab("Student Login", buildLoginPanel());
        tabs.addTab("New Registration", buildRegisterPanel());

        card.add(tabs, BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        JLabel dbHint = new JLabel("Database: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        dbHint.setFont(Theme.FONT_CAPTION);
        dbHint.setForeground(Theme.TEXT_MUTED);
        root.add(dbHint, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(new EmptyBorder(24, 20, 16, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel idLbl = new JLabel("USN or Email");
        idLbl.setFont(Theme.FONT_BODY_BOLD);
        form.add(idLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(loginIdentifierField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel pwLbl = new JLabel("Password");
        pwLbl.setFont(Theme.FONT_BODY_BOLD);
        form.add(pwLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(loginPasswordField, gbc);

        JLabel hint = new JLabel("Sample Student: 1DT25CI097  •  Default Password: student123", SwingConstants.CENTER);
        hint.setFont(Theme.FONT_CAPTION);
        hint.setForeground(Theme.TEXT_MUTED);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 0, 6);
        form.add(hint, gbc);

        ModernComponents.RoundedButton loginBtn = ModernComponents.primaryButton(
                "Login to Student Dashboard", Theme.STUDENT_PRIMARY, Theme.STUDENT_HOVER);
        loginBtn.addActionListener(e -> handleLogin());
        loginPasswordField.addActionListener(e -> handleLogin());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(loginBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnWrap, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(new EmptyBorder(14, 18, 12, 18));

        regDeptCombo.setEditable(true);
        ModernComponents.styleComboBox(regDeptCombo);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "USN*", regUsnField);
        addRow(form, gbc, 1, "Full Name*", regNameField);
        addRow(form, gbc, 2, "Department*", regDeptCombo);
        addRow(form, gbc, 3, "Email*", regEmailField);
        addRow(form, gbc, 4, "Phone*", regPhoneField);
        addRow(form, gbc, 5, "Password*", regPasswordField);
        addRow(form, gbc, 6, "Confirm Password*", regConfirmField);

        ModernComponents.RoundedButton registerBtn = ModernComponents.primaryButton(
                "Register & Open Dashboard", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        registerBtn.addActionListener(e -> handleRegister());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(registerBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_SURFACE);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnWrap, BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(field, gbc);
    }

    private void handleLogin() {
        String identifier = loginIdentifierField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your USN/Email and password.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<Student> student = studentDAO.authenticate(identifier, password);
        if (student.isPresent()) {
            dispose();
            SwingUtilities.invokeLater(() -> new StudentDashboardFrame(student.get()).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this, "Invalid USN/Email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String usn = regUsnField.getText().trim().toUpperCase();
        String name = regNameField.getText().trim();
        Object deptObj = regDeptCombo.getSelectedItem();
        String dept = deptObj == null ? "" : deptObj.toString().trim();
        String email = regEmailField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String pwd = new String(regPasswordField.getPassword());
        String confirm = new String(regConfirmField.getPassword());

        if (usn.isEmpty() || name.isEmpty() || dept.isEmpty() || email.isEmpty() || phone.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields marked with * are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pwd.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pwd.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (studentDAO.findByUsn(usn).isPresent()) {
            JOptionPane.showMessageDialog(this, "A student with USN '" + usn + "' is already registered.", "Duplicate USN", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (studentDAO.findByEmail(email).isPresent()) {
            JOptionPane.showMessageDialog(this, "A student with email '" + email + "' is already registered.", "Duplicate Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student created = studentDAO.add(new Student(0, usn, name, dept, email, phone, pwd));
        JOptionPane.showMessageDialog(this, "Registration successful! Welcome, " + created.getName() + ".", "Account Created", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        SwingUtilities.invokeLater(() -> new StudentDashboardFrame(created).setVisible(true));
    }
}
