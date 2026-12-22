package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.UpvoteDAO;
import com.library.model.Book;
import com.library.model.Student;
import com.library.service.TrendingService;
import com.library.service.TrendingService.BookTrendingInfo;
import com.library.service.TrendingService.PopularityCategory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Book catalogue browser, search, and upvoting panel for students with Cards & Table views.
 */
public class StudentBrowsePanel extends JPanel {
    private final BookDAO bookDAO;
    private final Student student;
    private final UpvoteDAO upvoteDAO;
    private final TrendingService trendingService;
    private final Runnable onUpvoteChanged;

    private final ModernComponents.RoundedTextField searchField =
            new ModernComponents.RoundedTextField(16, "Search title, author, barcode...", Theme.STUDENT_PRIMARY);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JComboBox<String> popularityFilter = new JComboBox<>(new String[]{
            "All Popularity",
            PopularityCategory.TRENDING.getLabel(),
            PopularityCategory.POPULAR.getLabel(),
            PopularityCategory.LESS_POPULAR.getLabel()
    });
    private final JComboBox<String> sortCombo = new JComboBox<>(new String[]{
            "Default", "Trending Score", "Most Upvoted", "Title A-Z"
    });
    private final JCheckBox availableOnlyCheck = new JCheckBox("Available Only", false);
    private final JLabel countLabel = new JLabel();

    private final JPanel cardsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));
    private final DefaultTableModel tableModel;
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewContainer = new JPanel(viewCards);
    private boolean cardMode = true;
    private final ModernComponents.RoundedButton toggleViewBtn = ModernComponents.secondaryButton("Table View");

    private final List<Integer> displayedBookIds = new ArrayList<>();

    public StudentBrowsePanel(BookDAO bookDAO, Student student, UpvoteDAO upvoteDAO,
                              TrendingService trendingService, Runnable onUpvoteChanged) {
        this.bookDAO = bookDAO;
        this.student = student;
        this.upvoteDAO = upvoteDAO;
        this.trendingService = trendingService;
        this.onUpvoteChanged = onUpvoteChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        // Responsive wrapping filter bar inside a subtle rounded card
        ModernComponents.RoundedPanel filterCard = ModernComponents.createSectionCard(null);
        JPanel filterBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setOpaque(false);

        ModernComponents.styleComboBox(categoryFilter);
        ModernComponents.styleComboBox(popularityFilter);
        ModernComponents.styleComboBox(sortCombo);

        availableOnlyCheck.setOpaque(false);
        availableOnlyCheck.setFont(Theme.FONT_SMALL);
        availableOnlyCheck.setForeground(Theme.TEXT_PRIMARY);

        ModernComponents.RoundedButton resetBtn = ModernComponents.secondaryButton("Reset");
        resetBtn.setFont(Theme.FONT_SMALL_BOLD);
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            popularityFilter.setSelectedIndex(0);
            sortCombo.setSelectedIndex(0);
            availableOnlyCheck.setSelected(false);
            applyFilters();
        });

        toggleViewBtn.setFont(Theme.FONT_SMALL_BOLD);
        toggleViewBtn.addActionListener(e -> {
            cardMode = !cardMode;
            viewCards.show(viewContainer, cardMode ? "CARDS" : "TABLE");
            toggleViewBtn.setText(cardMode ? "Table View" : "Card View");
        });

        countLabel.setFont(Theme.FONT_SMALL);
        countLabel.setForeground(Theme.TEXT_MUTED);

        filterBar.add(searchField);
        filterBar.add(categoryFilter);
        filterBar.add(popularityFilter);
        filterBar.add(sortCombo);
        filterBar.add(availableOnlyCheck);
        filterBar.add(resetBtn);
        filterBar.add(toggleViewBtn);
        filterBar.add(countLabel);

        filterCard.add(filterBar, BorderLayout.CENTER);
        add(filterCard, BorderLayout.NORTH);

        // Cards View
        cardsGrid.setBackground(Theme.BG_CANVAS);
        JScrollPane cardsScroll = new JScrollPane(cardsGrid);
        cardsScroll.setBorder(null);
        cardsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(18);
        cardsScroll.getViewport().setBackground(Theme.BG_CANVAS);

        // Table View
        tableModel = new DefaultTableModel(
                new Object[]{"Barcode", "Title", "Author", "Category", "Available", "Status", "Popularity", "Upvotes", "Upvote"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 8; }
        };
        JTable table = new JTable(tableModel);
        ModernComponents.styleTable(table, Theme.STUDENT_SOFT);
        new UpvoteButtonColumn(table, 8, this::handleToggleRow);

        viewContainer.setOpaque(false);
        viewContainer.add(cardsScroll, "CARDS");
        viewContainer.add(ModernComponents.wrapScroll(table), "TABLE");
        add(viewContainer, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        categoryFilter.addActionListener(e -> applyFilters());
        popularityFilter.addActionListener(e -> applyFilters());
        sortCombo.addActionListener(e -> applyFilters());
        availableOnlyCheck.addActionListener(e -> applyFilters());

        refresh();
    }

    public void refresh() {
        String selectedCat = categoryFilter.getSelectedItem() != null
                ? categoryFilter.getSelectedItem().toString()
                : "All Categories";

        Set<String> categories = new LinkedHashSet<>();
        categories.add("All Categories");
        for (Book b : bookDAO.findAll()) {
            if (!b.getCategory().isBlank()) {
                categories.add(b.getCategory());
            }
        }

        var listeners = categoryFilter.getActionListeners();
        for (var l : listeners) categoryFilter.removeActionListener(l);
        categoryFilter.removeAllItems();
        for (String c : categories) categoryFilter.addItem(c);
        categoryFilter.setSelectedItem(categories.contains(selectedCat) ? selectedCat : "All Categories");
        for (var l : listeners) categoryFilter.addActionListener(l);

        applyFilters();
    }

    private void applyFilters() {
        tableModel.setRowCount(0);
        cardsGrid.removeAll();
        displayedBookIds.clear();

        String query = searchField.getText();
        String category = categoryFilter.getSelectedItem() == null
                ? "All Categories"
                : categoryFilter.getSelectedItem().toString();
        String popFilter = popularityFilter.getSelectedItem() == null
                ? "All Popularity"
                : popularityFilter.getSelectedItem().toString();
        String sortBy = sortCombo.getSelectedItem() == null
                ? "Default"
                : sortCombo.getSelectedItem().toString();
        boolean onlyAvail = availableOnlyCheck.isSelected();

        String userKey = "STUDENT:" + student.getId();
        Set<Integer> upvotedIds = upvoteDAO.getUpvotedBookIdsByUser(userKey);
        Map<Integer, BookTrendingInfo> trendingMap = trendingService.getTrendingInfoMap();

        List<Book> matches = new ArrayList<>();
        for (Book b : bookDAO.search(query)) {
            if (!"All Categories".equals(category) && !b.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (onlyAvail && b.getAvailableCopies() <= 0) {
                continue;
            }
            BookTrendingInfo info = trendingMap.get(b.getId());
            if (!"All Popularity".equals(popFilter) && info != null
                    && !info.getCategory().getLabel().equals(popFilter)) {
                continue;
            }
            matches.add(b);
        }

        if ("Trending Score".equals(sortBy)) {
            matches.sort(Comparator.comparingDouble((Book b) -> {
                BookTrendingInfo info = trendingMap.get(b.getId());
                return info != null ? info.getTrendingScore() : 0.0;
            }).reversed());
        } else if ("Most Upvoted".equals(sortBy)) {
            matches.sort(Comparator.comparingInt((Book b) -> {
                BookTrendingInfo info = trendingMap.get(b.getId());
                return info != null ? info.getTotalUpvotes() : 0;
            }).reversed());
        } else if ("Title A-Z".equals(sortBy)) {
            matches.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
        }

        int shown = 0;
        for (Book b : matches) {
            BookTrendingInfo info = trendingMap.get(b.getId());
            String popLabel = info != null ? info.getCategory().getLabel() : PopularityCategory.LESS_POPULAR.getLabel();
            int upvotes = info != null ? info.getTotalUpvotes() : 0;
            boolean hasUpvoted = upvotedIds.contains(b.getId());
            String status = b.getAvailableCopies() > 0 ? "Available" : "Checked Out";

            displayedBookIds.add(b.getId());
            cardsGrid.add(new BookCard(b, info, null, hasUpvoted, null, () -> toggleBookUpvote(b.getId())));

            tableModel.addRow(new Object[]{
                    b.getBarcode(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategory(),
                    b.getAvailableCopies() + " / " + b.getTotalCopies(),
                    status,
                    popLabel,
                    upvotes,
                    hasUpvoted ? "▲ " + upvotes : "△ " + upvotes
            });
            shown++;
        }

        if (shown == 0) {
            JLabel empty = new JLabel("No books match your current filters.");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(24, 12, 24, 12));
            cardsGrid.add(empty);
        }

        countLabel.setText(shown + " book(s)");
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
                applyFilters();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update upvote: " + ex.getMessage(),
                    "Upvote Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
