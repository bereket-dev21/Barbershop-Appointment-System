package com.barbershop.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class JdbcConnectionTest {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/barbershop_db";

    private static final String USER = "postgres";

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter PostgreSQL password: ");
        String password = scanner.nextLine();

        try {
            Class.forName("org.postgresql.Driver");

            try (Connection connection =
                         DriverManager.getConnection(URL, USER, password)) {

                System.out.println(
                        "PostgreSQL JDBC Connection Successful!");

                System.out.println(
                        "Database: " + connection.getCatalog());
            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());

        } finally {
            password = null;
        }
    }
}