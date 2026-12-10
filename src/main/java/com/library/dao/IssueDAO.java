package com.library.dao;

import com.library.model.IssueRecord;
import com.library.util.ExcelDatabase;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Issue/Return records backed by the Issues Excel sheet.
 */
public class IssueDAO {

    public List<IssueRecord> findAll() {
        List<IssueRecord> records = new ArrayList<>();
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_ISSUES);
            if (sheet == null) return records;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                int id = ExcelDatabase.getIntCell(row, 0);
                if (id <= 0) continue;
                records.add(mapRow(row));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Issues sheet", e);
        }
        return records;
    }

    public Optional<IssueRecord> findById(int id) {
        return findAll().stream().filter(r -> r.getId() == id).findFirst();
    }

    public List<IssueRecord> findByStudentId(int studentId) {
        return findAll().stream().filter(r -> r.getStudentId() == studentId).toList();
    }

    public List<IssueRecord> findActiveIssues() {
        return findAll().stream()
                .filter(r -> IssueRecord.STATUS_ISSUED.equalsIgnoreCase(r.getStatus()))
                .toList();
    }

    public IssueRecord add(IssueRecord record) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_ISSUES);
            int nextId = ExcelDatabase.getNextId(sheet);
            record.setId(nextId);

            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            writeRow(row, record);
            ExcelDatabase.saveWorkbook(wb);
            return record;
        } catch (IOException e) {
            throw new RuntimeException("Error adding issue record to Excel", e);
        }
    }

    public void update(IssueRecord record) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_ISSUES);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && ExcelDatabase.getIntCell(row, 0) == record.getId()) {
                    writeRow(row, record);
                    ExcelDatabase.saveWorkbook(wb);
                    return;
                }
            }
            throw new IllegalArgumentException("IssueRecord ID not found: " + record.getId());
        } catch (IOException e) {
            throw new RuntimeException("Error updating issue record in Excel", e);
        }
    }

    private IssueRecord mapRow(Row row) {
        return new IssueRecord(
                ExcelDatabase.getIntCell(row, 0),
                ExcelDatabase.getIntCell(row, 1),
                ExcelDatabase.getIntCell(row, 2),
                ExcelDatabase.getDateCell(row, 3),
                ExcelDatabase.getDateCell(row, 4),
                ExcelDatabase.getDateCell(row, 5),
                ExcelDatabase.getStringCell(row, 6),
                ExcelDatabase.getDoubleCell(row, 7),
                ExcelDatabase.getBooleanCell(row, 8)
        );
    }

    private void writeRow(Row row, IssueRecord record) {
        row.createCell(0).setCellValue(record.getId());
        row.createCell(1).setCellValue(record.getBookId());
        row.createCell(2).setCellValue(record.getStudentId());
        row.createCell(3).setCellValue(record.getIssueDate() == null ? "" : record.getIssueDate().toString());
        row.createCell(4).setCellValue(record.getDueDate() == null ? "" : record.getDueDate().toString());
        row.createCell(5).setCellValue(record.getReturnDate() == null ? "" : record.getReturnDate().toString());
        row.createCell(6).setCellValue(record.getStatus());
        row.createCell(7).setCellValue(record.getFineAmount());
        row.createCell(8).setCellValue(record.isFinePaid());
    }
}
