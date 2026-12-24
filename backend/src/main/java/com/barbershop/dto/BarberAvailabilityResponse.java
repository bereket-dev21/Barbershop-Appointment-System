package com.barbershop.dto;

public class BarberAvailabilityResponse {

    private Long barberId;
    private String barberName;
    private boolean available;
    private String message;

    public BarberAvailabilityResponse() {
    }

    public BarberAvailabilityResponse(
            Long barberId,
            String barberName,
            boolean available,
            String message) {

        this.barberId = barberId;
        this.barberName = barberName;
        this.available = available;
        this.message = message;
    }

    public Long getBarberId() {
        return barberId;
    }

    public void setBarberId(Long barberId) {
        this.barberId = barberId;
    }

    public String getBarberName() {
        return barberName;
    }

    public void setBarberName(String barberName) {
        this.barberName = barberName;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}