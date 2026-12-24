
package com.barbershop.controller;

import jakarta.validation.Valid;

import com.barbershop.User;
import com.barbershop.dto.CreateUserRequest;
import com.barbershop.dto.UserResponse;
import com.barbershop.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole()
        );
    }

    // Get all users (ADMIN only)
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable("id") Long id) {

        return userService.getUserById(id)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Public registration always creates CUSTOMER accounts
    @PostMapping
    public ResponseEntity<?> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        try {
            User user = buildUser(request, "CUSTOMER");

            User savedUser = userService.saveUser(user);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToResponse(savedUser));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Create BARBER login account (ADMIN only)
    @PostMapping("/barber")
    public ResponseEntity<?> createBarberUser(
            @Valid @RequestBody CreateUserRequest request) {

        try {
            User user = buildUser(request, "BARBER");

            User savedUser = userService.saveUser(user);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToResponse(savedUser));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    private User buildUser(
            CreateUserRequest request,
            String role) {

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(role);

        return user;
    }

    // Delete user by ID (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable("id") Long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
