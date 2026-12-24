
package com.barbershop;

import com.barbershop.repository.AppointmentRepository;
import com.barbershop.repository.BarberRepository;
import com.barbershop.repository.BarberScheduleRepository;
import com.barbershop.repository.ServiceRepository;
import com.barbershop.repository.UserRepository;
import com.barbershop.service.AppointmentService;
import com.barbershop.service.NotificationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BarberRepository barberRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private BarberScheduleRepository scheduleRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment appointment;

    @BeforeEach
    void setUp() {
        appointment = mock(Appointment.class);
        when(appointmentRepository.findById(1L))
                .thenReturn(Optional.of(appointment));
    }

    @Test
    void shouldAllowPendingToConfirmed() {

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        when(appointment.getCustomer())
                .thenReturn(mock(User.class));

        when(appointmentRepository.save(appointment))
                .thenReturn(appointment);

        Appointment result =
                appointmentService.updateAppointmentStatus(
                        1L, AppointmentStatus.CONFIRMED);

        assertNotNull(result);

        verify(appointment).setStatus(AppointmentStatus.CONFIRMED);
        verify(appointmentRepository).save(appointment);

        verify(notificationService).createNotification(
                any(User.class),
                eq(appointment),
                eq("Your appointment has been confirmed."),
                eq("APPOINTMENT_CONFIRMED")
        );

        System.out.println("PENDING TO CONFIRMED TEST PASSED");
    }

    @Test
    void shouldAllowConfirmedToCompleted() {

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.CONFIRMED);

        when(appointment.getCustomer())
                .thenReturn(mock(User.class));

        when(appointmentRepository.save(appointment))
                .thenReturn(appointment);

        Appointment result =
                appointmentService.updateAppointmentStatus(
                        1L, AppointmentStatus.COMPLETED);

        assertNotNull(result);

        verify(appointment).setStatus(AppointmentStatus.COMPLETED);
        verify(appointmentRepository).save(appointment);

        verify(notificationService).createNotification(
                any(User.class),
                eq(appointment),
                eq("Your appointment has been completed."),
                eq("APPOINTMENT_COMPLETED")
        );

        System.out.println("CONFIRMED TO COMPLETED TEST PASSED");
    }

    @Test
    void shouldRejectPendingToCompleted() {

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        1L, AppointmentStatus.COMPLETED)
        );

        verify(appointmentRepository, never()).save(any());
        verifyNoInteractions(notificationService);

        System.out.println("INVALID PENDING TO COMPLETED TEST PASSED");
    }

    @Test
    void shouldRejectCompletedToCancelled() {

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.COMPLETED);

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        1L, AppointmentStatus.CANCELLED)
        );

        verify(appointmentRepository, never()).save(any());
        verifyNoInteractions(notificationService);

        System.out.println("INVALID COMPLETED TO CANCELLED TEST PASSED");
    }

    @Test
    void shouldRejectSameStatus() {

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        1L, AppointmentStatus.PENDING)
        );

        assertEquals(
                "Appointment already has this status",
                exception.getMessage()
        );

        verify(appointmentRepository, never()).save(any());
        verifyNoInteractions(notificationService);

        System.out.println("SAME STATUS TEST PASSED");
    }
}
