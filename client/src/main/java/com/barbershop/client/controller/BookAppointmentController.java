
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import javafx.application.Platform;
import javafx.collections.FXCollections;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class BookAppointmentController {

    private static final String API = "http://localhost:8081";

    private static final String GOLD = "#E8C77A";
    private static final String GREEN = "#62C98A";
    private static final String RED = "#FF7777";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private final AtomicLong availabilityRequestId = new AtomicLong();

    private ComboBox<LookupItem> barberBox;
    private ComboBox<LookupItem> serviceBox;
    private DatePicker datePicker;
    private TextField timeField;
    private TextArea notesArea;
    private Label message;
    private VBox availabilityPanel;
    private Button bookButton;

    private String currentAuthorizationHeader;

    public void show(
            Stage stage,
            String fullName,
            String email,
            String authorizationHeader) {

        currentAuthorizationHeader = authorizationHeader;

        BorderPane root = new BorderPane();

        // HEADER
        Label logo = new Label("✂  THE BARBER'S LEDGER");
        logo.getStyleClass().add("page-title");

        Label subtitle = new Label("CUSTOMER PORTAL  /  BOOKING");
        subtitle.getStyleClass().add("muted-label");

        VBox brand = new VBox(5, logo, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label customerLabel = new Label("WELCOME, " + fullName);
        customerLabel.getStyleClass().add("muted-label");

        HBox header = new HBox(
                20, brand, headerSpacer, customerLabel
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 35, 22, 35));
        header.getStyleClass().add("panel");

        root.setTop(header);

        // PAGE HEADING
        Label title = new Label("BOOK AN APPOINTMENT");
        title.getStyleClass().add("page-title");

        Label description = new Label(
                "Choose a service, date and time to see which barbers are available."
        );
        description.getStyleClass().add("muted-label");

        VBox pageHeading = new VBox(8, title, description);

        // BARBER
        barberBox = new ComboBox<>();
        barberBox.setPromptText("Select an available barber");
        barberBox.setMaxWidth(Double.MAX_VALUE);
        barberBox.setPrefHeight(43);

        // SERVICE
        serviceBox = new ComboBox<>();
        serviceBox.setPromptText("Select a service");
        serviceBox.setMaxWidth(Double.MAX_VALUE);
        serviceBox.setPrefHeight(43);

        // DATE
        datePicker = new DatePicker();
        datePicker.setPromptText("Select appointment date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPrefHeight(43);
        datePicker.setEditable(false);

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        // TIME
        timeField = new TextField();
        timeField.setPromptText("Example: 10:00");
        timeField.setMaxWidth(Double.MAX_VALUE);
        timeField.setPrefHeight(43);

        // NOTES
        notesArea = new TextArea();
        notesArea.setPromptText(
                "Enter any special requests or notes (optional)"
        );
        notesArea.setPrefRowCount(4);
        notesArea.setWrapText(true);

        // AVAILABILITY
        Label availabilityTitle = new Label("BARBER AVAILABILITY");
        availabilityTitle.getStyleClass().add("section-title");

        Label availabilityHint = new Label(
                "Choose a service, date and time to check all active barbers."
        );
        availabilityHint.setWrapText(true);
        availabilityHint.getStyleClass().add("muted-label");

        availabilityPanel = new VBox(10);
        availabilityPanel.setPadding(new Insets(15));
        availabilityPanel.getStyleClass().add("content-card");
        availabilityPanel.getChildren().add(availabilityHint);

        VBox availabilitySection = new VBox(
                10,
                availabilityTitle,
                availabilityPanel
        );

        // FORM
        VBox form = new VBox(
                17,
                createField("01", "SELECT SERVICE", serviceBox),
                createField("02", "APPOINTMENT DATE", datePicker),
                createField("03", "START TIME (24-HOUR FORMAT)", timeField),
                availabilitySection,
                createField("04", "SELECT AVAILABLE BARBER", barberBox),
                createField("05", "CUSTOMER NOTES", notesArea)
        );

        // BOOK BUTTON
        bookButton = new Button("CONFIRM APPOINTMENT");
        bookButton.getStyleClass().add("gold-button");
        bookButton.setMaxWidth(Double.MAX_VALUE);
        bookButton.setPrefHeight(49);

        // BACK BUTTON
        Button backButton = new Button("←  BACK TO DASHBOARD");
        backButton.getStyleClass().add("secondary-button");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setPrefHeight(43);

        message = new Label("Loading available barbers and services...");
        message.setWrapText(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.getStyleClass().add("muted-label");

        bookButton.setOnAction(event ->
                bookAppointment(authorizationHeader, bookButton)
        );

        backButton.setOnAction(event ->
                new CustomerDashboardController().show(
                        stage,
                        fullName,
                        email,
                        authorizationHeader
                )
        );

        // AVAILABILITY LISTENERS
        serviceBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> checkAvailability()
        );

        datePicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> checkAvailability()
        );

        timeField.textProperty().addListener(
                (observable, oldValue, newValue) -> checkAvailability()
        );

        VBox formCard = new VBox(
                22,
                form,
                bookButton,
                message,
                backButton
        );

        formCard.setPadding(new Insets(30));
        formCard.setMaxWidth(650);
        formCard.getStyleClass().add("card");

        VBox content = new VBox(
                25,
                pageHeading,
                formCard
        );

        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(35));
        content.setMaxWidth(800);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        StackPane center = new StackPane(scrollPane);
        center.setAlignment(Pos.TOP_CENTER);

        root.setCenter(center);

        Scene scene = new Scene(root, 1100, 900);

        AppTheme.apply(scene);

        stage.setTitle("The Barber's Ledger - Book Appointment");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(650);
        stage.show();

        loadOptions();
    }

    private VBox createField(
            String number,
            String heading,
            Control control) {

        Label numberLabel = new Label(number);
        numberLabel.setStyle(
                "-fx-text-fill: " + GOLD + ";" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Label headingLabel = new Label(heading);
        headingLabel.getStyleClass().add("section-title");

        return new VBox(
                7,
                numberLabel,
                headingLabel,
                control
        );
    }

    // LOAD ACTIVE BARBERS AND SERVICES
    private void loadOptions() {

        Task<Void> task = new Task<>() {

            @Override
            protected Void call() throws Exception {

                HttpRequest barberRequest = HttpRequest.newBuilder()
                        .uri(URI.create(API + "/api/barbers/active"))
                        .GET()
                        .build();

                HttpResponse<String> barberResponse = client.send(
                        barberRequest,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (barberResponse.statusCode() != 200) {
                    throw new Exception("Could not load barbers.");
                }

                HttpRequest serviceRequest = HttpRequest.newBuilder()
                        .uri(URI.create(API + "/api/services/active"))
                        .GET()
                        .build();

                HttpResponse<String> serviceResponse = client.send(
                        serviceRequest,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (serviceResponse.statusCode() != 200) {
                    throw new Exception("Could not load services.");
                }

                JsonNode barbers = mapper.readTree(barberResponse.body());
                JsonNode services = mapper.readTree(serviceResponse.body());

                List<LookupItem> serviceItems = new ArrayList<>();

                for (JsonNode service : services) {
                    serviceItems.add(new LookupItem(
                            service.path("id").asLong(),
                            service.path("name").asText()
                    ));
                }

                Platform.runLater(() -> {

                    serviceBox.getItems().setAll(serviceItems);

                    if (serviceItems.isEmpty() || barbers.isEmpty()) {
                        setMessage(
                                "No active barbers or services are available.",
                                true
                        );
                    } else {
                        setMessage(
                                "Select a service, date and time to check barber availability.",
                                false
                        );
                    }
                });

                return null;
            }
        };

        task.setOnFailed(event ->
                setMessage(
                        "Loading failed: " +
                                task.getException().getMessage(),
                        true
                )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // CHECK BARBER AVAILABILITY
    private void checkAvailability() {

        if (barberBox == null || serviceBox == null ||
                datePicker == null || timeField == null) {
            return;
        }

        LookupItem service = serviceBox.getValue();
        LocalDate date = datePicker.getValue();
        String timeText = timeField.getText().trim();

        if (service == null || date == null || timeText.isEmpty()) {

            availabilityRequestId.incrementAndGet();
            barberBox.getItems().clear();
            barberBox.setValue(null);

            showAvailabilityHint(
                    "Select a service, date and time to see available barbers."
            );

            return;
        }

        if (date.isBefore(LocalDate.now())) {
            availabilityRequestId.incrementAndGet();
            barberBox.getItems().clear();
            barberBox.setValue(null);
            showAvailabilityHint("Please select today or a future date.");
            return;
        }

        LocalTime startTime;

        try {
            startTime = LocalTime.parse(
                    timeText,
                    DateTimeFormatter.ofPattern("HH:mm")
            );
        } catch (Exception exception) {

            availabilityRequestId.incrementAndGet();
            barberBox.getItems().clear();
            barberBox.setValue(null);

            showAvailabilityHint(
                    "Enter a valid time in HH:mm format, for example 10:00."
            );

            return;
        }

        if (date.equals(LocalDate.now()) &&
                !startTime.isAfter(LocalTime.now())) {

            availabilityRequestId.incrementAndGet();
            barberBox.getItems().clear();
            barberBox.setValue(null);

            showAvailabilityHint("Please choose a future time.");
            return;
        }

        long requestId = availabilityRequestId.incrementAndGet();

        showAvailabilityHint("Checking barber availability...");

        barberBox.getItems().clear();
        barberBox.setValue(null);

        String url = API +
                "/api/appointments/availability" +
                "?serviceId=" + service.id +
                "&appointmentDate=" + date +
                "&startTime=" + startTime.format(
                        DateTimeFormatter.ofPattern("HH:mm")
                );

        Task<List<AvailabilityItem>> task = new Task<>() {

            @Override
            protected List<AvailabilityItem> call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", currentAuthorizationHeader)
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new Exception(
                            "Availability check failed (HTTP " +
                                    response.statusCode() + "): " +
                                    response.body()
                    );
                }

                JsonNode results = mapper.readTree(response.body());

                List<AvailabilityItem> items = new ArrayList<>();

                for (JsonNode item : results) {

                    items.add(new AvailabilityItem(
                            item.path("barberId").asLong(),
                            item.path("barberName").asText("Unknown barber"),
                            item.path("available").asBoolean(false),
                            item.path("message").asText("")
                    ));
                }

                return items;
            }
        };

        task.setOnSucceeded(event -> {

            if (requestId != availabilityRequestId.get()) {
                return;
            }

            List<AvailabilityItem> results = task.getValue();

            displayAvailability(results);

            List<LookupItem> availableBarbers = new ArrayList<>();

            for (AvailabilityItem item : results) {
                if (item.available) {
                    availableBarbers.add(
                            new LookupItem(item.id, item.name)
                    );
                }
            }

            barberBox.getItems().setAll(availableBarbers);

            if (availableBarbers.isEmpty()) {

                barberBox.setValue(null);

                setMessage(
                        "No barbers are available at this time. Please try another time or date.",
                        true
                );

            } else {

                setMessage(
                        availableBarbers.size() +
                                " barber(s) available. Select your preferred barber to continue.",
                        false
                );
            }
        });

        task.setOnFailed(event -> {

            if (requestId != availabilityRequestId.get()) {
                return;
            }

            barberBox.getItems().clear();
            barberBox.setValue(null);

            showAvailabilityHint(
                    "Could not check availability. Please try again."
            );

            setMessage(
                    task.getException().getMessage(),
                    true
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // DISPLAY AVAILABILITY
    private void displayAvailability(List<AvailabilityItem> items) {

        availabilityPanel.getChildren().clear();

        if (items.isEmpty()) {
            showAvailabilityHint("No barber information was returned.");
            return;
        }

        for (AvailabilityItem item : items) {

            Label nameLabel = new Label(item.name);
            nameLabel.getStyleClass().add("section-title");

            Label statusLabel = new Label(
                    item.available ? "AVAILABLE" : "UNAVAILABLE"
            );

            statusLabel.setStyle(
                    "-fx-text-fill: " +
                            (item.available ? GREEN : RED) +
                            ";" +
                    "-fx-font-size: 10px;" +
                    "-fx-font-weight: bold;"
            );

            Label reasonLabel = new Label(item.message);
            reasonLabel.getStyleClass().add("muted-label");

            VBox details = new VBox(4, nameLabel, reasonLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(
                    12,
                    details,
                    spacer,
                    statusLabel
            );

            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10));
            row.getStyleClass().add("content-card");

            availabilityPanel.getChildren().add(row);
        }
    }

    private void showAvailabilityHint(String text) {

        availabilityPanel.getChildren().clear();

        Label hint = new Label(text);
        hint.setWrapText(true);
        hint.getStyleClass().add("muted-label");

        availabilityPanel.getChildren().add(hint);
    }

    // BOOK APPOINTMENT
    private void bookAppointment(
            String authorizationHeader,
            Button button) {

        LookupItem barber = barberBox.getValue();
        LookupItem service = serviceBox.getValue();

        if (service == null || barber == null ||
                datePicker.getValue() == null ||
                timeField.getText().trim().isEmpty()) {

            setMessage(
                    "Please select a service, date, time and available barber.",
                    true
            );
            return;
        }

        if (datePicker.getValue().isBefore(LocalDate.now())) {
            setMessage("Please select today or a future date.", true);
            return;
        }

        LocalTime appointmentTime;

        try {
            appointmentTime = LocalTime.parse(
                    timeField.getText().trim(),
                    DateTimeFormatter.ofPattern("HH:mm")
            );
        } catch (Exception exception) {
            setMessage(
                    "Enter time in HH:mm format, for example 10:00.",
                    true
            );
            return;
        }

        if (datePicker.getValue().equals(LocalDate.now()) &&
                !appointmentTime.isAfter(LocalTime.now())) {
            setMessage("Please choose a future time.", true);
            return;
        }

        if (notesArea.getText().length() > 1000) {
            setMessage("Notes cannot exceed 1000 characters.", true);
            return;
        }

        ObjectNode requestData = mapper.createObjectNode();

        requestData.put("barberId", barber.id);
        requestData.put("serviceId", service.id);
        requestData.put(
                "appointmentDate",
                datePicker.getValue().toString()
        );
        requestData.put("startTime", appointmentTime.toString());
        requestData.put("customerNotes", notesArea.getText());

        button.setDisable(true);
        setMessage("Booking your appointment...", false);

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API + "/api/appointments"))
                        .header("Authorization", authorizationHeader)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(
                                mapper.writeValueAsString(requestData)
                        ))
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 201) {
                    throw new Exception(
                            "Booking failed (HTTP " +
                                    response.statusCode() + "): " +
                                    response.body()
                    );
                }

                return response.body();
            }
        };

        task.setOnSucceeded(event -> {

            button.setDisable(false);

            setMessage(
                    "Appointment booked successfully! Your appointment is pending confirmation.",
                    false
            );

            barberBox.getItems().clear();
            barberBox.setValue(null);
            serviceBox.setValue(null);
            datePicker.setValue(null);
            timeField.clear();
            notesArea.clear();

            showAvailabilityHint(
                    "Select a new service, date and time to check availability."
            );
        });

        task.setOnFailed(event -> {

            button.setDisable(false);

            setMessage(
                    task.getException().getMessage(),
                    true
            );

            checkAvailability();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void setMessage(String text, boolean error) {

        message.setText(text);

        message.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: " +
                (error ? RED : GOLD) + ";"
        );
    }

    private static class LookupItem {

        private final long id;
        private final String name;

        public LookupItem(long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class AvailabilityItem {

        private final long id;
        private final String name;
        private final boolean available;
        private final String message;

        public AvailabilityItem(
                long id,
                String name,
                boolean available,
                String message) {

            this.id = id;
            this.name = name;
            this.available = available;
            this.message = message;
        }
    }
}
