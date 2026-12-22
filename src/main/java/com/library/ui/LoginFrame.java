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
    private final ModernComponents.RoundedTextField usernameField =
            new ModernComponents.RoundedTextField(18, "Enter username", Theme.ADMIN_PRIMARY);
    private final ModernComponents.RoundedPasswordField passwordField =
            new ModernComponents.RoundedPasswordField(18, Theme.ADMIN_PRIMARY);
    private final AdminDAO adminDAO = new AdminDAO();

    public LoginFrame() {
        setTitle("Library Management System - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 380);
        setMinimumSize(new Dimension(420, 350));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        root.setBackground(Theme.BG_CANVAS);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setOpaque(false);
        JLabel header = new JLabel("Admin Portal", SwingConstants.CENTER);
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.ADMIN_PRIMARY);
        JLabel sub = new JLabel("Sign in to manage books, members, and loans", SwingConstants.CENTER);
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_SECONDARY);
        headerPanel.add(header, BorderLayout.CENTER);
        headerPanel.add(sub, BorderLayout.SOUTH);
        root.add(headerPanel, BorderLayout.NORTH);

        // Surface Card
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(
                new BorderLayout(0, 16), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        card.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(Theme.FONT_BODY_BOLD);
        form.add(userLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(Theme.FONT_BODY_BOLD);
        form.add(passLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        form.add(passwordField, gbc);

        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(Theme.FONT_CAPTION);
        hint.setForeground(Theme.TEXT_MUTED);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 0, 4);
        form.add(hint, gbc);

        card.add(form, BorderLayout.CENTER);

        ModernComponents.RoundedButton loginBtn =
                ModernComponents.primaryButton("Sign In", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        loginBtn.addActionListener(e -> handleLogin());

        ModernComponents.RoundedButton backBtn = ModernComponents.secondaryButton("← Back to Roles");
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionFrame().setVisible(true));
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(backBtn);
        btnPanel.add(loginBtn);
        card.add(btnPanel, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        JLabel dbHint = new JLabel("Database: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        dbHint.setFont(Theme.FONT_CAPTION);
        dbHint.setForeground(Theme.TEXT_MUTED);
        root.add(dbHint, BorderLayout.SOUTH);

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
