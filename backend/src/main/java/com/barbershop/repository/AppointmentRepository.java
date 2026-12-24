
package com.barbershop.repository;

import com.barbershop.Appointment;
import com.barbershop.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long>,
                JpaSpecificationExecutor<Appointment> {

    List<Appointment> findByCustomerId(Long customerId);

    List<Appointment> findByBarberId(Long barberId);

    List<Appointment> findByAppointmentDate(LocalDate appointmentDate);

    List<Appointment> findByBarberIdAndAppointmentDate(
            Long barberId,
            LocalDate appointmentDate
    );

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByCustomerIdAndStatus(
            Long customerId,
            AppointmentStatus status
    );

    List<Appointment> findByBarberIdAndStatus(
            Long barberId,
            AppointmentStatus status
    );

    List<Appointment> findByAppointmentDateAndStatus(
            LocalDate appointmentDate,
            AppointmentStatus status
    );

    boolean existsByBarberIdAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            Long barberId,
            LocalDate appointmentDate,
            List<AppointmentStatus> statuses,
            LocalTime endTime,
            LocalTime startTime
    );

    // Find confirmed appointments that have not received reminders
    List<Appointment>
    findByStatusAndReminderSentFalseAndAppointmentDateBetween(
            AppointmentStatus status,
            LocalDate startDate,
            LocalDate endDate
    );

    // Count appointments by status within a date range
    long countByAppointmentDateBetweenAndStatus(
            LocalDate startDate,
            LocalDate endDate,
            AppointmentStatus status
    );

    // Count all appointments within a date range
    long countByAppointmentDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Calculate income from completed appointments
    @Query("""
            SELECT COALESCE(SUM(a.service.price), 0)
            FROM Appointment a
            WHERE a.appointmentDate BETWEEN :startDate AND :endDate
            AND a.status = :status
            """)
    BigDecimal calculateIncome(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") AppointmentStatus status
    );
}
