
package com.barbershop.service;

import com.barbershop.*;
import com.barbershop.dto.AppointmentRequest;
import com.barbershop.dto.BarberAvailabilityResponse;
import com.barbershop.repository.AppointmentRepository;
import com.barbershop.repository.BarberRepository;
import com.barbershop.repository.BarberScheduleRepository;
import com.barbershop.repository.ServiceRepository;
import com.barbershop.repository.UserRepository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final BarberRepository barberRepository;
    private final ServiceRepository serviceRepository;
    private final BarberScheduleRepository scheduleRepository;
    private final NotificationService notificationService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            BarberRepository barberRepository,
            ServiceRepository serviceRepository,
            BarberScheduleRepository scheduleRepository,
            NotificationService notificationService) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.barberRepository = barberRepository;
        this.serviceRepository = serviceRepository;
        this.scheduleRepository = scheduleRepository;
        this.notificationService = notificationService;
    }

    // =====================================================
    // CHECK AVAILABILITY OF ALL ACTIVE BARBERS
    // =====================================================

    @Transactional(readOnly = true)
    public List<BarberAvailabilityResponse> checkBarberAvailability(
            Long serviceId,
            LocalDate appointmentDate,
            LocalTime startTime) {

        if (appointmentDate == null || startTime == null) {
            throw new IllegalArgumentException(
                    "Appointment date and start time are required");
        }

        if (appointmentDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Appointment date cannot be in the past");
        }

        com.barbershop.Service service =
                serviceRepository.findById(serviceId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Service not found"));

        if (!service.isActive()) {
            throw new IllegalArgumentException(
                    "Service is not active");
        }

        LocalTime endTime = startTime.plusMinutes(
                service.getDurationMinutes());

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Appointment cannot extend beyond midnight");
        }

        List<BarberAvailabilityResponse> results =
                new ArrayList<>();

        List<Barber> barbers =
                barberRepository.findByActiveTrue();

        for (Barber barber : barbers) {

            String barberName =
                    barber.getUser().getFullName();

            boolean available = true;
            String message = "Available";

            // Check barber's working schedule
            var schedule =
                    scheduleRepository.findByBarberIdAndDayOfWeek(
                            barber.getId(),
                            appointmentDate.getDayOfWeek());

            if (schedule.isEmpty()
                    || !schedule.get().isActive()) {

                available = false;
                message = "Not working on this day";

            } else {

                var workingSchedule = schedule.get();

                // Check working hours
                if (startTime.isBefore(
                            workingSchedule.getStartTime())
                        || endTime.isAfter(
                            workingSchedule.getEndTime())) {

                    available = false;
                    message = "Outside working hours";

                } else {

                    // Check break time
                    LocalTime breakStart =
                            workingSchedule.getBreakStartTime();

                    LocalTime breakEnd =
                            workingSchedule.getBreakEndTime();

                    if (breakStart != null
                            && breakEnd != null
                            && startTime.isBefore(breakEnd)
                            && endTime.isAfter(breakStart)) {

                        available = false;
                        message = "Barber is on break";
                    }
                }
            }

            // Check existing pending and confirmed bookings
            if (available) {

                boolean alreadyBooked =
                        appointmentRepository
                                .existsByBarberIdAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                                        barber.getId(),
                                        appointmentDate,
                                        List.of(
                                                AppointmentStatus.PENDING,
                                                AppointmentStatus.CONFIRMED
                                        ),
                                        endTime,
                                        startTime
                                );

                if (alreadyBooked) {
                    available = false;
                    message = "Already booked at this time";
                }
            }

            // Add barber availability result
            results.add(
                    new BarberAvailabilityResponse(
                            barber.getId(),
                            barberName,
                            available,
                            message
                    )
            );
        }

        return results;
    }

    // =====================================================
    // CREATE APPOINTMENT FOR AUTHENTICATED CUSTOMER
    // =====================================================

    public Appointment createAppointment(
            AppointmentRequest request,
            String authenticatedEmail) {

        User customer = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer account not found"));

        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new IllegalArgumentException(
                    "Only customers can book appointments");
        }

        Barber barber = barberRepository
                .findByIdWithLock(request.getBarberId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Barber not found"));

        if (!barber.isActive()) {
            throw new IllegalArgumentException(
                    "Barber is not active");
        }

        com.barbershop.Service service =
                serviceRepository.findById(request.getServiceId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Service not found"));

        if (!service.isActive()) {
            throw new IllegalArgumentException(
                    "Service is not active");
        }

        LocalDate appointmentDate =
                request.getAppointmentDate();

        LocalTime startTime =
                request.getStartTime();

        if (appointmentDate == null || startTime == null) {
            throw new IllegalArgumentException(
                    "Appointment date and time are required");
        }

        LocalTime endTime = startTime.plusMinutes(
                service.getDurationMinutes());

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Appointment cannot extend beyond midnight");
        }

        var schedule = scheduleRepository
                .findByBarberIdAndDayOfWeek(
                        barber.getId(),
                        appointmentDate.getDayOfWeek())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Barber does not work on this day"));

        if (!schedule.isActive()) {
            throw new IllegalArgumentException(
                    "Barber is not available on this day");
        }

        if (startTime.isBefore(schedule.getStartTime())
                || endTime.isAfter(schedule.getEndTime())) {

            throw new IllegalArgumentException(
                    "Appointment is outside working hours");
        }

        LocalTime breakStart =
                schedule.getBreakStartTime();

        LocalTime breakEnd =
                schedule.getBreakEndTime();

        if (breakStart != null && breakEnd != null) {

            boolean overlapsBreak =
                    startTime.isBefore(breakEnd)
                    && endTime.isAfter(breakStart);

            if (overlapsBreak) {
                throw new IllegalArgumentException(
                        "Appointment overlaps the barber's break time");
            }
        }

        // Final double-booking protection
        boolean alreadyBooked =
                appointmentRepository
                        .existsByBarberIdAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                                barber.getId(),
                                appointmentDate,
                                List.of(
                                        AppointmentStatus.PENDING,
                                        AppointmentStatus.CONFIRMED
                                ),
                                endTime,
                                startTime
                        );

        if (alreadyBooked) {
            throw new IllegalArgumentException(
                    "This time slot is already booked");
        }

        Appointment appointment = new Appointment();

        appointment.setCustomer(customer);
        appointment.setBarber(barber);
        appointment.setService(service);
        appointment.setAppointmentDate(appointmentDate);
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setCustomerNotes(
                request.getCustomerNotes());
        appointment.setStatus(AppointmentStatus.PENDING);

        return appointmentRepository.save(appointment);
    }

    // =====================================================
    // GET ALL APPOINTMENTS (ADMIN)
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // =====================================================
    // SEARCH APPOINTMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> searchAppointments(
            Long customerId,
            Long barberId,
            LocalDate appointmentDate,
            AppointmentStatus status) {

        Specification<Appointment> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        if (customerId != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("customer").get("id"),
                                    customerId));
        }

        if (barberId != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("barber").get("id"),
                                    barberId));
        }

        if (appointmentDate != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("appointmentDate"),
                                    appointmentDate));
        }

        if (status != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("status"),
                                    status));
        }

        return appointmentRepository.findAll(specification);
    }

    // =====================================================
    // GET CUSTOMER APPOINTMENTS BY CUSTOMER ID
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> getCustomerAppointments(
            Long customerId) {

        return appointmentRepository.findByCustomerId(customerId);
    }

    // =====================================================
    // GET LOGGED-IN CUSTOMER APPOINTMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> getMyAppointments(
            String authenticatedEmail) {

        User customer = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer account not found"));

        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new IllegalArgumentException(
                    "Only customers can view their own appointments");
        }

        return appointmentRepository.findByCustomerId(
                customer.getId());
    }

    // =====================================================
    // GET BARBER APPOINTMENTS BY BARBER ID
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> getBarberAppointments(
            Long barberId) {

        return appointmentRepository.findByBarberId(barberId);
    }

    // =====================================================
    // GET LOGGED-IN BARBER APPOINTMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Appointment> getMyBarberAppointments(
            String authenticatedEmail) {

        User user = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found"));

        if (!"BARBER".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only barbers can view barber appointments");
        }

        Barber barber = barberRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Barber profile not found"));

        return appointmentRepository.findByBarberId(
                barber.getId());
    }

    // =====================================================
    // FIND APPOINTMENT BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public Appointment getAppointmentById(Long id) {

        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));
    }

    // =====================================================
    // UPDATE APPOINTMENT STATUS (ADMIN)
    // =====================================================

    public Appointment updateAppointmentStatus(
            Long id,
            AppointmentStatus newStatus) {

        Appointment appointment = getAppointmentById(id);

        return changeAppointmentStatus(
                appointment,
                newStatus);
    }

    // =====================================================
    // UPDATE BARBER'S OWN APPOINTMENT STATUS
    // =====================================================

    public Appointment updateBarberAppointmentStatus(
            Long appointmentId,
            AppointmentStatus newStatus,
            String authenticatedEmail) {

        User user = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found"));

        if (!"BARBER".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only barbers can update barber appointments");
        }

        Barber barber = barberRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Barber profile not found"));

        Appointment appointment =
                getAppointmentById(appointmentId);

        if (!appointment.getBarber().getId()
                .equals(barber.getId())) {

            throw new IllegalArgumentException(
                    "You cannot update another barber's appointment");
        }

        if (newStatus != AppointmentStatus.CONFIRMED
                && newStatus != AppointmentStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "Barbers can only confirm or complete appointments");
        }

        return changeAppointmentStatus(
                appointment,
                newStatus);
    }

    // =====================================================
    // SHARED APPOINTMENT STATUS AND NOTIFICATION LOGIC
    // =====================================================

    private Appointment changeAppointmentStatus(
            Appointment appointment,
            AppointmentStatus newStatus) {

        AppointmentStatus currentStatus =
                appointment.getStatus();

        if (currentStatus == newStatus) {
            throw new IllegalArgumentException(
                    "Appointment already has this status");
        }

        boolean validTransition = switch (currentStatus) {

            case PENDING ->
                    newStatus == AppointmentStatus.CONFIRMED
                    || newStatus == AppointmentStatus.CANCELLED
                    || newStatus == AppointmentStatus.NO_SHOW;

            case CONFIRMED ->
                    newStatus == AppointmentStatus.COMPLETED
                    || newStatus == AppointmentStatus.CANCELLED
                    || newStatus == AppointmentStatus.NO_SHOW;

            case COMPLETED, CANCELLED, NO_SHOW -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid appointment status transition: "
                    + currentStatus + " to " + newStatus);
        }

        appointment.setStatus(newStatus);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        String message = switch (newStatus) {

            case CONFIRMED ->
                    "Your appointment has been confirmed.";

            case CANCELLED ->
                    "Your appointment has been cancelled.";

            case COMPLETED ->
                    "Your appointment has been completed.";

            case NO_SHOW ->
                    "Your appointment has been marked as no-show.";

            default ->
                    "Your appointment status has been updated.";
        };

        notificationService.createNotification(
                appointment.getCustomer(),
                updatedAppointment,
                message,
                "APPOINTMENT_" + newStatus.name()
        );

        return updatedAppointment;
    }

    // =====================================================
    // CANCEL CUSTOMER'S OWN PENDING APPOINTMENT
    // =====================================================

    public Appointment cancelMyAppointment(
            Long appointmentId,
            String authenticatedEmail) {

        User customer = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer account not found"));

        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new IllegalArgumentException(
                    "Only customers can cancel their appointments");
        }

        Appointment appointment =
                getAppointmentById(appointmentId);

        if (!appointment.getCustomer().getId()
                .equals(customer.getId())) {

            throw new IllegalArgumentException(
                    "You cannot cancel another customer's appointment");
        }

        if (appointment.getStatus()
                != AppointmentStatus.PENDING) {

            throw new IllegalArgumentException(
                    "Only pending appointments can be cancelled");
        }

        return changeAppointmentStatus(
                appointment,
                AppointmentStatus.CANCELLED);
    }
}
