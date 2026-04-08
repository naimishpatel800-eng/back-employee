package com.example.demo.util;

import com.example.demo.dto.AccountExcelDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.List;

public class ExcelGenerator {

    public static <T> byte[] generateExcel(List<T> data, Class<T> type, String sheetName) {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet(sheetName);

            Field[] fields = type.getDeclaredFields();

            // ✅ Create Header Row
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);

                String headerName;

                if (fields[i].isAnnotationPresent(ExcelColumn.class)) {
                    ExcelColumn annotation = fields[i].getAnnotation(ExcelColumn.class);
                    headerName = annotation.value();
                } else {
                    headerName = fields[i].getName();
                }

                headerRow.createCell(i).setCellValue(headerName);
            }

            // ✅ Create Data Rows
            int rowIndex = 1;

            for (T item : data) {
                Row row = sheet.createRow(rowIndex++);

                for (int col = 0; col < fields.length; col++) {
                    Object value = fields[col].get(item);
                    row.createCell(col)
                            .setCellValue(value != null ? value.toString() : "");
                }
            }

            // ✅ Auto-size columns
            for (int i = 0; i < fields.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel file", e);
        }
    }

   
}