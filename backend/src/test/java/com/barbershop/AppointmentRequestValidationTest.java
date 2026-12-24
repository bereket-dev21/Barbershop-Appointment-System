
package com.barbershop;

import com.barbershop.dto.AppointmentRequest;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidAppointmentRequest() {

        AppointmentRequest request = validRequest();

        assertTrue(validator.validate(request).isEmpty());

        System.out.println("VALID APPOINTMENT REQUEST TEST PASSED");
    }

    @Test
    void shouldRejectMissingRequiredFields() {

        AppointmentRequest request = new AppointmentRequest();

        assertFalse(validator.validate(request).isEmpty());

        System.out.println("REQUIRED FIELDS TEST PASSED");
    }

    @Test
    void shouldRejectInvalidBarberId() {

        AppointmentRequest request = validRequest();
        request.setBarberId(0L);

        assertTrue(
                validator.validate(request).stream()
                        .anyMatch(error ->
                                error.getPropertyPath().toString()
                                        .equals("barberId"))
        );

        System.out.println("INVALID BARBER ID TEST PASSED");
    }

    @Test
    void shouldRejectInvalidServiceId() {

        AppointmentRequest request = validRequest();
        request.setServiceId(0L);

        assertTrue(
                validator.validate(request).stream()
                        .anyMatch(error ->
                                error.getPropertyPath().toString()
                                        .equals("serviceId"))
        );

        System.out.println("INVALID SERVICE ID TEST PASSED");
    }

    @Test
    void shouldRejectPastAppointmentDate() {

        AppointmentRequest request = validRequest();
        request.setAppointmentDate(LocalDate.now().minusDays(1));

        assertTrue(
                validator.validate(request).stream()
                        .anyMatch(error ->
                                error.getPropertyPath().toString()
                                        .equals("appointmentDate"))
        );

        System.out.println("PAST APPOINTMENT DATE TEST PASSED");
    }

    @Test
    void shouldRejectNotesLongerThan1000Characters() {

        AppointmentRequest request = validRequest();
        request.setCustomerNotes("A".repeat(1001));

        assertTrue(
                validator.validate(request).stream()
                        .anyMatch(error ->
                                error.getPropertyPath().toString()
                                        .equals("customerNotes"))
        );

        System.out.println("NOTES LENGTH TEST PASSED");
    }

    private AppointmentRequest validRequest() {

        AppointmentRequest request = new AppointmentRequest();

        request.setBarberId(1L);
        request.setServiceId(1L);
        request.setAppointmentDate(LocalDate.now());
        request.setStartTime(LocalTime.of(10, 0));
        request.setCustomerNotes("Regular haircut");

        return request;
    }
}
