
package com.barbershop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AppointmentReportResponse {

    private LocalDate startDate;
    private LocalDate endDate;

    private long totalAppointments;
    private long pendingAppointments;
    private long confirmedAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long noShowAppointments;

    private BigDecimal totalIncome;

    public AppointmentReportResponse() {
    }

    public AppointmentReportResponse(
            LocalDate startDate,
            LocalDate endDate,
            long totalAppointments,
            long pendingAppointments,
            long confirmedAppointments,
            long completedAppointments,
            long cancelledAppointments,
            long noShowAppointments,
            BigDecimal totalIncome) {

        this.startDate = startDate;
        this.endDate = endDate;
        this.totalAppointments = totalAppointments;
        this.pendingAppointments = pendingAppointments;
        this.confirmedAppointments = confirmedAppointments;
        this.completedAppointments = completedAppointments;
        this.cancelledAppointments = cancelledAppointments;
        this.noShowAppointments = noShowAppointments;
        this.totalIncome = totalIncome;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public long getTotalAppointments() {
        return totalAppointments;
    }

    public long getPendingAppointments() {
        return pendingAppointments;
    }

    public long getConfirmedAppointments() {
        return confirmedAppointments;
    }

    public long getCompletedAppointments() {
        return completedAppointments;
    }

    public long getCancelledAppointments() {
        return cancelledAppointments;
    }

    public long getNoShowAppointments() {
        return noShowAppointments;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }
}
