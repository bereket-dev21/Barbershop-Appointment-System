package com.barbershop.dto;

import com.barbershop.BarberSchedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class BarberScheduleResponse {

    private Long id;
    private Long barberId;
    private String barberName;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalTime breakStartTime;
    private LocalTime breakEndTime;
    private boolean active;

    public BarberScheduleResponse(BarberSchedule schedule) {
        this.id = schedule.getId();
        this.barberId = schedule.getBarber().getId();
        this.barberName = schedule.getBarber().getUser().getFullName();
        this.dayOfWeek = schedule.getDayOfWeek();
        this.startTime = schedule.getStartTime();
        this.endTime = schedule.getEndTime();
        this.breakStartTime = schedule.getBreakStartTime();
        this.breakEndTime = schedule.getBreakEndTime();
        this.active = schedule.isActive();
    }

    public Long getId() {
        return id;
    }

    public Long getBarberId() {
        return barberId;
    }

    public String getBarberName() {
        return barberName;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public LocalTime getBreakStartTime() {
        return breakStartTime;
    }

    public LocalTime getBreakEndTime() {
        return breakEndTime;
    }

    public boolean isActive() {
        return active;
    }
}