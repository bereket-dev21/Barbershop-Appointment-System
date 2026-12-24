
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.barbershop.client.MainApp;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class RegisterController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String normalizeEthiopianPhone(String phone) {

        String cleaned = phone.replaceAll("[\\s()-]", "");

        if (cleaned.startsWith("+251")) {
            cleaned = "0" + cleaned.substring(4);
        }

        return cleaned;
    }

    private boolean isValidEthiopianPhone(String phone) {

        String normalized = normalizeEthiopianPhone(phone);

        return normalized.matches("^(09|07)[0-9]{8}$");
    }

    public void show(Stage stage) {

        Label title = new Label("CREATE ACCOUNT");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Create your account to book barbershop services."
        );
        subtitle.getStyleClass().add("muted-label");

        // FULL NAME
        Label nameLabel = new Label("Full Name");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter your full name");
        nameField.setPrefHeight(40);

        // EMAIL
        Label emailLabel = new Label("Email Address");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(40);

        // PHONE
        Label phoneLabel = new Label("Phone Number");

        TextField phoneField = new TextField();
        phoneField.setPromptText("09XXXXXXXX or 07XXXXXXXX");
        phoneField.setPrefHeight(40);

        Label phoneHint = new Label(
                "Ethio telecom: 09... | Safaricom: 07... | +251 accepted"
        );
        phoneHint.getStyleClass().add("muted-label");

        // PASSWORD
        Label passwordLabel = new Label("Password");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");
        passwordField.setPrefHeight(40);

        // CONFIRM PASSWORD
        Label confirmLabel = new Label("Confirm Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setPrefHeight(40);

        // REGISTER BUTTON
        Button registerButton = new Button("CREATE ACCOUNT");
        registerButton.getStyleClass().add("gold-button");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(44);

        Label message = new Label();
        message.setWrapText(true);
        message.getStyleClass().add("muted-label");

        // REGISTRATION
        registerButton.setOnAction(event -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String normalizedPhone = normalizeEthiopianPhone(phone);
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            String emailPattern =
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

            if (name.isEmpty() || email.isEmpty()
                    || phone.isEmpty() || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                message.setText("Please fill in all fields.");
                return;
            }

            if (name.length() < 2 || name.length() > 100) {
                message.setText(
                        "Full name must be between 2 and 100 characters."
                );
                return;
            }

            if (!email.matches(emailPattern)) {
                message.setText("Please enter a valid email address.");
                return;
            }

            if (!isValidEthiopianPhone(phone)) {
                message.setText(
                        "Invalid phone number. Enter a valid Ethiopian " +
                        "mobile number starting with 09 or 07, or use +251."
                );
                return;
            }

            if (password.length() < 8) {
                message.setText(
                        "Password must contain at least 8 characters."
                );
                return;
            }

            if (!password.equals(confirmPassword)) {
                message.setText("Passwords do not match.");
                return;
            }

            registerButton.setDisable(true);
            message.setText("Creating your account...");

            Task<String> registrationTask = new Task<>() {

                @Override
                protected String call() throws Exception {

                    Map<String, String> userData = Map.of(
                            "fullName", name,
                            "email", email,
                            "password", password,
                            "phoneNumber", normalizedPhone
                    );

                    String json =
                            objectMapper.writeValueAsString(userData);

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(
                                    "http://localhost:8081/api/users"
                            ))
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers.ofString(json)
                            )
                            .build();

                    HttpResponse<String> response = httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

                    if (response.statusCode() == 201) {
                        return "SUCCESS";
                    }

                    if (response.statusCode() == 409) {
                        return "This email address is already registered.";
                    }

                    if (response.statusCode() == 400) {
                        return "Invalid registration information. "
                                + response.body();
                    }

                    return "Registration failed. HTTP Status: "
                            + response.statusCode() + ". "
                            + response.body();
                }
            };

            registrationTask.setOnSucceeded(e -> {

                registerButton.setDisable(false);

                if ("SUCCESS".equals(registrationTask.getValue())) {

                    message.setText(
                            "Account created successfully! You can now log in."
                    );

                    nameField.clear();
                    emailField.clear();
                    phoneField.clear();
                    passwordField.clear();
                    confirmPasswordField.clear();

                } else {

                    message.setText(registrationTask.getValue());
                }
            });

            registrationTask.setOnFailed(e -> {

                registerButton.setDisable(false);

                Throwable error = registrationTask.getException();

                message.setText(
                        "Registration error: " + error.getMessage()
                );
            });

            Thread thread = new Thread(registrationTask);
            thread.setDaemon(true);
            thread.start();
        });

        // BACK TO LOGIN
        Hyperlink backLink = new Hyperlink("Back to Login");

        backLink.setOnAction(event -> {
            MainApp mainApp = new MainApp();
            mainApp.start(stage);
        });

        // FORM CARD
        VBox form = new VBox(
                10,
                title,
                subtitle,
                nameLabel,
                nameField,
                emailLabel,
                emailField,
                phoneLabel,
                phoneField,
                phoneHint,
                passwordLabel,
                passwordField,
                confirmLabel,
                confirmPasswordField,
                registerButton,
                message,
                backLink
        );

        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(30));
        form.setMaxWidth(450);
        form.getStyleClass().add("card");

        // PAGE LAYOUT
        VBox container = new VBox(form);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(25));

        Scene scene = new Scene(container, 900, 750);

        AppTheme.apply(scene);

        stage.setTitle("Barbershop - Registration");
        stage.setScene(scene);
        stage.setMinWidth(750);
        stage.setMinHeight(650);
        stage.show();
    }
}
