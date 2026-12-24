
package com.barbershop.controller;

import com.barbershop.dto.AppointmentReportResponse;
import com.barbershop.service.AppointmentReportService;
import com.barbershop.service.PdfReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class PdfReportController {

    private final AppointmentReportService reportService;
    private final PdfReportService pdfReportService;

    public PdfReportController(
            AppointmentReportService reportService,
            PdfReportService pdfReportService) {

        this.reportService = reportService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/appointments/pdf")
    public ResponseEntity<byte[]> downloadAppointmentPdf(
            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        AppointmentReportResponse report =
                reportService.generateReport(startDate, endDate);

        byte[] pdf =
                pdfReportService.generateAppointmentReport(report);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=appointment-report.pdf"
                )
                .body(pdf);
    }
}
