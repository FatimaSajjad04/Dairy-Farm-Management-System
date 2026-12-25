package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.Vaccination;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.closePopUp;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class VaccinationController implements Initializable {
    @FXML
    ComboBox<String> animalVaccine;
    @FXML
    ComboBox<VetItem> veterinarianCombo;
    @FXML
    ComboBox<String> vaccineId;
    @FXML
    DatePicker vaccinationDate;
    @FXML
    TextArea vaccineNotes;
    @FXML
    Button vaccinationBtn;

    ObservableList<String> vaccines;
    ObservableList<String> animals;
    ObservableList<VetItem> veterinarians;

    // Inner class to store vet information
    public static class VetItem {
        private final int id;
        private final String name;

        public VetItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.setVaccines();
        this.setAnimals();
        this.setVeterinarians();

        vaccinationBtn.setOnMouseClicked((MouseEvent mouseEvent) -> {
            if (validateInputs()) {
                try {
                    // Get next vaccination ID
                    int nextVaccinationId = getNextVaccinationId();

                    Vaccination vaccination = new Vaccination();
                    vaccination.setVaccination_id(nextVaccinationId);
                    vaccination.setAnimal_id(animalVaccine.getValue());
                    vaccination.setVaccination_name(vaccineId.getValue());
                    vaccination.setVaccination_date(Date.valueOf(vaccinationDate.getValue()));

                    // Get the selected veterinarian
                    VetItem selectedVet = veterinarianCombo.getValue();
                    if (selectedVet != null) {
                        Employee vet = Employee.getEmployeeById(selectedVet.getId());
                        vaccination.setAdministered_by(vet);

                        if (vaccination.save()) {
                            displayAlert("SUCCESS", "Vaccination saved successfully.", Alert.AlertType.INFORMATION);
                            closePopUp(mouseEvent);
                        } else {
                            displayAlert("ERROR", "Failed to save vaccination record!", Alert.AlertType.ERROR);
                        }
                    } else {
                        displayAlert("ERROR", "Please select a veterinarian", Alert.AlertType.ERROR);
                    }
                } catch (SQLException e) {
                    displayAlert("ERROR", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
                    e.printStackTrace();
                }
            }
        });
    }

    private int getNextVaccinationId() throws SQLException {
        String query = "SELECT MAX(vaccination_id) FROM Vaccination";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1) + 1;
            }
            return 1; // Start with 1 if no records exist
        }
    }

    private boolean validateInputs() {
        if (animalVaccine.getValue() == null || animalVaccine.getValue().isEmpty()) {
            displayAlert("VALIDATION ERROR", "Please select an animal", Alert.AlertType.ERROR);
            return false;
        }

        if (veterinarianCombo.getValue() == null) {
            displayAlert("VALIDATION ERROR", "Please select a veterinarian", Alert.AlertType.ERROR);
            return false;
        }

        if (vaccineId.getValue() == null || vaccineId.getValue().isEmpty()) {
            displayAlert("VALIDATION ERROR", "Please select a vaccine", Alert.AlertType.ERROR);
            return false;
        }

        if (vaccinationDate.getValue() == null) {
            displayAlert("VALIDATION ERROR", "Please select a vaccination date", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    public void initData(Vaccination vaccination) {
        animalVaccine.setValue(vaccination.getAnimal_id());
        vaccineId.setValue(vaccination.getVaccination_name());
        vaccinationDate.setValue(vaccination.getVaccination_date().toLocalDate());

        // Set the veterinarian in the combo box
        Employee administrator = vaccination.getAdministered_by();
        if (administrator != null) {
            for (VetItem vet : veterinarians) {
                if (vet.getId() == administrator.getEmployeeID()) {
                    veterinarianCombo.setValue(vet);
                    break;
                }
            }
        }

        vaccinationBtn.setText("UPDATE");
        vaccinationBtn.setOnMouseClicked((MouseEvent mouseEvent) -> {
            if (validateInputs()) {
                vaccination.setAnimal_id(animalVaccine.getValue());
                vaccination.setVaccination_name(vaccineId.getValue());
                vaccination.setVaccination_date(Date.valueOf(vaccinationDate.getValue()));

                // Get the selected veterinarian
                VetItem selectedVet = veterinarianCombo.getValue();
                if (selectedVet != null) {
                    Employee vet = Employee.getEmployeeById(selectedVet.getId());
                    vaccination.setAdministered_by(vet);

                    if (vaccination.update()) {
                        displayAlert("SUCCESS", "Vaccination updated successfully.", Alert.AlertType.INFORMATION);
                        closePopUp(mouseEvent);
                    } else {
                        displayAlert("ERROR", "Failed to update vaccination record!", Alert.AlertType.ERROR);
                    }
                } else {
                    displayAlert("ERROR", "Please select a veterinarian", Alert.AlertType.ERROR);
                }
            }
        });
    }

    public void setAnimals() {
        this.animals = FXCollections.observableArrayList();
        for (String id : getAnimalsIds()) {
            animals.add(id);
        }
        animalVaccine.setItems(animals);
    }

    public ArrayList<String> getAnimalsIds() {
        ArrayList<String> ids = new ArrayList<>();
        String query = "SELECT Animal_id FROM animal ORDER BY created_at DESC";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                ids.add(resultSet.getString("Animal_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public void setVaccines() {
        this.vaccines = FXCollections.observableArrayList();
        vaccines.addAll("FMD Vaccine", "Brucellosis Vaccine", "Rabies Vaccine", "Anthrax Vaccine", "Blackleg Vaccine");
        vaccineId.setItems(this.vaccines);
    }

    public void setVeterinarians() {
        this.veterinarians = FXCollections.observableArrayList();

        String query = "SELECT e.Employee_id, e.first_name FROM employees e " +
                "JOIN veterinarians v ON e.Employee_id = v.Employee_id " +
                "ORDER BY e.first_name";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("Employee_id");
                String name = resultSet.getString("first_name");
                veterinarians.add(new VetItem(id, name));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("DATABASE ERROR", "Failed to load veterinarians: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        veterinarianCombo.setItems(veterinarians);

        // Set a custom string converter to display just the name
        veterinarianCombo.setConverter(new StringConverter<VetItem>() {
            @Override
            public String toString(VetItem vetItem) {
                return vetItem == null ? "" : vetItem.getName();
            }

            @Override
            public VetItem fromString(String string) {
                return veterinarians.stream()
                        .filter(vet -> vet.getName().equals(string))
                        .findFirst()
                        .orElse(null);
            }
        });
    }
}