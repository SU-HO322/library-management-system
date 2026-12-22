package com.library.ui;

import com.library.model.Book;
import com.library.service.TrendingService.BookTrendingInfo;
import com.library.service.TrendingService.PopularityCategory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Clean, modern book card with consistent cover dimensions, visual hierarchy,
 * popularity/availability badges, and an interactive upvote button.
 */
public class BookCard extends ModernComponents.RoundedPanel {

    private static final int CARD_WIDTH = 310;
    private static final int CARD_HEIGHT = 172;

    public BookCard(Book book, BookTrendingInfo trendingInfo, Integer rank,
                    boolean hasUpvoted, String extraNote, Runnable onToggleUpvote) {
        super(new BorderLayout(12, 0), Theme.RADIUS_MD, Theme.BG_SURFACE, Theme.BORDER_LIGHT);
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setMinimumSize(new Dimension(260, CARD_HEIGHT));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                setBorderColor(Theme.BORDER_MED);
                setFillColor(Theme.BG_HOVER);
            }
            @Override public void mouseExited(MouseEvent e) {
                setBorderColor(Theme.BORDER_LIGHT);
                setFillColor(Theme.BG_SURFACE);
            }
        });

        // Left: Consistent Book Cover Thumbnail (64x96)
        Color coverColor = pickCoverColor(book.getCategory());
        ModernComponents.RoundedPanel cover = new ModernComponents.RoundedPanel(
                new BorderLayout(), Theme.RADIUS_SM, coverColor, null);
        cover.setPreferredSize(new Dimension(64, 100));
        cover.setBorder(new EmptyBorder(8, 6, 8, 6));

        JLabel coverMonogram = new JLabel(getInitials(book.getTitle()), SwingConstants.CENTER);
        coverMonogram.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 18));
        coverMonogram.setForeground(Color.WHITE);

        JLabel barcodeTag = new JLabel(book.getBarcode(), SwingConstants.CENTER);
        barcodeTag.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 10));
        barcodeTag.setForeground(new Color(255, 255, 255, 210));

        cover.add(coverMonogram, BorderLayout.CENTER);
        cover.add(barcodeTag, BorderLayout.SOUTH);

        if (rank != null) {
            JLabel rankLabel = new JLabel("#" + rank, SwingConstants.CENTER);
            rankLabel.setFont(Theme.FONT_CAPTION);
            rankLabel.setForeground(new Color(255, 255, 255, 230));
            cover.add(rankLabel, BorderLayout.NORTH);
        }

        JPanel coverWrap = new JPanel(new BorderLayout());
        coverWrap.setOpaque(false);
        coverWrap.add(cover, BorderLayout.NORTH);
        add(coverWrap, BorderLayout.WEST);

        // Right: Clear Visual Hierarchy (Badges -> Title/Author -> Footer with Availability & Upvote)
        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setOpaque(false);

        // Top badges row
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgeRow.setOpaque(false);

        PopularityCategory popCat = trendingInfo != null
                ? trendingInfo.getCategory()
                : PopularityCategory.LESS_POPULAR;
        badgeRow.add(createPopularityBadge(popCat));

        boolean available = book.getAvailableCopies() > 0;
        badgeRow.add(ModernComponents.createBadge(
                available ? book.getAvailableCopies() + " avail." : "Checked out",
                available ? Theme.SUCCESS : Theme.DANGER,
                available ? Theme.SUCCESS_BG : Theme.DANGER_BG
        ));
        content.add(badgeRow, BorderLayout.NORTH);

        // Center: Title + Author + Category/Note
        JPanel meta = new JPanel();
        meta.setOpaque(false);
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(truncate(book.getTitle(), 28));
        titleLabel.setFont(Theme.FONT_H3);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setToolTipText(book.getTitle());

        JLabel authorLabel = new JLabel("by " + truncate(book.getAuthor(), 26));
        authorLabel.setFont(Theme.FONT_SMALL);
        authorLabel.setForeground(Theme.TEXT_SECONDARY);

        String sub = extraNote != null && !extraNote.isBlank()
                ? truncate(extraNote, 32)
                : book.getCategory();
        JLabel subLabel = new JLabel(sub);
        subLabel.setFont(Theme.FONT_CAPTION);
        subLabel.setForeground(Theme.TEXT_MUTED);
        if (extraNote != null) subLabel.setToolTipText(extraNote);

        meta.add(Box.createVerticalStrut(2));
        meta.add(titleLabel);
        meta.add(Box.createVerticalStrut(2));
        meta.add(authorLabel);
        meta.add(Box.createVerticalStrut(4));
        meta.add(subLabel);
        content.add(meta, BorderLayout.CENTER);

        // Bottom: Upvote count & interactive toggle button
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        int totalUpvotes = trendingInfo != null ? trendingInfo.getTotalUpvotes() : 0;
        int recent = trendingInfo != null ? trendingInfo.getRecentUpvotes() : 0;
        String statsText = recent > 0 ? totalUpvotes + " upvotes (" + recent + " recent)" : totalUpvotes + " upvotes";
        JLabel statsLabel = new JLabel(statsText);
        statsLabel.setFont(Theme.FONT_CAPTION);
        statsLabel.setForeground(Theme.TEXT_MUTED);

        if (onToggleUpvote != null) {
            String btnText = (hasUpvoted ? "▲ Upvoted " : "△ Upvote ") + totalUpvotes;
            ModernComponents.RoundedButton upvoteBtn = new ModernComponents.RoundedButton(
                    btnText,
                    Theme.RADIUS_SM,
                    hasUpvoted ? Theme.STUDENT_SOFT : Theme.BG_SUBTLE,
                    hasUpvoted ? new Color(204, 251, 241) : Theme.BORDER_LIGHT,
                    hasUpvoted ? Theme.STUDENT_PRIMARY : Theme.TEXT_PRIMARY,
                    hasUpvoted ? Theme.STUDENT_PRIMARY : Theme.BORDER_MED
            );
            upvoteBtn.setFont(Theme.FONT_SMALL_BOLD);
            upvoteBtn.setBorder(new EmptyBorder(4, 10, 4, 10));
            upvoteBtn.addActionListener(e -> onToggleUpvote.run());
            footer.add(upvoteBtn, BorderLayout.EAST);
        }
        footer.add(statsLabel, BorderLayout.WEST);

        content.add(footer, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    private static JLabel createPopularityBadge(PopularityCategory cat) {
        return switch (cat) {
            case TRENDING -> ModernComponents.createBadge(cat.getLabel(), Theme.TRENDING_FG, Theme.TRENDING_BG);
            case POPULAR -> ModernComponents.createBadge(cat.getLabel(), Theme.POPULAR_FG, Theme.POPULAR_BG);
            case LESS_POPULAR -> ModernComponents.createBadge(cat.getLabel(), Theme.LESS_POP_FG, Theme.LESS_POP_BG);
        };
    }

    private static Color pickCoverColor(String category) {
        if (category == null) return new Color(51, 65, 85);
        String c = category.toLowerCase();
        if (c.contains("java")) return new Color(30, 64, 175);
        if (c.contains("ai") || c.contains("ml")) return new Color(15, 118, 110);
        if (c.contains("algo")) return new Color(109, 40, 217);
        if (c.contains("data")) return new Color(180, 83, 9);
        if (c.contains("soft")) return new Color(190, 24, 93);
        return new Color(51, 65, 85);
    }

    private static String getInitials(String title) {
        if (title == null || title.isBlank()) return "BK";
        String[] parts = title.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }

    private static String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
