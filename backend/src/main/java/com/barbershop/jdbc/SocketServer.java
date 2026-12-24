package com.barbershop.jdbc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketServer {

    public static void main(String[] args) {

        int port = 5001;

        System.out.println("Barbershop Socket Server starting...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server listening on port " + port);
            System.out.println("Waiting for client connection...");

            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader input = new BufferedReader(
                         new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter output = new PrintWriter(
                         clientSocket.getOutputStream(), true)) {

                System.out.println("Client connected!");

                String message = input.readLine();

                System.out.println("Client says: " + message);

                output.println(
                        "Welcome to Barbershop Appointment System!");
            }

        } catch (IOException e) {
            System.out.println("Socket server error: " + e.getMessage());
        }

        System.out.println("Server stopped.");
    }
}