package com.qa.framework.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * DATA-DRIVEN TESTING - reads a sheet from an .xlsx file into Object[][] for a TestNG @DataProvider.
 * Row 1 = headers (skipped). Every other row = one test run.
 */
public final class ExcelReader {

    private ExcelReader() { }

    public static Object[][] readSheet(String classpathFile, String sheetName) {
        try (InputStream in = ExcelReader.class.getClassLoader().getResourceAsStream(classpathFile)) {
            if (in == null) {
                throw new IllegalArgumentException("Excel file not found: " + classpathFile);
            }
            try (Workbook wb = WorkbookFactory.create(in)) {
                Sheet sheet = wb.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalArgumentException("Sheet not found: " + sheetName);
                }
                DataFormatter fmt = new DataFormatter();
                int cols = sheet.getRow(0).getLastCellNum();
                List<Object[]> rows = new ArrayList<>();
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    Object[] values = new Object[cols];
                    boolean empty = true;
                    for (int c = 0; c < cols; c++) {
                        Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        String v = fmt.formatCellValue(cell);
                        values[c] = v;
                        if (!v.isBlank()) empty = false;
                    }
                    if (!empty) rows.add(values);
                }
                return rows.toArray(new Object[0][]);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read Excel " + classpathFile, e);
        }
    }
}
