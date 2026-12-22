package com.library.ui;

import com.library.dao.UpvoteDAO;
import com.library.model.Book;
import com.library.model.Student;
import com.library.service.TrendingService;
import com.library.service.TrendingService.BookTrendingInfo;
import com.library.service.TrendingService.PopularityCategory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Dedicated Trending Books panel showing ranked book cards, popularity badges, and interactive upvotes.
 */
public class StudentTrendingPanel extends JPanel {
    private final Student student;
    private final UpvoteDAO upvoteDAO;
    private final TrendingService trendingService;
    private final Runnable onUpvoteChanged;

    private final JComboBox<String> categoryFilter = new JComboBox<>(new String[]{
            "All Popularity",
            PopularityCategory.TRENDING.getLabel(),
            PopularityCategory.POPULAR.getLabel(),
            PopularityCategory.LESS_POPULAR.getLabel()
    });
    private final JLabel statusLabel = new JLabel();
    private final JPanel cardsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));
    private final DefaultTableModel tableModel;
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewContainer = new JPanel(viewCards);
    private boolean cardMode = true;
    private final ModernComponents.RoundedButton toggleViewBtn = ModernComponents.secondaryButton("Table View");
    private final List<Integer> displayedBookIds = new ArrayList<>();

    public StudentTrendingPanel(Student student, UpvoteDAO upvoteDAO,
                                TrendingService trendingService, Runnable onUpvoteChanged) {
        this.student = student;
        this.upvoteDAO = upvoteDAO;
        this.trendingService = trendingService;
        this.onUpvoteChanged = onUpvoteChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        ModernComponents.RoundedPanel topCard = ModernComponents.createSectionCard(null);
        JPanel topBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        topBar.setOpaque(false);

        JLabel titleLbl = new JLabel("Trending & Popular Books");
        titleLbl.setFont(Theme.FONT_H3);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        ModernComponents.styleComboBox(categoryFilter);
        categoryFilter.addActionListener(e -> refresh());

        ModernComponents.RoundedButton refreshBtn = ModernComponents.secondaryButton("Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.addActionListener(e -> refresh());

        toggleViewBtn.setFont(Theme.FONT_SMALL_BOLD);
        toggleViewBtn.addActionListener(e -> {
            cardMode = !cardMode;
            viewCards.show(viewContainer, cardMode ? "CARDS" : "TABLE");
            toggleViewBtn.setText(cardMode ? "Table View" : "Card View");
        });

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);

        topBar.add(titleLbl);
        topBar.add(categoryFilter);
        topBar.add(refreshBtn);
        topBar.add(toggleViewBtn);
        topBar.add(statusLabel);

        topCard.add(topBar, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        // Cards View
        cardsGrid.setBackground(Theme.BG_CANVAS);
        JScrollPane cardsScroll = new JScrollPane(cardsGrid);
        cardsScroll.setBorder(null);
        cardsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(18);
        cardsScroll.getViewport().setBackground(Theme.BG_CANVAS);

        // Table View
        tableModel = new DefaultTableModel(
                new Object[]{"Rank", "Title", "Author", "Category", "Popularity", "Upvotes", "Recent (7d)", "Action"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        JTable table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.STUDENT_SOFT);
        new UpvoteButtonColumn(table, 7, this::handleToggleRow);

        viewContainer.setOpaque(false);
        viewContainer.add(cardsScroll, "CARDS");
        viewContainer.add(ModernComponents.wrapScroll(table), "TABLE");
        add(viewContainer, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        cardsGrid.removeAll();
        displayedBookIds.clear();

        String selected = categoryFilter.getSelectedItem() != null
                ? categoryFilter.getSelectedItem().toString()
                : "All Popularity";

        String userKey = "STUDENT:" + student.getId();
        Set<Integer> upvotedIds = upvoteDAO.getUpvotedBookIdsByUser(userKey);
        List<BookTrendingInfo> ranked = trendingService.getRankedBooks();

        int rank = 1;
        for (BookTrendingInfo info : ranked) {
            if (!"All Popularity".equals(selected) && !info.getCategory().getLabel().equals(selected)) {
                rank++;
                continue;
            }
            Book b = info.getBook();
            boolean hasUpvoted = upvotedIds.contains(b.getId());
            displayedBookIds.add(b.getId());

            cardsGrid.add(new BookCard(b, info, rank, hasUpvoted, null, () -> toggleBookUpvote(b.getId())));

            tableModel.addRow(new Object[]{
                    "#" + rank,
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategory(),
                    info.getCategory().getLabel(),
                    info.getTotalUpvotes(),
                    info.getRecentUpvotes(),
                    hasUpvoted ? "▲ " + info.getTotalUpvotes() : "△ " + info.getTotalUpvotes()
            });
            rank++;
        }

        if (displayedBookIds.isEmpty()) {
            JLabel empty = new JLabel("No books in this popularity category yet.");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(24, 12, 24, 12));
            cardsGrid.add(empty);
        }

        statusLabel.setText(displayedBookIds.size() + " book(s)");
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private void handleToggleRow(int row) {
        if (row < 0 || row >= displayedBookIds.size()) return;
        toggleBookUpvote(displayedBookIds.get(row));
    }

    private void toggleBookUpvote(int bookId) {
        String userKey = "STUDENT:" + student.getId();
        try {
            upvoteDAO.toggleUpvote(bookId, userKey);
            if (onUpvoteChanged != null) {
                onUpvoteChanged.run();
            } else {
                refresh();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update upvote: " + ex.getMessage(),
                    "Upvote Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
