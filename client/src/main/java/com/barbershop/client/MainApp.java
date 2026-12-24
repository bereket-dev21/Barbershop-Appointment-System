
package com.barbershop.client;

import com.barbershop.client.controller.RegisterController;
import com.barbershop.client.controller.CustomerDashboardController;
import com.barbershop.client.controller.AdminDashboardController;
import com.barbershop.client.controller.BarberDashboardController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public class MainApp extends Application {

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    // Apply the shared stylesheet to a screen.
    private void applyTheme(Stage stage) {
        if (stage.getScene() != null) {
            AppTheme.apply(stage.getScene());
        }
    }

    @Override
    public void start(Stage stage) {

        // BRAND
        Label title = new Label("✂ THE BARBER'S LEDGER");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "APPOINTMENT & SERVICE BOOKING SYSTEM"
        );
        subtitle.getStyleClass().add("muted-label");

        Label welcome = new Label("Welcome Back!");
        welcome.getStyleClass().add("section-title");

        // LOGIN FIELDS
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(42);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(42);

        // LOGIN BUTTON
        Button loginButton = new Button("LOGIN");
        loginButton.getStyleClass().add("gold-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(45);

        Label message = new Label();
        message.setWrapText(true);

        loginButton.setOnAction(event -> {

            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (email.isEmpty() || password.isBlank()) {
                message.setText("Enter email and password.");
                message.setTextFill(Color.RED);
                return;
            }

            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

                message.setText("Enter a valid email address.");
                message.setTextFill(Color.RED);
                return;
            }

            loginButton.setDisable(true);
            message.setText("Logging in...");
            message.setTextFill(Color.web("#E8C77A"));

            Task<String> task = new Task<>() {

                @Override
                protected String call() throws Exception {

                    String json = mapper.writeValueAsString(
                            Map.of(
                                    "email", email,
                                    "password", password
                            )
                    );

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(
                                    "http://localhost:8081/api/auth/login"
                            ))
                            .header("Content-Type", "application/json")
                            .POST(
                                    HttpRequest.BodyPublishers.ofString(json)
                            )
                            .build();

                    HttpResponse<String> response = client.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

                    if (response.statusCode() == 200) {
                        return response.body();
                    }

                    if (response.statusCode() == 401) {
                        throw new Exception(
                                "Invalid email or password."
                        );
                    }

                    throw new Exception(
                            "Login failed. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }
            };

            task.setOnSucceeded(e -> {

                loginButton.setDisable(false);

                try {
                    JsonNode data = mapper.readTree(task.getValue());

                    String fullName = data.path("fullName").asText();
                    String userEmail = data.path("email").asText();
                    String role = data.path("role").asText();

                    if (fullName.isBlank()
                            || userEmail.isBlank()
                            || role.isBlank()) {

                        throw new Exception(
                                "Login response is missing user information."
                        );
                    }

                    String credentials = userEmail + ":" + password;

                    String authorizationHeader = "Basic "
                            + Base64.getEncoder().encodeToString(
                            credentials.getBytes(StandardCharsets.UTF_8)
                    );

                    if (role.equalsIgnoreCase("CUSTOMER")) {

                        CustomerDashboardController dashboard =
                                new CustomerDashboardController();

                        dashboard.show(
                                stage,
                                fullName,
                                userEmail,
                                authorizationHeader
                        );

                        applyTheme(stage);

                    } else if (role.equalsIgnoreCase("ADMIN")) {

                        AdminDashboardController dashboard =
                                new AdminDashboardController();

                        dashboard.show(
                                stage,
                                fullName,
                                userEmail,
                                authorizationHeader,
                                () -> start(stage)
                        );

                        applyTheme(stage);

                    } else if (role.equalsIgnoreCase("BARBER")) {

                        BarberDashboardController dashboard =
                                new BarberDashboardController();

                        dashboard.show(
                                stage,
                                fullName,
                                userEmail,
                                authorizationHeader,
                                () -> start(stage)
                        );

                        applyTheme(stage);

                    } else {

                        showDashboard(
                                stage,
                                fullName,
                                userEmail,
                                role
                        );
                    }

                } catch (Exception ex) {

                    message.setText(
                            "Could not open dashboard: "
                                    + ex.getMessage()
                    );

                    message.setTextFill(Color.RED);
                }
            });

            task.setOnFailed(e -> {

                loginButton.setDisable(false);

                Throwable error = task.getException();

                message.setText(
                        error == null
                                ? "Login failed. Please try again."
                                : error.getMessage()
                );

                message.setTextFill(Color.RED);
            });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });

        // REGISTRATION LINK
        Hyperlink registerLink = new Hyperlink(
                "Don't have an account? Register"
        );

        registerLink.setOnAction(event -> {

            RegisterController controller =
                    new RegisterController();

            controller.show(stage);
            applyTheme(stage);
        });

        // LOGIN FORM
        VBox form = new VBox(
                12,
                title,
                subtitle,
                new Separator(),
                welcome,
                new Label("Email Address"),
                emailField,
                new Label("Password"),
                passwordField,
                loginButton,
                message,
                registerLink
        );

        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(35));
        form.setMaxWidth(440);
        form.getStyleClass().add("card");

        StackPane root = new StackPane(form);
        root.setPadding(new Insets(30));

        stage.setTitle("The Barber's Ledger - Login");

        Scene scene = new Scene(root, 950, 650);

        stage.setScene(AppTheme.apply(scene));

        stage.setMinWidth(800);
        stage.setMinHeight(550);

        stage.show();
    }

    // =====================================================
    // GENERAL DASHBOARD
    // =====================================================

    private void showDashboard(
            Stage stage,
            String fullName,
            String email,
            String role) {

        Label title = new Label("✂ THE BARBER'S LEDGER");
        title.getStyleClass().add("page-title");

        Label welcome = new Label("Welcome, " + fullName + "!");
        welcome.getStyleClass().add("section-title");

        Label emailLabel = new Label("Email: " + email);
        Label roleLabel = new Label("Role: " + role);

        Label message = new Label("Login successful!");

        Button logoutButton = new Button("LOG OUT");
        logoutButton.getStyleClass().add("gold-button");
        logoutButton.setOnAction(event -> start(stage));

        VBox content = new VBox(
                18,
                title,
                new Separator(),
                welcome,
                emailLabel,
                roleLabel,
                message,
                logoutButton
        );

        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(35));
        content.setMaxWidth(500);
        content.getStyleClass().add("card");

        StackPane root = new StackPane(content);
        root.setPadding(new Insets(30));

        stage.setTitle("The Barber's Ledger - Dashboard");

        Scene scene = new Scene(root, 950, 650);

        stage.setScene(AppTheme.apply(scene));

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
