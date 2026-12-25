package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.BreedingRecord;
import com.dfms.dairy_farm_management_system.models.Animal;
import com.dfms.dairy_farm_management_system.models.Employee;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class UpdateBreedingRecordController implements Initializable {
    @FXML
    private ComboBox<String> cowMotherID;
    @FXML
    private ComboBox<String> cowFatherID;
    @FXML
    private ComboBox<Integer> handledByEmployee;
    @FXML
    private DatePicker serviceDate;
    @FXML
    private DatePicker expectedDeliveryDate;
    @FXML
    private TextField healthStatus;
    @FXML
    private TextField birthType;
    @FXML
    private TextField method;
    @FXML
    private CheckBox confirmedPregnancy;
    @FXML
    private DatePicker actualDeliveryDate;
    @FXML
    private Button updateBtn;

    private ObservableList<String> cows;
    private ObservableList<Integer> employees;
    private BreedingRecord currentRecord;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCows();
        setEmployees();
        updateBtn.setText("UPDATE");
    }

    @FXML
    private void handleUpdate(Event event) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        // Update the current record with new values
        Animal mother = new Animal();
        mother.setAnimalId(cowMotherID.getValue());
        Animal father = new Animal();
        father.setAnimalId(cowFatherID.getValue());
        Employee employee = new Employee();
        employee.setEmployeeID(handledByEmployee.getValue());

        currentRecord.setMother(mother);
        currentRecord.setFather(father);
        currentRecord.setHandled_by(employee);
        currentRecord.setDate_of_service(Date.valueOf(serviceDate.getValue()));
        currentRecord.setExpected_delivery_date(Date.valueOf(expectedDeliveryDate.getValue()));
        currentRecord.setHealth_status(healthStatus.getText());
        currentRecord.setBirthType(birthType.getText());
        currentRecord.setMethod(method.getText());
        currentRecord.setConfirmed_pregnancy(confirmedPregnancy.isSelected());
        currentRecord.setPregnancy_status(confirmedPregnancy.isSelected());

        if (actualDeliveryDate.getValue() != null) {
            currentRecord.setActual_delivery_date(Date.valueOf(actualDeliveryDate.getValue()));
        }

        if (currentRecord.update()) {
            Node source = (Node) event.getSource();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.close();
            displayAlert("Success", "Breeding record updated successfully.", Alert.AlertType.INFORMATION);
        } else {
            displayAlert("Error", "Some error happened while updating!", Alert.AlertType.ERROR);
        }
    }

    private boolean inputsAreEmpty() {
        return cowMotherID.getValue() == null ||
                cowFatherID.getValue() == null ||
                handledByEmployee.getValue() == null ||
                serviceDate.getValue() == null ||
                expectedDeliveryDate.getValue() == null ||
                healthStatus.getText().isEmpty() ||
                birthType.getText().isEmpty() ||
                method.getText().isEmpty();
    }

    public void setCurrentRecord(BreedingRecord record) {
        this.currentRecord = record;
        
        // Set form values from the record
        if (record != null) {
            cowMotherID.setValue(record.getMother() != null ? record.getMother().getAnimalId() : null);
            cowFatherID.setValue(record.getFather() != null ? record.getFather().getAnimalId() : null);
            handledByEmployee.setValue(record.getHandled_by() != null ? record.getHandled_by().getEmployeeID() : null);
            serviceDate.setValue(record.getDate_of_service() != null ? record.getDate_of_service().toLocalDate() : null);
            expectedDeliveryDate.setValue(record.getExpected_delivery_date() != null ? record.getExpected_delivery_date().toLocalDate() : null);
            healthStatus.setText(record.getHealth_status());
            birthType.setText(record.getBirthType());
            method.setText(record.getMethod());
            confirmedPregnancy.setSelected(record.isConfirmed_pregnancy());
            if (record.getActual_delivery_date() != null) {
                actualDeliveryDate.setValue(record.getActual_delivery_date().toLocalDate());
            }
        }
    }

    private void setCows() {
        // Get cow IDs from the database
        ObservableList<String> collection = FXCollections.observableArrayList();
        String query = "SELECT Animal_id FROM Animal WHERE Type IN ('cow', 'bull')";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                collection.add(resultSet.getString("Animal_id"));
            }

            this.cows = collection;
            cowMotherID.setItems(cows);
            cowFatherID.setItems(cows);
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load animal IDs: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void setEmployees() {
        // Get employee IDs from the database
        ObservableList<Integer> collection = FXCollections.observableArrayList();
        String query = "SELECT Employee_id FROM Employees";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                collection.add(resultSet.getInt("Employee_id"));
            }

            this.employees = collection;
            handledByEmployee.setItems(employees);
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load employee IDs: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCancel(Event event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}


