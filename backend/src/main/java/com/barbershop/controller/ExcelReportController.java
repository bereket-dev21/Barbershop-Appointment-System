
package com.barbershop.controller;

import com.barbershop.dto.AppointmentReportResponse;
import com.barbershop.service.AppointmentReportService;
import com.barbershop.service.ExcelReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ExcelReportController {

    private final AppointmentReportService reportService;
    private final ExcelReportService excelReportService;

    public ExcelReportController(
            AppointmentReportService reportService,
            ExcelReportService excelReportService) {

        this.reportService = reportService;
        this.excelReportService = excelReportService;
    }

    @GetMapping("/appointments/excel")
    public ResponseEntity<byte[]> downloadAppointmentExcel(
            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        AppointmentReportResponse report =
                reportService.generateReport(startDate, endDate);

        byte[] excel =
                excelReportService.generateAppointmentReport(report);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=appointment-report.xlsx"
                )
                .body(excel);
    }
}
