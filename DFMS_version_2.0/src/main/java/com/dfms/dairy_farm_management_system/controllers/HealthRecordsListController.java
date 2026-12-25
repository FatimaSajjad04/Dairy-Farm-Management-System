package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.HealthRecordController;
import com.dfms.dairy_farm_management_system.models.HealthRecord;
import com.dfms.dairy_farm_management_system.models.Veterinarian;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.sql.Date;
import java.util.List;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class HealthRecordsListController implements Initializable {
    @FXML
    private TableView<HealthRecord> healthRecordsTable;
    @FXML
    private TableColumn<HealthRecord, Integer> idColumn;
    @FXML
    private TableColumn<HealthRecord, Integer> animalIdColumn;
    @FXML
    private TableColumn<HealthRecord, Date> visitDateColumn;
    @FXML
    private TableColumn<HealthRecord, String> diagnosisColumn;
    @FXML
    private TableColumn<HealthRecord, String> veterinarianColumn;
    @FXML
    private TableColumn<HealthRecord, Date> nextCheckupColumn;
    @FXML
    private Button addHealthRecordBtn;
    @FXML
    private Button editHealthRecordBtn;
    @FXML
    private Button deleteHealthRecordBtn;
    @FXML
    private Button viewDetailsBtn;

    private ObservableList<HealthRecord> healthRecords;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadHealthRecords();
        setupButtons();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("HealthRecord_id"));
        animalIdColumn.setCellValueFactory(new PropertyValueFactory<>("Animal_id"));
        visitDateColumn.setCellValueFactory(new PropertyValueFactory<>("VisitDate"));
        diagnosisColumn.setCellValueFactory(new PropertyValueFactory<>("Diagnosis"));

        // Using a custom cell factory to display veterinarian information using polymorphism
        veterinarianColumn.setCellValueFactory(cellData -> {
            HealthRecord record = cellData.getValue();
            if (record.getAttendingVet() != null) {
                if (record.getAttendingVet() instanceof Veterinarian) {
                    Veterinarian vet = (Veterinarian) record.getAttendingVet();
                    return new javafx.beans.property.SimpleStringProperty(
                            vet.getFirstName() + " " + vet.getLastName() + " (" + vet.getSpecialization() + ")"
                    );
                } else {
                    return new javafx.beans.property.SimpleStringProperty(
                            record.getAttendingVet().getFirstName() + " " + record.getAttendingVet().getLastName()
                    );
                }
            } else {
                return new javafx.beans.property.SimpleStringProperty("Unknown");
            }
        });

        nextCheckupColumn.setCellValueFactory(new PropertyValueFactory<>("NextCheckupDate"));
    }

    private void loadHealthRecords() {
        List<HealthRecord> recordsList = HealthRecord.getAllHealthRecords();
        healthRecords = FXCollections.observableArrayList(recordsList);
        healthRecordsTable.setItems(healthRecords);
    }

    private void setupButtons() {
        addHealthRecordBtn.setOnMouseClicked((MouseEvent event) -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/views/pop_ups/health_record.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initStyle(StageStyle.UNDECORATED);
                stage.setScene(new Scene(root));
                stage.showAndWait();

                // Refresh the table after a new record is added
                loadHealthRecords();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        editHealthRecordBtn.setOnMouseClicked((MouseEvent event) -> {
            HealthRecord selectedRecord = healthRecordsTable.getSelectionModel().getSelectedItem();
            if (selectedRecord != null) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/views/pop_ups/health_record.fxml"));
                    Parent root = loader.load();

                    HealthRecordController controller = loader.getController();
                    controller.initData(selectedRecord);

                    Stage stage = new Stage();
                    stage.initModality(Modality.APPLICATION_MODAL);
                    stage.initStyle(StageStyle.UNDECORATED);
                    stage.setScene(new Scene(root));
                    stage.showAndWait();

                    // Refresh the table after a record is edited
                    loadHealthRecords();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                displayAlert("Error", "Please select a health record to edit.", Alert.AlertType.ERROR);
            }
        });

        deleteHealthRecordBtn.setOnMouseClicked((MouseEvent event) -> {
            HealthRecord selectedRecord = healthRecordsTable.getSelectionModel().getSelectedItem();
            if (selectedRecord != null) {
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Confirm Delete");
                confirmAlert.setHeaderText("Delete Health Record");
                confirmAlert.setContentText("Are you sure you want to delete this health record?");

                if (confirmAlert.showAndWait().get() == ButtonType.OK) {
                    if (selectedRecord.delete()) {
                        displayAlert("Success", "Health record deleted successfully.", Alert.AlertType.INFORMATION);
                        loadHealthRecords();
                    } else {
                        displayAlert("Error", "Failed to delete health record.", Alert.AlertType.ERROR);
                    }
                }
            } else {
                displayAlert("Error", "Please select a health record to delete.", Alert.AlertType.ERROR);
            }
        });

        viewDetailsBtn.setOnMouseClicked((MouseEvent event) -> {
            HealthRecord selectedRecord = healthRecordsTable.getSelectionModel().getSelectedItem();
            if (selectedRecord != null) {
                displayHealthRecordDetails(selectedRecord);
            } else {
                displayAlert("Error", "Please select a health record to view details.", Alert.AlertType.ERROR);
            }
        });
    }

    private void displayHealthRecordDetails(HealthRecord record) {
        // Create a dialog to display health record details
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Health Record Details");
        dialog.setHeaderText("Health Record #" + record.getHealthRecord_id());

        // Set the button types
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK);

        // Create a grid to display the details
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        // Add the health record details
        grid.add(new Label("Animal ID:"), 0, 0);
        grid.add(new Label(String.valueOf(record.getAnimal_id())), 1, 0);

        grid.add(new Label("Visit Date:"), 0, 1);
        grid.add(new Label(record.getVisitDate().toString()), 1, 1);

        grid.add(new Label("Diagnosis:"), 0, 2);
        grid.add(new Label(record.getDiagnosis()), 1, 2);

        grid.add(new Label("Treatment:"), 0, 3);
        TextArea treatmentArea = new TextArea(record.getTreatment());
        treatmentArea.setEditable(false);
        treatmentArea.setPrefHeight(100);
        grid.add(treatmentArea, 1, 3);

        grid.add(new Label("Veterinarian:"), 0, 4);
        String vetInfo = "Unknown";
        if (record.getAttendingVet() != null) {
            if (record.getAttendingVet() instanceof Veterinarian) {
                Veterinarian vet = (Veterinarian) record.getAttendingVet();
                vetInfo = vet.getFirstName() + " " + vet.getLastName() +
                        "\nSpecialization: " + vet.getSpecialization() +
                        "\nLicense: " + vet.getLicenseNumber();
            } else {
                vetInfo = record.getAttendingVet().getFirstName() + " " +
                        record.getAttendingVet().getLastName();
            }
        }
        grid.add(new Label(vetInfo), 1, 4);

        grid.add(new Label("Next Checkup:"), 0, 5);
        grid.add(new Label(record.getNextCheckupDate() != null ?
                record.getNextCheckupDate().toString() : "None"), 1, 5);

        // Display medicines
        grid.add(new Label("Medicines:"), 0, 6);

        if (record.getMedicinesGiven().size() > 0) {
            VBox medicinesBox = new VBox(5);
            for (HealthRecord.Medicine med : record.getMedicinesGiven()) {
                medicinesBox.getChildren().add(
                        new Label(med.getMedicine() + " - " + med.getDosage())
                );
            }
            grid.add(medicinesBox, 1, 6);
        } else {
            grid.add(new Label("No medicines prescribed"), 1, 6);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait();
    }

    // Method to filter health records by animal
    public void filterByAnimal(int animalId) {
        List<HealthRecord> filteredRecords = HealthRecord.getHealthRecordsForAnimal(String.valueOf(animalId));
        healthRecords = FXCollections.observableArrayList(filteredRecords);
        healthRecordsTable.setItems(healthRecords);
    }

    // Method to filter health records by veterinarian - using polymorphism
    public void filterByVeterinarian(Veterinarian vet) {
        List<HealthRecord> filteredRecords = HealthRecord.getHealthRecordsByVeterinarian(vet);
        healthRecords = FXCollections.observableArrayList(filteredRecords);
        healthRecordsTable.setItems(healthRecords);
    }

    // Method to reset filters
    public void resetFilters() {
        loadHealthRecords();
    }
}
