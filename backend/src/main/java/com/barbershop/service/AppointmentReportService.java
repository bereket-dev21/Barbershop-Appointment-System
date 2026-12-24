
package com.barbershop.service;

import com.barbershop.AppointmentStatus;
import com.barbershop.dto.AppointmentReportResponse;
import com.barbershop.repository.AppointmentRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Transactional(readOnly = true)
public class AppointmentReportService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentReportService(
            AppointmentRepository appointmentRepository) {

        this.appointmentRepository = appointmentRepository;
    }

    public AppointmentReportResponse generateReport(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        long totalAppointments =
                appointmentRepository.countByAppointmentDateBetween(
                        startDate,
                        endDate);

        long pendingAppointments = countByStatus(
                startDate, endDate, AppointmentStatus.PENDING);

        long confirmedAppointments = countByStatus(
                startDate, endDate, AppointmentStatus.CONFIRMED);

        long completedAppointments = countByStatus(
                startDate, endDate, AppointmentStatus.COMPLETED);

        long cancelledAppointments = countByStatus(
                startDate, endDate, AppointmentStatus.CANCELLED);

        long noShowAppointments = countByStatus(
                startDate, endDate, AppointmentStatus.NO_SHOW);

        BigDecimal totalIncome =
                appointmentRepository.calculateIncome(
                        startDate,
                        endDate,
                        AppointmentStatus.COMPLETED);

        if (totalIncome == null) {
            totalIncome = BigDecimal.ZERO;
        }

        return new AppointmentReportResponse(
                startDate,
                endDate,
                totalAppointments,
                pendingAppointments,
                confirmedAppointments,
                completedAppointments,
                cancelledAppointments,
                noShowAppointments,
                totalIncome
        );
    }

    private long countByStatus(
            LocalDate startDate,
            LocalDate endDate,
            AppointmentStatus status) {

        return appointmentRepository
                .countByAppointmentDateBetweenAndStatus(
                        startDate,
                        endDate,
                        status);
    }
}
