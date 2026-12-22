package com.library.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Centralized design tokens (colors, typography, spacing, and radii) for the Library Management System.
 */
public final class Theme {
    private Theme() {}

    // Surfaces & Canvas
    public static final Color BG_CANVAS = new Color(245, 247, 250);
    public static final Color BG_SURFACE = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(241, 245, 249);
    public static final Color BG_HOVER = new Color(248, 250, 252);

    // Borders
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color BORDER_MED = new Color(203, 213, 225);

    // Typography Colors
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // Brand Accents
    public static final Color ADMIN_PRIMARY = new Color(30, 64, 175);
    public static final Color ADMIN_HOVER = new Color(29, 78, 216);
    public static final Color ADMIN_SOFT = new Color(239, 246, 255);

    public static final Color STUDENT_PRIMARY = new Color(15, 118, 110);
    public static final Color STUDENT_HOVER = new Color(13, 148, 136);
    public static final Color STUDENT_SOFT = new Color(240, 253, 250);

    // Semantic Colors
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color WARNING = new Color(161, 98, 7);
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 226, 226);

    // Popularity Badge Colors
    public static final Color TRENDING_FG = new Color(194, 65, 12);
    public static final Color TRENDING_BG = new Color(255, 237, 213);
    public static final Color POPULAR_FG = new Color(29, 78, 216);
    public static final Color POPULAR_BG = new Color(219, 234, 254);
    public static final Color LESS_POP_FG = new Color(71, 85, 105);
    public static final Color LESS_POP_BG = new Color(241, 245, 249);

    // Radii & Spacing
    public static final int RADIUS_SM = 8;
    public static final int RADIUS_MD = 12;
    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 16;
    public static final int SPACE_LG = 24;

    // Typography
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_H2 = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_H3 = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_CAPTION = new Font(FONT_FAMILY, Font.PLAIN, 11);

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("OptionPane.background", BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", FONT_BODY_BOLD);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("CheckBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("ToolTip.background", TEXT_PRIMARY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", FONT_SMALL);
    }
}
