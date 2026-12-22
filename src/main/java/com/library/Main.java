package com.library;

import com.library.ui.RoleSelectionFrame;
import com.library.ui.Theme;
import com.library.util.ExcelDatabase;

import javax.swing.*;

/**
 * Application entry point for the Library Management System desktop app.
 */
public class Main {
    public static void main(String[] args) {
        ExcelDatabase.initializeIfNeeded();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing LookAndFeel
            }
            Theme.applyGlobalDefaults();
            new RoleSelectionFrame().setVisible(true);
        });
    }
}
