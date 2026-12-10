package com.library.dao;

import com.library.model.Student;
import com.library.util.ExcelDatabase;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Student CRUD backed by the Students Excel sheet.
 */
public class StudentDAO {

    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_STUDENTS);
            if (sheet == null) return students;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                int id = ExcelDatabase.getIntCell(row, 0);
                if (id <= 0) continue;
                students.add(mapRow(row));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Students sheet", e);
        }
        return students;
    }

    public Optional<Student> findById(int id) {
        return findAll().stream().filter(s -> s.getId() == id).findFirst();
    }

    public Optional<Student> findByUsn(String usn) {
        if (usn == null || usn.isBlank()) return Optional.empty();
        String target = usn.trim();
        return findAll().stream().filter(s -> s.getUsn().equalsIgnoreCase(target)).findFirst();
    }

    public Optional<Student> findByEmail(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        String target = email.trim();
        return findAll().stream().filter(s -> s.getEmail().equalsIgnoreCase(target)).findFirst();
    }

    public Optional<Student> authenticate(String usnOrEmail, String password) {
        if (usnOrEmail == null || usnOrEmail.isBlank() || password == null) {
            return Optional.empty();
        }
        String idInput = usnOrEmail.trim();
        return findAll().stream()
                .filter(s -> (s.getUsn().equalsIgnoreCase(idInput) || s.getEmail().equalsIgnoreCase(idInput))
                        && password.equals(s.getPassword()))
                .findFirst();
    }

    public Student add(Student student) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_STUDENTS);
            int nextId = ExcelDatabase.getNextId(sheet);
            student.setId(nextId);
            if (student.getPassword() == null || student.getPassword().isBlank()) {
                student.setPassword("student123");
            }

            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            writeRow(row, student);
            ExcelDatabase.saveWorkbook(wb);
            return student;
        } catch (IOException e) {
            throw new RuntimeException("Error adding student to Excel", e);
        }
    }

    public void update(Student student) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_STUDENTS);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && ExcelDatabase.getIntCell(row, 0) == student.getId()) {
                    if (student.getPassword() == null || student.getPassword().isBlank()) {
                        String existingPwd = ExcelDatabase.getStringCell(row, 6);
                        student.setPassword(existingPwd.isEmpty() ? "student123" : existingPwd);
                    }
                    writeRow(row, student);
                    ExcelDatabase.saveWorkbook(wb);
                    return;
                }
            }
            throw new IllegalArgumentException("Student ID not found: " + student.getId());
        } catch (IOException e) {
            throw new RuntimeException("Error updating student in Excel", e);
        }
    }

    public void delete(int studentId) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_STUDENTS);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && ExcelDatabase.getIntCell(row, 0) == studentId) {
                    int lastRow = sheet.getLastRowNum();
                    if (i < lastRow) {
                        sheet.shiftRows(i + 1, lastRow, -1);
                    } else {
                        sheet.removeRow(row);
                    }
                    ExcelDatabase.saveWorkbook(wb);
                    return;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error deleting student from Excel", e);
        }
    }

    private Student mapRow(Row row) {
        String pwd = ExcelDatabase.getStringCell(row, 6);
        return new Student(
                ExcelDatabase.getIntCell(row, 0),
                ExcelDatabase.getStringCell(row, 1),
                ExcelDatabase.getStringCell(row, 2),
                ExcelDatabase.getStringCell(row, 3),
                ExcelDatabase.getStringCell(row, 4),
                ExcelDatabase.getStringCell(row, 5),
                pwd.isEmpty() ? "student123" : pwd
        );
    }

    private void writeRow(Row row, Student student) {
        row.createCell(0).setCellValue(student.getId());
        row.createCell(1).setCellValue(student.getUsn());
        row.createCell(2).setCellValue(student.getName());
        row.createCell(3).setCellValue(student.getDepartment());
        row.createCell(4).setCellValue(student.getEmail());
        row.createCell(5).setCellValue(student.getPhone());
        row.createCell(6).setCellValue(student.getPassword() == null ? "student123" : student.getPassword());
    }
}
