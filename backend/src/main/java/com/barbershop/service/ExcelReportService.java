
package com.barbershop.service;

import com.barbershop.dto.AppointmentReportResponse;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
public class ExcelReportService {

    public byte[] generateAppointmentReport(
            AppointmentReportResponse report) {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Appointment Report");

            // Create title style
            CellStyle titleStyle = workbook.createCellStyle();

            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);

            titleStyle.setFont(titleFont);

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);

            headerStyle.setFont(headerFont);

            // Report title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);

            titleCell.setCellValue(
                    "BARBERSHOP APPOINTMENT REPORT"
            );

            titleCell.setCellStyle(titleStyle);

            // Reporting period
            Row periodRow = sheet.createRow(2);

            periodRow.createCell(0).setCellValue(
                    "Reporting Period"
            );

            periodRow.createCell(1).setCellValue(
                    report.getStartDate()
                            + " to "
                            + report.getEndDate()
            );

            // Table headers
            Row headerRow = sheet.createRow(4);

            Cell descriptionHeader = headerRow.createCell(0);
            descriptionHeader.setCellValue("Description");
            descriptionHeader.setCellStyle(headerStyle);

            Cell valueHeader = headerRow.createCell(1);
            valueHeader.setCellValue("Value");
            valueHeader.setCellStyle(headerStyle);

            // Report data
            addRow(sheet, 5, "Total Appointments",
                    report.getTotalAppointments());

            addRow(sheet, 6, "Pending Appointments",
                    report.getPendingAppointments());

            addRow(sheet, 7, "Confirmed Appointments",
                    report.getConfirmedAppointments());

            addRow(sheet, 8, "Completed Appointments",
                    report.getCompletedAppointments());

            addRow(sheet, 9, "Cancelled Appointments",
                    report.getCancelledAppointments());

            addRow(sheet, 10, "No-Show Appointments",
                    report.getNoShowAppointments());

            Row incomeRow = sheet.createRow(11);

            incomeRow.createCell(0).setCellValue(
                    "Total Recorded Income (ETB)"
            );

            incomeRow.createCell(1).setCellValue(
                    report.getTotalIncome().doubleValue()
            );

            // Automatically adjust column widths
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            // Write Excel file
            workbook.write(output);

            return output.toByteArray();

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Failed to generate Excel report",
                    exception
            );
        }
    }

    private void addRow(
            Sheet sheet,
            int rowNumber,
            String description,
            long value) {

        Row row = sheet.createRow(rowNumber);

        row.createCell(0).setCellValue(description);
        row.createCell(1).setCellValue(value);
    }
}
