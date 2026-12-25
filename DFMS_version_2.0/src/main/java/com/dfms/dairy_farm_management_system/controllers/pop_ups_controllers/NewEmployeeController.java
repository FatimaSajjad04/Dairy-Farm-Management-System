package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.*;
import java.util.Collections;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class NewEmployeeController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.setGenderComboItems();
        validatePhoneInput(phoneNumberInput);
        validateDecimalInput(salaryInput);
        validateEmailInput(emailInput);
        
        // Add validation for numeric fields
        validateNumericInput(employeeIdInput, "Employee ID");
        validateNumericInput(CNICinput, "CNIC");
        validateNumericInput(phoneNumberInput, "Phone Number");
        
        shiftCombo.setItems(FXCollections.observableArrayList("Morning", "Evening", "Night"));
        statusCombo.setItems(FXCollections.observableArrayList("Active", "On Leave", "Terminated"));

        // Initialize employee type dropdown - INCLUDING Manager
        employeeTypeCombo.setItems(FXCollections.observableArrayList(
                "Regular Employee", "Veterinarian", "Milker", "Cleaner", "Maintenance Staff", "Manager"));

        // Default to Regular Employee
        employeeTypeCombo.setValue("Regular Employee");

        // Initially hide all specialized fields
        veterinarianFields.setVisible(false);
        milkerFields.setVisible(false);
        cleanerFields.setVisible(false);
        maintenanceFields.setVisible(false);
        managerFields.setVisible(false);  // Add this line

        // Add listener for employee type selection
        employeeTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            handleEmployeeTypeChange(newVal);
        });
    }

    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = DBConfig.getConnection();

    @FXML
    TextField lastNameInput;
    @FXML
    TextField firstNameInput;
    @FXML
    TextField addressInput;
    @FXML
    TextField emailInput;
    @FXML
    TextField phoneNumberInput;
    @FXML
    TextField salaryInput;
    @FXML
    ComboBox<String> genderCombo;
    @FXML
    DatePicker hireDate;
    @FXML
    TextField employeeIdInput;
    @FXML
    ComboBox<String> shiftCombo;
    @FXML
    ComboBox<String> statusCombo;

    // Employee type selector
    @FXML private ComboBox<String> employeeTypeCombo;

    // Container panes for specialized fields
    @FXML private VBox veterinarianFields;
    @FXML private VBox milkerFields;
    @FXML private VBox cleanerFields;
    @FXML private VBox maintenanceFields;
    @FXML private VBox managerFields;  // Add this field

    // Veterinarian fields
    @FXML private TextField licenseNumberInput;
    @FXML private TextField specializationInputVet;

    // Milker fields
    @FXML private TextField cowsPerShiftInput;
    @FXML private TextField milkingSpeedInput;

    // Cleaner fields
    @FXML private TextField cleaningAreaInput;
    @FXML private CheckBox hazardousMaterialCheck;

    // Maintenance staff fields
    @FXML private TextField specializationInputMaint;
    @FXML private CheckBox licensedCheck;

    // Manager fields - Add these
    @FXML private TextField departmentInput;
    @FXML private CheckBox managementCertificationCheck;

    @FXML
    private TextField CNICinput;

    public void setGenderComboItems() {
        this.genderCombo.setItems(FXCollections.observableArrayList("Male", "Female"));
    }

    private void handleEmployeeTypeChange(String employeeType) {
        // Hide all specialized fields first
        veterinarianFields.setVisible(false);
        milkerFields.setVisible(false);
        cleanerFields.setVisible(false);
        maintenanceFields.setVisible(false);
        managerFields.setVisible(false);  // Add this line

        // Show only the relevant fields
        switch(employeeType) {
            case "Veterinarian":
                veterinarianFields.setVisible(true);
                break;
            case "Milker":
                milkerFields.setVisible(true);
                break;
            case "Cleaner":
                cleanerFields.setVisible(true);
                break;
            case "Maintenance Staff":
                maintenanceFields.setVisible(true);
                break;
            case "Manager":  // Add this case
                managerFields.setVisible(true);
                break;
            default:
                // Nothing to show for regular employee
                break;
        }
    }

    public void setShiftComboItems() {
        this.shiftCombo.setItems(FXCollections.observableArrayList("Morning", "Evening", "Night"));
    }

    public void setStatusComboItems() {
        this.statusCombo.setItems(FXCollections.observableArrayList("inactive", "active"));
    }

    @FXML
    public void addEmployee(MouseEvent mouseEvent) throws SQLException {
        try {
            this.connection = DBConfig.getConnection();

            if (inputsAreEmpty()) {
                displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
                return;
            }

            // Validate numeric fields before proceeding
            if (!validateNumericFields()) {
                return;
            }

            String employeeType = employeeTypeCombo.getValue();

            // Check if specialized fields are complete based on employee type
            if (!validateSpecializedFields(employeeType)) {
                return;
            }

            // Parse all fields with error handling
            int employeeID, phone;
            long CNIC;
            float salary;

            try {
                employeeID = Integer.parseInt(this.employeeIdInput.getText());
                phone = Integer.parseInt(this.phoneNumberInput.getText());
                CNIC = Long.parseLong(this.CNICinput.getText());
                salary = Float.parseFloat(this.salaryInput.getText());
            } catch (NumberFormatException e) {
                displayAlert("Error", "Invalid number format: " + e.getMessage(), Alert.AlertType.ERROR);
                return;
            }

            if (!isUnique(employeeID, CNIC)) {
                displayAlert("Error", "Employee_id or CNIC already exists", Alert.AlertType.ERROR);
                return;
            }

            // Create the appropriate employee type
            boolean saveSuccess = false;
            String errorMessage = "";

            System.out.println("Creating employee of type: " + employeeType);

            switch(employeeType) {
                case "Veterinarian":
                    try {
                        Veterinarian vet = new Veterinarian();
                        setBaseEmployeeFields(vet);
                        vet.setLicenseNumber(licenseNumberInput.getText());
                        vet.setSpecialization(specializationInputVet.getText());
                        saveSuccess = vet.save();
                    } catch (Exception e) {
                        errorMessage = "Veterinarian save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;

                case "Milker":
                    try {
                        Milker milker = new Milker();
                        setBaseEmployeeFields(milker);
                        milker.setCowsPerShift(Integer.parseInt(cowsPerShiftInput.getText()));
                        milker.setMilkingSpeed(Integer.parseInt(milkingSpeedInput.getText()));
                        saveSuccess = milker.save();
                    } catch (Exception e) {
                        errorMessage = "Milker save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;

                case "Cleaner":
                    try {
                        Cleaner cleaner = new Cleaner();
                        setBaseEmployeeFields(cleaner);
                        cleaner.setCleaningArea(cleaningAreaInput.getText());
                        cleaner.setHazardousMaterialTraining(hazardousMaterialCheck.isSelected());
                        saveSuccess = cleaner.save();
                    } catch (Exception e) {
                        errorMessage = "Cleaner save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;

                case "Maintenance Staff":
                    try {
                        MaintenanceStaff staff = new MaintenanceStaff();
                        setBaseEmployeeFields(staff);
                        staff.setSpecialization(specializationInputMaint.getText());
                        staff.setLicensed(licensedCheck.isSelected());
                        saveSuccess = staff.save();
                    } catch (Exception e) {
                        errorMessage = "Maintenance Staff save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;

                case "Manager":  // Add this case
                    try {
                        Manager manager = new Manager();
                        setBaseEmployeeFields(manager);
                        manager.setDepartment(departmentInput.getText());
                        manager.setHasManagementCertification(managementCertificationCheck.isSelected());
                        saveSuccess = manager.save();
                    } catch (Exception e) {
                        errorMessage = "Manager save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;

                default:
                    // Regular employee
                    try {
                        Employee employee = new Employee();
                        setBaseEmployeeFields(employee);
                        saveSuccess = employee.save();
                    } catch (Exception e) {
                        errorMessage = "Regular Employee save error: " + e.getMessage();
                        e.printStackTrace();
                    }
                    break;
            }

            if (saveSuccess) {
                displayAlert("Success", "Employee added successfully", Alert.AlertType.INFORMATION);
                ((Node) (mouseEvent.getSource())).getScene().getWindow().hide();
            } else {
                String fullError = "Failed to save employee";
                if (!errorMessage.isEmpty()) {
                    fullError += "\nDetails: " + errorMessage;
                }
                displayAlert("Error", fullError, Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Unexpected error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Helper method to set common employee fields
    private void setBaseEmployeeFields(Employee employee) {
        employee.setEmployeeID(Integer.parseInt(employeeIdInput.getText()));
        employee.setFirstName(firstNameInput.getText());
        employee.setLastName(lastNameInput.getText());
        employee.setEmail(emailInput.getText());
        employee.setContact(Integer.parseInt(phoneNumberInput.getText()));
        employee.setAddress(addressInput.getText());
        employee.setCNIC(Long.parseLong(CNICinput.getText()));
        employee.setSalary(Float.parseFloat(salaryInput.getText()));
        employee.setHireDate(Date.valueOf(hireDate.getValue().toString()));
        employee.setGender(genderCombo.getValue());
        employee.setStatus(statusCombo.getValue());
        employee.setShift(shiftCombo.getValue());
    }

    // Validate that specialized fields are filled based on employee type
    private boolean validateSpecializedFields(String employeeType) {
        switch(employeeType) {
            case "Veterinarian":
                if (licenseNumberInput.getText().isEmpty() ||
                        specializationInputVet.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all veterinarian fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Milker":
                if (cowsPerShiftInput.getText().isEmpty() ||
                        milkingSpeedInput.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all milker fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Cleaner":
                if (cleaningAreaInput.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all cleaner fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Maintenance Staff":
                if (specializationInputMaint.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all maintenance staff fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Manager":  // Add this case
                if (departmentInput.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all manager fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;
        }
        return true;
    }

    //check if all inputs are filled
    public boolean inputsAreEmpty() {
        if (this.employeeIdInput.getText().isEmpty()
                || this.firstNameInput.getText().isEmpty()
                || this.lastNameInput.getText().isEmpty()
                || this.emailInput.getText().isEmpty()
                || this.phoneNumberInput.getText().isEmpty()
                || this.addressInput.getText().isEmpty()
                || this.CNICinput.getText().isEmpty()
                || this.salaryInput.getText().isEmpty()
                || this.hireDate.getValue() == null
                || this.genderCombo.getValue() == null
                || shiftCombo.getValue() == null
                || statusCombo.getValue() == null)
            return true;
        return false;
    }

    //check if email, CNIC and phone are unique
    public boolean isUnique(int Employee_id, long CNIC) {
        String query = "SELECT * FROM `employees` WHERE `Employee_id` = ? OR `CNIC` = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, Employee_id);
            stmt.setLong(2, CNIC);
            ResultSet resultSet = stmt.executeQuery();
            return !resultSet.next(); // true if unique
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    // Add this new validation method
    private void validateNumericInput(TextField textField, String fieldName) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                try {
                    // For CNIC, allow longer numbers
                    if (fieldName.equals("CNIC")) {
                        Long.parseLong(newValue);
                    } else {
                        // For Employee ID and Phone Number
                        Integer.parseInt(newValue);
                    }
                    textField.setStyle(""); // Clear any error styling
                } catch (NumberFormatException e) {
                    textField.setStyle("-fx-border-color: red;");
                    displayAlert("Invalid Input", 
                        fieldName + " must contain only numbers", 
                        Alert.AlertType.WARNING);
                    textField.setText(oldValue); // Revert to old value
                }
            }
        });
    }

    // Add this new validation method
    private boolean validateNumericFields() {
        try {
            // Validate Employee ID
            Integer.parseInt(employeeIdInput.getText());
            
            // Validate CNIC (can be longer number)
            Long.parseLong(CNICinput.getText());
            
            // Validate Phone Number
            Integer.parseInt(phoneNumberInput.getText());
            
            return true;
        } catch (NumberFormatException e) {
            displayAlert("Invalid Input", 
                "Employee ID, CNIC, and Phone Number must contain only numbers", 
                Alert.AlertType.ERROR);
            return false;
        }
    }
}
