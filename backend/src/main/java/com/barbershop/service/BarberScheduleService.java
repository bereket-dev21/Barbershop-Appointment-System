package com.barbershop.service;

import com.barbershop.Barber;
import com.barbershop.BarberSchedule;
import com.barbershop.dto.BarberScheduleRequest;
import com.barbershop.repository.BarberRepository;
import com.barbershop.repository.BarberScheduleRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Component
@Transactional
public class BarberScheduleService {

    private final BarberScheduleRepository scheduleRepository;
    private final BarberRepository barberRepository;

    public BarberScheduleService(
            BarberScheduleRepository scheduleRepository,
            BarberRepository barberRepository) {
        this.scheduleRepository = scheduleRepository;
        this.barberRepository = barberRepository;
    }

    @Transactional(readOnly = true)
    public List<BarberSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<BarberSchedule> getSchedulesByBarber(Long barberId) {
        if (!barberRepository.existsById(barberId)) {
            throw new IllegalArgumentException("Barber not found");
        }

        return scheduleRepository.findByBarberId(barberId);
    }

    @Transactional(readOnly = true)
    public List<BarberSchedule> getActiveSchedulesByBarber(Long barberId) {
        if (!barberRepository.existsById(barberId)) {
            throw new IllegalArgumentException("Barber not found");
        }

        return scheduleRepository.findByBarberIdAndActiveTrue(barberId);
    }

    @Transactional(readOnly = true)
    public BarberSchedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Schedule not found"));
    }

    public BarberSchedule createSchedule(BarberScheduleRequest request) {
        validateSchedule(request);

        Barber barber = barberRepository.findById(request.getBarberId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Barber not found"));

        if (!barber.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot create a schedule for an inactive barber");
        }

        if (scheduleRepository.existsByBarberIdAndDayOfWeek(
                request.getBarberId(), request.getDayOfWeek())) {
            throw new IllegalArgumentException(
                    "This barber already has a schedule for this day");
        }

        BarberSchedule schedule = new BarberSchedule();
        schedule.setBarber(barber);
        applyRequest(schedule, request);
        schedule.setActive(true);

        return scheduleRepository.save(schedule);
    }

    public BarberSchedule updateSchedule(
            Long id, BarberScheduleRequest request) {

        validateSchedule(request);

        BarberSchedule schedule = getScheduleById(id);

        Barber barber = barberRepository.findById(request.getBarberId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Barber not found"));

        if (!barber.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot assign a schedule to an inactive barber");
        }

        var existingSchedule = scheduleRepository.findByBarberIdAndDayOfWeek(
                request.getBarberId(), request.getDayOfWeek());

        if (existingSchedule.isPresent()
                && !existingSchedule.get().getId().equals(id)) {
            throw new IllegalArgumentException(
                    "This barber already has a schedule for this day");
        }

        schedule.setBarber(barber);
        applyRequest(schedule, request);

        return scheduleRepository.save(schedule);
    }

    public void deactivateSchedule(Long id) {
        BarberSchedule schedule = getScheduleById(id);
        schedule.setActive(false);
        scheduleRepository.save(schedule);
    }

    private void applyRequest(
            BarberSchedule schedule, BarberScheduleRequest request) {

        schedule.setDayOfWeek(request.getDayOfWeek());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setBreakStartTime(request.getBreakStartTime());
        schedule.setBreakEndTime(request.getBreakEndTime());
    }

    private void validateSchedule(BarberScheduleRequest request) {

        if (request.getStartTime() == null
                || request.getEndTime() == null
                || request.getDayOfWeek() == null
                || request.getBarberId() == null) {
            throw new IllegalArgumentException(
                    "Barber, day, start time and end time are required");
        }

        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        LocalTime breakStart = request.getBreakStartTime();
        LocalTime breakEnd = request.getBreakEndTime();

        if ((breakStart == null) != (breakEnd == null)) {
            throw new IllegalArgumentException(
                    "Both break start and break end times must be provided");
        }

        if (breakStart != null) {

            if (!breakStart.isBefore(breakEnd)) {
                throw new IllegalArgumentException(
                        "Break end time must be after break start time");
            }

            if (breakStart.isBefore(request.getStartTime())
                    || breakEnd.isAfter(request.getEndTime())) {
                throw new IllegalArgumentException(
                        "Break times must be within working hours");
            }
        }
    }
}