package com.barbershop.jdbc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class SocketClient {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 5001;

        System.out.println("Connecting to Barbershop Server...");

        try (Socket socket = new Socket(host, port);
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(
                     socket.getOutputStream(), true)) {

            System.out.println("Connected to server!");

            output.println(
                    "Hello! I want to book a haircut appointment.");

            String response = input.readLine();

            System.out.println("Server response: " + response);

        } catch (IOException e) {
            System.out.println("Socket client error: " + e.getMessage());
        }
    }
}