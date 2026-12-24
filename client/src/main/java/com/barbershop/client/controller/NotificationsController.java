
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

public class NotificationsController {

    private static final String GOLD = "#D6B45C";
    private static final String MUTED = "#AAAAAA";
    private static final String API =
            "http://localhost:8081/api/notifications";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private VBox notificationList;
    private Label message;
    private Label totalLabel;
    private Label unreadLabel;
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
        Label title = new Label("MY NOTIFICATIONS");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Stay updated with your appointments and booking activity."
        );
        subtitle.getStyleClass().add("muted-label");
        subtitle.setWrapText(true);

        VBox heading = new VBox(8, title, subtitle);

        // Notification statistics
        totalLabel = new Label("Total: --");
        unreadLabel = new Label("Unread: --");

        totalLabel.getStyleClass().add("section-title");

        unreadLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        HBox statistics = new HBox(
                25,
                totalLabel,
                unreadLabel
        );

        statistics.setAlignment(Pos.CENTER_LEFT);
        statistics.setPadding(new Insets(18));
        statistics.getStyleClass().add("content-card");

        // Notification history heading
        Label sectionTitle = new Label("NOTIFICATION HISTORY");
        sectionTitle.getStyleClass().add("section-title");

        refreshButton = new Button("↻  Refresh");
        refreshButton.getStyleClass().add("secondary-button");

        refreshButton.setOnAction(event ->
                loadNotifications(authorizationHeader)
        );

        Region sectionSpacer = new Region();
        HBox.setHgrow(sectionSpacer, Priority.ALWAYS);

        HBox sectionHeader = new HBox(
                sectionTitle,
                sectionSpacer,
                refreshButton
        );

        sectionHeader.setAlignment(Pos.CENTER_LEFT);

        // Message
        message = new Label("Loading notifications...");
        message.getStyleClass().add("muted-label");
        message.setWrapText(true);
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        // Notification cards
        notificationList = new VBox(15);
        notificationList.setPadding(new Insets(5, 0, 25, 0));
        notificationList.setFillWidth(true);

        VBox content = new VBox(
                22,
                heading,
                statistics,
                sectionHeader,
                message,
                notificationList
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

        stage.setTitle("Barbershop - Notifications");
        stage.setScene(scene);
        stage.show();

        loadNotifications(authorizationHeader);
    }

    // Load all notifications
    private void loadNotifications(String authorizationHeader) {

        message.setText("Loading notifications...");
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        notificationList.getChildren().clear();

        totalLabel.setText("Total: Loading...");
        unreadLabel.setText("Unread: Loading...");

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
                            "Could not load notifications. HTTP "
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

                JsonNode notifications =
                        mapper.readTree(task.getValue());

                notificationList.getChildren().clear();

                if (!notifications.isArray()) {
                    throw new Exception(
                            "Invalid notification response from server."
                    );
                }

                if (notifications.isEmpty()) {

                    totalLabel.setText("Total: 0");
                    unreadLabel.setText("Unread: 0");

                    message.setText("You have no notifications.");
                    message.setStyle(
                            "-fx-text-fill: " + MUTED + ";"
                    );

                    showEmptyState();
                    return;
                }

                int unreadCount = 0;

                for (JsonNode notification : notifications) {

                    boolean isRead =
                            notification.path("read").asBoolean(false);

                    if (!isRead) {
                        unreadCount++;
                    }
                }

                totalLabel.setText(
                        "Total: " + notifications.size()
                );

                unreadLabel.setText(
                        "Unread: " + unreadCount
                );

                message.setText(
                        "Here are your latest notifications."
                );

                message.setStyle(
                        "-fx-text-fill: " + MUTED + ";"
                );

                for (JsonNode notification : notifications) {

                    String id =
                            notification.path("id").asText();

                    String appointmentId =
                            notification.path("appointmentId").asText();

                    String notificationMessage =
                            notification.path("message").asText(
                                    "You have a new notification."
                            );

                    String type =
                            notification.path("type").asText("GENERAL");

                    boolean isRead =
                            notification.path("read").asBoolean(false);

                    String createdAt =
                            notification.path("createdAt").asText();

                    notificationList.getChildren().add(
                            createNotificationCard(
                                    id,
                                    appointmentId,
                                    notificationMessage,
                                    type,
                                    isRead,
                                    createdAt,
                                    authorizationHeader
                            )
                    );
                }

            } catch (Exception e) {

                message.setText(
                        "Error displaying notifications: "
                                + e.getMessage()
                );

                message.setStyle("-fx-text-fill: #E57373;");
            }
        });

        task.setOnFailed(event -> {

            refreshButton.setDisable(false);

            totalLabel.setText("Total: --");
            unreadLabel.setText("Unread: --");

            message.setText(
                    "Error: " + task.getException().getMessage()
            );

            message.setStyle("-fx-text-fill: #E57373;");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Create individual notification card
    private VBox createNotificationCard(
            String id,
            String appointmentId,
            String notificationMessage,
            String type,
            boolean isRead,
            String createdAt,
            String authorizationHeader) {

        Label icon = new Label(isRead ? "✓" : "●");

        icon.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: "
                        + (isRead ? "#70C99A" : GOLD) + ";"
        );

        Label typeLabel = new Label(type.replace("_", " "));
        typeLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GOLD + ";"
        );

        Label statusLabel = new Label(
                isRead ? "READ" : "UNREAD"
        );

        statusLabel.setPadding(new Insets(6, 12, 6, 12));

        statusLabel.setStyle(
                "-fx-background-color: "
                        + (isRead ? "#286348" : "#805C22") + ";" +
                "-fx-background-radius: 15;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(
                12,
                icon,
                typeLabel,
                spacer,
                statusLabel
        );

        topRow.setAlignment(Pos.CENTER_LEFT);

        Label notificationText =
                new Label(notificationMessage);

        notificationText.setWrapText(true);
        notificationText.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label appointmentLabel = new Label(
                "Appointment ID: " + appointmentId
        );
        appointmentLabel.getStyleClass().add("muted-label");

        Label dateLabel = new Label(
                "Date: " + createdAt
        );
        dateLabel.getStyleClass().add("muted-label");

        VBox details = new VBox(
                10,
                notificationText,
                appointmentLabel,
                dateLabel
        );

        VBox card = new VBox(16, topRow, details);

        card.getStyleClass().add("content-card");
        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);

        // Mark unread notification as read
        if (!isRead) {

            Button markReadButton =
                    new Button("✓  Mark as Read");

            markReadButton.getStyleClass().add("gold-button");

            markReadButton.setOnAction(event ->
                    markAsRead(
                            id,
                            authorizationHeader,
                            markReadButton
                    )
            );

            HBox actionBox = new HBox(markReadButton);
            actionBox.setAlignment(Pos.CENTER_RIGHT);

            card.getChildren().add(actionBox);
        }

        return card;
    }

    // Empty notification state
    private void showEmptyState() {

        Label icon = new Label("🔔");
        icon.setStyle("-fx-font-size: 42px;");

        Label title = new Label("All caught up!");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Your notifications will appear here when available."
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

        notificationList.getChildren().add(emptyBox);
    }

    // Mark notification as read
    private void markAsRead(
            String notificationId,
            String authorizationHeader,
            Button markReadButton) {

        markReadButton.setDisable(true);

        message.setText("Updating notification...");
        message.setStyle("-fx-text-fill: " + GOLD + ";");

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(
                                API + "/" + notificationId + "/read"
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
                            "Could not mark notification as read. HTTP "
                                    + response.statusCode()
                                    + ": " + response.body()
                    );
                }

                return response.body();
            }
        };

        task.setOnSucceeded(event -> {

            message.setText(
                    "Notification marked as read successfully!"
            );

            message.setStyle("-fx-text-fill: #70C99A;");

            loadNotifications(authorizationHeader);
        });

        task.setOnFailed(event -> {

            markReadButton.setDisable(false);

            message.setText(
                    "Update failed: "
                            + task.getException().getMessage()
            );

            message.setStyle("-fx-text-fill: #E57373;");

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Notification Error");
            alert.setHeaderText("Could not update notification");

            alert.setContentText(
                    task.getException().getMessage()
            );

            alert.getDialogPane().setStyle(
                    "-fx-background-color: #222222;"
            );

            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
