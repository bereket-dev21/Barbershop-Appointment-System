
package com.barbershop.repository;

import com.barbershop.AppointmentNotification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository
        extends JpaRepository<AppointmentNotification, Long> {

    // Get all notifications belonging to a customer
    List<AppointmentNotification>
    findByUserIdOrderByCreatedAtDesc(Long userId);

    // Get unread notifications belonging to a customer
    List<AppointmentNotification>
    findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);

    // Find a notification only if it belongs to the specified customer
    Optional<AppointmentNotification>
    findByIdAndUserId(Long id, Long userId);

    // Count unread notifications
    long countByUserIdAndReadFalse(Long userId);
}
