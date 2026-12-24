
package com.barbershop.controller;

import com.barbershop.Barber;
import com.barbershop.dto.BarberRequest;
import com.barbershop.dto.BarberResponse;
import com.barbershop.service.BarberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/barbers")
public class BarberController {

    private final BarberService barberService;

    public BarberController(BarberService barberService) {
        this.barberService = barberService;
    }

    private BarberResponse convertToResponse(Barber barber) {
        return new BarberResponse(
                barber.getId(),
                barber.getUser().getId(),
                barber.getUser().getFullName(),
                barber.getUser().getEmail(),
                barber.getUser().getPhoneNumber(),
                barber.getBio(),
                barber.getYearsExperience(),
                barber.getSpecialty(),
                barber.isActive()
        );
    }

    // View all barbers (ADMIN only)
    @GetMapping
    public List<BarberResponse> getAllBarbers() {
        return barberService.getAllBarbers()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // View my own barber profile (BARBER)
    @GetMapping("/my")
    public ResponseEntity<BarberResponse> getMyBarberProfile(
            Authentication authentication) {

        Barber barber =
                barberService.getBarberByEmail(authentication.getName());

        return ResponseEntity.ok(convertToResponse(barber));
    }

    // View active barbers (public)
    @GetMapping("/active")
    public List<BarberResponse> getActiveBarbers() {
        return barberService.getActiveBarbers()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // View one barber (public; numeric ID only)
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<BarberResponse> getBarberById(
            @PathVariable("id") Long id) {

        try {
            return ResponseEntity.ok(
                    convertToResponse(barberService.getBarberById(id))
            );
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    // Create barber profile (ADMIN only)
    @PostMapping
    public ResponseEntity<BarberResponse> createBarber(
            @Valid @RequestBody BarberRequest request) {

        Barber savedBarber = barberService.createBarber(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(savedBarber));
    }

    // Update barber profile (ADMIN only)
    @PutMapping("/{id}")
    public ResponseEntity<BarberResponse> updateBarber(
            @PathVariable("id") Long id,
            @Valid @RequestBody BarberRequest request) {

        Barber updatedBarber =
                barberService.updateBarber(id, request);

        return ResponseEntity.ok(convertToResponse(updatedBarber));
    }

    // Deactivate barber profile (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateBarber(
            @PathVariable("id") Long id) {

        barberService.deactivateBarber(id);

        return ResponseEntity.noContent().build();
    }
}
