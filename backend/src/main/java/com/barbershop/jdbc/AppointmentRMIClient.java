package com.barbershop.jdbc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AppointmentRMIClient {

    public static void main(String[] args) {

        try {
            Registry registry =
                    LocateRegistry.getRegistry("localhost", 1099);

            AppointmentService service =
                    (AppointmentService) registry.lookup(
                            "AppointmentService"
                    );

            System.out.println("Connected to RMI Server!");

            String bookingResult = service.bookAppointment(
                    "Abebe Kebede",
                    "Haircut"
            );

            System.out.println(bookingResult);

            String status =
                    service.getAppointmentStatus("Abebe Kebede");

            System.out.println("Appointment status: " + status);

        } catch (Exception e) {
            System.out.println("RMI Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}