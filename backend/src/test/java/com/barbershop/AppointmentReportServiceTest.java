
package com.barbershop;

import com.barbershop.dto.AppointmentReportResponse;
import com.barbershop.repository.AppointmentRepository;
import com.barbershop.service.AppointmentReportService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentReportServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentReportService reportService;

    @Test
    void shouldGenerateAppointmentReport() {

        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 7);

        when(appointmentRepository.countByAppointmentDateBetween(
                startDate, endDate)).thenReturn(5L);

        when(appointmentRepository.countByAppointmentDateBetweenAndStatus(
                startDate, endDate, AppointmentStatus.PENDING))
                .thenReturn(1L);

        when(appointmentRepository.countByAppointmentDateBetweenAndStatus(
                startDate, endDate, AppointmentStatus.CONFIRMED))
                .thenReturn(1L);

        when(appointmentRepository.countByAppointmentDateBetweenAndStatus(
                startDate, endDate, AppointmentStatus.COMPLETED))
                .thenReturn(2L);

        when(appointmentRepository.countByAppointmentDateBetweenAndStatus(
                startDate, endDate, AppointmentStatus.CANCELLED))
                .thenReturn(1L);

        when(appointmentRepository.countByAppointmentDateBetweenAndStatus(
                startDate, endDate, AppointmentStatus.NO_SHOW))
                .thenReturn(0L);

        when(appointmentRepository.calculateIncome(
                startDate, endDate, AppointmentStatus.COMPLETED))
                .thenReturn(new BigDecimal("300.50"));

        AppointmentReportResponse report =
                reportService.generateReport(startDate, endDate);

        assertNotNull(report);
        assertEquals(5L, report.getTotalAppointments());
        assertEquals(1L, report.getPendingAppointments());
        assertEquals(1L, report.getConfirmedAppointments());
        assertEquals(2L, report.getCompletedAppointments());
        assertEquals(1L, report.getCancelledAppointments());
        assertEquals(0L, report.getNoShowAppointments());

        assertEquals(
                new BigDecimal("300.50"),
                report.getTotalIncome()
        );

        System.out.println("APPOINTMENT REPORT TEST PASSED");
    }

    @Test
    void shouldRejectInvalidDateRange() {

        LocalDate startDate = LocalDate.of(2026, 12, 7);
        LocalDate endDate = LocalDate.of(2026, 12, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.generateReport(startDate, endDate)
        );

        System.out.println("INVALID DATE RANGE TEST PASSED");
    }
}
