package com.library.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Manages the Excel (.xlsx) workbook used as the application's database.
 * Automatically initializes the workbook and sample seed data on first run.
 */
public final class ExcelDatabase {
    public static final String DB_FILE_PATH = "data" + File.separator + "library_data.xlsx";

    public static final String SHEET_ADMINS = "Admins";
    public static final String SHEET_BOOKS = "Books";
    public static final String SHEET_STUDENTS = "Students";
    public static final String SHEET_ISSUES = "Issues";
    public static final String SHEET_UPVOTES = "Upvotes";

    private static final Object LOCK = new Object();

    private ExcelDatabase() {}

    public static void initializeIfNeeded() {
        synchronized (LOCK) {
            Path dbPath = Paths.get(DB_FILE_PATH);
            if (Files.exists(dbPath)) {
                ensureStudentPasswordColumn(dbPath);
                ensureUpvotesSheet(dbPath);
                return;
            }
            try {
                if (dbPath.getParent() != null) {
                    Files.createDirectories(dbPath.getParent());
                }
                try (Workbook workbook = new XSSFWorkbook()) {
                    createSeedWorkbook(workbook);
                    try (FileOutputStream fos = new FileOutputStream(dbPath.toFile())) {
                        workbook.write(fos);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to initialize Excel database at " + DB_FILE_PATH, e);
            }
        }
    }

    private static void ensureStudentPasswordColumn(Path dbPath) {
        try (FileInputStream fis = new FileInputStream(dbPath.toFile());
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet students = wb.getSheet(SHEET_STUDENTS);
            if (students == null) return;
            Row header = students.getRow(0);
            if (header == null) return;
            if (!"password".equalsIgnoreCase(getStringCell(header, 6))) {
                Cell hCell = header.createCell(6);
                hCell.setCellValue("password");
                hCell.setCellStyle(header.getCell(0).getCellStyle());
                for (int i = 1; i <= students.getLastRowNum(); i++) {
                    Row row = students.getRow(i);
                    if (row != null && getIntCell(row, 0) > 0 && getStringCell(row, 6).isEmpty()) {
                        row.createCell(6).setCellValue("student123");
                    }
                }
                students.autoSizeColumn(6);
                try (FileOutputStream fos = new FileOutputStream(dbPath.toFile())) {
                    wb.write(fos);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to migrate Students sheet schema", e);
        }
    }

    private static void ensureUpvotesSheet(Path dbPath) {
        try (FileInputStream fis = new FileInputStream(dbPath.toFile());
             Workbook wb = new XSSFWorkbook(fis)) {
            if (wb.getSheet(SHEET_UPVOTES) != null) return;
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Sheet upvotes = wb.createSheet(SHEET_UPVOTES);
            createHeader(upvotes, headerStyle, "id", "book_id", "user_key", "created_at");
            for (int c = 0; c < 4; c++) {
                upvotes.autoSizeColumn(c);
            }
            try (FileOutputStream fos = new FileOutputStream(dbPath.toFile())) {
                wb.write(fos);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to migrate Upvotes sheet schema", e);
        }
    }

    public static Workbook openWorkbook() throws IOException {
        initializeIfNeeded();
        synchronized (LOCK) {
            try (FileInputStream fis = new FileInputStream(DB_FILE_PATH)) {
                return new XSSFWorkbook(fis);
            }
        }
    }

    public static void saveWorkbook(Workbook workbook) throws IOException {
        synchronized (LOCK) {
            Path dbPath = Paths.get(DB_FILE_PATH);
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
            try (FileOutputStream fos = new FileOutputStream(dbPath.toFile())) {
                workbook.write(fos);
            }
        }
    }

    public static int getNextId(Sheet sheet) {
        int maxId = 0;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            int id = getIntCell(row, 0);
            if (id > maxId) {
                maxId = id;
            }
        }
        return maxId + 1;
    }

    public static String getStringCell(Row row, int col) {
        if (row == null) return "";
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    LocalDate d = cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    yield d.toString();
                }
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    public static int getIntCell(Row row, int col) {
        if (row == null) return 0;
        Cell cell = row.getCell(col);
        if (cell == null) return 0;
        return switch (cell.getCellType()) {
            case NUMERIC -> (int) Math.round(cell.getNumericCellValue());
            case STRING -> {
                String s = cell.getStringCellValue().trim();
                yield s.isEmpty() ? 0 : (int) Double.parseDouble(s);
            }
            default -> 0;
        };
    }

    public static double getDoubleCell(Row row, int col) {
        if (row == null) return 0.0;
        Cell cell = row.getCell(col);
        if (cell == null) return 0.0;
        return switch (cell.getCellType()) {
            case NUMERIC -> cell.getNumericCellValue();
            case STRING -> {
                String s = cell.getStringCellValue().trim();
                yield s.isEmpty() ? 0.0 : Double.parseDouble(s);
            }
            default -> 0.0;
        };
    }

    public static boolean getBooleanCell(Row row, int col) {
        if (row == null) return false;
        Cell cell = row.getCell(col);
        if (cell == null) return false;
        return switch (cell.getCellType()) {
            case BOOLEAN -> cell.getBooleanCellValue();
            case STRING -> Boolean.parseBoolean(cell.getStringCellValue().trim());
            case NUMERIC -> cell.getNumericCellValue() != 0;
            default -> false;
        };
    }

    public static LocalDate getDateCell(Row row, int col) {
        if (row == null) return null;
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String text = getStringCell(row, col);
        if (text.isEmpty()) {
            return null;
        }
        return LocalDate.parse(text);
    }

    private static void createSeedWorkbook(Workbook wb) {
        CellStyle headerStyle = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 1. Admins sheet
        Sheet admins = wb.createSheet(SHEET_ADMINS);
        createHeader(admins, headerStyle, "id", "username", "password", "full_name");
        addRow(admins, 1, "admin", "admin123", "Head Librarian");

        // 2. Books sheet
        Sheet books = wb.createSheet(SHEET_BOOKS);
        createHeader(books, headerStyle, "id", "barcode", "title", "author", "category", "total_copies", "available_copies");
        addRow(books, 1, "BK1001", "Effective Java", "Joshua Bloch", "Java Programming", 5, 4);
        addRow(books, 2, "BK1002", "Head First Java", "Kathy Sierra", "Java Programming", 4, 4);
        addRow(books, 3, "BK1003", "Hands-On Machine Learning", "Aurelien Geron", "AI & ML", 4, 3);
        addRow(books, 4, "BK1004", "Pattern Recognition and Machine Learning", "Christopher Bishop", "AI & ML", 3, 3);
        addRow(books, 5, "BK1005", "Deep Learning", "Ian Goodfellow", "AI & ML", 3, 2);
        addRow(books, 6, "BK1006", "Introduction to Algorithms", "Thomas H. Cormen", "Algorithms", 5, 5);
        addRow(books, 7, "BK1007", "Database System Concepts", "Abraham Silberschatz", "Database Systems", 4, 3);
        addRow(books, 8, "BK1008", "Clean Code", "Robert C. Martin", "Software Engineering", 4, 4);
        addRow(books, 9, "BK1009", "Artificial Intelligence: A Modern Approach", "Stuart Russell", "AI & ML", 3, 3);
        addRow(books, 10, "BK1010", "Java: The Complete Reference", "Herbert Schildt", "Java Programming", 6, 6);

        // 3. Students sheet
        Sheet students = wb.createSheet(SHEET_STUDENTS);
        createHeader(students, headerStyle, "id", "usn", "name", "department", "email", "phone", "password");
        addRow(students, 1, "1DT25CI097", "Shreyas Adithyanjan", "CSE-AIML", "shreyas@dsatm.edu", "9876543210", "student123");
        addRow(students, 2, "1DT25CI080", "Puneeth Raj B L", "CSE-AIML", "puneeth@dsatm.edu", "9876543211", "student123");
        addRow(students, 3, "1DT25CI116", "Vinay C", "CSE-AIML", "vinay@dsatm.edu", "9876543212", "student123");
        addRow(students, 4, "1DT25CS045", "Ananya Sharma", "CSE", "ananya@dsatm.edu", "9876543213", "student123");
        addRow(students, 5, "1DT25IS022", "Rohan Verma", "ISE", "rohan@dsatm.edu", "9876543214", "student123");

        // 4. Issues sheet (with past history, an overdue item, and a due-soon item)
        Sheet issues = wb.createSheet(SHEET_ISSUES);
        createHeader(issues, headerStyle, "id", "book_id", "student_id", "issue_date", "due_date", "return_date", "status", "fine_amount", "fine_paid");
        LocalDate today = LocalDate.now();
        // Returned history for Student 1 (AI & ML + Java) -> enables recommendations
        addRow(issues, 1, 3, 1, today.minusDays(40).toString(), today.minusDays(26).toString(), today.minusDays(28).toString(), "RETURNED", 0.0, true);
        addRow(issues, 2, 1, 1, today.minusDays(25).toString(), today.minusDays(11).toString(), today.minusDays(12).toString(), "RETURNED", 0.0, true);
        // Active overdue loan for Student 2 (due 5 days ago -> Rs. 25 fine)
        addRow(issues, 3, 1, 2, today.minusDays(19).toString(), today.minusDays(5).toString(), "", "ISSUED", 0.0, false);
        // Active due-soon loan for Student 3 (due tomorrow -> triggers reminder)
        addRow(issues, 4, 3, 3, today.minusDays(13).toString(), today.plusDays(1).toString(), "", "ISSUED", 0.0, false);
        // Active normal loan for Student 4
        addRow(issues, 5, 5, 4, today.minusDays(3).toString(), today.plusDays(11).toString(), "", "ISSUED", 0.0, false);
        // Active normal loan for Student 5
        addRow(issues, 6, 7, 5, today.minusDays(2).toString(), today.plusDays(12).toString(), "", "ISSUED", 0.0, false);

        // 5. Upvotes sheet
        Sheet upvotes = wb.createSheet(SHEET_UPVOTES);
        createHeader(upvotes, headerStyle, "id", "book_id", "user_key", "created_at");
        addRow(upvotes, 1, 3, "STUDENT:2", today.minusDays(1).atStartOfDay().toString());
        addRow(upvotes, 2, 3, "STUDENT:3", today.minusDays(1).atStartOfDay().toString());
        addRow(upvotes, 3, 3, "STUDENT:4", today.atStartOfDay().toString());
        addRow(upvotes, 4, 3, "STUDENT:5", today.atStartOfDay().toString());
        addRow(upvotes, 5, 1, "STUDENT:2", today.minusDays(20).atStartOfDay().toString());
        addRow(upvotes, 6, 1, "STUDENT:3", today.minusDays(18).atStartOfDay().toString());
        addRow(upvotes, 7, 1, "STUDENT:4", today.minusDays(15).atStartOfDay().toString());
        addRow(upvotes, 8, 8, "STUDENT:1", today.minusDays(2).atStartOfDay().toString());
        addRow(upvotes, 9, 8, "STUDENT:2", today.minusDays(1).atStartOfDay().toString());
        addRow(upvotes, 10, 6, "STUDENT:5", today.minusDays(30).atStartOfDay().toString());

        for (Sheet sheet : new Sheet[]{admins, books, students, issues, upvotes}) {
            int cols = sheet.getRow(0).getLastCellNum();
            for (int c = 0; c < cols; c++) {
                sheet.autoSizeColumn(c);
            }
        }
    }

    private static void createHeader(Sheet sheet, CellStyle style, String... headers) {
        Row row = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private static void addRow(Sheet sheet, Object... values) {
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            Object val = values[i];
            if (val instanceof Number num) {
                cell.setCellValue(num.doubleValue());
            } else if (val instanceof Boolean b) {
                cell.setCellValue(b);
            } else {
                cell.setCellValue(val == null ? "" : val.toString());
            }
        }
    }
}
