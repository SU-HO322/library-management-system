package com.library.ui;

import com.library.util.ExcelDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Role selection landing screen allowing entry to either the Admin Portal or Student Portal.
 */
public class RoleSelectionFrame extends JFrame {

    public RoleSelectionFrame() {
        setTitle("Library Management System - Select Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 460);
        setMinimumSize(new Dimension(560, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Theme.BG_CANVAS);
        root.setBorder(new EmptyBorder(0, 0, 18, 0));

        // Top Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.ADMIN_PRIMARY);
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Smart Desktop Library Portal  •  Select Your Role to Continue", SwingConstants.CENTER);
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setBorder(new EmptyBorder(6, 0, 0, 0));

        banner.add(title, BorderLayout.CENTER);
        banner.add(subtitle, BorderLayout.SOUTH);
        root.add(banner, BorderLayout.NORTH);

        // Two Role Cards (responsive grid)
        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        cardsRow.setOpaque(false);
        cardsRow.setBorder(new EmptyBorder(6, 32, 6, 32));

        cardsRow.add(createRoleCard(
                "Admin / Librarian",
                "Manage book inventory, student records, barcode-assisted issue & return, and overdue fines.",
                Theme.ADMIN_PRIMARY,
                Theme.ADMIN_HOVER,
                "Open Admin Login",
                () -> {
                    dispose();
                    SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
                }
        ));

        cardsRow.add(createRoleCard(
                "Student / Member",
                "Browse & upvote books, discover trending titles, view personalized picks, due dates & fines.",
                Theme.STUDENT_PRIMARY,
                Theme.STUDENT_HOVER,
                "Student Login / Register",
                () -> {
                    dispose();
                    SwingUtilities.invokeLater(() -> new StudentAuthFrame().setVisible(true));
                }
        ));

        root.add(cardsRow, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Database: " + ExcelDatabase.DB_FILE_PATH, SwingConstants.CENTER);
        footer.setFont(Theme.FONT_CAPTION);
        footer.setForeground(Theme.TEXT_MUTED);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createRoleCard(String heading, String description, Color accentColor,
                                  Color hoverAccent, String buttonText, Runnable action) {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(
                new BorderLayout(0, 14), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { card.setBorderColor(Theme.BORDER_MED); }
            @Override public void mouseExited(MouseEvent e) { card.setBorderColor(Theme.BORDER_LIGHT); }
        });

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        ModernComponents.RoundedPanel accentBar = new ModernComponents.RoundedPanel(
                new BorderLayout(), 4, accentColor, null);
        accentBar.setPreferredSize(new Dimension(36, 4));
        JPanel barWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barWrap.setOpaque(false);
        barWrap.add(accentBar);
        top.add(barWrap, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel(heading);
        titleLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 18));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        top.add(titleLabel, BorderLayout.CENTER);

        JTextArea descArea = new JTextArea(description);
        descArea.setFont(Theme.FONT_BODY);
        descArea.setForeground(Theme.TEXT_SECONDARY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFocusable(false);

        ModernComponents.RoundedButton btn = ModernComponents.primaryButton(buttonText, accentColor, hoverAccent);
        btn.setPreferredSize(new Dimension(180, 40));
        btn.addActionListener(e -> action.run());

        card.add(top, BorderLayout.NORTH);
        card.add(descArea, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }
}
