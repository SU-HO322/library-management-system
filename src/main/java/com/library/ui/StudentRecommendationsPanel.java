package com.library.ui;

import com.library.dao.UpvoteDAO;
import com.library.model.Book;
import com.library.model.Student;
import com.library.service.RecommendationService;
import com.library.service.TrendingService;
import com.library.service.TrendingService.BookTrendingInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Displays personalized book recommendations as clean Book Cards for the logged-in student.
 */
public class StudentRecommendationsPanel extends JPanel {
    private final Student student;
    private final RecommendationService recommendationService;
    private final UpvoteDAO upvoteDAO;
    private final TrendingService trendingService;
    private final Runnable onUpvoteChanged;

    private final JLabel infoLabel = new JLabel();
    private final JPanel cardsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));

    public StudentRecommendationsPanel(Student student, RecommendationService recommendationService,
                                       UpvoteDAO upvoteDAO, TrendingService trendingService,
                                       Runnable onUpvoteChanged) {
        this.student = student;
        this.recommendationService = recommendationService;
        this.upvoteDAO = upvoteDAO;
        this.trendingService = trendingService;
        this.onUpvoteChanged = onUpvoteChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        ModernComponents.RoundedPanel topCard = ModernComponents.createSectionCard("Personalized Recommendations");
        infoLabel.setFont(Theme.FONT_SMALL);
        infoLabel.setForeground(Theme.TEXT_SECONDARY);
        topCard.add(infoLabel, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        cardsGrid.setBackground(Theme.BG_CANVAS);
        JScrollPane scroll = new JScrollPane(cardsGrid);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(Theme.BG_CANVAS);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        cardsGrid.removeAll();
        List<RecommendationService.RecommendedBook> recs = recommendationService.recommendForStudent(student.getId(), 10);
        Map<Integer, BookTrendingInfo> trendingMap = trendingService.getTrendingInfoMap();
        Set<Integer> upvotedIds = upvoteDAO.getUpvotedBookIdsByUser("STUDENT:" + student.getId());

        for (RecommendationService.RecommendedBook r : recs) {
            Book b = r.book();
            BookTrendingInfo info = trendingMap.get(b.getId());
            boolean hasUpvoted = upvotedIds.contains(b.getId());
            cardsGrid.add(new BookCard(b, info, null, hasUpvoted, r.reason(), () -> {
                upvoteDAO.toggleUpvote(b.getId(), "STUDENT:" + student.getId());
                if (onUpvoteChanged != null) {
                    onUpvoteChanged.run();
                } else {
                    refresh();
                }
            }));
        }

        if (recs.isEmpty()) {
            infoLabel.setText("No unread available books left to recommend right now.");
            JLabel empty = new JLabel("Check back soon as new books become available.");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(24, 12, 24, 12));
            cardsGrid.add(empty);
        } else {
            infoLabel.setText("Curated for " + student.getName()
                    + " based on your borrowing history, preferred categories, and community popularity.");
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }
}
