
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboardController {

    private static final String API =
            "http://localhost:8081/api";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private Stage stage;
    private String fullName;
    private String authorizationHeader;
    private Runnable logoutAction;

    // Appointments
    private VBox appointmentList;
    private Label appointmentMessage;
    private TextField appointmentSearchField;
    private DatePicker appointmentDateFilter;
    private ComboBox<String> appointmentStatusFilter;
    private JsonNode allAppointments;

    // Reports
    private DatePicker reportStartDate;
    private DatePicker reportEndDate;
    private Label reportMessage;
    private VBox reportResults;

    // Services
    private VBox serviceList;
    private Label serviceMessage;

    // =========================================================
    // MAIN ENTRY POINT
    // =========================================================

    public void show(
            Stage stage,
            String fullName,
            String email,
            String authorizationHeader,
            Runnable logoutAction) {

        this.stage = stage;
        this.fullName = fullName;
        this.authorizationHeader = authorizationHeader;
        this.logoutAction = logoutAction;

        showDashboard();

        loadAppointments();
        loadServices();
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    private void showDashboard() {

        Label brand = new Label("✂  THE BARBER'S LEDGER");
        brand.getStyleClass().add("page-title");

        Label title = new Label("ADMINISTRATION");
        title.getStyleClass().add("section-title");

        Label welcome = new Label("Welcome, " + fullName);
        welcome.getStyleClass().add("muted-label");

        Button logoutButton = createButton("Log Out", true);

        logoutButton.setOnAction(e -> {
            if (logoutAction != null) {
                logoutAction.run();
            }
        });

        HBox header = new HBox(20, welcome, logoutButton);
        header.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(welcome, Priority.ALWAYS);

        VBox heading = new VBox(8, brand, title, header);
        heading.setPadding(new Insets(20));
        heading.getStyleClass().add("panel");

        Tab appointmentsTab = new Tab("Appointments");
        appointmentsTab.setClosable(false);
        appointmentsTab.setContent(createAppointmentsView());

        Tab reportsTab = new Tab("Reports");
        reportsTab.setClosable(false);
        reportsTab.setContent(createReportsView());

        Tab servicesTab = new Tab("Manage Services");
        servicesTab.setClosable(false);
        servicesTab.setContent(createServicesView());

        Tab barbersTab = new Tab("Manage Barbers");
        barbersTab.setClosable(false);
        barbersTab.setContent(
                new ManageBarbersController()
                        .createView(authorizationHeader)
        );

        Tab schedulesTab = new Tab("Manage Schedules");
        schedulesTab.setClosable(false);
        schedulesTab.setContent(
                new ManageBarberSchedulesController()
                        .createView(authorizationHeader)
        );

        TabPane tabPane = new TabPane(
                appointmentsTab,
                reportsTab,
                servicesTab,
                barbersTab,
                schedulesTab
        );

        VBox root = new VBox(15, heading, tabPane);
        root.setPadding(new Insets(18));

        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Scene scene = new Scene(root, 1150, 750);

        AppTheme.apply(scene);

        stage.setTitle("Barbershop - Admin Dashboard");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    // =========================================================
    // APPOINTMENTS VIEW
    // =========================================================

    private VBox createAppointmentsView() {

        Label heading = sectionTitle("Appointment Management");

        appointmentSearchField = new TextField();
        appointmentSearchField.setPromptText(
                "Search customer, barber, service or ID"
        );
        appointmentSearchField.setPrefWidth(300);

        appointmentSearchField.setOnAction(
                e -> applyAppointmentFilters()
        );

        appointmentDateFilter = new DatePicker();
        appointmentDateFilter.setPromptText("Filter by date");

        appointmentStatusFilter = new ComboBox<>();
        appointmentStatusFilter.getItems().addAll(
                "All Statuses",
                "PENDING",
                "CONFIRMED",
                "COMPLETED",
                "CANCELLED",
                "NO_SHOW"
        );

        appointmentStatusFilter.setValue("All Statuses");

        Button searchButton = createButton("Search", true);
        searchButton.setOnAction(
                e -> applyAppointmentFilters()
        );

        Button clearButton = createButton("Clear Filters", false);
        clearButton.setOnAction(e -> {
            appointmentSearchField.clear();
            appointmentDateFilter.setValue(null);
            appointmentStatusFilter.setValue("All Statuses");
            applyAppointmentFilters();
        });

        Button refreshButton = createButton("Refresh", false);
        refreshButton.setOnAction(e -> loadAppointments());

        FlowPane filters = new FlowPane(
                10,
                10,
                appointmentSearchField,
                appointmentDateFilter,
                appointmentStatusFilter,
                searchButton,
                clearButton,
                refreshButton
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        appointmentMessage = mutedLabel("Loading appointments...");

        appointmentList = new VBox(12);
        appointmentList.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(appointmentList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        VBox view = new VBox(
                15,
                heading,
                filters,
                appointmentMessage,
                scrollPane
        );

        view.setPadding(new Insets(18));

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return view;
    }

    // =========================================================
    // LOAD APPOINTMENTS
    // =========================================================

    private void loadAppointments() {

        appointmentMessage.setText("Loading appointments...");
        appointmentList.getChildren().clear();

        runAsync(() -> {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API + "/appointments"))
                    .header("Authorization", authorizationHeader)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = send(request);

            if (response.statusCode() != 200) {
                showAppointmentMessage(
                        "Could not load appointments. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
                return;
            }

            JsonNode result = mapper.readTree(response.body());

            Platform.runLater(() -> {
                allAppointments = result;
                applyAppointmentFilters();
            });

        }, error -> showAppointmentMessage(
                "Appointment loading error: " + error
        ));
    }

    // =========================================================
    // APPOINTMENT SEARCH AND FILTERS
    // =========================================================

    private void applyAppointmentFilters() {

        if (allAppointments == null || !allAppointments.isArray()) {
            displayAppointments(mapper.createArrayNode());
            return;
        }

        String keyword = appointmentSearchField.getText()
                .trim()
                .toLowerCase();

        LocalDate selectedDate = appointmentDateFilter.getValue();

        String selectedStatus = appointmentStatusFilter.getValue();

        ArrayNode filtered = mapper.createArrayNode();

        for (JsonNode appointment : allAppointments) {

            String id = appointment.path("id").asText("");

            String customer = appointment.path("customerName")
                    .asText("").toLowerCase();

            String barber = appointment.path("barberName")
                    .asText("").toLowerCase();

            String service = appointment.path("serviceName")
                    .asText("").toLowerCase();

            String date = appointment.path("appointmentDate")
                    .asText("");

            String status = appointment.path("status")
                    .asText("");

            boolean matchesKeyword =
                    keyword.isEmpty()
                    || id.contains(keyword)
                    || customer.contains(keyword)
                    || barber.contains(keyword)
                    || service.contains(keyword);

            boolean matchesDate =
                    selectedDate == null
                    || date.startsWith(selectedDate.toString());

            boolean matchesStatus =
                    selectedStatus == null
                    || selectedStatus.equals("All Statuses")
                    || status.equalsIgnoreCase(selectedStatus);

            if (matchesKeyword && matchesDate && matchesStatus) {
                filtered.add(appointment);
            }
        }

        displayAppointments(filtered);
    }

    // =========================================================
    // DISPLAY APPOINTMENTS
    // =========================================================

    private void displayAppointments(JsonNode appointments) {

        appointmentList.getChildren().clear();

        if (appointments == null
                || !appointments.isArray()
                || appointments.isEmpty()) {

            appointmentMessage.setText("No appointments found.");
            return;
        }

        appointmentMessage.setText(
                "Appointments found: " + appointments.size()
        );

        for (JsonNode appointment : appointments) {

            long id = appointment.path("id").asLong();

            String customer = appointment.path("customerName")
                    .asText("Unknown");

            String barber = appointment.path("barberName")
                    .asText("Unknown");

            String service = appointment.path("serviceName")
                    .asText("Unknown");

            String date = appointment.path("appointmentDate")
                    .asText("");

            String start = appointment.path("startTime")
                    .asText("");

            String end = appointment.path("endTime")
                    .asText("");

            String status = appointment.path("status")
                    .asText("UNKNOWN");

            String notes = appointment.path("customerNotes")
                    .asText("");

            Label details = detailLabel(
                    "Appointment #" + id
                            + "\nCustomer: " + customer
                            + "\nBarber: " + barber
                            + "\nService: " + service
                            + "\nDate: " + date
                            + "\nTime: " + start + " - " + end
                            + "\nStatus: " + status
                            + "\nCustomer Notes: " + notes
            );

            Button confirmButton = createButton("Confirm", true);
            Button completeButton =
                    createButton("Mark Completed", true);

            Button cancelButton =
                    createButton("Cancel Appointment", false);

            confirmButton.setOnAction(
                    e -> updateStatus(id, "CONFIRMED")
            );

            completeButton.setOnAction(
                    e -> updateStatus(id, "COMPLETED")
            );

            cancelButton.setOnAction(
                    e -> updateStatus(id, "CANCELLED")
            );

            HBox actions = new HBox(10);
            actions.setAlignment(Pos.CENTER_LEFT);

            if ("PENDING".equalsIgnoreCase(status)) {
                actions.getChildren().addAll(
                        confirmButton,
                        cancelButton
                );

            } else if ("CONFIRMED".equalsIgnoreCase(status)) {
                actions.getChildren().addAll(
                        completeButton,
                        cancelButton
                );
            }

            VBox card = new VBox(12, details, actions);
            card.getStyleClass().add("content-card");
            card.setPadding(new Insets(16));

            appointmentList.getChildren().add(card);
        }
    }

    // =========================================================
    // UPDATE APPOINTMENT STATUS
    // =========================================================

    private void updateStatus(long appointmentId, String newStatus) {

        appointmentMessage.setText(
                "Updating appointment #" + appointmentId + "..."
        );

        runAsync(() -> {

            String encodedStatus = URLEncoder.encode(
                    newStatus,
                    StandardCharsets.UTF_8
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            API + "/appointments/" + appointmentId
                                    + "/status?status=" + encodedStatus
                    ))
                    .header("Authorization", authorizationHeader)
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = send(request);

            if (response.statusCode() == 200) {
                Platform.runLater(() -> {
                    appointmentMessage.setText(
                            "Appointment updated to " + newStatus
                    );
                    loadAppointments();
                });

            } else {
                showAppointmentMessage(
                        "Update failed. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
            }

        }, error -> showAppointmentMessage(
                "Update error: " + error
        ));
    }

    // =========================================================
    // REPORTS VIEW
    // =========================================================

    private VBox createReportsView() {

        Label title = sectionTitle("Appointment Reports");

        Label instruction = mutedLabel(
                "Select a start date and end date to generate your report."
        );

        reportStartDate = new DatePicker(
                LocalDate.now().withDayOfMonth(1)
        );

        reportEndDate = new DatePicker(LocalDate.now());

        Button generateButton =
                createButton("Generate Report", true);

        generateButton.setOnAction(e -> loadReport());

        Button pdfButton = createButton("Download PDF", false);
        pdfButton.setOnAction(e -> downloadReport("pdf"));

        Button excelButton = createButton("Download Excel", false);
        excelButton.setOnAction(e -> downloadReport("excel"));

        HBox dateControls = new HBox(
                10,
                mutedLabel("From:"),
                reportStartDate,
                mutedLabel("To:"),
                reportEndDate
        );

        dateControls.setAlignment(Pos.CENTER_LEFT);

        HBox buttons = new HBox(
                10,
                generateButton,
                pdfButton,
                excelButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        reportMessage = mutedLabel(
                "Choose dates and click Generate Report."
        );

        reportResults = new VBox(12);
        reportResults.setPadding(new Insets(15));

        ScrollPane scrollPane = new ScrollPane(reportResults);
        scrollPane.setFitToWidth(true);

        VBox view = new VBox(
                18,
                title,
                instruction,
                dateControls,
                buttons,
                reportMessage,
                scrollPane
        );

        view.setPadding(new Insets(18));

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return view;
    }

    // =========================================================
    // LOAD REPORT
    // =========================================================

    private void loadReport() {

        LocalDate start = reportStartDate.getValue();
        LocalDate end = reportEndDate.getValue();

        if (start == null || end == null) {
            reportMessage.setText("Please select both dates.");
            return;
        }

        if (start.isAfter(end)) {
            reportMessage.setText(
                    "Start date cannot be after end date."
            );
            return;
        }

        reportMessage.setText("Generating report...");
        reportResults.getChildren().clear();

        runAsync(() -> {

            String url = API + "/reports/appointments"
                    + "?startDate=" + start
                    + "&endDate=" + end;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authorizationHeader)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = send(request);

            if (response.statusCode() != 200) {
                showReportMessage(
                        "Report failed. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
                return;
            }

            JsonNode report = mapper.readTree(response.body());

            Platform.runLater(() -> displayReport(report));

        }, error -> showReportMessage(
                "Report error: " + error
        ));
    }

    // =========================================================
    // DISPLAY REPORT
    // =========================================================

    private void displayReport(JsonNode report) {

        reportResults.getChildren().clear();

        addReportRow(
                "Report Period",
                report.path("startDate").asText()
                        + " to "
                        + report.path("endDate").asText()
        );

        addReportRow(
                "Total Appointments",
                report.path("totalAppointments").asText("0")
        );

        addReportRow(
                "Pending Appointments",
                report.path("pendingAppointments").asText("0")
        );

        addReportRow(
                "Confirmed Appointments",
                report.path("confirmedAppointments").asText("0")
        );

        addReportRow(
                "Completed Appointments",
                report.path("completedAppointments").asText("0")
        );

        addReportRow(
                "Cancelled Appointments",
                report.path("cancelledAppointments").asText("0")
        );

        addReportRow(
                "No-Show Appointments",
                report.path("noShowAppointments").asText("0")
        );

        addReportRow(
                "Total Income",
                report.path("totalIncome").asText("0") + " ETB"
        );

        reportMessage.setText("Report generated successfully.");
    }

    private void addReportRow(String heading, String value) {

        Label label = detailLabel(heading + ": " + value);

        label.setPadding(new Insets(14));
        label.setMaxWidth(Double.MAX_VALUE);
        label.getStyleClass().add("content-card");

        reportResults.getChildren().add(label);
    }

    // =========================================================
    // DOWNLOAD PDF OR EXCEL REPORT
    // =========================================================

    private void downloadReport(String format) {

        LocalDate start = reportStartDate.getValue();
        LocalDate end = reportEndDate.getValue();

        if (start == null || end == null) {
            reportMessage.setText("Please select both dates.");
            return;
        }

        if (start.isAfter(end)) {
            reportMessage.setText(
                    "Start date cannot be after end date."
            );
            return;
        }

        boolean pdf = format.equalsIgnoreCase("pdf");

        String extension = pdf ? ".pdf" : ".xlsx";
        String endpoint = pdf ? "pdf" : "excel";

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Save Appointment Report");
        chooser.setInitialFileName(
                "appointment-report" + extension
        );

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        pdf ? "PDF Files" : "Excel Files",
                        "*" + extension
                )
        );

        File selectedFile = chooser.showSaveDialog(stage);

        if (selectedFile == null) {
            reportMessage.setText("Download cancelled.");
            return;
        }

        reportMessage.setText("Downloading report...");

        runAsync(() -> {

            String url = API + "/reports/appointments/"
                    + endpoint
                    + "?startDate=" + start
                    + "&endDate=" + end;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", authorizationHeader)
                    .GET()
                    .build();

            HttpResponse<byte[]> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofByteArray()
            );

            if (response.statusCode() != 200) {

                String error = new String(
                        response.body(),
                        StandardCharsets.UTF_8
                );

                showReportMessage(
                        "Download failed. HTTP "
                                + response.statusCode()
                                + ": " + error
                );
                return;
            }

            Files.write(
                    selectedFile.toPath(),
                    response.body()
            );

            Platform.runLater(() -> reportMessage.setText(
                    "Report saved: " + selectedFile.getAbsolutePath()
            ));

        }, error -> showReportMessage(
                "Download error: " + error
        ));
    }

    // =========================================================
    // MANAGE SERVICES VIEW
    // =========================================================

    private VBox createServicesView() {

        Label title = sectionTitle("Manage Services");

        Button addButton = createButton("Add New Service", true);
        addButton.setOnAction(e -> openServiceForm(null));

        Button refreshButton = createButton("Refresh Services", false);
        refreshButton.setOnAction(e -> loadServices());

        HBox controls = new HBox(10, addButton, refreshButton);

        serviceMessage = mutedLabel("Loading services...");

        serviceList = new VBox(12);
        serviceList.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(serviceList);
        scrollPane.setFitToWidth(true);

        VBox view = new VBox(
                15,
                title,
                controls,
                serviceMessage,
                scrollPane
        );

        view.setPadding(new Insets(18));

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return view;
    }

    // =========================================================
    // LOAD SERVICES
    // =========================================================

    private void loadServices() {

        serviceMessage.setText("Loading services...");
        serviceList.getChildren().clear();

        runAsync(() -> {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API + "/services"))
                    .header("Authorization", authorizationHeader)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = send(request);

            if (response.statusCode() != 200) {
                showServiceMessage(
                        "Could not load services. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
                return;
            }

            JsonNode services = mapper.readTree(response.body());

            Platform.runLater(() -> displayServices(services));

        }, error -> showServiceMessage(
                "Service loading error: " + error
        ));
    }

    // =========================================================
    // DISPLAY SERVICES
    // =========================================================

    private void displayServices(JsonNode services) {

        serviceList.getChildren().clear();

        if (services == null
                || !services.isArray()
                || services.isEmpty()) {

            serviceMessage.setText("No services found.");
            return;
        }

        serviceMessage.setText(
                "Total services: " + services.size()
        );

        for (JsonNode service : services) {

            long id = service.path("id").asLong();

            String name = service.path("name")
                    .asText("Unnamed");

            String description = service.path("description")
                    .asText("");

            String price = service.path("price")
                    .asText("0");

            String duration = service.path("durationMinutes")
                    .asText("0");

            boolean active = service.path("active")
                    .asBoolean(false);

            Label details = detailLabel(
                    "Service #" + id
                            + "\nName: " + name
                            + "\nDescription: " + description
                            + "\nPrice: " + price + " ETB"
                            + "\nDuration: " + duration + " minutes"
                            + "\nStatus: " + (active ? "ACTIVE" : "INACTIVE")
            );

            Button editButton = createButton("Edit", true);
            editButton.setOnAction(
                    e -> openServiceForm(service)
            );

            Button deactivateButton =
                    createButton("Deactivate", false);

            deactivateButton.setOnAction(
                    e -> deactivateService(id)
            );

            HBox actions = new HBox(10, editButton);

            if (active) {
                actions.getChildren().add(deactivateButton);
            }

            VBox card = new VBox(12, details, actions);
            card.setPadding(new Insets(16));
            card.getStyleClass().add("content-card");

            serviceList.getChildren().add(card);
        }
    }

    // =========================================================
    // ADD OR EDIT SERVICE FORM
    // =========================================================

    private void openServiceForm(JsonNode existingService) {

        boolean editing = existingService != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Service" : "Add New Service"
        );

        dialog.setHeaderText(
                editing
                        ? "Update service information"
                        : "Enter the new service information"
        );

        ButtonType saveButton = new ButtonType(
                editing ? "Update" : "Save",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Example: Haircut");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Service description");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);

        TextField priceField = new TextField();
        priceField.setPromptText("Example: 150");

        TextField durationField = new TextField();
        durationField.setPromptText("Example: 30");

        if (editing) {

            nameField.setText(
                    existingService.path("name").asText("")
            );

            descriptionField.setText(
                    existingService.path("description").asText("")
            );

            priceField.setText(
                    existingService.path("price").asText("")
            );

            durationField.setText(
                    existingService.path("durationMinutes").asText("")
            );
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.add(new Label("Service Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionField, 1, 1);

        grid.add(new Label("Price (ETB):"), 0, 2);
        grid.add(priceField, 1, 2);

        grid.add(new Label("Duration (minutes):"), 0, 3);
        grid.add(durationField, 1, 3);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(descriptionField, Priority.ALWAYS);
        GridPane.setHgrow(priceField, Priority.ALWAYS);
        GridPane.setHgrow(durationField, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(button -> {

            if (button != saveButton) {
                return;
            }

            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();
            String priceText = priceField.getText().trim();
            String durationText = durationField.getText().trim();

            if (name.length() < 2 || name.length() > 100) {
                showServiceMessage(
                        "Service name must contain 2 to 100 characters."
                );
                return;
            }

            if (description.length() > 500) {
                showServiceMessage(
                        "Description cannot exceed 500 characters."
                );
                return;
            }

            BigDecimal price;
            int duration;

            try {
                price = new BigDecimal(priceText);

                if (price.compareTo(BigDecimal.ZERO) <= 0) {
                    showServiceMessage(
                            "Price must be greater than zero."
                    );
                    return;
                }

            } catch (NumberFormatException ex) {
                showServiceMessage("Enter a valid service price.");
                return;
            }

            try {
                duration = Integer.parseInt(durationText);

                if (duration < 1) {
                    showServiceMessage(
                            "Duration must be at least 1 minute."
                    );
                    return;
                }

            } catch (NumberFormatException ex) {
                showServiceMessage(
                        "Enter a valid duration in minutes."
                );
                return;
            }

            Map<String, Object> serviceData = new HashMap<>();
            serviceData.put("name", name);
            serviceData.put("description", description);
            serviceData.put("price", price);
            serviceData.put("durationMinutes", duration);

            saveService(
                    editing
                            ? existingService.path("id").asLong()
                            : null,
                    serviceData
            );
        });
    }

    // =========================================================
    // SAVE SERVICE
    // =========================================================

    private void saveService(
            Long serviceId,
            Map<String, Object> serviceData) {

        boolean editing = serviceId != null;

        serviceMessage.setText(
                editing ? "Updating service..." : "Creating service..."
        );

        runAsync(() -> {

            String json = mapper.writeValueAsString(serviceData);

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(
                            editing
                                    ? API + "/services/" + serviceId
                                    : API + "/services"
                    ))
                    .header("Authorization", authorizationHeader)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");

            if (editing) {
                builder.PUT(
                        HttpRequest.BodyPublishers.ofString(json)
                );
            } else {
                builder.POST(
                        HttpRequest.BodyPublishers.ofString(json)
                );
            }

            HttpResponse<String> response = send(builder.build());

            if (response.statusCode() == 200
                    || response.statusCode() == 201) {

                Platform.runLater(() -> {
                    serviceMessage.setText(
                            editing
                                    ? "Service updated successfully."
                                    : "Service created successfully."
                    );
                    loadServices();
                });

            } else {
                showServiceMessage(
                        "Save failed. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
            }

        }, error -> showServiceMessage(
                "Service save error: " + error
        ));
    }

    // =========================================================
    // DEACTIVATE SERVICE
    // =========================================================

    private void deactivateService(long serviceId) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Deactivate Service");
        confirmation.setHeaderText(
                "Deactivate service #" + serviceId + "?"
        );

        confirmation.setContentText(
                "This service will no longer be available for new bookings."
        );

        confirmation.showAndWait().ifPresent(result -> {

            if (result != ButtonType.OK) {
                return;
            }

            serviceMessage.setText("Deactivating service...");

            runAsync(() -> {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API + "/services/" + serviceId))
                        .header("Authorization", authorizationHeader)
                        .DELETE()
                        .build();

                HttpResponse<String> response = send(request);

                if (response.statusCode() >= 200
                        && response.statusCode() < 300) {

                    Platform.runLater(() -> {
                        serviceMessage.setText(
                                "Service deactivated successfully."
                        );
                        loadServices();
                    });

                } else {
                    showServiceMessage(
                            "Deactivation failed. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }

            }, error -> showServiceMessage(
                    "Deactivation error: " + error
            ));
        });
    }

    // =========================================================
    // COMMON HTTP METHOD
    // =========================================================

    private HttpResponse<String> send(
            HttpRequest request) throws Exception {

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    // =========================================================
    // BACKGROUND THREAD HELPER
    // =========================================================

    private void runAsync(
            CheckedTask task,
            java.util.function.Consumer<String> errorHandler) {

        Thread thread = new Thread(() -> {

            try {
                task.run();

            } catch (Exception ex) {

                String message = ex.getMessage() == null
                        ? ex.getClass().getSimpleName()
                        : ex.getMessage();

                Platform.runLater(
                        () -> errorHandler.accept(message)
                );
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    @FunctionalInterface
    private interface CheckedTask {
        void run() throws Exception;
    }

    // =========================================================
    // DESIGN HELPERS
    // =========================================================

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

    private Label detailLabel(String text) {

        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("muted-label");

        return label;
    }

    private Button createButton(String text, boolean primary) {

        Button button = new Button(text);
        button.setCursor(javafx.scene.Cursor.HAND);
        button.setPadding(new Insets(10, 16, 10, 16));

        button.getStyleClass().add(
                primary ? "gold-button" : "secondary-button"
        );

        return button;
    }

    // =========================================================
    // MESSAGE HELPERS
    // =========================================================

    private void showAppointmentMessage(String message) {
        Platform.runLater(
                () -> appointmentMessage.setText(message)
        );
    }

    private void showReportMessage(String message) {
        Platform.runLater(
                () -> reportMessage.setText(message)
        );
    }

    private void showServiceMessage(String message) {
        Platform.runLater(
                () -> serviceMessage.setText(message)
        );
    }
}
