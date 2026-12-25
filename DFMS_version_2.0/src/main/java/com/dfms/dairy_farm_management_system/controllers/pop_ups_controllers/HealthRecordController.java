package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Animal;
import com.dfms.dairy_farm_management_system.models.HealthRecord;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.Veterinarian;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class HealthRecordController implements Initializable {
    @FXML
    ComboBox<Animal> animalIdCombo;
    @FXML
    DatePicker visitDate;
    @FXML
    TextField diagnosisField;
    @FXML
    TextArea treatmentArea;
    @FXML
    ComboBox<Employee> veterinarianCombo;  // Using Employee as the type to leverage polymorphism
    @FXML
    DatePicker nextCheckupDate;
    @FXML
    TextField medicineField;
    @FXML
    TextField dosageField;
    @FXML
    Button addMedicineBtn;
    @FXML
    TableView<MedicineTableItem> medicinesTable;
    @FXML
    TableColumn<MedicineTableItem, String> medicineColumn;
    @FXML
    TableColumn<MedicineTableItem, String> dosageColumn;
    @FXML
    Button removeMedicineBtn;
    @FXML
    Button saveHealthRecordBtn;

    private ObservableList<Employee> veterinarians;  // Using Employee as the type for polymorphism
    private ObservableList<Animal> animals; // Added list of animals
    private ObservableList<MedicineTableItem> medicines = FXCollections.observableArrayList();

    // Helper class for TableView
    public static class MedicineTableItem {
        private String medicine;
        private String dosage;

        public MedicineTableItem(String medicine, String dosage) {
            this.medicine = medicine;
            this.dosage = dosage;
        }

        public String getMedicine() {
            return medicine;
        }

        public void setMedicine(String medicine) {
            this.medicine = medicine;
        }

        public String getDosage() {
            return dosage;
        }

        public void setDosage(String dosage) {
            this.dosage = dosage;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Load data for ComboBoxes
        loadVeterinarians();
        loadAnimals(); // Added to load animals

        // Configure ComboBoxes
        veterinarianCombo.setItems(veterinarians);
        animalIdCombo.setItems(animals); // Set animals to the ComboBox

        // Configure how animals are displayed in the combo box
        animalIdCombo.setConverter(new StringConverter<Animal>() {
            @Override
            public String toString(Animal animal) {
                if (animal == null) return "";
                return animal.getAnimalId() + " - " ;
            }

            @Override
            public Animal fromString(String string) {
                // Not needed for ComboBox
                return null;
            }
        });

        // Configure how veterinarians are displayed in the combo box using polymorphism
        veterinarianCombo.setConverter(new StringConverter<Employee>() {
            @Override
            public String toString(Employee employee) {
                if (employee == null) return "";

                // Use polymorphism to display vet-specific information if it's a Veterinarian
                if (employee instanceof Veterinarian) {
                    Veterinarian vet = (Veterinarian) employee;
                    return vet.getFirstName() + " " + vet.getLastName() + " (" + vet.getSpecialization() + ")";
                } else {
                    return employee.getFirstName() + " " + employee.getLastName();
                }
            }

            @Override
            public Employee fromString(String string) {
                // Not needed for ComboBox
                return null;
            }
        });

        // Setup medicines table
        medicineColumn.setCellValueFactory(new PropertyValueFactory<>("medicine"));
        dosageColumn.setCellValueFactory(new PropertyValueFactory<>("dosage"));
        medicinesTable.setItems(medicines);

        // Add medicine button handler
        addMedicineBtn.setOnMouseClicked((MouseEvent event) -> {
            String medicine = medicineField.getText();
            String dosage = dosageField.getText();

            if (medicine != null && !medicine.isEmpty()) {
                medicines.add(new MedicineTableItem(medicine, dosage));
                medicineField.clear();
                dosageField.clear();
            }
        });

        // Remove medicine button handler
        removeMedicineBtn.setOnMouseClicked((MouseEvent event) -> {
            MedicineTableItem selected = medicinesTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                medicines.remove(selected);
            }
        });

        // Save health record button handler - now using polymorphism with attendingVet
        saveHealthRecordBtn.setOnMouseClicked((MouseEvent mouseEvent) -> {
            if (!validateInputs()) {
                displayAlert("Error", "Please fill in all required fields.", Alert.AlertType.ERROR);
                return;
            }

            HealthRecord record = new HealthRecord();
            record.setHealthRecord_id(HealthRecord.getNextId()); // Auto-generate ID

            // Get selected animal
            Animal selectedAnimal = animalIdCombo.getValue();
            if (selectedAnimal != null) {
                record.setAnimal_id(String.valueOf(selectedAnimal.getAnimalId()));
            } else {
                displayAlert("Error", "Please select an animal.", Alert.AlertType.ERROR);
                return;
            }

            record.setVisitDate(Date.valueOf(visitDate.getValue()));
            record.setDiagnosis(diagnosisField.getText());
            record.setTreatment(treatmentArea.getText());

            // Using polymorphism - we directly set the vet object
            Employee selectedEmployee = veterinarianCombo.getValue();
            if (selectedEmployee != null) {
                record.setAttendingVet(selectedEmployee);
            }

            if (nextCheckupDate.getValue() != null) {
                record.setNextCheckupDate(Date.valueOf(nextCheckupDate.getValue()));
            }

            // Add medicines
            for (MedicineTableItem item : medicines) {
                record.addMedicine(item.getMedicine(), item.getDosage());
            }

            if (record.save()) {
                closePopUp(mouseEvent);
                displayAlert("Success", "Health record added successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
            }
        });
    }

    public void initData(HealthRecord healthRecord) {
        // Find and select the correct animal
        for (Animal animal : animals) {
            if (String.valueOf(animal.getAnimalId()).equals(healthRecord.getAnimal_id())) {
                animalIdCombo.setValue(animal);
                break;
            }
        }

        visitDate.setValue(healthRecord.getVisitDate().toLocalDate());
        diagnosisField.setText(healthRecord.getDiagnosis());
        treatmentArea.setText(healthRecord.getTreatment());

        // Use the polymorphic getAttendingVet
        Employee attendingVet = healthRecord.getAttendingVet();
        if (attendingVet != null) {
            veterinarianCombo.setValue(attendingVet);
        }

        if (healthRecord.getNextCheckupDate() != null) {
            nextCheckupDate.setValue(healthRecord.getNextCheckupDate().toLocalDate());
        }

        // Clear and populate medicines table
        medicines.clear();
        for (HealthRecord.Medicine med : healthRecord.getMedicinesGiven()) {
            medicines.add(new MedicineTableItem(med.getMedicine(), med.getDosage()));
        }

        saveHealthRecordBtn.setText("UPDATE");
        saveHealthRecordBtn.setOnMouseClicked((MouseEvent event) -> {
            if (!validateInputs()) {
                displayAlert("Error", "Please fill in all required fields.", Alert.AlertType.ERROR);
                return;
            }

            // Get selected animal
            Animal selectedAnimal = animalIdCombo.getValue();
            if (selectedAnimal != null) {
                healthRecord.setAnimal_id(String.valueOf(selectedAnimal.getAnimalId()));
            } else {
                displayAlert("Error", "Please select an animal.", Alert.AlertType.ERROR);
                return;
            }

            healthRecord.setVisitDate(Date.valueOf(visitDate.getValue()));
            healthRecord.setDiagnosis(diagnosisField.getText());
            healthRecord.setTreatment(treatmentArea.getText());

            // Using the polymorphic setter
            Employee selectedEmployee = veterinarianCombo.getValue();
            if (selectedEmployee != null) {
                try {
                    healthRecord.setAttendingVet(selectedEmployee);
                } catch (IllegalArgumentException e) {
                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                    return;
                }
            } else {
                healthRecord.setAttendingVet(null);
            }

            if (nextCheckupDate.getValue() != null) {
                healthRecord.setNextCheckupDate(Date.valueOf(nextCheckupDate.getValue()));
            } else {
                healthRecord.setNextCheckupDate(null);
            }

            // Update medicines
            healthRecord.getMedicinesGiven().clear();
            for (MedicineTableItem item : medicines) {
                healthRecord.addMedicine(item.getMedicine(), item.getDosage());
            }

            if (healthRecord.update()) {
                closePopUp(event);
                displayAlert("Success", "Health record updated successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Error", "Some error happened while updating!", Alert.AlertType.ERROR);
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = animalIdCombo.getValue() != null &&
                visitDate.getValue() != null &&
                diagnosisField.getText() != null && !diagnosisField.getText().isEmpty() &&
                veterinarianCombo.getValue() != null;

        // Using polymorphism to validate that the selected employee is a veterinarian
        if (isValid && !(veterinarianCombo.getValue() instanceof Veterinarian)) {
            displayAlert("Error", "Selected employee must be a veterinarian.", Alert.AlertType.ERROR);
            return false;
        }

        return isValid;
    }

    private void loadVeterinarians() {
        ObservableList<Employee> collection = FXCollections.observableArrayList();

        try {
            ResultSet resultSet = Veterinarian.getAllVeterinarians();
            while (resultSet != null && resultSet.next()) {
                // Create Veterinarian objects (which are also Employee objects through inheritance)
                Veterinarian vet = new Veterinarian();
                // Set employee data
                vet.setEmployeeID(resultSet.getInt("Employee_id"));
                vet.setFirstName(resultSet.getString("first_name"));
                vet.setLastName(resultSet.getString("last_name"));
                vet.setGender(resultSet.getString("gender"));
                vet.setCNIC(resultSet.getLong("CNIC"));
                vet.setEmail(resultSet.getString("email"));
                vet.setAddress(resultSet.getString("address"));
                vet.setSalary(resultSet.getFloat("salary"));
                vet.setHireDate(resultSet.getDate("hire_date"));
                vet.setStatus(resultSet.getString("Status"));
                vet.setShift(resultSet.getString("Shift"));
                vet.setContact(resultSet.getInt("Contact"));
                vet.setCreatedAt(resultSet.getTimestamp("created_at"));
                vet.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set veterinarian-specific data
                vet.setLicenseNumber(resultSet.getString("license_number"));
                vet.setSpecialization(resultSet.getString("specialization"));

                // Add to the collection as an Employee (polymorphism)
                collection.add(vet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        this.veterinarians = collection;
    }

    // New method to load animals from the database
    private void loadAnimals() {
        ObservableList<Animal> collection = FXCollections.observableArrayList();

        try {
            // Query to get all animals
            Connection connection = getConnection();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM animal");

            while (resultSet != null && resultSet.next()) {
                Animal animal = new Animal();
                animal.setAnimalId(resultSet.getString("Animal_id"));
                // animal.setName(resultSet.getString("name"));
                animal.setBreedId(resultSet.getInt("Breed_id"));
                // Add other animal properties as needed

                collection.add(animal);
            }

            if (resultSet != null) resultSet.close();
            if (statement != null) statement.close();
            if (connection != null) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Database Error", "Failed to load animals: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        this.animals = collection;
    }
}