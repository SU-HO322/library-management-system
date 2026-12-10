package com.library.ui;

import com.library.dao.AdminDAO;
import com.library.model.Admin;
import com.library.util.ExcelDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

/**
 * Module 1: Admin Login screen.
 */
public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final AdminDAO adminDAO = new AdminDAO();

    public LoginFrame() {
        setTitle("Library Management System - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        root.setBackground(new Color(245, 248, 252));

        JLabel header = new JLabel("Library Management System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(20, 60, 115));
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JLabel hint = new JLabel("Default: admin / admin123  |  DB: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(hint, gbc);

        root.add(form, BorderLayout.CENTER);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(25, 95, 175));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(e -> handleLogin());

        JButton backBtn = new JButton("<- Back to Roles");
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(backBtn);
        btnPanel.add(loginBtn);
        root.add(btnPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
        setContentPane(root);
    }

    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<Admin> admin = adminDAO.authenticate(user, pass);
        if (admin.isPresent()) {
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardFrame(admin.get()).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
