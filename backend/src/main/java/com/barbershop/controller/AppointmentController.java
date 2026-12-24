
package com.barbershop.controller;

import com.barbershop.Appointment;
import com.barbershop.AppointmentStatus;
import com.barbershop.dto.AppointmentRequest;
import com.barbershop.dto.AppointmentResponse;
import com.barbershop.dto.BarberAvailabilityResponse;
import com.barbershop.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Create appointment (CUSTOMER)
    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.createAppointment(
                        request,
                        authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AppointmentResponse(appointment));
    }

    // Check which barbers are available at a selected date and time
    @GetMapping("/availability")
    public ResponseEntity<List<BarberAvailabilityResponse>>
            checkBarberAvailability(

            @RequestParam("serviceId") Long serviceId,

            @RequestParam("appointmentDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate appointmentDate,

            @RequestParam("startTime")
            @DateTimeFormat(pattern = "HH:mm")
            LocalTime startTime) {

        List<BarberAvailabilityResponse> availability =
                appointmentService.checkBarberAvailability(
                        serviceId,
                        appointmentDate,
                        startTime);

        return ResponseEntity.ok(availability);
    }

    // Get all appointments (ADMIN)
    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {

        List<AppointmentResponse> appointments =
                appointmentService.getAllAppointments()
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Search and filter appointments (ADMIN)
    @GetMapping("/search")
    public ResponseEntity<List<AppointmentResponse>> searchAppointments(
            @RequestParam(name = "customerId", required = false)
            Long customerId,

            @RequestParam(name = "barberId", required = false)
            Long barberId,

            @RequestParam(name = "appointmentDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate appointmentDate,

            @RequestParam(name = "status", required = false)
            AppointmentStatus status) {

        List<AppointmentResponse> appointments =
                appointmentService.searchAppointments(
                        customerId,
                        barberId,
                        appointmentDate,
                        status)
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Get appointments belonging to the logged-in customer
    @GetMapping("/my")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            Authentication authentication) {

        List<AppointmentResponse> appointments =
                appointmentService.getMyAppointments(
                        authentication.getName())
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Get appointments belonging to the logged-in barber
    @GetMapping("/barber/my")
    public ResponseEntity<List<AppointmentResponse>> getMyBarberAppointments(
            Authentication authentication) {

        List<AppointmentResponse> appointments =
                appointmentService.getMyBarberAppointments(
                        authentication.getName())
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Cancel the logged-in customer's own pending appointment
    @PutMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelMyAppointment(
            @PathVariable("id") Long id,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.cancelMyAppointment(
                        id,
                        authentication.getName());

        return ResponseEntity.ok(
                new AppointmentResponse(appointment));
    }

    // Get appointments belonging to a customer by ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AppointmentResponse>> getCustomerAppointments(
            @PathVariable("customerId") Long customerId) {

        List<AppointmentResponse> appointments =
                appointmentService.getCustomerAppointments(customerId)
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Get appointments belonging to a barber by ID
    @GetMapping("/barber/{barberId}")
    public ResponseEntity<List<AppointmentResponse>> getBarberAppointments(
            @PathVariable("barberId") Long barberId) {

        List<AppointmentResponse> appointments =
                appointmentService.getBarberAppointments(barberId)
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Get appointment by ID
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(
            @PathVariable("id") Long id) {

        Appointment appointment =
                appointmentService.getAppointmentById(id);

        return ResponseEntity.ok(new AppointmentResponse(appointment));
    }

    // Update appointment status (ADMIN or assigned BARBER)
    @PutMapping("/{id}/status")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") AppointmentStatus status,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .filter(authority ->
                        authority.equals("ROLE_ADMIN")
                        || authority.equals("ROLE_BARBER"))
                .findFirst()
                .orElse("");

        Appointment appointment;

        if ("ROLE_BARBER".equals(role)) {

            appointment =
                    appointmentService.updateBarberAppointmentStatus(
                            id,
                            status,
                            authentication.getName());

        } else if ("ROLE_ADMIN".equals(role)) {

            appointment =
                    appointmentService.updateAppointmentStatus(
                            id,
                            status);

        } else {
            throw new IllegalArgumentException(
                    "You are not allowed to update appointment status");
        }

        return ResponseEntity.ok(
                new AppointmentResponse(appointment));
    }
}
