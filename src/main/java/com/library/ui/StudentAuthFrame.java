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
    private static final Color TEAL_ACCENT = new Color(18, 128, 108);

    private final StudentDAO studentDAO = new StudentDAO();

    // Login fields
    private final JTextField loginIdentifierField = new JTextField(20);
    private final JPasswordField loginPasswordField = new JPasswordField(20);

    // Registration fields
    private final JTextField regUsnField = new JTextField(18);
    private final JTextField regNameField = new JTextField(18);
    private final JComboBox<String> regDeptCombo = new JComboBox<>(new String[]{
            "CSE-AIML", "CSE", "ISE", "ECE", "EEE", "ME", "Civil"
    });
    private final JTextField regEmailField = new JTextField(18);
    private final JTextField regPhoneField = new JTextField(18);
    private final JPasswordField regPasswordField = new JPasswordField(18);
    private final JPasswordField regConfirmField = new JPasswordField(18);

    public StudentAuthFrame() {
        setTitle("Library Management System - Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(244, 247, 252));
        root.setBorder(new EmptyBorder(14, 18, 14, 18));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel header = new JLabel("Student Portal", SwingConstants.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEAL_ACCENT);

        JButton backBtn = new JButton("<- Back to Roles");
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });
        headerPanel.add(header, BorderLayout.WEST);
        headerPanel.add(backBtn, BorderLayout.EAST);
        root.add(headerPanel, BorderLayout.NORTH);

        // Tabs for Login and Register
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Student Login", buildLoginPanel());
        tabs.addTab("New Student Registration", buildRegisterPanel());

        root.add(tabs, BorderLayout.CENTER);

        JLabel dbHint = new JLabel("Excel DB: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        dbHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        dbHint.setForeground(Color.DARK_GRAY);
        root.add(dbHint, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("USN or Email:"), gbc);
        gbc.gridx = 1;
        form.add(loginIdentifierField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(loginPasswordField, gbc);

        JLabel hint = new JLabel("Sample Student: 1DT25CI097  |  Default Password: student123", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(95, 105, 120));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(hint, gbc);

        JButton loginBtn = new JButton("Login to Student Dashboard");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(TEAL_ACCENT);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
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
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 22, 14, 22));

        regDeptCombo.setEditable(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "USN:*", regUsnField);
        addRow(form, gbc, 1, "Full Name:*", regNameField);
        addRow(form, gbc, 2, "Department:*", regDeptCombo);
        addRow(form, gbc, 3, "Email:*", regEmailField);
        addRow(form, gbc, 4, "Phone:*", regPhoneField);
        addRow(form, gbc, 5, "Password:*", regPasswordField);
        addRow(form, gbc, 6, "Confirm Password:*", regConfirmField);

        JButton registerBtn = new JButton("Register & Open Dashboard");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setBackground(new Color(25, 95, 175));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> handleRegister());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(registerBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnWrap, BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        form.add(new JLabel(label), gbc);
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
