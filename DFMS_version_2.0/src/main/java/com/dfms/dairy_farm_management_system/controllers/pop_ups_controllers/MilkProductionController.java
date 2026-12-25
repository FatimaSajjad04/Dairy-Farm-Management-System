package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.MilkProduction;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.Connection;
import java.sql.SQLException;

public class MilkProductionController {
    @FXML private TextField employeeIdField;
    @FXML private DatePicker productionDatePicker;
    @FXML private TextField morningMilkField;
    @FXML private TextField eveningMilkField;
    @FXML private TextField totalMilkField;
    @FXML private Button saveButton;

    private MilkProduction milkProduction;
    private Runnable callback;

    // Set the MilkProduction object for the popup
    public void setMilkProduction(MilkProduction production) {
        if (production == null) {
            this.milkProduction = new MilkProduction();
        } else {
            this.milkProduction = production;
            employeeIdField.setText(String.valueOf(production.getEmployee_id()));
            productionDatePicker.setValue(production.getProduction_date().toLocalDate());
            morningMilkField.setText(String.valueOf(production.getMorning_milk()));
            eveningMilkField.setText(String.valueOf(production.getEvening_milk()));
            totalMilkField.setText(String.valueOf(production.getMorning_milk() + production.getEvening_milk()));
        }
    }

    // Set a callback to update the main table
    public void setCallback(Runnable callback) {
        this.callback = callback;
    }

    // Handle save action
    @FXML
    private void handleSave() {
        try {
            // Validate input fields
            if (employeeIdField.getText().isEmpty() ||
                    productionDatePicker.getValue() == null ||
                    morningMilkField.getText().isEmpty() ||
                    eveningMilkField.getText().isEmpty()) {
                showError("Please fill in all fields.");
                return;
            }

            int employeeId = Integer.parseInt(employeeIdField.getText());
            Date productionDate = Date.valueOf(productionDatePicker.getValue());
            float morningMilk = Float.parseFloat(morningMilkField.getText());
            float eveningMilk = Float.parseFloat(eveningMilkField.getText());

            milkProduction.setEmployee_id(employeeId);
            milkProduction.setProduction_date(productionDate);
            milkProduction.setMorning_milk(morningMilk);
            milkProduction.setEvening_milk(eveningMilk);
            milkProduction.setTotal_milk();

            boolean success = milkProduction.getProduction_id() == 0
                    ? milkProduction.save()
                    : milkProduction.update();

            if (success) {
                // Run the callback to refresh the main table
                if (callback != null) {
                    callback.run();
                }

                // Close the popup window
                Stage stage = (Stage) saveButton.getScene().getWindow();
                stage.hide(); // Use hide() instead of close()
            } else {
                showError("Failed to save milk production.");
            }
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for milk quantities.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        try {
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.hide(); // Use hide() instead of close()
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Show error dialog with the message
    private void showError(String message) {
        try {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}