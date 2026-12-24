package com.barbershop.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class JdbcCrudTest {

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

                System.out.println("Connected to PostgreSQL!");

                // CREATE: Insert a new customer
                String insertSQL =
                        "INSERT INTO jdbc_test (full_name, email) VALUES (?, ?)";

                try (PreparedStatement statement =
                             connection.prepareStatement(insertSQL)) {

                    statement.setString(1, "Abebe Kebede");
                    statement.setString(2, "abebe@example.com");

                    int inserted = statement.executeUpdate();

                    System.out.println("Inserted records: " + inserted);
                }

                // READ: Display all customers
                String selectSQL =
                        "SELECT id, full_name, email FROM jdbc_test ORDER BY id";

                try (PreparedStatement statement =
                             connection.prepareStatement(selectSQL);
                     ResultSet resultSet = statement.executeQuery()) {

                    System.out.println("\nCustomer records:");

                    while (resultSet.next()) {
                        System.out.println(
                                resultSet.getLong("id") + " | " +
                                resultSet.getString("full_name") + " | " +
                                resultSet.getString("email")
                        );
                    }
                }

                // UPDATE: Change a customer's name
                String updateSQL =
                        "UPDATE jdbc_test SET full_name = ? WHERE email = ?";

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSQL)) {

                    statement.setString(1, "Abebe Updated");
                    statement.setString(2, "abebe@example.com");

                    int updated = statement.executeUpdate();

                    System.out.println("\nUpdated records: " + updated);
                }

                // DELETE: Remove the test customer
                String deleteSQL =
                        "DELETE FROM jdbc_test WHERE email = ?";

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteSQL)) {

                    statement.setString(1, "abebe@example.com");

                    int deleted = statement.executeUpdate();

                    System.out.println("Deleted records: " + deleted);
                }

            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("JDBC operation failed!");
            System.out.println(e.getMessage());

        } finally {
            password = null;
            scanner.close();
        }
    }
}