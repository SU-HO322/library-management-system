package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.StudentDAO;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import com.library.service.LibraryService;
import com.library.service.RecommendationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Module 4: Book Issue and Return + Smart Barcode Scanning + Intelligent Book Recommendation.
 */
public class IssueReturnPanel extends JPanel {
    private final BookDAO bookDAO;
    private final StudentDAO studentDAO;
    private final IssueDAO issueDAO;
    private final LibraryService libraryService;
    private final RecommendationService recommendationService;
    private final Runnable onDataChanged;

    private final ModernComponents.RoundedTextField barcodeScanField =
            new ModernComponents.RoundedTextField(16, "Scan or type barcode...", Theme.ADMIN_PRIMARY);
    private final JComboBox<Book> bookCombo = new JComboBox<>();
    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private final JLabel scanStatusLabel = new JLabel("Ready to scan book barcode (USB scanner or type + Enter).");
    private final JLabel recLabel = new JLabel("Recommendations: Select a student.");

    private final DefaultTableModel issueTableModel;
    private final JTable issueTable;

    public IssueReturnPanel(BookDAO bookDAO, StudentDAO studentDAO, IssueDAO issueDAO,
                            LibraryService libraryService, RecommendationService recommendationService,
                            Runnable onDataChanged) {
        this.bookDAO = bookDAO;
        this.studentDAO = studentDAO;
        this.issueDAO = issueDAO;
        this.libraryService = libraryService;
        this.recommendationService = recommendationService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 4, 4, 4));

        // Top Panel: Smart Barcode Scanner + Issue/Return Cards
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setOpaque(false);

        ModernComponents.RoundedPanel scanCard = ModernComponents.createSectionCard("Smart Barcode Scanner");
        JPanel scanBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 4));
        scanBar.setOpaque(false);
        scanBar.add(barcodeScanField);
        ModernComponents.RoundedButton scanLookupBtn =
                ModernComponents.primaryButton("Lookup Barcode", Theme.ADMIN_PRIMARY, Theme.ADMIN_HOVER);
        ModernComponents.RoundedButton simulateScanBtn = ModernComponents.secondaryButton("Simulate Scan");
        scanLookupBtn.setFont(Theme.FONT_SMALL_BOLD);
        simulateScanBtn.setFont(Theme.FONT_SMALL_BOLD);
        scanStatusLabel.setFont(Theme.FONT_SMALL);
        scanStatusLabel.setForeground(Theme.ADMIN_PRIMARY);
        scanBar.add(scanLookupBtn);
        scanBar.add(simulateScanBtn);
        scanBar.add(scanStatusLabel);
        scanCard.add(scanBar, BorderLayout.CENTER);

        barcodeScanField.addActionListener(e -> handleBarcodeScan());
        scanLookupBtn.addActionListener(e -> handleBarcodeScan());
        simulateScanBtn.addActionListener(e -> simulateBarcodeScan());

        ModernComponents.RoundedPanel actionCard = ModernComponents.createSectionCard("Issue & Return Operations");
        ModernComponents.styleComboBox(bookCombo);
        ModernComponents.styleComboBox(studentCombo);

        JPanel actionBody = new JPanel(new BorderLayout(0, 8));
        actionBody.setOpaque(false);

        JPanel actionRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 4));
        actionRow.setOpaque(false);

        JLabel bookLbl = new JLabel("Book:");
        bookLbl.setFont(Theme.FONT_SMALL_BOLD);
        bookLbl.setForeground(Theme.TEXT_SECONDARY);

        JLabel studentLbl = new JLabel("Student:");
        studentLbl.setFont(Theme.FONT_SMALL_BOLD);
        studentLbl.setForeground(Theme.TEXT_SECONDARY);

        ModernComponents.RoundedButton issueBtn =
                ModernComponents.primaryButton("Issue Book (14 Days)", Theme.SUCCESS, new Color(22, 163, 74));
        ModernComponents.RoundedButton returnBtn =
                ModernComponents.primaryButton("Return Selected", new Color(180, 83, 9), new Color(217, 119, 6));

        actionRow.add(bookLbl);
        actionRow.add(bookCombo);
        actionRow.add(studentLbl);
        actionRow.add(studentCombo);
        actionRow.add(issueBtn);
        actionRow.add(returnBtn);

        recLabel.setFont(Theme.FONT_SMALL);
        recLabel.setForeground(Theme.TEXT_SECONDARY);
        recLabel.setBorder(new EmptyBorder(0, 4, 0, 0));

        actionBody.add(actionRow, BorderLayout.CENTER);
        actionBody.add(recLabel, BorderLayout.SOUTH);
        actionCard.add(actionBody, BorderLayout.CENTER);

        studentCombo.addActionListener(e -> updateRecommendationBanner());
        issueBtn.addActionListener(e -> issueSelectedBook());
        returnBtn.addActionListener(e -> returnSelectedRecord());

        topPanel.add(scanCard, BorderLayout.NORTH);
        topPanel.add(actionCard, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Issues Table
        issueTableModel = new DefaultTableModel(
                new Object[]{"Issue ID", "Barcode", "Book Title", "Student USN", "Student Name",
                        "Issue Date", "Due Date", "Return Date", "Status", "Fine (Rs.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        issueTable = new JTable(issueTableModel);
        ModernComponents.styleTable(issueTable, Theme.ADMIN_SOFT);
        issueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ModernComponents.RoundedPanel tableCard = ModernComponents.createSectionCard("Loan Transactions");
        tableCard.add(ModernComponents.wrapScroll(issueTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        Book prevBook = (Book) bookCombo.getSelectedItem();
        Student prevStudent = (Student) studentCombo.getSelectedItem();

        bookCombo.removeAllItems();
        List<Book> books = bookDAO.findAll();
        for (Book b : books) {
            bookCombo.addItem(b);
        }
        if (prevBook != null) {
            for (int i = 0; i < bookCombo.getItemCount(); i++) {
                if (bookCombo.getItemAt(i).getId() == prevBook.getId()) {
                    bookCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        studentCombo.removeAllItems();
        List<Student> students = studentDAO.findAll();
        for (Student s : students) {
            studentCombo.addItem(s);
        }
        if (prevStudent != null) {
            for (int i = 0; i < studentCombo.getItemCount(); i++) {
                if (studentCombo.getItemAt(i).getId() == prevStudent.getId()) {
                    studentCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        Map<Integer, Book> bookMap = books.stream().collect(Collectors.toMap(Book::getId, b -> b));
        Map<Integer, Student> studentMap = students.stream().collect(Collectors.toMap(Student::getId, s -> s));

        issueTableModel.setRowCount(0);
        for (IssueRecord r : issueDAO.findAll()) {
            Book b = bookMap.get(r.getBookId());
            Student s = studentMap.get(r.getStudentId());
            issueTableModel.addRow(new Object[]{
                    r.getId(),
                    b != null ? b.getBarcode() : "-",
                    b != null ? b.getTitle() : "Book #" + r.getBookId(),
                    s != null ? s.getUsn() : "-",
                    s != null ? s.getName() : "Student #" + r.getStudentId(),
                    r.getIssueDate(),
                    r.getDueDate(),
                    r.getReturnDate() == null ? "-" : r.getReturnDate(),
                    r.getStatus(),
                    String.format("%.2f", r.getFineAmount())
            });
        }
        updateRecommendationBanner();
    }

    private void handleBarcodeScan() {
        String code = barcodeScanField.getText().trim();
        if (code.isEmpty()) return;

        Optional<Book> found = bookDAO.findByBarcode(code);
        if (found.isEmpty()) {
            scanStatusLabel.setForeground(Theme.DANGER);
            scanStatusLabel.setText("No book found for barcode: " + code);
            return;
        }

        Book book = found.get();
        for (int i = 0; i < bookCombo.getItemCount(); i++) {
            if (bookCombo.getItemAt(i).getId() == book.getId()) {
                bookCombo.setSelectedIndex(i);
                break;
            }
        }
        scanStatusLabel.setForeground(Theme.SUCCESS);
        scanStatusLabel.setText("Scanned: " + book.getTitle() + " (Available: " + book.getAvailableCopies() + "/" + book.getTotalCopies() + ")");
        barcodeScanField.selectAll();
    }

    private void simulateBarcodeScan() {
        List<Book> books = bookDAO.findAll();
        if (books.isEmpty()) return;
        String[] choices = books.stream().map(b -> b.getBarcode() + " - " + b.getTitle()).toArray(String[]::new);
        String picked = (String) JOptionPane.showInputDialog(
                this,
                "Select a book barcode to simulate scanning:",
                "Simulate Barcode Scanner",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );
        if (picked != null) {
            String code = picked.split(" - ")[0].trim();
            barcodeScanField.setText(code);
            handleBarcodeScan();
        }
    }

    private void updateRecommendationBanner() {
        Student selected = (Student) studentCombo.getSelectedItem();
        if (selected == null) {
            recLabel.setText("Recommendations: Select a student.");
            return;
        }
        List<RecommendationService.RecommendedBook> recs = recommendationService.recommendForStudent(selected.getId(), 3);
        if (recs.isEmpty()) {
            recLabel.setText("Recommendations for " + selected.getName() + ": No additional available titles.");
        } else {
            String summary = recs.stream()
                    .map(r -> r.book().getTitle() + " [" + r.book().getBarcode() + "]")
                    .collect(Collectors.joining("  •  "));
            recLabel.setText("Recommended for " + selected.getName() + ": " + summary);
        }
    }

    private void issueSelectedBook() {
        Book book = (Book) bookCombo.getSelectedItem();
        Student student = (Student) studentCombo.getSelectedItem();
        if (book == null || student == null) {
            JOptionPane.showMessageDialog(this, "Please select both a Book and a Student.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            IssueRecord record = libraryService.issueBook(book.getId(), student.getId());
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    "Issued '" + book.getTitle() + "' to " + student.getName() + ".\nDue Date: " + record.getDueDate(),
                    "Book Issued",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Issue Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnSelectedRecord() {
        int row = issueTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an issued record from the table to return.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int issueId = Integer.parseInt(issueTableModel.getValueAt(row, 0).toString());
        try {
            IssueRecord returned = libraryService.returnBook(issueId);
            onDataChanged.run();
            String msg = "Book returned successfully.";
            if (returned.getFineAmount() > 0) {
                msg += String.format("\nOverdue Fine Calculated: Rs. %.2f", returned.getFineAmount());
            }
            JOptionPane.showMessageDialog(this, msg, "Book Returned", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Return Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
