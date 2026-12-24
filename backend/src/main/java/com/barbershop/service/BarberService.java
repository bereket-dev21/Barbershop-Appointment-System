
package com.barbershop.service;

import com.barbershop.Barber;
import com.barbershop.User;
import com.barbershop.dto.BarberRequest;
import com.barbershop.repository.BarberRepository;
import com.barbershop.repository.UserRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class BarberService {

    private final BarberRepository barberRepository;
    private final UserRepository userRepository;

    public BarberService(
            BarberRepository barberRepository,
            UserRepository userRepository) {

        this.barberRepository = barberRepository;
        this.userRepository = userRepository;
    }

    public List<Barber> getAllBarbers() {
        return barberRepository.findAll();
    }

    public List<Barber> getActiveBarbers() {
        return barberRepository.findByActiveTrue();
    }

    public Barber getBarberById(Long id) {
        return barberRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Barber profile not found"
                        ));
    }

    // Find the barber profile using the logged-in user's email
    public Barber getBarberByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found"
                        ));

        return barberRepository.findByUserId(user.getId())
                .filter(Barber::isActive)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Active barber profile not found"
                        ));
    }

    public Barber createBarber(BarberRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!"BARBER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                    "The selected user must have the BARBER role");
        }

        if (barberRepository.existsByUserId(request.getUserId())) {
            throw new IllegalArgumentException(
                    "This user already has a barber profile");
        }

        Barber barber = new Barber();
        barber.setUser(user);
        barber.setBio(request.getBio());
        barber.setYearsExperience(request.getYearsExperience());
        barber.setSpecialty(request.getSpecialty());
        barber.setActive(true);

        return barberRepository.save(barber);
    }

    public Barber updateBarber(Long id, BarberRequest request) {

        Barber barber = getBarberById(id);

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!"BARBER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                    "The selected user must have the BARBER role");
        }

        if (!barber.getUser().getId().equals(request.getUserId())
                && barberRepository.existsByUserId(request.getUserId())) {
            throw new IllegalArgumentException(
                    "This user already has a barber profile");
        }

        barber.setUser(user);
        barber.setBio(request.getBio());
        barber.setYearsExperience(request.getYearsExperience());
        barber.setSpecialty(request.getSpecialty());

        return barberRepository.save(barber);
    }

    public void deactivateBarber(Long id) {
        Barber barber = getBarberById(id);
        barber.setActive(false);
        barberRepository.save(barber);
    }
}
