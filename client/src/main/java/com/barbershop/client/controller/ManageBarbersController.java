
package com.barbershop.client.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class ManageBarbersController {

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String authorizationHeader;

    private VBox barberList;
    private Label messageLabel;

    private static final String BASE_URL =
            "http://localhost:8081/api";

    public VBox createView(String authorizationHeader) {

        this.authorizationHeader = authorizationHeader;

        Label heading = new Label("Manage Barbers");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Create, update and manage barber profiles."
        );
        subtitle.getStyleClass().add("muted-label");

        Button addButton = new Button("Add New Barber");
        addButton.getStyleClass().add("gold-button");
        addButton.setOnAction(e -> openAddBarberForm());

        Button refreshButton = new Button("Refresh Barbers");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(e -> loadBarbers());

        HBox controls = new HBox(12, addButton, refreshButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        messageLabel = new Label("Loading barbers...");
        messageLabel.getStyleClass().add("muted-label");

        barberList = new VBox(14);
        barberList.setPadding(new Insets(5));

        ScrollPane scrollPane = new ScrollPane(barberList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("content-card");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox header = new VBox(6, heading, subtitle);

        VBox view = new VBox(
                18,
                header,
                controls,
                messageLabel,
                scrollPane
        );

        view.setPadding(new Insets(20));
        view.getStyleClass().add("content-card");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        loadBarbers();

        return view;
    }

    // =====================================================
    // DIALOG THEME
    // =====================================================

    private void applyDialogTheme(Dialog<?> dialog) {

        URL cssUrl = getClass().getResource("/barbershop.css");

        if (cssUrl != null) {
            String stylesheet = cssUrl.toExternalForm();

            if (!dialog.getDialogPane().getStylesheets()
                    .contains(stylesheet)) {
                dialog.getDialogPane().getStylesheets().add(stylesheet);
            }
        }

        dialog.getDialogPane().getStyleClass().add("content-card");
    }

    private void styleFormGrid(GridPane grid) {
        grid.setHgap(14);
        grid.setVgap(14);
        grid.setPadding(new Insets(18));

        for (javafx.scene.Node node : grid.getChildren()) {
            if (node instanceof Label label) {
                label.getStyleClass().add("muted-label");
            }
        }
    }

    private void styleDialogButtons(Dialog<?> dialog) {

        Platform.runLater(() -> {
            Button save = (Button) dialog.getDialogPane()
                    .lookupButton(ButtonType.OK);

            if (save != null) {
                save.getStyleClass().add("gold-button");
            }

            for (ButtonType type : dialog.getDialogPane().getButtonTypes()) {
                Button button = (Button) dialog.getDialogPane()
                        .lookupButton(type);

                if (button != null && type != ButtonType.OK) {
                    button.getStyleClass().add("secondary-button");
                }
            }
        });
    }

    // =====================================================
    // LOAD BARBERS
    // =====================================================

    private void loadBarbers() {

        messageLabel.setText("Loading barbers...");
        barberList.getChildren().clear();

        Thread thread = new Thread(() -> {

            try {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/barbers"))
                        .header("Authorization", authorizationHeader)
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    Platform.runLater(() ->
                            messageLabel.setText(
                                    "Could not load barbers. HTTP "
                                            + response.statusCode()
                                            + ": " + response.body()
                            )
                    );
                    return;
                }

                JsonNode barbers = mapper.readTree(response.body());

                Platform.runLater(() -> displayBarbers(barbers));

            } catch (Exception ex) {

                Platform.runLater(() ->
                        messageLabel.setText(
                                "Loading error: " + ex.getMessage()
                        )
                );
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    private void displayBarbers(JsonNode barbers) {

        barberList.getChildren().clear();

        if (barbers == null || !barbers.isArray() || barbers.isEmpty()) {
            messageLabel.setText("No barbers found.");
            return;
        }

        messageLabel.setText("Total barbers: " + barbers.size());

        for (JsonNode barber : barbers) {

            long id = barber.path("id").asLong();
            String fullName = barber.path("fullName").asText("Unknown");
            String email = barber.path("email").asText("");
            String phone = barber.path("phoneNumber").asText("");
            String bio = barber.path("bio").asText("");
            String specialty = barber.path("specialty").asText("");
            String experience = barber.path("yearsExperience").asText("0");

            boolean active = barber.path("active").asBoolean(false);

            Label nameLabel = new Label(fullName);
            nameLabel.getStyleClass().add("section-title");

            Label idLabel = new Label("BARBER #" + id);
            idLabel.getStyleClass().add("muted-label");

            Label details = new Label(
                    "Email: " + email
                    + "\nPhone: " + phone
                    + "\nSpecialty: " + specialty
                    + "\nExperience: " + experience + " years"
                    + "\nBiography: " + bio
            );

            details.setWrapText(true);

            Label statusLabel = new Label(
                    active ? "ACTIVE" : "INACTIVE"
            );
            statusLabel.getStyleClass().add("muted-label");

            VBox information = new VBox(
                    8,
                    idLabel,
                    nameLabel,
                    details,
                    statusLabel
            );

            Button editButton = new Button("Edit Profile");
            editButton.getStyleClass().add("gold-button");
            editButton.setOnAction(e -> openEditBarberForm(barber));

            Button deactivateButton = new Button("Deactivate");
            deactivateButton.getStyleClass().add("secondary-button");
            deactivateButton.setOnAction(e -> deactivateBarber(id));

            HBox actions = new HBox(10, editButton);
            actions.setAlignment(Pos.CENTER_LEFT);

            if (active) {
                actions.getChildren().add(deactivateButton);
            }

            VBox card = new VBox(14, information, actions);
            card.setPadding(new Insets(18));
            card.getStyleClass().add("card");

            barberList.getChildren().add(card);
        }
    }

    // =====================================================
    // ADD BARBER
    // =====================================================

    private void openAddBarberForm() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Add New Barber");
        dialog.setHeaderText("Create a barber account and profile");

        applyDialogTheme(dialog);

        ButtonType saveButton = new ButtonType(
                "Create Barber",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email address");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Account password");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone number");

        TextArea bioField = new TextArea();
        bioField.setPromptText("Short biography");
        bioField.setPrefRowCount(3);
        bioField.setWrapText(true);

        TextField experienceField = new TextField();
        experienceField.setPromptText("Years of experience");

        TextField specialtyField = new TextField();
        specialtyField.setPromptText("Specialty");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(18));

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);

        grid.add(new Label("Password:"), 0, 2);
        grid.add(passwordField, 1, 2);

        grid.add(new Label("Phone Number:"), 0, 3);
        grid.add(phoneField, 1, 3);

        grid.add(new Label("Biography:"), 0, 4);
        grid.add(bioField, 1, 4);

        grid.add(new Label("Experience (years):"), 0, 5);
        grid.add(experienceField, 1, 5);

        grid.add(new Label("Specialty:"), 0, 6);
        grid.add(specialtyField, 1, 6);

        styleFormGrid(grid);

        dialog.getDialogPane().setContent(grid);
        styleDialogButtons(dialog);

        dialog.showAndWait().ifPresent(result -> {

            if (result != saveButton) {
                return;
            }

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String phone = phoneField.getText().trim();
            String bio = bioField.getText().trim();
            String specialty = specialtyField.getText().trim();
            String experienceText = experienceField.getText().trim();

            if (name.length() < 2 || name.length() > 100) {
                showMessage("Full name must contain 2 to 100 characters.");
                return;
            }

            if (email.isBlank() || !email.contains("@")) {
                showMessage("Enter a valid email address.");
                return;
            }

            if (password.length() < 8) {
                showMessage("Password must contain at least 8 characters.");
                return;
            }

            if (phone.isBlank()) {
                showMessage("Enter the barber's phone number.");
                return;
            }

            if (bio.length() > 500 || specialty.length() > 100) {
                showMessage("Biography or specialty is too long.");
                return;
            }

            int experience;

            try {
                experience = Integer.parseInt(experienceText);

                if (experience < 0) {
                    showMessage("Experience cannot be negative.");
                    return;
                }

            } catch (NumberFormatException ex) {
                showMessage("Enter a valid number of experience years.");
                return;
            }

            createBarberAccount(
                    name,
                    email,
                    password,
                    phone,
                    bio,
                    experience,
                    specialty
            );
        });
    }

    private void createBarberAccount(
            String name,
            String email,
            String password,
            String phone,
            String bio,
            int experience,
            String specialty) {

        showMessage("Creating barber account...");

        Thread thread = new Thread(() -> {

            try {

                Map<String, Object> userData = new HashMap<>();
                userData.put("fullName", name);
                userData.put("email", email);
                userData.put("password", password);
                userData.put("phoneNumber", phone);

                String userJson = mapper.writeValueAsString(userData);

                HttpRequest userRequest = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/users/barber"))
                        .header("Authorization", authorizationHeader)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(userJson))
                        .build();

                HttpResponse<String> userResponse = httpClient.send(
                        userRequest,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (userResponse.statusCode() != 200
                        && userResponse.statusCode() != 201) {

                    Platform.runLater(() ->
                            showMessage(
                                    "Account creation failed. HTTP "
                                            + userResponse.statusCode()
                                            + ": " + userResponse.body()
                            )
                    );
                    return;
                }

                JsonNode createdUser = mapper.readTree(userResponse.body());
                long userId = createdUser.path("id").asLong(0);

                if (userId <= 0) {
                    Platform.runLater(() ->
                            showMessage(
                                    "Account was created, but its user ID "
                                    + "could not be read. Check the backend response."
                            )
                    );
                    return;
                }

                Map<String, Object> barberData = new HashMap<>();
                barberData.put("userId", userId);
                barberData.put("bio", bio);
                barberData.put("yearsExperience", experience);
                barberData.put("specialty", specialty);

                String barberJson = mapper.writeValueAsString(barberData);

                HttpRequest barberRequest = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/barbers"))
                        .header("Authorization", authorizationHeader)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(barberJson))
                        .build();

                HttpResponse<String> barberResponse = httpClient.send(
                        barberRequest,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (barberResponse.statusCode() == 200
                        || barberResponse.statusCode() == 201) {

                    Platform.runLater(() -> {
                        showMessage(
                                "Barber account and profile created successfully."
                        );
                        loadBarbers();
                    });

                } else {

                    Platform.runLater(() ->
                            showMessage(
                                    "User account created, but barber profile "
                                    + "creation failed. HTTP "
                                    + barberResponse.statusCode()
                                    + ": " + barberResponse.body()
                            )
                    );
                }

            } catch (Exception ex) {

                Platform.runLater(() ->
                        showMessage("Creation error: " + ex.getMessage())
                );
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    // =====================================================
    // EDIT BARBER PROFILE
    // =====================================================

    private void openEditBarberForm(JsonNode barber) {

        long barberId = barber.path("id").asLong();
        long userId = barber.path("userId").asLong();

        TextArea bioField = new TextArea(
                barber.path("bio").asText("")
        );
        bioField.setWrapText(true);
        bioField.setPrefRowCount(3);

        TextField experienceField = new TextField(
                barber.path("yearsExperience").asText("0")
        );

        TextField specialtyField = new TextField(
                barber.path("specialty").asText("")
        );

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Barber Profile");
        dialog.setHeaderText("Update barber profile information");

        applyDialogTheme(dialog);

        ButtonType updateButton = new ButtonType(
                "Update",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                updateButton,
                ButtonType.CANCEL
        );

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(18));

        grid.add(new Label("Biography:"), 0, 0);
        grid.add(bioField, 1, 0);

        grid.add(new Label("Experience (years):"), 0, 1);
        grid.add(experienceField, 1, 1);

        grid.add(new Label("Specialty:"), 0, 2);
        grid.add(specialtyField, 1, 2);

        styleFormGrid(grid);

        dialog.getDialogPane().setContent(grid);
        styleDialogButtons(dialog);

        dialog.showAndWait().ifPresent(result -> {

            if (result != updateButton) {
                return;
            }

            String bio = bioField.getText().trim();
            String specialty = specialtyField.getText().trim();

            if (bio.length() > 500 || specialty.length() > 100) {
                showMessage("Biography or specialty is too long.");
                return;
            }

            int experience;

            try {
                experience = Integer.parseInt(
                        experienceField.getText().trim()
                );

                if (experience < 0) {
                    showMessage("Experience cannot be negative.");
                    return;
                }

            } catch (NumberFormatException ex) {
                showMessage("Enter a valid experience number.");
                return;
            }

            Map<String, Object> barberData = new HashMap<>();
            barberData.put("userId", userId);
            barberData.put("bio", bio);
            barberData.put("yearsExperience", experience);
            barberData.put("specialty", specialty);

            updateBarber(barberId, barberData);
        });
    }

    private void updateBarber(
            long barberId,
            Map<String, Object> barberData) {

        showMessage("Updating barber profile...");

        Thread thread = new Thread(() -> {

            try {

                String json = mapper.writeValueAsString(barberData);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/barbers/" + barberId))
                        .header("Authorization", authorizationHeader)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() == 200) {

                    Platform.runLater(() -> {
                        showMessage("Barber profile updated successfully.");
                        loadBarbers();
                    });

                } else {

                    Platform.runLater(() ->
                            showMessage(
                                    "Update failed. HTTP "
                                            + response.statusCode()
                                            + ": " + response.body()
                            )
                    );
                }

            } catch (Exception ex) {

                Platform.runLater(() ->
                        showMessage("Update error: " + ex.getMessage())
                );
            }

        });

        thread.setDaemon(true);
        thread.start();
    }

    // =====================================================
    // DEACTIVATE BARBER
    // =====================================================

    private void deactivateBarber(long barberId) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Deactivate Barber");
        confirmation.setHeaderText("Deactivate barber #" + barberId);
        confirmation.setContentText(
                "This barber will no longer be available for new bookings."
        );

        applyDialogTheme(confirmation);

        confirmation.showAndWait().ifPresent(result -> {

            if (result != ButtonType.OK) {
                return;
            }

            showMessage("Deactivating barber...");

            Thread thread = new Thread(() -> {

                try {

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/barbers/" + barberId))
                            .header("Authorization", authorizationHeader)
                            .DELETE()
                            .build();

                    HttpResponse<String> response = httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

                    if (response.statusCode() == 200
                            || response.statusCode() == 204) {

                        Platform.runLater(() -> {
                            showMessage("Barber deactivated successfully.");
                            loadBarbers();
                        });

                    } else {

                        Platform.runLater(() ->
                                showMessage(
                                        "Deactivation failed. HTTP "
                                                + response.statusCode()
                                                + ": " + response.body()
                                )
                        );
                    }

                } catch (Exception ex) {

                    Platform.runLater(() ->
                            showMessage(
                                    "Deactivation error: " + ex.getMessage()
                            )
                    );
                }

            });

            thread.setDaemon(true);
            thread.start();
        });
    }

    // =====================================================
    // MESSAGE
    // =====================================================

    private void showMessage(String message) {

        if (Platform.isFxApplicationThread()) {
            messageLabel.setText(message);
        } else {
            Platform.runLater(() -> messageLabel.setText(message));
        }
    }
}
