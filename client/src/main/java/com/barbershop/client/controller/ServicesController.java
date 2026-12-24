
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

public class ServicesController {

    private static final String GOLD = "#D6B45C";
    private static final String MUTED = "#AAAAAA";

    private static final String API =
            "http://localhost:8081/api/services/active";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private VBox serviceList;
    private Label message;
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

        // Dashboard button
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

        // Booking button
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
        Label title = new Label("OUR SERVICES");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Discover our professional grooming and barbering services."
        );
        subtitle.getStyleClass().add("muted-label");
        subtitle.setWrapText(true);

        VBox heading = new VBox(8, title, subtitle);

        // List heading
        countLabel = new Label("Available services");
        countLabel.getStyleClass().add("section-title");

        refreshButton = new Button("↻  Refresh");
        refreshButton.getStyleClass().add("secondary-button");

        refreshButton.setOnAction(event -> loadServices());

        Region listSpacer = new Region();
        HBox.setHgrow(listSpacer, Priority.ALWAYS);

        HBox listHeader = new HBox(
                12,
                countLabel,
                listSpacer,
                refreshButton
        );

        listHeader.setAlignment(Pos.CENTER_LEFT);

        // Loading message
        message = new Label("Loading available services...");
        message.getStyleClass().add("muted-label");
        message.setWrapText(true);
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        // Service cards
        serviceList = new VBox(16);
        serviceList.setPadding(new Insets(5, 0, 25, 0));
        serviceList.setFillWidth(true);

        VBox content = new VBox(
                22,
                heading,
                listHeader,
                message,
                serviceList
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

        stage.setTitle("Barbershop - Available Services");
        stage.setScene(scene);
        stage.show();

        loadServices();
    }

    // Load active services from backend
    private void loadServices() {

        message.setText("Loading available services...");
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        serviceList.getChildren().clear();
        countLabel.setText("Loading services...");
        refreshButton.setDisable(true);

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new Exception(
                            "Could not load services. HTTP "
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
                JsonNode services = mapper.readTree(task.getValue());

                serviceList.getChildren().clear();

                if (!services.isArray() || services.isEmpty()) {

                    countLabel.setText("0 services");

                    message.setText(
                            "No services are currently available."
                    );

                    message.setStyle(
                            "-fx-text-fill: " + MUTED + ";"
                    );

                    showEmptyState();
                    return;
                }

                countLabel.setText(
                        services.size() + " available service(s)"
                );

                message.setText(
                        "Choose from our professional services:"
                );

                message.setStyle(
                        "-fx-text-fill: " + MUTED + ";"
                );

                for (JsonNode service : services) {

                    String name =
                            service.path("name").asText("Service");

                    String description =
                            service.path("description")
                                    .asText(
                                            "Professional barbershop service."
                                    );

                    String price =
                            service.path("price").asText("0");

                    String duration =
                            service.path("durationMinutes").asText("0");

                    serviceList.getChildren().add(
                            createServiceCard(
                                    name,
                                    description,
                                    price,
                                    duration
                            )
                    );
                }

            } catch (Exception e) {

                message.setText(
                        "Error displaying services: " + e.getMessage()
                );

                message.setStyle("-fx-text-fill: #E57373;");
            }
        });

        task.setOnFailed(event -> {

            refreshButton.setDisable(false);
            countLabel.setText("Services unavailable");

            message.setText(
                    task.getException().getMessage()
            );

            message.setStyle("-fx-text-fill: #E57373;");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Individual service card
    private VBox createServiceCard(
            String name,
            String description,
            String price,
            String duration) {

        Label serviceIcon = new Label("✂");
        serviceIcon.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label serviceName = new Label(name.toUpperCase());
        serviceName.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label serviceDescription = new Label(description);
        serviceDescription.setWrapText(true);
        serviceDescription.getStyleClass().add("muted-label");

        VBox nameBox = new VBox(
                7,
                serviceName,
                serviceDescription
        );

        VBox iconBox = new VBox(serviceIcon);
        iconBox.setAlignment(Pos.TOP_CENTER);
        iconBox.setMinWidth(48);

        HBox topRow = new HBox(16, iconBox, nameBox);
        topRow.setAlignment(Pos.TOP_LEFT);

        // Price
        Label priceTitle = new Label("PRICE");
        priceTitle.getStyleClass().add("muted-label");
        priceTitle.setStyle("-fx-font-size: 10px;");

        Label priceValue = new Label(price + " ETB");
        priceValue.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        VBox priceBox = new VBox(5, priceTitle, priceValue);

        // Duration
        Label durationTitle = new Label("DURATION");
        durationTitle.getStyleClass().add("muted-label");
        durationTitle.setStyle("-fx-font-size: 10px;");

        Label durationValue =
                new Label(duration + " minutes");

        durationValue.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        VBox durationBox = new VBox(
                5,
                durationTitle,
                durationValue
        );

        HBox information = new HBox(
                30,
                priceBox,
                durationBox
        );

        information.setAlignment(Pos.CENTER_LEFT);

        Separator separator = new Separator();

        VBox card = new VBox(
                17,
                topRow,
                separator,
                information
        );

        card.getStyleClass().add("content-card");
        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // Empty services state
    private void showEmptyState() {

        Label icon = new Label("✂");
        icon.setStyle(
                "-fx-font-size: 42px;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label title = new Label("No services available");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Please check again later."
        );
        description.getStyleClass().add("muted-label");

        VBox emptyBox = new VBox(
                12,
                icon,
                title,
                description
        );

        emptyBox.getStyleClass().add("content-card");
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(40));

        serviceList.getChildren().add(emptyBox);
    }
}
