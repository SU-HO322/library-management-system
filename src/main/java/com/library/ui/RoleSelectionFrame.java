package com.library.ui;

import com.library.util.ExcelDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Role selection landing screen allowing entry to either the Admin Portal or Student Portal.
 */
public class RoleSelectionFrame extends JFrame {

    public RoleSelectionFrame() {
        setTitle("Library Management System - Select Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(new Color(244, 247, 252));
        root.setBorder(new EmptyBorder(0, 0, 16, 0));

        // Top Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(20, 60, 115));
        banner.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Smart Desktop Library Portal  •  Select Your Role to Continue", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(205, 224, 248));
        subtitle.setBorder(new EmptyBorder(4, 0, 0, 0));

        banner.add(title, BorderLayout.CENTER);
        banner.add(subtitle, BorderLayout.SOUTH);
        root.add(banner, BorderLayout.NORTH);

        // Two Role Cards
        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        cardsRow.setOpaque(false);
        cardsRow.setBorder(new EmptyBorder(10, 28, 6, 28));

        cardsRow.add(createRoleCard(
                "Admin / Librarian",
                "Manage book inventory, student records, barcode-assisted issue & return, and overdue fines.",
                new Color(25, 95, 175),
                "Open Admin Login",
                () -> {
                    dispose();
                    SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
                }
        ));

        cardsRow.add(createRoleCard(
                "Student / Member",
                "Browse & search available books, view personalized recommendations, due dates, fines & history.",
                new Color(18, 128, 108),
                "Student Login / Register",
                () -> {
                    dispose();
                    SwingUtilities.invokeLater(() -> new StudentAuthFrame().setVisible(true));
                }
        ));

        root.add(cardsRow, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Shared Excel Database: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footer.setForeground(new Color(95, 105, 120));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createRoleCard(String heading, String description, Color accentColor, String buttonText, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(215, 224, 236), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);

        JPanel stripe = new JPanel();
        stripe.setPreferredSize(new Dimension(10, 4));
        stripe.setBackground(accentColor);
        top.add(stripe, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel(heading);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        top.add(titleLabel, BorderLayout.CENTER);

        JTextArea descArea = new JTextArea(description);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setForeground(new Color(70, 80, 95));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFocusable(false);

        JButton btn = new JButton(buttonText);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(accentColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 36));
        btn.addActionListener(e -> action.run());

        card.add(top, BorderLayout.NORTH);
        card.add(descArea, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }
}
