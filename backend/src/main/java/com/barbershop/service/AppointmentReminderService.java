
package com.barbershop.service;

import com.barbershop.Appointment;
import com.barbershop.AppointmentStatus;
import com.barbershop.repository.AppointmentRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AppointmentReminderService {

    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    public AppointmentReminderService(
            AppointmentRepository appointmentRepository,
            NotificationService notificationService) {

        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
    }

    // Check for upcoming appointments every minute
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void sendAppointmentReminders() {

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime reminderDeadline = now.plusHours(24);

        LocalDate startDate = now.toLocalDate();
        LocalDate endDate = reminderDeadline.toLocalDate();

        List<Appointment> appointments =
                appointmentRepository
                        .findByStatusAndReminderSentFalseAndAppointmentDateBetween(
                                AppointmentStatus.CONFIRMED,
                                startDate,
                                endDate
                        );

        for (Appointment appointment : appointments) {

            LocalDateTime appointmentDateTime =
                    appointment.getAppointmentDate()
                            .atTime(appointment.getStartTime());

            // Send reminders only for future appointments
            // within the next 24 hours
            if (appointmentDateTime.isAfter(now)
                    && !appointmentDateTime.isAfter(reminderDeadline)) {

                String message =
                        "Reminder: Your appointment is scheduled for "
                        + appointment.getAppointmentDate()
                        + " at "
                        + appointment.getStartTime()
                        + ".";

                notificationService.createNotification(
                        appointment.getCustomer(),
                        appointment,
                        message,
                        "APPOINTMENT_REMINDER"
                );

                // Prevent duplicate reminders
                appointment.setReminderSent(true);

                appointmentRepository.save(appointment);
            }
        }
    }
}
