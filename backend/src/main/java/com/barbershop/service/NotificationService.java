
package com.barbershop.service;

import com.barbershop.Appointment;
import com.barbershop.AppointmentNotification;
import com.barbershop.User;

import com.barbershop.dto.NotificationResponse;

import com.barbershop.repository.NotificationRepository;
import com.barbershop.repository.UserRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public AppointmentNotification createNotification(
            User user,
            Appointment appointment,
            String message,
            String type) {

        AppointmentNotification notification =
                new AppointmentNotification();

        notification.setUser(user);
        notification.setAppointment(appointment);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(NotificationResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyUnreadNotifications(
            String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(
                        user.getId())
                .stream()
                .map(NotificationResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        User user = getUserByEmail(email);

        return notificationRepository.countByUserIdAndReadFalse(
                user.getId());
    }

    public NotificationResponse markAsRead(
            Long notificationId,
            String email) {

        User user = getUserByEmail(email);

        AppointmentNotification notification =
                notificationRepository
                        .findByIdAndUserId(
                                notificationId,
                                user.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Notification not found"));

        notification.setRead(true);

        return new NotificationResponse(
                notificationRepository.save(notification));
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"));
    }
}
