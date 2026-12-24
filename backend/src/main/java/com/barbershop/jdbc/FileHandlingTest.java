package com.barbershop.jdbc;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileHandlingTest {

    public static void main(String[] args) {

        Path filePath = Paths.get("appointments.txt");

        // WRITE: Save appointment information
        try (BufferedWriter writer =
                     Files.newBufferedWriter(filePath)) {

            writer.write("BARBERSHOP APPOINTMENT RECORD");
            writer.newLine();
            writer.write("-----------------------------");
            writer.newLine();
            writer.write("Customer: Abebe Kebede");
            writer.newLine();
            writer.write("Barber: Test Barber");
            writer.newLine();
            writer.write("Service: Haircut");
            writer.newLine();
            writer.write("Date: 2026-12-05");
            writer.newLine();
            writer.write("Time: 10:00 AM");
            writer.newLine();
            writer.write("Status: CONFIRMED");
            writer.newLine();

            System.out.println("Appointment saved successfully!");

        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
            return;
        }

        // READ: Display saved appointment information
        System.out.println("\nReading appointment file:");

        try (BufferedReader reader =
                     Files.newBufferedReader(filePath)) {

            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        System.out.println("\nFile handling completed!");
        System.out.println("File location: " + filePath.toAbsolutePath());
    }
}