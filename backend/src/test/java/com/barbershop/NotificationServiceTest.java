
package com.barbershop;

import com.barbershop.dto.NotificationResponse;
import com.barbershop.repository.NotificationRepository;
import com.barbershop.repository.UserRepository;
import com.barbershop.service.NotificationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User user;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        user = mock(User.class);
        appointment = mock(Appointment.class);
    }

    private void stubCustomer() {
        when(user.getId()).thenReturn(2L);
        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user));
    }

    private AppointmentNotification createNotificationMock() {
        when(appointment.getId()).thenReturn(5L);

        AppointmentNotification notification =
                mock(AppointmentNotification.class);

        when(notification.getAppointment()).thenReturn(appointment);

        return notification;
    }

    @Test
    void shouldCreateNotification() {
        when(notificationRepository.save(any(AppointmentNotification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentNotification result =
                notificationService.createNotification(
                        user,
                        appointment,
                        "Your appointment has been confirmed.",
                        "APPOINTMENT_CONFIRMED"
                );

        assertNotNull(result);
        assertEquals(
                "Your appointment has been confirmed.",
                result.getMessage()
        );
        assertEquals("APPOINTMENT_CONFIRMED", result.getType());
        assertFalse(result.isRead());

        verify(notificationRepository)
                .save(any(AppointmentNotification.class));
    }

    @Test
    void shouldReturnMyNotifications() {
        stubCustomer();

        AppointmentNotification notification = createNotificationMock();

        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(2L))
                .thenReturn(List.of(notification));

        List<NotificationResponse> result =
                notificationService.getMyNotifications(
                        "customer@example.com"
                );

        assertEquals(1, result.size());

        verify(notificationRepository)
                .findByUserIdOrderByCreatedAtDesc(2L);
    }

    @Test
    void shouldReturnUnreadNotifications() {
        stubCustomer();

        AppointmentNotification notification = createNotificationMock();

        when(notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(2L))
                .thenReturn(List.of(notification));

        List<NotificationResponse> result =
                notificationService.getMyUnreadNotifications(
                        "customer@example.com"
                );

        assertEquals(1, result.size());

        verify(notificationRepository)
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(2L);
    }

    @Test
    void shouldReturnUnreadCount() {
        stubCustomer();

        when(notificationRepository.countByUserIdAndReadFalse(2L))
                .thenReturn(3L);

        long result =
                notificationService.getUnreadCount("customer@example.com");

        assertEquals(3L, result);
    }

    @Test
    void shouldMarkNotificationAsRead() {
        stubCustomer();

        AppointmentNotification notification = createNotificationMock();

        when(notificationRepository.findByIdAndUserId(10L, 2L))
                .thenReturn(Optional.of(notification));

        when(notificationRepository.save(notification))
                .thenReturn(notification);

        NotificationResponse result =
                notificationService.markAsRead(
                        10L,
                        "customer@example.com"
                );

        assertNotNull(result);

        verify(notification).setRead(true);
        verify(notificationRepository).save(notification);
    }

    @Test
    void shouldRejectNotificationBelongingToAnotherUser() {
        stubCustomer();

        when(notificationRepository.findByIdAndUserId(10L, 2L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.markAsRead(
                        10L,
                        "customer@example.com"
                )
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnknownUser() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.getUnreadCount(
                        "unknown@example.com"
                )
        );
    }
}
