package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.BreedingRecord;
import com.dfms.dairy_farm_management_system.models.Animal;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class BreedingRecordController implements Initializable {
    @FXML
    ComboBox<String> cowMotherID;
    @FXML
    ComboBox<String> cowFatherID;
    @FXML
    DatePicker serviceDate;
    @FXML
    DatePicker expectedDeliveryDate;
    @FXML
    TextField healthStatus;
    @FXML
    TextField birthType;
    @FXML
    TextField method;
    @FXML
    CheckBox confirmedPregnancy;
    @FXML
    DatePicker actualDeliveryDate;
    @FXML
    Button saveBtn;

    ObservableList<String> cows;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.setCows();
        saveBtn.setOnMouseClicked((MouseEvent mouseEvent) -> {
            BreedingRecord breedingRecord = new BreedingRecord();
            // Set mother and father as Animal objects
            breedingRecord.setMother(getAnimalById(cowMotherID.getValue()));
            breedingRecord.setFather(getAnimalById(cowFatherID.getValue()));
            breedingRecord.setDate_of_service(Date.valueOf(serviceDate.getValue()));
            breedingRecord.setExpected_delivery_date(Date.valueOf(expectedDeliveryDate.getValue()));
            breedingRecord.setHealth_status(healthStatus.getText());
            breedingRecord.setBirthType(birthType.getText());
            breedingRecord.setMethod(method.getText());
            breedingRecord.setConfirmed_pregnancy(confirmedPregnancy.isSelected());
            breedingRecord.setActual_delivery_date(actualDeliveryDate.getValue() != null ? Date.valueOf(actualDeliveryDate.getValue()) : null);

            if (breedingRecord.save()) {
                closePopUp(mouseEvent);
                displayAlert("Success", "Breeding record added successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
            }
        });
    }

    public void initData(BreedingRecord breedingRecord) {
        // Set ComboBox values using Animal objects' IDs
        cowMotherID.setValue(breedingRecord.getMother() != null ? breedingRecord.getMother().getAnimalId() : null);
        cowFatherID.setValue(breedingRecord.getFather() != null ? breedingRecord.getFather().getAnimalId() : null);
        serviceDate.setValue(breedingRecord.getDate_of_service() != null ? breedingRecord.getDate_of_service().toLocalDate() : null);
        expectedDeliveryDate.setValue(breedingRecord.getExpected_delivery_date() != null ? breedingRecord.getExpected_delivery_date().toLocalDate() : null);
        healthStatus.setText(breedingRecord.getHealth_status());
        birthType.setText(breedingRecord.getBirthType());
        method.setText(breedingRecord.getMethod());
        confirmedPregnancy.setSelected(breedingRecord.isConfirmed_pregnancy());
        actualDeliveryDate.setValue(breedingRecord.getActual_delivery_date() != null ? breedingRecord.getActual_delivery_date().toLocalDate() : null);
        saveBtn.setText("UPDATE");
        saveBtn.setOnMouseClicked((MouseEvent mouseEvent) -> {
            breedingRecord.setMother(getAnimalById(cowMotherID.getValue()));
            breedingRecord.setFather(getAnimalById(cowFatherID.getValue()));
            breedingRecord.setDate_of_service(Date.valueOf(serviceDate.getValue()));
            breedingRecord.setExpected_delivery_date(Date.valueOf(expectedDeliveryDate.getValue()));
            breedingRecord.setHealth_status(healthStatus.getText());
            breedingRecord.setBirthType(birthType.getText());
            breedingRecord.setMethod(method.getText());
            breedingRecord.setConfirmed_pregnancy(confirmedPregnancy.isSelected());
            breedingRecord.setActual_delivery_date(actualDeliveryDate.getValue() != null ? Date.valueOf(actualDeliveryDate.getValue()) : null);

            if (breedingRecord.update()) {
                closePopUp(mouseEvent);
                displayAlert("Success", "Breeding record updated successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Error", "Some error happened while updating!", Alert.AlertType.ERROR);
            }
        });
    }

    public void setCows() {
        // Get cow IDs from the database
        ObservableList<String> collection = FXCollections.observableArrayList();
        for (String cow : getCows()) {
            collection.add(cow);
        }
        this.cows = collection;
        cowMotherID.setItems(cows);
        cowFatherID.setItems(cows);
    }

    public ArrayList<String> getCows() {
        ArrayList<String> cows = new ArrayList<>();
        String query = "SELECT Animal_id FROM Animal WHERE type = 'cow' ORDER BY created_at DESC";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                cows.add(resultSet.getString("id"));
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
        return cows;
    }

    // Helper to fetch Animal object by ID
    private Animal getAnimalById(String animalId) {
        if (animalId == null) return null;
        String query = "SELECT * FROM Animal WHERE Animal_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, animalId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Animal animal = new Animal();
                animal.setAnimalId(rs.getString("Animal_id"));
                // ...set other fields if needed...
                return animal;
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
        return null;
    }
}
