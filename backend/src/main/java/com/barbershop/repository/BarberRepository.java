
package com.barbershop.repository;

import com.barbershop.Barber;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BarberRepository extends JpaRepository<Barber, Long> {

    // Find all active barber profiles
    List<Barber> findByActiveTrue();

    // Find a barber profile using the linked user account ID
    Optional<Barber> findByUserId(Long userId);

    // Check whether a user already has a barber profile
    boolean existsByUserId(Long userId);

    // Find a barber using a database lock for appointment booking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Barber b WHERE b.id = :barberId")
    Optional<Barber> findByIdWithLock(
            @Param("barberId") Long barberId
    );
}
