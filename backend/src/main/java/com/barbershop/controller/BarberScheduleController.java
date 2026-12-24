package com.barbershop.controller;

import com.barbershop.BarberSchedule;
import com.barbershop.dto.BarberScheduleRequest;
import com.barbershop.dto.BarberScheduleResponse;
import com.barbershop.service.BarberScheduleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/barber-schedules")
public class BarberScheduleController {

    private final BarberScheduleService scheduleService;

    public BarberScheduleController(
            BarberScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ResponseEntity<List<BarberScheduleResponse>> getAllSchedules() {
        List<BarberScheduleResponse> schedules =
                scheduleService.getAllSchedules()
                        .stream()
                        .map(BarberScheduleResponse::new)
                        .toList();

        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/barber/{barberId}")
    public ResponseEntity<List<BarberScheduleResponse>>
            getSchedulesByBarber(
                    @PathVariable("barberId") Long barberId) {

        List<BarberScheduleResponse> schedules =
                scheduleService.getSchedulesByBarber(barberId)
                        .stream()
                        .map(BarberScheduleResponse::new)
                        .toList();

        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/barber/{barberId}/active")
    public ResponseEntity<List<BarberScheduleResponse>>
            getActiveSchedulesByBarber(
                    @PathVariable("barberId") Long barberId) {

        List<BarberScheduleResponse> schedules =
                scheduleService.getActiveSchedulesByBarber(barberId)
                        .stream()
                        .map(BarberScheduleResponse::new)
                        .toList();

        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarberScheduleResponse> getScheduleById(
            @PathVariable("id") Long id) {

        BarberSchedule schedule = scheduleService.getScheduleById(id);

        return ResponseEntity.ok(
                new BarberScheduleResponse(schedule));
    }

    @PostMapping
    public ResponseEntity<BarberScheduleResponse> createSchedule(
            @Valid @RequestBody BarberScheduleRequest request) {

        BarberSchedule schedule =
                scheduleService.createSchedule(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BarberScheduleResponse(schedule));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BarberScheduleResponse> updateSchedule(
            @PathVariable("id") Long id,
            @Valid @RequestBody BarberScheduleRequest request) {

        BarberSchedule schedule =
                scheduleService.updateSchedule(id, request);

        return ResponseEntity.ok(
                new BarberScheduleResponse(schedule));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateSchedule(
            @PathVariable("id") Long id) {

        scheduleService.deactivateSchedule(id);

        return ResponseEntity.noContent().build();
    }
}