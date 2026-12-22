package com.library.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable modern Swing components with subtle rounded corners, clean borders, and consistent hover/focus states.
 */
public final class ModernComponents {
    private ModernComponents() {}

    /**
     * Panel with subtle rounded corners and optional 1px hairline border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color borderColor;
        private Color fillColor;

        public RoundedPanel(LayoutManager layout, int radius, Color fillColor, Color borderColor) {
            super(layout);
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this(new BorderLayout(), radius, fillColor, borderColor);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Moderately rounded button with smooth hover and pressed color states.
     */
    public static class RoundedButton extends JButton {
        private final int radius;
        private Color normalBg;
        private Color hoverBg;
        private Color borderCol;
        private boolean hovered = false;
        private boolean pressed = false;

        public RoundedButton(String text, Color bg, Color hoverBg, Color fg, Color borderCol) {
            this(text, Theme.RADIUS_SM, bg, hoverBg, fg, borderCol);
        }

        public RoundedButton(String text, int radius, Color bg, Color hoverBg, Color fg, Color borderCol) {
            super(text);
            this.radius = radius;
            this.normalBg = bg;
            this.hoverBg = hoverBg;
            this.borderCol = borderCol;

            setForeground(fg);
            setFont(Theme.FONT_BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 14, 7, 14));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        public void updateColors(Color bg, Color hoverBg, Color fg, Color borderCol) {
            this.normalBg = bg;
            this.hoverBg = hoverBg;
            this.borderCol = borderCol;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = normalBg;
            if (!isEnabled()) {
                fill = Theme.BG_SUBTLE;
            } else if (pressed) {
                fill = hoverBg.darker();
            } else if (hovered) {
                fill = hoverBg;
            }

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            if (borderCol != null) {
                g2.setColor(borderCol);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundedButton primaryButton(String text, Color accent, Color hoverAccent) {
        return new RoundedButton(text, accent, hoverAccent, Color.WHITE, null);
    }

    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, Theme.BG_SURFACE, Theme.BG_SUBTLE, Theme.TEXT_PRIMARY, Theme.BORDER_MED);
    }

    public static RoundedButton dangerButton(String text) {
        return new RoundedButton(text, Theme.DANGER_BG, new Color(254, 202, 202), Theme.DANGER, new Color(252, 165, 165));
    }

    public static RoundedButton headerOutlineButton(String text) {
        return new RoundedButton(text, new Color(255, 255, 255, 28), new Color(255, 255, 255, 52),
                Color.WHITE, new Color(255, 255, 255, 90));
    }

    /**
     * Rounded border for inputs with focus state awareness.
     */
    public static class RoundedFieldBorder extends AbstractBorder {
        private final int radius;
        private Color color;

        public RoundedFieldBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 10, 6, 10);
            return insets;
        }
    }

    /**
     * Styled rounded text field with optional placeholder and focus highlight.
     */
    public static class RoundedTextField extends JTextField {
        private String placeholder;
        private final RoundedFieldBorder fieldBorder;

        public RoundedTextField(int columns, String placeholder, Color focusColor) {
            super(columns);
            this.placeholder = placeholder;
            this.fieldBorder = new RoundedFieldBorder(Theme.RADIUS_SM, Theme.BORDER_MED);
            setOpaque(false);
            setFont(Theme.FONT_BODY);
            setForeground(Theme.TEXT_PRIMARY);
            setBorder(fieldBorder);

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    fieldBorder.setColor(focusColor);
                    repaint();
                }
                @Override public void focusLost(FocusEvent e) {
                    fieldBorder.setColor(Theme.BORDER_MED);
                    repaint();
                }
            });
        }

        public RoundedTextField(int columns) {
            this(columns, null, Theme.ADMIN_PRIMARY);
        }

        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEditable() ? Theme.BG_SURFACE : Theme.BG_SUBTLE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS_SM, Theme.RADIUS_SM);
            g2.dispose();
            super.paintComponent(g);

            if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !isFocusOwner()) {
                Graphics2D gph = (Graphics2D) g.create();
                gph.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gph.setColor(Theme.TEXT_MUTED);
                gph.setFont(Theme.FONT_BODY);
                FontMetrics fm = gph.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gph.drawString(placeholder, 11, y);
                gph.dispose();
            }
        }
    }

    /**
     * Styled rounded password field with focus highlight.
     */
    public static class RoundedPasswordField extends JPasswordField {
        private final RoundedFieldBorder fieldBorder;

        public RoundedPasswordField(int columns, Color focusColor) {
            super(columns);
            this.fieldBorder = new RoundedFieldBorder(Theme.RADIUS_SM, Theme.BORDER_MED);
            setOpaque(false);
            setFont(Theme.FONT_BODY);
            setForeground(Theme.TEXT_PRIMARY);
            setBorder(fieldBorder);

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    fieldBorder.setColor(focusColor);
                    repaint();
                }
                @Override public void focusLost(FocusEvent e) {
                    fieldBorder.setColor(Theme.BORDER_MED);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.BG_SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS_SM, Theme.RADIUS_SM);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(Theme.FONT_BODY);
        combo.setBackground(Theme.BG_SURFACE);
        combo.setForeground(Theme.TEXT_PRIMARY);
        combo.setBorder(new RoundedFieldBorder(Theme.RADIUS_SM, Theme.BORDER_MED));
    }

    public static JLabel createBadge(String text, Color fg, Color bg) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS_SM, Theme.RADIUS_SM);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(Theme.FONT_CAPTION);
        badge.setForeground(fg);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));
        return badge;
    }

    public static RoundedPanel createSectionCard(String titleText) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(8, 8), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        if (titleText != null && !titleText.isBlank()) {
            JLabel title = new JLabel(titleText);
            title.setFont(Theme.FONT_H3);
            title.setForeground(Theme.TEXT_PRIMARY);
            title.setBorder(new EmptyBorder(0, 0, 4, 0));
            card.add(title, BorderLayout.NORTH);
        }
        return card;
    }

    public static void styleTable(JTable table, Color selectionBg) {
        table.setRowHeight(34);
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setBackground(Theme.BG_SURFACE);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(selectionBg);
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.BG_SUBTLE);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setFont(Theme.FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_LIGHT));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Theme.BG_SURFACE : new Color(250, 251, 253));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane wrapScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1));
        sp.getViewport().setBackground(Theme.BG_SURFACE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /**
     * Clean modern tabbed pane with subtle rounded pill highlight on the selected tab.
     */
    public static void styleTabbedPane(JTabbedPane tabs, Color activeColor, Color activeBg) {
        tabs.setFont(Theme.FONT_BODY_BOLD);
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(6, 4, 8, 4);
                tabInsets = new Insets(7, 14, 7, 14);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(4, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                if (!isSelected) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(activeBg);
                g2.fillRoundRect(x + 2, y + 2, w - 4, h - 4, Theme.RADIUS_SM, Theme.RADIUS_SM);
                g2.setColor(activeColor);
                g2.fillRoundRect(x + 10, y + h - 4, w - 20, 3, 3, 3);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                // No heavy box borders around tabs
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BORDER_LIGHT);
                int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
                g2.drawLine(0, y, tabPane.getWidth(), y);
                g2.dispose();
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect,
                                               boolean isSelected) {
                // Remove dotted focus outline
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                g.setFont(font);
                g.setColor(isSelected ? activeColor : Theme.TEXT_SECONDARY);
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }
        });
    }
}
