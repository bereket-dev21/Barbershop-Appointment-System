package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class ManageBarberSchedulesController {

    private static final String BASE_URL = "http://localhost:8081/api";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private String authorizationHeader;
    private VBox scheduleList;
    private Label messageLabel;

    public VBox createView(String authorizationHeader) {

        this.authorizationHeader = authorizationHeader;

        Label heading = new Label("Manage Barber Schedules");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Create and manage barber working hours and break times."
        );
        subtitle.getStyleClass().add("muted-label");

        Button addButton = new Button("Add Schedule");
        addButton.getStyleClass().add("gold-button");
        addButton.setOnAction(e -> showScheduleDialog(null));

        Button refreshButton = new Button("Refresh Schedules");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(e -> loadSchedules());

        HBox buttons = new HBox(10, addButton, refreshButton);

        messageLabel = new Label("Loading schedules...");
        messageLabel.getStyleClass().add("muted-label");

        scheduleList = new VBox(12);
        scheduleList.setPadding(new Insets(5));

        ScrollPane scrollPane = new ScrollPane(scheduleList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("panel");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox root = new VBox(
                15,
                heading,
                subtitle,
                buttons,
                messageLabel,
                scrollPane
        );

        root.setPadding(new Insets(20));
        root.getStyleClass().add("panel");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        loadSchedules();

        return root;
    }

    // =====================================================
    // LOAD SCHEDULES
    // =====================================================

    private void loadSchedules() {

        messageLabel.setText("Loading schedules...");
        scheduleList.getChildren().clear();

        Thread thread = new Thread(() -> {

            try {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/barber-schedules"))
                        .header("Authorization", authorizationHeader)
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    showMessage(
                            "Could not load schedules. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                    return;
                }

                JsonNode schedules = mapper.readTree(response.body());

                Platform.runLater(() -> displaySchedules(schedules));

            } catch (Exception ex) {
                showMessage("Error loading schedules: " + ex.getMessage());
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    private void displaySchedules(JsonNode schedules) {

        scheduleList.getChildren().clear();

        if (schedules == null || !schedules.isArray()
                || schedules.isEmpty()) {

            messageLabel.setText("No schedules found.");

            Label emptyLabel = new Label(
                    "No barber schedules are available. "
                            + "Select Add Schedule to create one."
            );
            emptyLabel.getStyleClass().add("muted-label");

            scheduleList.getChildren().add(emptyLabel);
            return;
        }

        messageLabel.setText(
                "Total schedules: " + schedules.size()
        );

        for (JsonNode schedule : schedules) {
            scheduleList.getChildren().add(
                    createScheduleCard(schedule)
            );
        }
    }

    // =====================================================
    // SCHEDULE CARD
    // =====================================================

    private VBox createScheduleCard(JsonNode schedule) {

        long id = schedule.path("id").asLong();
        long barberId = schedule.path("barberId").asLong();

        String barberName = schedule.path("barberName")
                .asText("Unknown");

        String day = schedule.path("dayOfWeek").asText();
        String start = schedule.path("startTime").asText();
        String end = schedule.path("endTime").asText();

        String breakStart =
                schedule.path("breakStartTime").isNull()
                        ? "None"
                        : schedule.path("breakStartTime").asText();

        String breakEnd =
                schedule.path("breakEndTime").isNull()
                        ? "None"
                        : schedule.path("breakEndTime").asText();

        boolean active = schedule.path("active").asBoolean(false);

        Label barberLabel = new Label(barberName);
        barberLabel.getStyleClass().add("section-title");

        Label details = new Label(
                "Schedule ID: " + id
                        + "\nBarber ID: " + barberId
                        + "\nDay: " + day
                        + "\nWorking hours: " + start + " - " + end
                        + "\nBreak: " + breakStart + " - " + breakEnd
        );

        details.setWrapText(true);
        details.getStyleClass().add("muted-label");

        Label status = new Label(
                active ? "ACTIVE" : "INACTIVE"
        );

        status.getStyleClass().add(
                active ? "gold-button" : "secondary-button"
        );

        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("gold-button");
        editButton.setOnAction(e -> showScheduleDialog(schedule));

        Button deactivateButton = new Button("Deactivate");
        deactivateButton.getStyleClass().add("secondary-button");
        deactivateButton.setDisable(!active);
        deactivateButton.setOnAction(e -> deactivateSchedule(id));

        HBox actions = new HBox(10, editButton, deactivateButton);

        VBox card = new VBox(
                10,
                barberLabel,
                details,
                status,
                actions
        );

        card.setPadding(new Insets(18));
        card.getStyleClass().add("content-card");

        return card;
    }

    // =====================================================
    // ADD / EDIT SCHEDULE DIALOG
    // =====================================================

    private void showScheduleDialog(JsonNode existing) {

        boolean editing = existing != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Barber Schedule" : "Add Barber Schedule"
        );

        dialog.setHeaderText(
                editing
                        ? "Update barber working schedule"
                        : "Create a new barber working schedule"
        );

        applyDialogTheme(dialog);

        ButtonType saveButton = new ButtonType(
                editing ? "Update Schedule" : "Save Schedule",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField barberIdField = new TextField();
        barberIdField.setPromptText("Enter barber ID");

        ComboBox<DayOfWeek> dayBox = new ComboBox<>(
                FXCollections.observableArrayList(DayOfWeek.values())
        );
        dayBox.setPromptText("Select day");
        dayBox.setMaxWidth(Double.MAX_VALUE);

        TextField startField = new TextField("09:00");
        startField.setPromptText("HH:mm");

        TextField endField = new TextField("17:00");
        endField.setPromptText("HH:mm");

        TextField breakStartField = new TextField("12:00");
        breakStartField.setPromptText("HH:mm or empty");

        TextField breakEndField = new TextField("13:00");
        breakEndField.setPromptText("HH:mm or empty");

        if (editing) {

            barberIdField.setText(
                    existing.path("barberId").asText()
            );

            barberIdField.setEditable(false);

            dayBox.setValue(
                    DayOfWeek.valueOf(
                            existing.path("dayOfWeek").asText()
                    )
            );

            startField.setText(
                    existing.path("startTime").asText()
            );

            endField.setText(
                    existing.path("endTime").asText()
            );

            breakStartField.setText(
                    existing.path("breakStartTime").isNull()
                            ? ""
                            : existing.path("breakStartTime").asText()
            );

            breakEndField.setText(
                    existing.path("breakEndTime").isNull()
                            ? ""
                            : existing.path("breakEndTime").asText()
            );
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(14);
        grid.setPadding(new Insets(15));

        addFormRow(grid, 0, "Barber ID:", barberIdField);
        addFormRow(grid, 1, "Day:", dayBox);
        addFormRow(grid, 2, "Start time (HH:mm):", startField);
        addFormRow(grid, 3, "End time (HH:mm):", endField);
        addFormRow(grid, 4, "Break start (HH:mm):", breakStartField);
        addFormRow(grid, 5, "Break end (HH:mm):", breakEndField);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {

            if (result != saveButton) {
                return;
            }

            try {

                long barberId = Long.parseLong(
                        barberIdField.getText().trim()
                );

                if (barberId <= 0) {
                    throw new IllegalArgumentException(
                            "Barber ID must be greater than zero."
                    );
                }

                DayOfWeek day = dayBox.getValue();

                if (day == null) {
                    throw new IllegalArgumentException(
                            "Please select a day."
                    );
                }

                LocalTime start = LocalTime.parse(
                        startField.getText().trim()
                );

                LocalTime end = LocalTime.parse(
                        endField.getText().trim()
                );

                if (!end.isAfter(start)) {
                    throw new IllegalArgumentException(
                            "End time must be after start time."
                    );
                }

                String breakStartText =
                        breakStartField.getText().trim();

                String breakEndText =
                        breakEndField.getText().trim();

                if (breakStartText.isEmpty()
                        != breakEndText.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Enter both break times or leave both empty."
                    );
                }

                if (!breakStartText.isEmpty()) {

                    LocalTime breakStart =
                            LocalTime.parse(breakStartText);

                    LocalTime breakEnd =
                            LocalTime.parse(breakEndText);

                    if (!breakEnd.isAfter(breakStart)
                            || breakStart.isBefore(start)
                            || breakEnd.isAfter(end)) {

                        throw new IllegalArgumentException(
                                "Break must be inside working hours."
                        );
                    }
                }

                saveSchedule(
                        editing ? existing.path("id").asLong() : null,
                        barberId,
                        day,
                        start,
                        end,
                        breakStartText,
                        breakEndText
                );

            } catch (Exception ex) {

                showMessage(
                        "Invalid schedule: " + ex.getMessage()
                );
            }
        });
    }

    private void addFormRow(
            GridPane grid,
            int row,
            String labelText,
            javafx.scene.Node field) {

        Label label = new Label(labelText);
        label.getStyleClass().add("muted-label");

        GridPane.setHgrow(field, Priority.ALWAYS);

        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }

    private void applyDialogTheme(Dialog<?> dialog) {

        String css = AppTheme.class
                .getResource("/barbershop.css")
                .toExternalForm();

        if (!dialog.getDialogPane().getStylesheets().contains(css)) {
            dialog.getDialogPane().getStylesheets().add(css);
        }
    }

    // =====================================================
    // SAVE SCHEDULE
    // =====================================================

    private void saveSchedule(
            Long id,
            long barberId,
            DayOfWeek day,
            LocalTime start,
            LocalTime end,
            String breakStart,
            String breakEnd) {

        showMessage("Saving schedule...");

        Thread thread = new Thread(() -> {

            try {

                ObjectNode json = mapper.createObjectNode();

                json.put("barberId", barberId);
                json.put("dayOfWeek", day.name());
                json.put("startTime", start.toString());
                json.put("endTime", end.toString());

                if (breakStart.isEmpty()) {
                    json.putNull("breakStartTime");
                    json.putNull("breakEndTime");
                } else {
                    json.put("breakStartTime", breakStart);
                    json.put("breakEndTime", breakEnd);
                }

                String path = id == null
                        ? "/barber-schedules"
                        : "/barber-schedules/" + id;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + path))
                        .header("Authorization", authorizationHeader)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .method(
                                id == null ? "POST" : "PUT",
                                HttpRequest.BodyPublishers.ofString(
                                        mapper.writeValueAsString(json),
                                        StandardCharsets.UTF_8
                                )
                        )
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() == 200
                        || response.statusCode() == 201) {

                    showMessage("Schedule saved successfully.");
                    loadSchedules();

                } else {

                    showMessage(
                            "Could not save schedule. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }

            } catch (Exception ex) {

                showMessage(
                        "Error saving schedule: " + ex.getMessage()
                );
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    // =====================================================
    // DEACTIVATE SCHEDULE
    // =====================================================

    private void deactivateSchedule(long id) {

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Are you sure you want to deactivate this schedule?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirm.setTitle("Deactivate Schedule");
        confirm.setHeaderText("Deactivate Schedule #" + id);

        applyDialogTheme(confirm);

        confirm.showAndWait().ifPresent(result -> {

            if (result != ButtonType.YES) {
                return;
            }

            showMessage("Deactivating schedule...");

            Thread thread = new Thread(() -> {

                try {

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(
                                    BASE_URL + "/barber-schedules/" + id
                            ))
                            .header("Authorization", authorizationHeader)
                            .DELETE()
                            .build();

                    HttpResponse<String> response = client.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

                    if (response.statusCode() == 204) {

                        showMessage("Schedule deactivated successfully.");
                        loadSchedules();

                    } else {

                        showMessage(
                                "Could not deactivate schedule. HTTP "
                                        + response.statusCode()
                                        + ": " + response.body()
                        );
                    }

                } catch (Exception ex) {

                    showMessage(
                            "Error deactivating schedule: "
                                    + ex.getMessage()
                    );
                }
            });

            thread.setDaemon(true);
            thread.start();
        });
    }

    // =====================================================
    // STATUS MESSAGE
    // =====================================================

    private void showMessage(String message) {

        Platform.runLater(() -> {
            if (messageLabel != null) {
                messageLabel.setText(message);
            }
        });
    }
}