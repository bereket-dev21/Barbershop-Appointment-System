
package com.barbershop;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentConcurrencyTest {

    @Test
    void shouldPreventTwoSimultaneousBookings() throws Exception {

        String email = "newcustomer@example.com";
        String password = "Customer2026!Test";

        String credentials = Base64.getEncoder().encodeToString(
                (email + ":" + password).getBytes(StandardCharsets.UTF_8)
        );

        LocalDate appointmentDate = LocalDate.now().plusDays(
                ThreadLocalRandom.current().nextInt(1, 366)
        );

        while (appointmentDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            appointmentDate = appointmentDate.plusDays(1);
        }

        String[] availableTimes = {
                "09:00:00", "09:30:00", "10:00:00",
                "10:30:00", "11:00:00", "11:30:00",
                "13:00:00", "13:30:00", "14:00:00",
                "14:30:00", "15:00:00", "15:30:00",
                "16:00:00", "16:30:00"
        };

        String startTime = availableTimes[
                ThreadLocalRandom.current().nextInt(availableTimes.length)
        ];

        String json = """
                {
                    "barberId": 1,
                    "serviceId": 1,
                    "appointmentDate": "%s",
                    "startTime": "%s",
                    "customerNotes": "Simultaneous booking test"
                }
                """.formatted(appointmentDate, startTime);

        HttpClient client = HttpClient.newHttpClient();

        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Integer> firstRequest = executor.submit(() -> {
                startSignal.await();
                return sendBookingRequest(client, credentials, json);
            });

            Future<Integer> secondRequest = executor.submit(() -> {
                startSignal.await();
                return sendBookingRequest(client, credentials, json);
            });

            startSignal.countDown();

            int firstStatus = firstRequest.get();
            int secondStatus = secondRequest.get();

            System.out.println("Appointment date: " + appointmentDate);
            System.out.println("Appointment time: " + startTime);
            System.out.println("First request HTTP status: " + firstStatus);
            System.out.println("Second request HTTP status: " + secondStatus);

            assertTrue(
                    (firstStatus == 201 && secondStatus == 409)
                            || (firstStatus == 409 && secondStatus == 201),
                    "Exactly one booking should succeed and the other should be rejected"
            );

            System.out.println("CONCURRENCY TEST PASSED");

        } finally {
            executor.shutdownNow();
        }
    }

    private int sendBookingRequest(
            HttpClient client,
            String credentials,
            String json
    ) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/appointments"))
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("Response: " + response.body());

        return response.statusCode();
    }
}
