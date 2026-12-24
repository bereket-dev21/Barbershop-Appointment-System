
package com.barbershop.dto;

import com.barbershop.Appointment;
import com.barbershop.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class AppointmentResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long barberId;
    private String barberName;
    private Long serviceId;
    private String serviceName;
    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String customerNotes;
    private AppointmentStatus status;
    private LocalDateTime createdAt;

    public AppointmentResponse(Appointment appointment) {
        this.id = appointment.getId();

        this.customerId = appointment.getCustomer().getId();
        this.customerName = appointment.getCustomer().getFullName();

        this.barberId = appointment.getBarber().getId();
        this.barberName = appointment.getBarber().getUser().getFullName();

        this.serviceId = appointment.getService().getId();
        this.serviceName = appointment.getService().getName();

        this.appointmentDate = appointment.getAppointmentDate();
        this.startTime = appointment.getStartTime();
        this.endTime = appointment.getEndTime();
        this.customerNotes = appointment.getCustomerNotes();
        this.status = appointment.getStatus();
        this.createdAt = appointment.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Long getBarberId() {
        return barberId;
    }

    public String getBarberName() {
        return barberName;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
