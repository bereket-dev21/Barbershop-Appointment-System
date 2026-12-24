
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MyAppointmentsController {

    private static final String GOLD = "#D6B45C";
    private static final String MUTED = "#AAAAAA";
    private static final String API =
            "http://localhost:8081/api/appointments";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private Label message;
    private VBox appointmentList;
    private Label countLabel;
    private Button refreshButton;

    public void show(
            Stage stage,
            String fullName,
            String email,
            String authorizationHeader) {

        // Brand
        Label brand = new Label("✂  THE BARBER'S LEDGER");
        brand.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label welcome = new Label("Welcome, " + fullName);
        welcome.getStyleClass().add("muted-label");

        VBox brandBox = new VBox(5, brand, welcome);

        // Dashboard navigation
        Button backButton = new Button("←  Dashboard");
        backButton.getStyleClass().add("secondary-button");

        backButton.setOnAction(event ->
                new CustomerDashboardController().show(
                        stage,
                        fullName,
                        email,
                        authorizationHeader
                )
        );

        // Booking navigation
        Button bookButton = new Button("+  Book Appointment");
        bookButton.getStyleClass().add("gold-button");

        bookButton.setOnAction(event ->
                new BookAppointmentController().show(
                        stage,
                        fullName,
                        email,
                        authorizationHeader
                )
        );

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(
                15,
                brandBox,
                headerSpacer,
                bookButton,
                backButton
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 30, 20, 30));

        // Page heading
        Label pageTitle = new Label("MY APPOINTMENTS");
        pageTitle.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "View your booking history and manage your appointments."
        );
        subtitle.getStyleClass().add("muted-label");
        subtitle.setWrapText(true);

        VBox heading = new VBox(8, pageTitle, subtitle);

        // Appointment list heading
        countLabel = new Label("Your bookings");
        countLabel.getStyleClass().add("section-title");

        refreshButton = new Button("↻  Refresh");
        refreshButton.getStyleClass().add("secondary-button");

        refreshButton.setOnAction(event ->
                loadAppointments(authorizationHeader)
        );

        Region listSpacer = new Region();
        HBox.setHgrow(listSpacer, Priority.ALWAYS);

        HBox listHeading = new HBox(
                15,
                countLabel,
                listSpacer,
                refreshButton
        );

        listHeading.setAlignment(Pos.CENTER_LEFT);

        // Status message
        message = new Label("Loading your appointments...");
        message.getStyleClass().add("muted-label");
        message.setWrapText(true);

        // Appointment cards
        appointmentList = new VBox(16);
        appointmentList.setPadding(new Insets(5, 0, 20, 0));
        appointmentList.setFillWidth(true);

        VBox content = new VBox(
                22,
                heading,
                listHeading,
                message,
                appointmentList
        );

        content.setPadding(new Insets(30));
        content.setMaxWidth(1050);
        content.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;" +
                "-fx-border-color: transparent;"
        );

        VBox root = new VBox(header, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Scene scene = new Scene(root, 1050, 720);
        AppTheme.apply(scene);

        stage.setTitle("Barbershop - My Appointments");
        stage.setScene(scene);
        stage.show();

        loadAppointments(authorizationHeader);
    }

    // Load customer's appointments
    private void loadAppointments(String authorizationHeader) {

        message.setText("Loading your appointments...");
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        appointmentList.getChildren().clear();
        countLabel.setText("Loading bookings...");
        refreshButton.setDisable(true);

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API + "/my"))
                        .header("Authorization", authorizationHeader)
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new Exception(
                            "Could not load appointments. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }

                return response.body();
            }
        };

        task.setOnSucceeded(event -> {

            refreshButton.setDisable(false);

            try {
                JsonNode appointments = mapper.readTree(task.getValue());

                appointmentList.getChildren().clear();

                if (!appointments.isArray() || appointments.isEmpty()) {

                    countLabel.setText("0 appointments");

                    message.setText(
                            "You have no appointments yet."
                    );

                    message.setStyle(
                            "-fx-text-fill: " + MUTED + ";"
                    );

                    showEmptyState();
                    return;
                }

                countLabel.setText(
                        appointments.size() + " appointment(s)"
                );

                message.setText(
                        "Here is your appointment history."
                );

                message.setStyle(
                        "-fx-text-fill: " + MUTED + ";"
                );

                for (JsonNode appointment : appointments) {

                    String id = appointment.path("id").asText();
                    String date = appointment.path("appointmentDate").asText();
                    String start = appointment.path("startTime").asText();
                    String end = appointment.path("endTime").asText();
                    String status = appointment.path("status").asText();

                    String barberName =
                            appointment.path("barberName").asText("");

                    String serviceName =
                            appointment.path("serviceName").asText("");

                    appointmentList.getChildren().add(
                            createAppointmentCard(
                                    id,
                                    date,
                                    start,
                                    end,
                                    status,
                                    barberName,
                                    serviceName,
                                    authorizationHeader
                            )
                    );
                }

            } catch (Exception e) {

                message.setText(
                        "Error displaying appointments: " + e.getMessage()
                );

                message.setStyle("-fx-text-fill: #E57373;");
            }
        });

        task.setOnFailed(event -> {

            refreshButton.setDisable(false);
            countLabel.setText("Appointments unavailable");

            message.setText(task.getException().getMessage());
            message.setStyle("-fx-text-fill: #E57373;");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Create an individual appointment card
    private VBox createAppointmentCard(
            String id,
            String date,
            String start,
            String end,
            String status,
            String barberName,
            String serviceName,
            String authorizationHeader) {

        Label appointmentNumber =
                new Label("APPOINTMENT  #" + id);

        appointmentNumber.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label statusLabel = new Label(status);
        statusLabel.setPadding(new Insets(6, 12, 6, 12));

        statusLabel.setStyle(
                "-fx-background-color: " + statusColor(status) + ";" +
                "-fx-background-radius: 15;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(
                10,
                appointmentNumber,
                spacer,
                statusLabel
        );

        topRow.setAlignment(Pos.CENTER_LEFT);

        Label dateLabel = new Label("📅  " + date);
        dateLabel.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;"
        );

        Label timeLabel =
                new Label("◷  " + start + "  -  " + end);

        timeLabel.getStyleClass().add("muted-label");

        VBox details = new VBox(12);
        details.getChildren().addAll(dateLabel, timeLabel);

        if (!serviceName.isBlank()) {
            Label serviceLabel = new Label(
                    "Service: " + serviceName
            );
            serviceLabel.getStyleClass().add("muted-label");
            details.getChildren().add(serviceLabel);
        }

        if (!barberName.isBlank()) {
            Label barberLabel = new Label(
                    "Barber: " + barberName
            );
            barberLabel.getStyleClass().add("muted-label");
            details.getChildren().add(barberLabel);
        }

        VBox card = new VBox(17, topRow, details);
        card.getStyleClass().add("content-card");

        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);

        if ("PENDING".equalsIgnoreCase(status)) {

            Button cancelButton =
                    new Button("Cancel Appointment");

            cancelButton.setStyle(
                    "-fx-background-color: #8B3535;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 7;" +
                    "-fx-padding: 10 17 10 17;" +
                    "-fx-cursor: hand;"
            );

            cancelButton.setOnAction(event ->
                    confirmCancellation(
                            id,
                            authorizationHeader,
                            cancelButton
                    )
            );

            HBox actions = new HBox(cancelButton);
            actions.setAlignment(Pos.CENTER_RIGHT);

            card.getChildren().add(actions);
        }

        return card;
    }

    // Empty appointment list
    private void showEmptyState() {

        Label icon = new Label("✂");
        icon.setStyle(
                "-fx-font-size: 42px;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label title = new Label("No appointments yet");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Your bookings will appear here after you make an appointment."
        );

        description.getStyleClass().add("muted-label");
        description.setWrapText(true);

        VBox emptyBox = new VBox(
                12,
                icon,
                title,
                description
        );

        emptyBox.getStyleClass().add("content-card");
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(45));

        appointmentList.getChildren().add(emptyBox);
    }

    // Appointment status colors
    private String statusColor(String status) {

        if (status == null) {
            return "#555555";
        }

        switch (status.toUpperCase()) {

            case "PENDING":
                return "#A87927";

            case "CONFIRMED":
                return "#287A58";

            case "COMPLETED":
                return "#345C88";

            case "CANCELLED":
                return "#8B3A3A";

            case "NO_SHOW":
                return "#665080";

            default:
                return "#555555";
        }
    }

    // Ask before cancellation
    private void confirmCancellation(
            String appointmentId,
            String authorizationHeader,
            Button cancelButton) {

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Cancel Appointment");

        confirmation.setHeaderText(
                "Cancel Appointment #" + appointmentId
        );

        confirmation.setContentText(
                "Are you sure you want to cancel this appointment?"
        );

        confirmation.getDialogPane().setStyle(
                "-fx-background-color: #222222;"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                cancelButton.setDisable(true);

                message.setText("Cancelling appointment...");
                message.setStyle("-fx-text-fill: " + GOLD + ";");

                cancelAppointment(
                        appointmentId,
                        authorizationHeader,
                        cancelButton
                );
            }
        });
    }

    // Send cancellation request
    private void cancelAppointment(
            String appointmentId,
            String authorizationHeader,
            Button cancelButton) {

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(
                                API + "/" + appointmentId + "/cancel"
                        ))
                        .header("Authorization", authorizationHeader)
                        .PUT(HttpRequest.BodyPublishers.noBody())
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new Exception(
                            "Cancellation failed. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }

                return response.body();
            }
        };

        task.setOnSucceeded(event -> {

            message.setText(
                    "Appointment cancelled successfully!"
            );

            message.setStyle("-fx-text-fill: #70C99A;");

            Alert success =
                    new Alert(Alert.AlertType.INFORMATION);

            success.setTitle("Cancellation Successful");
            success.setHeaderText(null);

            success.setContentText(
                    "Your appointment #" + appointmentId
                            + " has been cancelled."
            );

            success.getDialogPane().setStyle(
                    "-fx-background-color: #222222;"
            );

            success.showAndWait();

            loadAppointments(authorizationHeader);
        });

        task.setOnFailed(event -> {

            cancelButton.setDisable(false);

            message.setText(
                    "Cancellation failed: "
                            + task.getException().getMessage()
            );

            message.setStyle("-fx-text-fill: #E57373;");

            Alert error = new Alert(Alert.AlertType.ERROR);

            error.setTitle("Cancellation Error");
            error.setHeaderText("Could not cancel appointment");

            error.setContentText(
                    task.getException().getMessage()
            );

            error.getDialogPane().setStyle(
                    "-fx-background-color: #222222;"
            );

            error.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
