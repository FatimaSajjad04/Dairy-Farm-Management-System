package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.MilkStorage;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Date;

public class MilkStoragePopupController {

    @FXML private TextField typeField;
    @FXML private TextField volumeField;
    @FXML private DatePicker cleanedDatePicker;
    @FXML private TextField tankNameField;
    @FXML private TextField capacityField;
    @FXML private TextField temperatureField;
    @FXML private Button saveButton;

    private MilkStorage milkStorage;
    private Runnable callback;

    // Set the MilkStorage object for the popup
    public void setMilkStorage(MilkStorage storage) {
        if (storage == null) {
            this.milkStorage = new MilkStorage();
        } else {
            this.milkStorage = storage;
            typeField.setText(storage.getType());
            volumeField.setText(String.valueOf(storage.getCurrentVolume()));
            cleanedDatePicker.setValue(storage.getDateLastCleaned().toLocalDate());
            tankNameField.setText(storage.getTankName());
            capacityField.setText(String.valueOf(storage.getCapacity()));
            temperatureField.setText(String.valueOf(storage.getTemperature()));
        }
    }

    // Set a callback function that can be called after saving
    public void setCallback(Runnable callback) {
        this.callback = callback;
    }

    // Handle the save action
    @FXML
    private void handleSave() {
        try {
            // Validate fields before saving
            String type = typeField.getText().toLowerCase();
            if (type.isEmpty()) {
                showError("Type cannot be empty.");
                return;
            }

            // Validate milk type
            if (!type.matches("^(cow|bull|calf|goat|sheep)$")) {
                showError("Type must be one of: cow, bull, calf, goat, sheep");
                return;
            }

            String volumeText = volumeField.getText();
            String capacityText = capacityField.getText();
            String temperatureText = temperatureField.getText();
            String tankName = tankNameField.getText();

            if (volumeText.isEmpty() || capacityText.isEmpty() || temperatureText.isEmpty() || tankName.isEmpty()) {
                showError("All fields must be filled out.");
                return;
            }

            if (cleanedDatePicker.getValue() == null) {
                showError("Please select a cleaning date.");
                return;
            }

            // Parse floats and dates
            float volume = Float.parseFloat(volumeText);
            float capacity = Float.parseFloat(capacityText);
            float temperature = Float.parseFloat(temperatureText);
            Date cleanedDate = Date.valueOf(cleanedDatePicker.getValue());

            // Validate numeric values
            if (volume < 0 || capacity <= 0 || temperature < 0) {
                showError("Volume, capacity, and temperature must be positive numbers.");
                return;
            }

            if (volume > capacity) {
                showError("Current volume cannot exceed tank capacity.");
                return;
            }

            // Set values to the milkStorage object
            milkStorage.setType(type);
            milkStorage.setCurrentVolume(volume);
            milkStorage.setDateLastCleaned(cleanedDate);
            milkStorage.setTankName(tankName);
            milkStorage.setCapacity(capacity);
            milkStorage.setTemperature(temperature);

            // Save or update the milkStorage
            boolean success = milkStorage.getStorage_id() == 0 ? milkStorage.save() : milkStorage.update();

            if (success) {
                if (callback != null) callback.run();  // Call the callback to refresh the data
                ((Stage) saveButton.getScene().getWindow()).close();  // Close the popup
            } else {
                showError("Failed to save the milk storage. Please check all values and try again.");
            }
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for volume, capacity, and temperature.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error saving milk storage: " + e.getMessage());
        }
    }

    // Show error dialog with specific message
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
    @FXML
    private void handleCancel() {
        ((Stage) saveButton.getScene().getWindow()).close();
    }

}


