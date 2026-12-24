
package com.barbershop.controller;

import com.barbershop.dto.AppointmentReportResponse;
import com.barbershop.service.AppointmentReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports/appointments")
public class AppointmentReportController {

    private final AppointmentReportService reportService;

    public AppointmentReportController(
            AppointmentReportService reportService) {

        this.reportService = reportService;
    }

    @GetMapping
    public ResponseEntity<AppointmentReportResponse> getAppointmentReport(
            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        AppointmentReportResponse report =
                reportService.generateReport(startDate, endDate);

        return ResponseEntity.ok(report);
    }
}
