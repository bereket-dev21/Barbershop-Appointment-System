package com.barbershop.repository;

import com.barbershop.BarberSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface BarberScheduleRepository
        extends JpaRepository<BarberSchedule, Long> {

    List<BarberSchedule> findByBarberId(Long barberId);

    List<BarberSchedule> findByBarberIdAndActiveTrue(Long barberId);

    Optional<BarberSchedule> findByBarberIdAndDayOfWeek(
            Long barberId, DayOfWeek dayOfWeek);

    boolean existsByBarberIdAndDayOfWeek(
            Long barberId, DayOfWeek dayOfWeek);
}