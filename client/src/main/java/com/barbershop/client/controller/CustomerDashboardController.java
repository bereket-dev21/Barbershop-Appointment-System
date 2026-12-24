
package com.barbershop.client.controller;

import com.barbershop.client.AppTheme;
import com.barbershop.client.MainApp;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

public class CustomerDashboardController {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private Label totalLabel;
    private Label pendingLabel;
    private Label confirmedLabel;
    private Label completedLabel;
    private Label cancelledLabel;
    private Label statisticsMessage;

    public void show(
            Stage stage,
            String fullName,
            String email,
            String authorizationHeader) {

        BorderPane root = new BorderPane();

        // HEADER
        Label logo = new Label("✂  THE BARBER'S LEDGER");
        logo.getStyleClass().add("page-title");

        Label headerSubtitle = new Label("CUSTOMER PORTAL");
        headerSubtitle.getStyleClass().add("muted-label");

        VBox brand = new VBox(5, logo, headerSubtitle);

        Label signedIn = new Label("SIGNED IN: " + email);
        signedIn.getStyleClass().add("muted-label");

        Button logoutButton = createButton("LOG OUT", false);

        logoutButton.setOnAction(event -> {
            try {
                new MainApp().start(stage);
            } catch (Exception e) {
                showError("Could not return to the login screen.");
            }
        });

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(
                20, brand, headerSpacer, signedIn, logoutButton
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 35, 22, 35));
        header.getStyleClass().add("panel");

        root.setTop(header);

        // MAIN CONTENT
        VBox content = new VBox(25);
        content.setPadding(new Insets(35));
        content.setMaxWidth(1150);

        // ANIMATED WELCOME SECTION
        VBox welcomeSection = createWelcomeSection();

        // STATISTICS
        Label statisticsTitle = new Label(
                "MY APPOINTMENT STATISTICS"
        );
        statisticsTitle.getStyleClass().add("section-title");

        statisticsMessage = new Label("Loading your statistics...");
        statisticsMessage.getStyleClass().add("muted-label");

        totalLabel = new Label("...");
        pendingLabel = new Label("...");
        confirmedLabel = new Label("...");
        completedLabel = new Label("...");
        cancelledLabel = new Label("...");

        GridPane statisticsGrid = new GridPane();
        statisticsGrid.setHgap(15);
        statisticsGrid.setVgap(15);

        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(33.333);
            column.setHgrow(Priority.ALWAYS);
            statisticsGrid.getColumnConstraints().add(column);
        }

        statisticsGrid.add(
                createStatisticCard("TOTAL APPOINTMENTS", totalLabel), 0, 0
        );

        statisticsGrid.add(
                createStatisticCard("PENDING", pendingLabel), 1, 0
        );

        statisticsGrid.add(
                createStatisticCard("CONFIRMED", confirmedLabel), 2, 0
        );

        statisticsGrid.add(
                createStatisticCard("COMPLETED", completedLabel), 0, 1
        );

        statisticsGrid.add(
                createStatisticCard("CANCELLED", cancelledLabel), 1, 1
        );

        Button refreshButton = createButton(
                "↻  REFRESH STATISTICS", false
        );

        refreshButton.setOnAction(event ->
                loadStatistics(authorizationHeader)
        );

        VBox statisticsSection = new VBox(
                15,
                statisticsTitle,
                statisticsGrid,
                refreshButton,
                statisticsMessage
        );

        // CUSTOMER SERVICES
        Label actionsTitle = new Label("CUSTOMER SERVICES");
        actionsTitle.getStyleClass().add("section-title");

        Button bookButton = createButton("BOOK APPOINTMENT", true);
        Button appointmentsButton = createButton("MY APPOINTMENTS", false);
        Button servicesButton = createButton("VIEW SERVICES", false);
        Button notificationsButton = createButton("NOTIFICATIONS", false);

        bookButton.setOnAction(event ->
                new BookAppointmentController().show(
                        stage, fullName, email, authorizationHeader
                )
        );

        appointmentsButton.setOnAction(event ->
                new MyAppointmentsController().show(
                        stage, fullName, email, authorizationHeader
                )
        );

        servicesButton.setOnAction(event ->
                new ServicesController().show(
                        stage, fullName, email, authorizationHeader
                )
        );

        notificationsButton.setOnAction(event ->
                new NotificationsController().show(
                        stage, fullName, email, authorizationHeader
                )
        );

        VBox actions = new VBox(
                15,
                actionsTitle,

                createActionCard(
                        "01",
                        "BOOK APPOINTMENT",
                        "Choose a barber, service, date and time.",
                        bookButton
                ),

                createActionCard(
                        "02",
                        "MY APPOINTMENTS",
                        "View and manage your bookings.",
                        appointmentsButton
                ),

                createActionCard(
                        "03",
                        "VIEW SERVICES",
                        "Explore available barbershop services.",
                        servicesButton
                ),

                createActionCard(
                        "04",
                        "NOTIFICATIONS",
                        "Check appointment updates and reminders.",
                        notificationsButton
                )
        );

        content.getChildren().addAll(
                welcomeSection,
                createDivider(),
                statisticsSection,
                createDivider(),
                actions
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setStyle(
                "-fx-background: #111111;" +
                "-fx-background-color: #111111;"
        );

        StackPane center = new StackPane(scrollPane);
        center.setAlignment(Pos.TOP_CENTER);

        root.setCenter(center);

        Scene scene = new Scene(root, 1200, 850);

        AppTheme.apply(scene);

        stage.setTitle("The Barber's Ledger - Customer Portal");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.show();

        loadStatistics(authorizationHeader);
    }

    // ==========================================
    // ANIMATED CUSTOMER WELCOME SECTION
    // ==========================================

    private VBox createWelcomeSection() {

        Label portalLabel = new Label("CUSTOMER PORTAL");
        portalLabel.setStyle(
                "-fx-text-fill: #D6B45C;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 3px;"
        );

        Label welcomeTitle = new Label("Welcome Back!");
        welcomeTitle.setWrapText(true);
        welcomeTitle.setStyle(
                "-fx-text-fill: #F5D98B;" +
                "-fx-font-size: 38px;" +
                "-fx-font-weight: bold;"
        );

        Label welcomeSubtitle = new Label(
                "We're Glad You're Here."
        );
        welcomeSubtitle.setWrapText(true);
        welcomeSubtitle.setStyle(
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;"
        );

        Label description = new Label(
                "Your perfect look starts with the perfect appointment. " +
                "Explore our services, choose your favorite barber, " +
                "and book your next grooming experience with ease."
        );
        description.setWrapText(true);
        description.setMaxWidth(760);
        description.setStyle(
                "-fx-text-fill: #D0D0D0;" +
                "-fx-font-size: 15px;" +
                "-fx-line-spacing: 6px;"
        );

        Label slogan = new Label(
                "Look Sharp. Feel Confident. Stay Stylish."
        );
        slogan.setWrapText(true);
        slogan.setStyle(
                "-fx-text-fill: #E8C77A;" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;"
        );

        // DECORATIVE BARBERSHOP STICKERS
        Label scissorsSticker = createSticker("✂️");
        Label barberSticker = createSticker("💈");
        Label razorSticker = createSticker("🪒");

        HBox stickers = new HBox(
                16,
                scissorsSticker,
                barberSticker,
                razorSticker
        );

        stickers.setAlignment(Pos.CENTER);

        VBox welcomeText = new VBox(
                13,
                portalLabel,
                welcomeTitle,
                welcomeSubtitle,
                description,
                slogan
        );

        welcomeText.setAlignment(Pos.CENTER_LEFT);

        VBox welcomeCard = new VBox(
                22,
                welcomeText,
                stickers
        );

        welcomeCard.setPadding(new Insets(35, 38, 35, 38));
        welcomeCard.setMaxWidth(Double.MAX_VALUE);
        welcomeCard.setAlignment(Pos.CENTER_LEFT);

        welcomeCard.setStyle(
                "-fx-background-color: linear-gradient(" +
                "to bottom right, #29251B, #171717 65%, #242016);" +
                "-fx-background-radius: 18px;" +
                "-fx-border-color: #A98743;" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 18px;"
        );

        // START ENTRANCE ANIMATION
        playWelcomeAnimation(welcomeCard);

        // START STICKER ANIMATIONS
        pulseSticker(scissorsSticker, 1.15);
        pulseSticker(barberSticker, 1.10);
        pulseSticker(razorSticker, 1.15);

        return welcomeCard;
    }

    private Label createSticker(String emoji) {

        Label sticker = new Label(emoji);

        sticker.setAlignment(Pos.CENTER);
        sticker.setMinSize(65, 65);
        sticker.setPrefSize(65, 65);
        sticker.setMaxSize(65, 65);

        sticker.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-background-color: #30291C;" +
                "-fx-background-radius: 18px;" +
                "-fx-border-color: #B58A3B;" +
                "-fx-border-radius: 18px;" +
                "-fx-border-width: 1.2px;"
        );

        return sticker;
    }

    private void playWelcomeAnimation(Node node) {

        node.setOpacity(0);
        node.setTranslateY(25);

        FadeTransition fade = new FadeTransition(
                Duration.millis(1100), node
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(
                Duration.millis(1100), node
        );

        slide.setFromY(25);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition entrance = new ParallelTransition(
                fade,
                slide
        );

        entrance.play();
    }

    private void pulseSticker(Node sticker, double scale) {

        ScaleTransition pulse = new ScaleTransition(
                Duration.millis(1100), sticker
        );

        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(scale);
        pulse.setToY(scale);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(ScaleTransition.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);

        pulse.play();
    }

    // ==========================================
    // STATISTICS CARDS
    // ==========================================

    private VBox createStatisticCard(
            String heading,
            Label valueLabel) {

        Label title = new Label(heading);
        title.getStyleClass().add("muted-label");

        valueLabel.setStyle(
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #E8C77A;"
        );

        VBox card = new VBox(12, title, valueLabel);
        card.setPadding(new Insets(20));
        card.setMinHeight(105);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("stat-card");

        return card;
    }

    // ==========================================
    // CUSTOMER ACTION CARDS
    // ==========================================

    private VBox createActionCard(
            String number,
            String heading,
            String description,
            Button button) {

        Label numberLabel = new Label(number);
        numberLabel.setStyle(
                "-fx-text-fill: #E8C77A;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );

        Label title = new Label(heading);
        title.getStyleClass().add("section-title");

        Label details = new Label(description);
        details.getStyleClass().add("muted-label");

        VBox text = new VBox(7, numberLabel, title, details);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(20, text, spacer, button);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(row);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("content-card");

        return card;
    }

    // ==========================================
    // BUTTONS AND DIVIDERS
    // ==========================================

    private Button createButton(String text, boolean primary) {

        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);

        button.getStyleClass().add(
                primary ? "gold-button" : "secondary-button"
        );

        return button;
    }

    private Separator createDivider() {
        return new Separator();
    }

    // ==========================================
    // LOAD CUSTOMER APPOINTMENT STATISTICS
    // ==========================================

    private void loadStatistics(String authorizationHeader) {

        statisticsMessage.setText("Loading your statistics...");

        Thread thread = new Thread(() -> {

            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://localhost:8081/api/appointments/my"
                        ))
                        .header("Authorization", authorizationHeader)
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new RuntimeException(
                            "Server returned HTTP " + response.statusCode()
                    );
                }

                JsonNode appointments = objectMapper.readTree(response.body());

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

                    String status = appointment.path("status")
                            .asText("")
                            .toUpperCase(Locale.ROOT);

                    switch (status) {
                        case "PENDING" -> pending++;
                        case "CONFIRMED" -> confirmed++;
                        case "COMPLETED" -> completed++;
                        case "CANCELLED" -> cancelled++;
                        default -> {
                        }
                    }
                }

                final int t = total;
                final int p = pending;
                final int c = confirmed;
                final int d = completed;
                final int x = cancelled;

                Platform.runLater(() -> {

                    totalLabel.setText(String.valueOf(t));
                    pendingLabel.setText(String.valueOf(p));
                    confirmedLabel.setText(String.valueOf(c));
                    completedLabel.setText(String.valueOf(d));
                    cancelledLabel.setText(String.valueOf(x));

                    statisticsMessage.setText(
                            "Statistics updated successfully."
                    );
                });

            } catch (Exception e) {

                Platform.runLater(() ->
                        statisticsMessage.setText(
                                "Could not load statistics: " + e.getMessage()
                        )
                );

                System.err.println(
                        "Customer statistics error: " + e.getMessage()
                );
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
