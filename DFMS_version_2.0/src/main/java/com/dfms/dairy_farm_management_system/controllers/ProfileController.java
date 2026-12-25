package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.connection.Session;
import com.dfms.dairy_farm_management_system.models.User;
import com.dfms.dairy_farm_management_system.models.Employee;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class ProfileController implements Initializable {
    @FXML
    private TextField address_input;

    @FXML
    private TextField cnic_input;

    @FXML
    private TextField email_input;

    @FXML
    private TextField first_name_input;

    @FXML
    private TextField last_name_input;

    @FXML
    private TextField phone_input;

    @FXML
    private Button update_login_info_btn;

    @FXML
    private Button update_personal_info_btn;

    @FXML
    private PasswordField new_password_input;

    @FXML
    private PasswordField confirm_new_password_input;

    @FXML
    private PasswordField current_password_input;

    @FXML
    private StackPane new_password_pane;

    @FXML
    private StackPane confirm_new_password_pane;

    @FXML
    private StackPane current_password_pane;

    @FXML
    private GridPane loginInfoGPane;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Check if all FXML elements are properly injected
        if (checkFxmlInjection()) {
            try {
                validatePhoneInput(phone_input);

                // Initialize password fields
                initializePasswordFields();

                // Load user data
                getUserData();
            } catch (Exception e) {
                displayAlert("Error", "Failed to initialize profile: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        } else {
            displayAlert("Error", "FXML injection failed. Please check your FXML file.", Alert.AlertType.ERROR);
        }
    }

    private boolean checkFxmlInjection() {
        boolean allFieldsInjected = true;

        if (address_input == null) {
            System.err.println("address_input is null");
            allFieldsInjected = false;
        }
        if (cnic_input == null) {
            System.err.println("cnic_input is null");
            allFieldsInjected = false;
        }
        if (email_input == null) {
            System.err.println("email_input is null");
            allFieldsInjected = false;
        }
        if (first_name_input == null) {
            System.err.println("first_name_input is null");
            allFieldsInjected = false;
        }
        if (last_name_input == null) {
            System.err.println("last_name_input is null");
            allFieldsInjected = false;
        }
        if (phone_input == null) {
            System.err.println("phone_input is null");
            allFieldsInjected = false;
        }
        if (update_login_info_btn == null) {
            System.err.println("update_login_info_btn is null");
            allFieldsInjected = false;
        }
        if (update_personal_info_btn == null) {
            System.err.println("update_personal_info_btn is null");
            allFieldsInjected = false;
        }
        if (loginInfoGPane == null) {
            System.err.println("loginInfoGPane is null");
            allFieldsInjected = false;
        }

        return allFieldsInjected;
    }

    private void initializePasswordFields() {
        try {
            // Create new password fields if FXML injection failed for them
            if (current_password_pane == null) {
                current_password_pane = createPasswordFieldWithEye("Current password", "current_password_input");
            }
            if (new_password_pane == null) {
                new_password_pane = createPasswordFieldWithEye("New password", "new_password_input");
            }
            if (confirm_new_password_pane == null) {
                confirm_new_password_pane = createPasswordFieldWithEye("Confirm new password", "confirm_new_password_input");
            }

            // Get the password fields from the panes
            if (current_password_input == null) {
                current_password_input = (PasswordField) current_password_pane.getChildren().get(2);
            }
            if (new_password_input == null) {
                new_password_input = (PasswordField) new_password_pane.getChildren().get(2);
            }
            if (confirm_new_password_input == null) {
                confirm_new_password_input = (PasswordField) confirm_new_password_pane.getChildren().get(2);
            }

            // Place the password fields
            placePasswordFields();
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to initialize password fields: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public void getUserData() {
        try {
            User currentUser = Session.getCurrentUser();

            // Ensure employee data is loaded
            if (currentUser == null || currentUser.getEmployee() == null) {
                displayAlert("Error", "No user session found", Alert.AlertType.ERROR);
                return;
            }

            Employee employee = currentUser.getEmployee();

            // Set data with null checks and proper type conversions
            if (first_name_input != null) {
                first_name_input.setText(employee.getFirstName() != null ? employee.getFirstName() : "");
            }
            if (last_name_input != null) {
                last_name_input.setText(employee.getLastName() != null ? employee.getLastName() : "");
            }
            if (cnic_input != null) {
                cnic_input.setText(employee.getCNIC() != 0 ? String.valueOf(employee.getCNIC()) : "");
            }
            if (phone_input != null) {
                phone_input.setText(employee.getContact() != 0 ? String.valueOf(employee.getContact()) : "");
            }
            if (address_input != null) {
                address_input.setText(employee.getAddress() != null ? employee.getAddress() : "");
            }
            if (email_input != null) {
                email_input.setText(employee.getEmail() != null ? employee.getEmail() : "");
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load user data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void updateLoginInfo(MouseEvent event) {
        try {
            User currentUser = Session.getCurrentUser();

            if (currentUser == null) {
                displayAlert("Error", "No user session found", Alert.AlertType.ERROR);
                return;
            }

            if (current_password_input == null || new_password_input == null || confirm_new_password_input == null) {
                displayAlert("Error", "Password fields not initialized", Alert.AlertType.ERROR);
                return;
            }

            if (currentUser.validatePassword(current_password_input.getText())) {
                if (new_password_input.getText().equals(confirm_new_password_input.getText())) {
                    // Update email in employee
                    if (currentUser.getEmployee() != null && email_input != null) {
                        currentUser.getEmployee().setEmail(email_input.getText());
                        // Save employee changes
                        if (!currentUser.getEmployee().update()) {
                            displayAlert("Error", "Failed to update email", Alert.AlertType.ERROR);
                            return;
                        }
                    }

                    // Update password
                    currentUser.setPassword(new_password_input.getText());
                    if(currentUser.updatePassword()) {
                        displayAlert("Done", "Profile updated successfully", Alert.AlertType.INFORMATION);
                        getUserData();
                        resetPasswordsField();
                    } else {
                        displayAlert("Error", "Failed to update password", Alert.AlertType.ERROR);
                    }
                } else {
                    displayAlert("Error", "New password doesn't match password confirm!", Alert.AlertType.ERROR);
                }
            } else {
                displayAlert("Error", "Wrong password!", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Error updating login info: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void updatePersonalInfo(MouseEvent event) {
        try {
            User currentUser = Session.getCurrentUser();

            if (currentUser == null || currentUser.getEmployee() == null) {
                displayAlert("Error", "No user session found", Alert.AlertType.ERROR);
                return;
            }

            Employee employee = currentUser.getEmployee();

            // Check if all required fields are available
            if (first_name_input == null || last_name_input == null || cnic_input == null ||
                    phone_input == null || address_input == null) {
                displayAlert("Error", "Some fields are not available", Alert.AlertType.ERROR);
                return;
            }

            employee.setFirstName(first_name_input.getText());
            employee.setLastName(last_name_input.getText());

            // Parse CNIC as long (BIGINT in database)
            try {
                long cnic = Long.parseLong(cnic_input.getText());
                employee.setCNIC(cnic);
            } catch (NumberFormatException e) {
                displayAlert("Error", "CNIC must be a numeric value", Alert.AlertType.ERROR);
                return;
            }

            // Parse contact as long (BIGINT in database)
            try {
                int contact = Integer.parseInt(phone_input.getText());
                employee.setContact(contact);
            } catch (NumberFormatException e) {
                displayAlert("Error", "Phone must be a numeric value", Alert.AlertType.ERROR);
                return;
            }

            employee.setAddress(address_input.getText());

            // Update employee in database
            if(employee.update()) {
                displayAlert("Done", "Profile updated successfully", Alert.AlertType.INFORMATION);
                getUserData();
            } else {
                displayAlert("Error", "Failed to update profile", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Error updating personal info: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public StackPane createPasswordFieldWithEye(String promptext, String id) {
        PasswordField passwordField = new PasswordField();
        passwordField.setPrefHeight(Region.USE_COMPUTED_SIZE);
        passwordField.getStyleClass().add("input");
        passwordField.getStyleClass().add("password_input");
        passwordField.setPromptText(promptext);
        passwordField.setId(id);

        TextField textField = new TextField();
        passwordField.textProperty().bindBidirectional(textField.textProperty());
        textField.setPrefHeight(Region.USE_COMPUTED_SIZE);
        textField.getStyleClass().add("input");
        textField.getStyleClass().add("password_input");
        textField.setPromptText(promptext);

        Image eyeImage = new Image(getClass().getResourceAsStream("/images/eye.png"));
        Image closedEyeImage = new Image(getClass().getResourceAsStream("/images/closed-eye.png"));

        ImageView eyeImageView = new ImageView(eyeImage);
        ImageView closedEyeImageView = new ImageView(closedEyeImage);

        eyeImageView.setCursor(Cursor.HAND);
        closedEyeImageView.setCursor(Cursor.HAND);

        eyeImageView.setFitHeight(32);
        eyeImageView.setFitWidth(32);

        closedEyeImageView.setFitHeight(32);
        closedEyeImageView.setFitWidth(32);
        closedEyeImageView.setStyle("-fx-padding: 5px");

        Button showPassword = new Button();
        Button hidePassword = new Button();

        showPassword.getStyleClass().add("btn-search");
        hidePassword.getStyleClass().add("btn-search");

        showPassword.setGraphic(eyeImageView);
        hidePassword.setGraphic(closedEyeImageView);

        textField.toBack();
        hidePassword.toBack();
        passwordField.toFront();
        showPassword.toFront();

        switch (id) {
            case "current_password_input":
                StackPane.setMargin(textField, new Insets(0, 0, 10, 0));
                StackPane.setMargin(passwordField, new Insets(0, 0, 10, 0));

                StackPane.setMargin(showPassword, new Insets(0, 10, 10, 0));
                StackPane.setAlignment(showPassword, Pos.CENTER_RIGHT);

                StackPane.setMargin(hidePassword, new Insets(0, 10, 10, 0));
                StackPane.setAlignment(hidePassword, Pos.CENTER_RIGHT);
                break;

            case "new_password_input":
                StackPane.setMargin(textField, new Insets(0, 10, 0, 0));
                StackPane.setMargin(passwordField, new Insets(0, 10, 0, 0));

                StackPane.setMargin(showPassword, new Insets(0, 20, 0, 0));
                StackPane.setAlignment(showPassword, Pos.CENTER_RIGHT);

                StackPane.setMargin(hidePassword, new Insets(0, 20, 0, 0));
                StackPane.setAlignment(hidePassword, Pos.CENTER_RIGHT);
                break;

            case "confirm_new_password_input":
                StackPane.setMargin(textField, new Insets(0, 0, 0, 0));
                StackPane.setMargin(passwordField, new Insets(0, 0, 0, 0));

                StackPane.setMargin(showPassword, new Insets(0, 10, 0, 0));
                StackPane.setAlignment(showPassword, Pos.CENTER_RIGHT);

                StackPane.setMargin(hidePassword, new Insets(0, 10, 0, 0));
                StackPane.setAlignment(hidePassword, Pos.CENTER_RIGHT);
                break;
        }

        showPassword.setOnMousePressed((pressEvent) -> {
            textField.toFront();
            hidePassword.toFront();
            passwordField.toBack();
            showPassword.toBack();
        });

        hidePassword.setOnMousePressed((pressEvent) -> {
            textField.toBack();
            hidePassword.toBack();
            passwordField.toFront();
            showPassword.toFront();
        });

        StackPane root = new StackPane(textField, hidePassword, passwordField, showPassword);

        return root;
    }

    public void placePasswordFields() {
        if (loginInfoGPane != null) {
            loginInfoGPane.add(current_password_pane, 1, 0);
            loginInfoGPane.addRow(1);
            loginInfoGPane.add(new_password_pane, 0, 1);
            loginInfoGPane.add(confirm_new_password_pane, 1, 1);
            loginInfoGPane.setHgap(10);
            loginInfoGPane.setVgap(10);
            resetPasswordsField();
        }
    }

    public void resetPasswordsField() {
        if (current_password_input != null) {
            current_password_input.setText(null);
        }
        if (new_password_input != null) {
            new_password_input.setText(null);
        }
        if (confirm_new_password_input != null) {
            confirm_new_password_input.setText(null);
        }
    }
}