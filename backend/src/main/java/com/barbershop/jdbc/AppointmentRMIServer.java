package com.barbershop.jdbc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AppointmentRMIServer {

    public static void main(String[] args) {

        try {
            // Create the RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Create the appointment service
            AppointmentService service =
                    new AppointmentServiceImpl();

            // Register the remote service
            registry.rebind("AppointmentService", service);

            System.out.println("Barbershop RMI Server started!");
            System.out.println("RMI Registry running on port 1099");
            System.out.println("Appointment service is ready.");
            System.out.println("Waiting for client requests...");

        } catch (Exception e) {
            System.out.println("RMI Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}