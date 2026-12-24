package com.barbershop.dto;

public class BarberResponse {

    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String bio;
    private Integer yearsExperience;
    private String specialty;
    private boolean active;

    public BarberResponse(Long id, Long userId, String fullName,
                          String email, String phoneNumber, String bio,
                          Integer yearsExperience, String specialty,
                          boolean active) {
        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.yearsExperience = yearsExperience;
        this.specialty = specialty;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public String getSpecialty() {
        return specialty;
    }

    public boolean isActive() {
        return active;
    }
}