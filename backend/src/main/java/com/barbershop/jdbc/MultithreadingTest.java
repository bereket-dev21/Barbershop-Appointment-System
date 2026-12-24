package com.barbershop.jdbc;

class AppointmentTask extends Thread {

    private final String customerName;

    public AppointmentTask(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public void run() {

        System.out.println(
                Thread.currentThread().getName()
                + " is processing appointment for "
                + customerName
        );

        try {
            Thread.sleep(2000);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Appointment processing interrupted.");
            return;
        }

        System.out.println(
                "Appointment completed for " + customerName
        );
    }
}

public class MultithreadingTest {

    public static void main(String[] args) {

        System.out.println("Starting appointment processing...\n");

        AppointmentTask task1 =
                new AppointmentTask("Abebe Kebede");

        AppointmentTask task2 =
                new AppointmentTask("Mekdes Alemu");

        AppointmentTask task3 =
                new AppointmentTask("Dawit Bekele");

        task1.start();
        task2.start();
        task3.start();

        try {
            task1.join();
            task2.join();
            task3.join();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted.");
            return;
        }

        System.out.println("\nAll appointments processed!");
    }
}