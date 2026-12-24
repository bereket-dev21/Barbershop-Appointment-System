
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.application.Platform;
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
import java.nio.charset.StandardCharsets;

public class BarberDashboardController {

    private static final String API_URL =
            "http://localhost:8081/api/appointments";

    private static final String BARBER_URL =
            "http://localhost:8081/api/barbers";

    private static final String SCHEDULE_URL =
            "http://localhost:8081/api/barber-schedules";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private VBox appointmentContainer;
    private VBox scheduleContainer;
    private VBox profileContainer;

    private Label messageLabel;
    private Label scheduleMessageLabel;
    private Label profileMessageLabel;
    private Label statisticsMessageLabel;

    private Label totalLabel;
    private Label pendingLabel;
    private Label confirmedLabel;
    private Label completedLabel;
    private Label cancelledLabel;

    private String authorizationHeader;

    public void show(
            Stage stage,
            String fullName,
            String userEmail,
            String authorizationHeader,
            Runnable logoutAction) {

        this.authorizationHeader = authorizationHeader;

        // ---------------- HEADER ----------------

        Label brand = new Label("✂  THE BARBER'S LEDGER");
        brand.getStyleClass().add("page-title");

        Label subtitle = new Label("BARBER WORKSPACE");
        subtitle.getStyleClass().add("muted-label");

        Label welcomeLabel = new Label("Welcome back, " + fullName);
        welcomeLabel.getStyleClass().add("section-title");

        Label emailLabel = new Label(userEmail);
        emailLabel.getStyleClass().add("muted-label");

        VBox welcomeBox = new VBox(6, welcomeLabel, emailLabel);

        Button refreshButton = createButton("↻  Refresh", false);
        refreshButton.setOnAction(event -> refreshDashboard());

        Button logoutButton = createButton("Log Out", true);
        logoutButton.setOnAction(event -> logoutAction.run());

        HBox actions = new HBox(10, refreshButton, logoutButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox brandBox = new VBox(5, brand, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(15, brandBox, spacer, actions);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(20, topRow, welcomeBox);
        header.getStyleClass().add("panel");
        header.setPadding(new Insets(25));

        // ---------------- STATISTICS ----------------

        Label statisticsTitle =
                sectionTitle("MY APPOINTMENT STATISTICS");

        totalLabel = statisticValue();
        pendingLabel = statisticValue();
        confirmedLabel = statisticValue();
        completedLabel = statisticValue();
        cancelledLabel = statisticValue();

        GridPane statisticsGrid = new GridPane();
        statisticsGrid.setHgap(12);
        statisticsGrid.setVgap(12);

        statisticsGrid.add(
                createStatisticCard("TOTAL APPOINTMENTS", totalLabel),
                0, 0
        );

        statisticsGrid.add(
                createStatisticCard("PENDING", pendingLabel),
                1, 0
        );

        statisticsGrid.add(
                createStatisticCard("CONFIRMED", confirmedLabel),
                2, 0
        );

        statisticsGrid.add(
                createStatisticCard("COMPLETED", completedLabel),
                0, 1
        );

        statisticsGrid.add(
                createStatisticCard("CANCELLED", cancelledLabel),
                1, 1
        );

        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(33.33);
            column.setHgrow(Priority.ALWAYS);
            statisticsGrid.getColumnConstraints().add(column);
        }

        statisticsMessageLabel = mutedLabel(
                "Statistics will update when appointments load."
        );

        VBox statisticsSection = createSection(
                statisticsTitle,
                statisticsGrid,
                statisticsMessageLabel
        );

        // ---------------- PROFILE ----------------

        profileMessageLabel = mutedLabel("Loading profile...");
        profileContainer = new VBox(10);

        VBox profileSection = createSection(
                sectionTitle("MY BARBER PROFILE"),
                profileMessageLabel,
                profileContainer
        );

        // ---------------- APPOINTMENTS ----------------

        messageLabel = mutedLabel("Loading appointments...");
        appointmentContainer = new VBox(14);

        VBox appointmentSection = createSection(
                sectionTitle("MY APPOINTMENTS"),
                messageLabel,
                appointmentContainer
        );

        // ---------------- WORKING SCHEDULE ----------------

        scheduleMessageLabel =
                mutedLabel("Loading your working schedule...");

        scheduleContainer = new VBox(14);

        VBox scheduleSection = createSection(
                sectionTitle("MY WORKING SCHEDULE"),
                scheduleMessageLabel,
                scheduleContainer
        );

        // ---------------- MAIN LAYOUT ----------------

        VBox allContent = new VBox(
                20,
                header,
                statisticsSection,
                profileSection,
                appointmentSection,
                scheduleSection
        );

        allContent.setPadding(new Insets(25));

        ScrollPane scrollPane = new ScrollPane(allContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        VBox root = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Scene scene = new Scene(root, 1100, 900);

        AppTheme.apply(scene);

        stage.setTitle("The Barber's Ledger - Barber Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(650);
        stage.show();

        refreshDashboard();
    }

    // ---------------- REFRESH ----------------

    private void refreshDashboard() {
        loadAppointments();
        loadMySchedule();
        loadMyProfile();
    }

    // ---------------- DESIGN HELPERS ----------------

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private Label mutedLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("muted-label");
        return label;
    }

    private Label statisticValue() {
        Label label = new Label("...");
        label.getStyleClass().add("page-title");
        return label;
    }

    private VBox createSection(javafx.scene.Node... nodes) {
        VBox section = new VBox(15, nodes);
        section.setPadding(new Insets(22));
        section.setMaxWidth(Double.MAX_VALUE);
        section.getStyleClass().add("panel");
        return section;
    }

    private VBox createStatisticCard(
            String heading,
            Label valueLabel) {

        Label titleLabel = new Label(heading);
        titleLabel.setWrapText(true);
        titleLabel.getStyleClass().add("muted-label");

        VBox card = new VBox(12, titleLabel, valueLabel);
        card.setPadding(new Insets(18));
        card.setMinHeight(105);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("stat-card");

        return card;
    }

    private Button createButton(String text, boolean primary) {
        Button button = new Button(text);
        button.setCursor(javafx.scene.Cursor.HAND);
        button.setPadding(new Insets(11, 18, 11, 18));

        button.getStyleClass().add(
                primary ? "gold-button" : "secondary-button"
        );

        return button;
    }

    private void styleCard(VBox card) {
        card.setPadding(new Insets(18));
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("content-card");
    }

    private Label detailLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("muted-label");
        return label;
    }

    // ---------------- BARBER PROFILE ----------------

    private void loadMyProfile() {
        profileMessageLabel.setText("Loading profile...");
        profileContainer.getChildren().clear();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BARBER_URL + "/my"))
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .GET()
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        ).thenAccept(response -> {
            if (response.statusCode() == 200) {
                Platform.runLater(() ->
                        displayProfile(response.body())
                );
            } else {
                Platform.runLater(() ->
                        profileMessageLabel.setText(
                                "Unable to load profile. HTTP "
                                        + response.statusCode()
                        )
                );
            }
        }).exceptionally(error -> {
            Platform.runLater(() ->
                    profileMessageLabel.setText(
                            "Profile connection error: "
                                    + error.getMessage()
                    )
            );
            return null;
        });
    }

    private void displayProfile(String json) {
        profileContainer.getChildren().clear();

        try {
            JsonNode profile = objectMapper.readTree(json);

            addProfileField(
                    "Full Name",
                    getValue(profile, "fullName")
            );

            addProfileField(
                    "Email",
                    getValue(profile, "email")
            );

            addProfileField(
                    "Phone Number",
                    getValue(profile, "phoneNumber")
            );

            addProfileField(
                    "Specialty",
                    getValue(profile, "specialty")
            );

            addProfileField(
                    "Years of Experience",
                    getValue(profile, "yearsExperience")
            );

            addProfileField(
                    "Biography",
                    getValue(profile, "bio")
            );

            addProfileField(
                    "Account Status",
                    "true".equalsIgnoreCase(
                            getValue(profile, "active")
                    ) ? "Active" : "Inactive"
            );

            profileMessageLabel.setText(
                    "Your profile information"
            );

        } catch (Exception exception) {
            profileMessageLabel.setText(
                    "Error reading profile: " + exception.getMessage()
            );
        }
    }

    private void addProfileField(String field, String value) {
        Label fieldLabel = new Label(field);
        fieldLabel.setMinWidth(165);
        fieldLabel.getStyleClass().add("section-title");

        Label valueLabel = detailLabel(value);

        HBox row = new HBox(12, fieldLabel, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        profileContainer.getChildren().add(row);
    }

    // ---------------- APPOINTMENTS ----------------

    private void loadAppointments() {
        messageLabel.setText("Loading appointments...");
        appointmentContainer.getChildren().clear();

        statisticsMessageLabel.setText(
                "Loading appointment statistics..."
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/barber/my"))
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .GET()
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        ).thenAccept(response -> {
            if (response.statusCode() == 200) {
                Platform.runLater(() ->
                        displayAppointments(response.body())
                );
            } else {
                Platform.runLater(() -> {
                    messageLabel.setText(
                            "Unable to load appointments. HTTP "
                                    + response.statusCode()
                    );

                    statisticsMessageLabel.setText(
                            "Unable to load appointment statistics."
                    );
                });
            }
        }).exceptionally(error -> {
            Platform.runLater(() -> {
                messageLabel.setText(
                        "Connection error: " + error.getMessage()
                );

                statisticsMessageLabel.setText(
                        "Statistics connection error."
                );
            });
            return null;
        });
    }

    private void displayAppointments(String json) {
        appointmentContainer.getChildren().clear();

        try {
            JsonNode appointments = objectMapper.readTree(json);

            if (!appointments.isArray()) {
                throw new RuntimeException(
                        "Unexpected appointment response."
                );
            }

            int total = appointments.size();
            int pending = 0;
            int confirmed = 0;
            int completed = 0;
            int cancelled = 0;

            for (JsonNode appointment : appointments) {
                String status = getValue(
                        appointment, "status"
                );

                switch (status.toUpperCase()) {
                    case "PENDING":
                        pending++;
                        break;
                    case "CONFIRMED":
                        confirmed++;
                        break;
                    case "COMPLETED":
                        completed++;
                        break;
                    case "CANCELLED":
                        cancelled++;
                        break;
                    default:
                        break;
                }

                appointmentContainer.getChildren().add(
                        createAppointmentCard(appointment)
                );
            }

            totalLabel.setText(String.valueOf(total));
            pendingLabel.setText(String.valueOf(pending));
            confirmedLabel.setText(String.valueOf(confirmed));
            completedLabel.setText(String.valueOf(completed));
            cancelledLabel.setText(String.valueOf(cancelled));

            statisticsMessageLabel.setText(
                    "Statistics updated successfully."
            );

            messageLabel.setText(
                    total == 0
                            ? "You currently have no appointments."
                            : "Total appointments: " + total
            );

        } catch (Exception exception) {
            messageLabel.setText(
                    "Error reading appointment data: "
                            + exception.getMessage()
            );

            statisticsMessageLabel.setText(
                    "Could not calculate statistics."
            );
        }
    }

    private VBox createAppointmentCard(JsonNode appointment) {
        String id = getValue(appointment, "id");
        String customer = getValue(appointment, "customerName");
        String service = getValue(appointment, "serviceName");
        String date = getValue(appointment, "appointmentDate");
        String startTime = getValue(appointment, "startTime");
        String endTime = getValue(appointment, "endTime");
        String status = getValue(appointment, "status");
        String notes = getValue(appointment, "customerNotes");

        Label heading = sectionTitle("APPOINTMENT #" + id);

        Label customerLabel =
                detailLabel("Customer: " + customer);

        Label serviceLabel =
                detailLabel("Service: " + service);

        Label dateLabel =
                detailLabel("Date: " + date);

        Label timeLabel = detailLabel(
                "Time: " + startTime + " - " + endTime
        );

        Label notesLabel =
                detailLabel("Customer notes: " + notes);

        Label statusLabel =
                detailLabel("STATUS: " + status);

        VBox card = new VBox(
                10,
                heading,
                customerLabel,
                serviceLabel,
                dateLabel,
                timeLabel,
                notesLabel,
                statusLabel
        );

        if ("PENDING".equalsIgnoreCase(status)) {
            Button confirmButton = createButton(
                    "✓  Confirm Appointment", true
            );

            confirmButton.setOnAction(event ->
                    updateAppointmentStatus(
                            id, "CONFIRMED", confirmButton
                    )
            );

            card.getChildren().add(confirmButton);

        } else if ("CONFIRMED".equalsIgnoreCase(status)) {
            Button completeButton = createButton(
                    "✓  Mark Completed", true
            );

            completeButton.setOnAction(event ->
                    updateAppointmentStatus(
                            id, "COMPLETED", completeButton
                    )
            );

            card.getChildren().add(completeButton);
        }

        styleCard(card);
        return card;
    }

    // ---------------- WORKING SCHEDULE ----------------

    private void loadMySchedule() {
        scheduleMessageLabel.setText(
                "Loading your working schedule..."
        );

        scheduleContainer.getChildren().clear();

        HttpRequest profileRequest = HttpRequest.newBuilder()
                .uri(URI.create(BARBER_URL + "/my"))
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .GET()
                .build();

        httpClient.sendAsync(
                profileRequest,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        ).thenAccept(profileResponse -> {
            if (profileResponse.statusCode() != 200) {
                Platform.runLater(() ->
                        scheduleMessageLabel.setText(
                                "Unable to load barber profile. HTTP "
                                        + profileResponse.statusCode()
                        )
                );
                return;
            }

            try {
                JsonNode profile = objectMapper.readTree(
                        profileResponse.body()
                );

                String barberId = getValue(profile, "id");
                loadSchedulesForBarber(barberId);

            } catch (Exception exception) {
                Platform.runLater(() ->
                        scheduleMessageLabel.setText(
                                "Error reading barber profile: "
                                        + exception.getMessage()
                        )
                );
            }
        }).exceptionally(error -> {
            Platform.runLater(() ->
                    scheduleMessageLabel.setText(
                            "Profile connection error: "
                                    + error.getMessage()
                    )
            );
            return null;
        });
    }

    private void loadSchedulesForBarber(String barberId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        SCHEDULE_URL + "/barber/" + barberId
                ))
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .GET()
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        ).thenAccept(response -> {
            if (response.statusCode() == 200) {
                Platform.runLater(() ->
                        displaySchedules(response.body())
                );
            } else {
                Platform.runLater(() ->
                        scheduleMessageLabel.setText(
                                "Unable to load working schedule. HTTP "
                                        + response.statusCode()
                        )
                );
            }
        }).exceptionally(error -> {
            Platform.runLater(() ->
                    scheduleMessageLabel.setText(
                            "Schedule connection error: "
                                    + error.getMessage()
                    )
            );
            return null;
        });
    }

    private void displaySchedules(String json) {
        scheduleContainer.getChildren().clear();

        try {
            JsonNode schedules = objectMapper.readTree(json);

            if (!schedules.isArray() || schedules.isEmpty()) {
                scheduleMessageLabel.setText(
                        "No working schedules have been configured."
                );
                return;
            }

            scheduleMessageLabel.setText(
                    "Your working schedule: " + schedules.size()
                            + " day(s)"
            );

            for (JsonNode schedule : schedules) {
                String day = getValue(schedule, "dayOfWeek");
                String start = getValue(schedule, "startTime");
                String end = getValue(schedule, "endTime");

                String breakStart =
                        getValue(schedule, "breakStartTime");

                String breakEnd =
                        getValue(schedule, "breakEndTime");

                String active = getValue(schedule, "active");

                Label dayLabel = sectionTitle(day);

                Label workingHours = detailLabel(
                        "Working hours: " + start + " - " + end
                );

                Label breakHours = detailLabel(
                        "Break: " +
                        ("Not available".equals(breakStart)
                                || "Not available".equals(breakEnd)
                                ? "Not configured"
                                : breakStart + " - " + breakEnd)
                );

                Label statusLabel = detailLabel(
                        "Status: " +
                        ("true".equalsIgnoreCase(active)
                                ? "Active" : "Inactive")
                );

                VBox card = new VBox(
                        9,
                        dayLabel,
                        workingHours,
                        breakHours,
                        statusLabel
                );

                styleCard(card);
                scheduleContainer.getChildren().add(card);
            }

        } catch (Exception exception) {
            scheduleMessageLabel.setText(
                    "Error reading schedule data: "
                            + exception.getMessage()
            );
        }
    }

    // ---------------- UPDATE APPOINTMENT ----------------

    private void updateAppointmentStatus(
            String appointmentId,
            String newStatus,
            Button actionButton) {

        actionButton.setDisable(true);
        messageLabel.setText("Updating appointment...");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        API_URL + "/" + appointmentId
                                + "/status?status=" + newStatus
                ))
                .header("Authorization", authorizationHeader)
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        ).thenAccept(response -> {
            Platform.runLater(() -> {
                if (response.statusCode() == 200) {
                    messageLabel.setText(
                            "Appointment successfully updated to "
                                    + newStatus
                    );

                    loadAppointments();

                } else {
                    actionButton.setDisable(false);

                    messageLabel.setText(
                            "Update failed. HTTP "
                                    + response.statusCode()
                    );

                    System.out.println(
                            "Backend response: " + response.body()
                    );
                }
            });
        }).exceptionally(error -> {
            Platform.runLater(() -> {
                actionButton.setDisable(false);

                messageLabel.setText(
                        "Connection error: " + error.getMessage()
                );
            });
            return null;
        });
    }

    // ---------------- JSON HELPER ----------------

    private String getValue(JsonNode node, String fieldName) {
        JsonNode value = node.get(fieldName);

        if (value == null || value.isNull()) {
            return "Not available";
        }

        return value.asText();
    }
}
