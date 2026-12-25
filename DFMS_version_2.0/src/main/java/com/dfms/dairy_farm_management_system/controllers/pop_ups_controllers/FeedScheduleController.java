package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.FeedSchedule;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.closePopUp;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class FeedScheduleController {
    @FXML
    private ComboBox<String> animalCombo;
    @FXML
    private ComboBox<String> feedCombo;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField quantityField;
    @FXML
    private ComboBox<String> employeeCombo;
    @FXML
    private ComboBox<String> timeSlotCombo;
    @FXML
    private Button saveBtn;

    private Integer scheduleId = null; // null for new, set for update

    public void initialize() {
        setAnimalComboItems();
        setFeedComboItems();
        setEmployeeComboItems();
        setTimeSlotComboItems();

        saveBtn.setOnMouseClicked(this::handleSaveOrUpdate);
    }

    public void initData(FeedSchedule feedSchedule) {
        // First populate all combo boxes
        setAnimalComboItems();
        setFeedComboItems();
        setEmployeeComboItems();
        setTimeSlotComboItems();

        // Wait a bit to ensure combo boxes are populated
        Platform.runLater(() -> {
            // Then set the values
            this.scheduleId = feedSchedule.getScheduleId();
            animalCombo.setValue(feedSchedule.getAnimalId());
            feedCombo.setValue(getFeedNameById(feedSchedule.getFeedId()));
            datePicker.setValue(feedSchedule.getDate().toLocalDate());
            quantityField.setText(String.valueOf(feedSchedule.getQuantityGiven()));
            employeeCombo.setValue(getEmployeeFullNameById(feedSchedule.getEmployeeId()));
            timeSlotCombo.setValue(feedSchedule.getTimeSlot());
            saveBtn.setText("UPDATE");
        });
    }
    @FXML
    private void handleCancel(MouseEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
    private void handleSaveOrUpdate(MouseEvent mouseEvent) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }
        FeedSchedule schedule = new FeedSchedule();
        if (scheduleId != null) schedule.setScheduleId(scheduleId);
        schedule.setAnimalId(animalCombo.getValue());
        schedule.setFeedId(getFeedIdByName(feedCombo.getValue()));
        schedule.setDate(java.sql.Date.valueOf(datePicker.getValue()));
        schedule.setQuantityGiven(Double.parseDouble(quantityField.getText()));
        schedule.setEmployeeId(getEmployeeIdByName(employeeCombo.getValue()));
        schedule.setTimeSlot(timeSlotCombo.getValue());

        boolean success = (scheduleId == null) ? schedule.add() : schedule.update();
        if (success) {
            closePopUp(mouseEvent);
            displayAlert("SUCCESS", "Feed schedule " + (scheduleId == null ? "saved" : "updated") + " successfully", Alert.AlertType.INFORMATION);
        } else {
            displayAlert("ERROR", "Some error happened while saving!", Alert.AlertType.ERROR);
        }
    }

    private void setAnimalComboItems() {
        ObservableList<String> animals = FXCollections.observableArrayList();
        String query = "SELECT Animal_id FROM Animal";
        try (PreparedStatement statement = getConnection().prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                animals.add(resultSet.getString("Animal_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        animalCombo.setItems(animals);
    }

    private void setFeedComboItems() {
        ObservableList<String> feeds = FXCollections.observableArrayList();
        String query = "SELECT FeedName FROM FeedInventory";
        try (PreparedStatement statement = getConnection().prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                feeds.add(resultSet.getString("FeedName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        feedCombo.setItems(feeds);
    }

    private void setEmployeeComboItems() {
        ObservableList<String> employees = FXCollections.observableArrayList();
        String query = "SELECT first_name, last_name FROM Employees"; // Select both first and last names
        try (PreparedStatement statement = getConnection().prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String fullName = resultSet.getString("first_name") + " " + resultSet.getString("last_name"); // Concatenate them
                employees.add(fullName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        employeeCombo.setItems(employees);
    }

    private void setTimeSlotComboItems() {
        timeSlotCombo.setItems(FXCollections.observableArrayList("Morning", "Noon", "Evening"));
    }

    private boolean inputsAreEmpty() {
        return animalCombo.getValue() == null ||
                feedCombo.getValue() == null ||
                datePicker.getValue() == null ||
                quantityField.getText().isEmpty() ||
                employeeCombo.getValue() == null ||
                timeSlotCombo.getValue() == null;
    }

    private int getFeedIdByName(String feedName) {
        String query = "SELECT Feed_id FROM FeedInventory WHERE FeedName = ?";
        try (PreparedStatement statement = getConnection().prepareStatement(query)) {
            statement.setString(1, feedName);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("Feed_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private String getFeedNameById(int feedId) {
        String query = "SELECT FeedName FROM FeedInventory WHERE Feed_id = ?";
        try (PreparedStatement statement = getConnection().prepareStatement(query)) {
            statement.setInt(1, feedId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("FeedName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private int getEmployeeIdByName(String fullName) { // Expecting the full name now
        String[] names = fullName.split(" ");
        if (names.length < 2) {
            displayAlert("Error", "Invalid employee name format!", Alert.AlertType.ERROR);
            return -1;
        }
        String firstName = names[0];
        String lastName = names[names.length - 1]; // Handle potential middle names

        String query = "SELECT Employee_id FROM Employees WHERE first_name = ? AND last_name = ?";
        try (PreparedStatement statement = getConnection().prepareStatement(query)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("Employee_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private String getEmployeeFullNameById(int id) { // Corrected method name
        String query = "SELECT first_name, last_name FROM Employees WHERE Employee_id = ?";
        try (PreparedStatement statement = getConnection().prepareStatement(query)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("first_name") + " " + resultSet.getString("last_name"); // Concatenate here
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

