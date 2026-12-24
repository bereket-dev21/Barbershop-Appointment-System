
package com.barbershop.dto;

import com.barbershop.AppointmentNotification;

import java.time.LocalDateTime;

public class NotificationResponse {

    private Long id;
    private Long appointmentId;
    private String message;
    private String type;
    private boolean read;
    private LocalDateTime createdAt;

    public NotificationResponse(AppointmentNotification notification) {
        this.id = notification.getId();
        this.appointmentId = notification.getAppointment().getId();
        this.message = notification.getMessage();
        this.type = notification.getType();
        this.read = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
