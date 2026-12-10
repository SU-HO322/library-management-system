package com.library.dao;

import com.library.model.Admin;
import com.library.util.ExcelDatabase;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.util.Optional;

/**
 * Data Access Object for Admin authentication backed by the Admins Excel sheet.
 */
public class AdminDAO {

    public Optional<Admin> authenticate(String username, String password) {
        try (Workbook wb = ExcelDatabase.openWorkbook()) {
            Sheet sheet = wb.getSheet(ExcelDatabase.SHEET_ADMINS);
            if (sheet == null) return Optional.empty();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String u = ExcelDatabase.getStringCell(row, 1);
                String p = ExcelDatabase.getStringCell(row, 2);
                if (u.equalsIgnoreCase(username.trim()) && p.equals(password)) {
                    return Optional.of(new Admin(
                            ExcelDatabase.getIntCell(row, 0),
                            u,
                            p,
                            ExcelDatabase.getStringCell(row, 3)
                    ));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Admins sheet", e);
        }
        return Optional.empty();
    }
}
