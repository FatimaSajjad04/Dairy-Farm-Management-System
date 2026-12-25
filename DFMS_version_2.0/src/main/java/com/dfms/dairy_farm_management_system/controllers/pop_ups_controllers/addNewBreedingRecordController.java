package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.BreedingRecord;
import com.dfms.dairy_farm_management_system.models.Animal;
import com.dfms.dairy_farm_management_system.models.Employee;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class addNewBreedingRecordController implements Initializable {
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
    private Button saveBtn;

    private ObservableList<String> cows;
    private ObservableList<Integer> employees;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCows();
        setEmployees();
        saveBtn.setOnMouseClicked(this::handleSave);
    }

    private void handleSave(MouseEvent mouseEvent) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        BreedingRecord breedingRecord = new BreedingRecord();

        // Set mother and father
        Animal mother = new Animal();
        mother.setAnimalId(cowMotherID.getValue());
        Animal father = new Animal();
        father.setAnimalId(cowFatherID.getValue());

        // Set handled by employee
        Employee employee = new Employee();
        employee.setEmployeeID(handledByEmployee.getValue());

        breedingRecord.setMother(mother);
        breedingRecord.setFather(father);
        breedingRecord.setHandled_by(employee);
        breedingRecord.setDate_of_service(Date.valueOf(serviceDate.getValue()));
        breedingRecord.setExpected_delivery_date(Date.valueOf(expectedDeliveryDate.getValue()));
        breedingRecord.setHealth_status(healthStatus.getText());
        breedingRecord.setBirthType(birthType.getText());
        breedingRecord.setMethod(method.getText());
        breedingRecord.setConfirmed_pregnancy(confirmedPregnancy.isSelected());
        breedingRecord.setPregnancy_status(confirmedPregnancy.isSelected());

        if (actualDeliveryDate.getValue() != null) {
            breedingRecord.setActual_delivery_date(Date.valueOf(actualDeliveryDate.getValue()));
        }

        if (breedingRecord.save()) {
            closePopUp(mouseEvent);
            displayAlert("Success", "Breeding record added successfully.", Alert.AlertType.INFORMATION);
        } else {
            displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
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

    private void setCows() {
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

    public void initData(BreedingRecord record) {
        if (record != null) {
            cowMotherID.setValue(record.getMother().getAnimalId());
            cowFatherID.setValue(record.getFather().getAnimalId());
            handledByEmployee.setValue(record.getHandled_by().getEmployeeID());
            serviceDate.setValue(record.getDate_of_service().toLocalDate());
            expectedDeliveryDate.setValue(record.getExpected_delivery_date().toLocalDate());
            healthStatus.setText(record.getHealth_status());
            birthType.setText(record.getBirthType());
            method.setText(record.getMethod());
            confirmedPregnancy.setSelected(record.isConfirmed_pregnancy());

            if (record.getActual_delivery_date() != null) {
                actualDeliveryDate.setValue(record.getActual_delivery_date().toLocalDate());
            }

            saveBtn.setText("UPDATE");
            saveBtn.setOnMouseClicked(event -> {
                if (inputsAreEmpty()) {
                    displayAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
                    return;
                }

                Animal mother = new Animal();
                mother.setAnimalId(cowMotherID.getValue());
                Animal father = new Animal();
                father.setAnimalId(cowFatherID.getValue());
                Employee employee = new Employee();
                employee.setEmployeeID(handledByEmployee.getValue());

                record.setMother(mother);
                record.setFather(father);
                record.setHandled_by(employee);
                record.setDate_of_service(Date.valueOf(serviceDate.getValue()));
                record.setExpected_delivery_date(Date.valueOf(expectedDeliveryDate.getValue()));
                record.setHealth_status(healthStatus.getText());
                record.setBirthType(birthType.getText());
                record.setMethod(method.getText());
                record.setConfirmed_pregnancy(confirmedPregnancy.isSelected());
                record.setPregnancy_status(confirmedPregnancy.isSelected());

                if (actualDeliveryDate.getValue() != null) {
                    record.setActual_delivery_date(Date.valueOf(actualDeliveryDate.getValue()));
                }

                if (record.update()) {
                    closePopUp(event);
                    displayAlert("Success", "Breeding record updated successfully.", Alert.AlertType.INFORMATION);
                } else {
                    displayAlert("Error", "Some error happened while updating!", Alert.AlertType.ERROR);
                }
            });
        }
    }

    @FXML
    private void handleCancel(MouseEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}




