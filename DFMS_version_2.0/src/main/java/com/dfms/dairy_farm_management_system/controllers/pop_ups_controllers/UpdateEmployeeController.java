// UPDATE EMPLOYEES CONTROLLER
/*package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class UpdateEmployeeController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setStatusComboItems();
        setShiftComboItems();
        updateBtn.setOnMouseClicked(mouseEvent -> {
            updateEmployee(mouseEvent);
        });
    }

    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = DBConfig.getConnection();

    private boolean isUserEmployee = false;
    private User associatedUser = null;

    @FXML
    private TextField addressInput;

    @FXML
    private TextField EmployeeIDInput;

    @FXML
    private TextField CNICInput;

    @FXML
    private ComboBox<String> statusCombo;

    @FXML
    private TextField emailInput;

    @FXML
    private TextField firstNameInput;

    @FXML
    private DatePicker hireDate;

    @FXML
    private TextField lastNameInput;

    @FXML
    private TextField phoneNumberInput;

    @FXML
    private ComboBox<String> shiftCombo;

    @FXML
    private TextField salaryInput;

    @FXML
    private Button updateBtn;

    @FXML
    void updateEmployee(MouseEvent event) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }
        if (isUserEmployee && associatedUser != null) {
            updateUserEmployee(event);
        } else {
            int employeeID = Integer.parseInt(EmployeeIDInput.getText());

            Employee employee = getEmployee(employeeID);
            updateEmployeeFields(employee);

            if (employee.update()) {
                displayAlert("Success", "Employee updated successfully", Alert.AlertType.INFORMATION);
                closePopUp(event);
            } else {
                displayAlert("Error", "Error while updating employee", Alert.AlertType.ERROR);
            }
        }
    }
    private void updateUserEmployee(MouseEvent event) {
        if (associatedUser == null) {
            displayAlert("Error", "User information not found", Alert.AlertType.ERROR);
            return;
        }

        // Update the employee data in the User object
        updateEmployeeFields(associatedUser.getEmployee());

        if (associatedUser.update()) {
            displayAlert("Success", "Employee updated successfully", Alert.AlertType.INFORMATION);
            closePopUp(event);
        } else {
            displayAlert("Error", "Error while updating employee", Alert.AlertType.ERROR);
        }
    }

    private void updateEmployeeFields(Employee employee) {
        employee.setFirstName(firstNameInput.getText());
        employee.setLastName(lastNameInput.getText());
        employee.setCNIC(Integer.parseInt(CNICInput.getText()));
        employee.setEmployeeID(Integer.parseInt(EmployeeIDInput.getText()));
        employee.setAddress(addressInput.getText());
        employee.setEmail(emailInput.getText());
        employee.setContact(Integer.parseInt(phoneNumberInput.getText()));
        employee.setSalary(Float.parseFloat(salaryInput.getText()));
        employee.setStatus(statusCombo.getValue());
        employee.setShift(shiftCombo.getValue());
    }
    private User getUser(String employee_id) {
        User user = new User();
        String query = "SELECT u.*, e.* FROM users u JOIN employees e ON u.Employee_id = e.Employee_id WHERE u.Employee_id = ? LIMIT 1";
        Connection con = getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, Integer.parseInt(employee_id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                // Set user fields (from users table)
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEncryptedPassword(rs.getString("password"));
                user.setLastLogin(rs.getTimestamp("last_login"));
                user.setStatus(rs.getString("status"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
                // Set employee fields (from employees table)
                user.getEmployee().setEmployeeID(rs.getInt("Employee_id"));
                user.getEmployee().setFirstName(rs.getString("first_name"));
                user.getEmployee().setLastName(rs.getString("last_name"));
                user.getEmployee().setEmail(rs.getString("email"));
                user.getEmployee().setContact(rs.getInt("Contact"));
                user.getEmployee().setCNIC(rs.getLong("CNIC"));
                user.getEmployee().setGender(rs.getString("gender"));
                user.getEmployee().setAddress(rs.getString("address"));
                user.getEmployee().setHireDate(rs.getDate("hire_date"));
                user.getEmployee().setSalary(rs.getFloat("salary"));
                user.getEmployee().setStatus(rs.getString("Status"));
                user.getEmployee().setShift(rs.getString("Shift"));
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
        return user;
    }

    //get current user data
    public void fetchEmployee(Employee employee) {
        emailInput.setText(employee.getEmail());
        firstNameInput.setText(employee.getFirstName());
        lastNameInput.setText(employee.getLastName());
        salaryInput.setText(String.valueOf(employee.getSalary()));
        addressInput.setText(employee.getAddress());
        CNICInput.setText(String.valueOf(employee.getCNIC()));
        phoneNumberInput.setText(String.valueOf(employee.getContact()));
        statusCombo.setValue(employee.getStatus());
        shiftCombo.setValue(employee.getShift());
        hireDate.setValue(employee.getHireDate().toLocalDate());
    }

    // New method to check if employee has an associated User account
    public void checkForUserAccount(int employeeId) {
        Connection con = getConnection();
        try {
            String query = "SELECT COUNT(*) FROM users WHERE Employee_id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                isUserEmployee = true;
                associatedUser = getUser(String.valueOf(employeeId));
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // Modified method to support loading either a regular employee or a user-employee
    public void loadEmployeeData(int employeeId) {
        // First check if this employee has a user account
        checkForUserAccount(employeeId);

        if (isUserEmployee) {
            // Employee has a user account, load from User
            fetchEmployee(associatedUser.getEmployee());
        } else {
            // Regular employee, load directly
            Employee employee = getEmployee(employeeId);
            fetchEmployee(employee);
        }
    }

    public static Employee getEmployee(int employee_id) {
        Employee employee = new Employee();
        String query = "SELECT * FROM employees WHERE Employee_id = '" + employee_id + "' LIMIT 1";
        Connection con = getConnection();
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                employee.setEmployeeID(rs.getInt("Employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setContact(rs.getInt("Contact"));
                employee.setAddress(rs.getString("address"));
                employee.setCNIC(rs.getInt("CNIC"));
                employee.setGender(rs.getString("gender"));
                employee.setHireDate(rs.getDate("hire_date"));
                employee.setSalary(rs.getFloat("salary"));
                employee.setStatus(rs.getString("Status"));
                employee.setShift(rs.getString("Shift"));
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
        return employee;
    }

    public void setShiftComboItems() {
        this.shiftCombo.setItems(FXCollections.observableArrayList("Morning", "Evening", "Night"));
    }

    public void setStatusComboItems() {
        this.statusCombo.setItems(FXCollections.observableArrayList("Active", "On Leave", "Terminated"));
    }

    public boolean inputsAreEmpty() {
        return firstNameInput.getText().isEmpty() ||
                lastNameInput.getText().isEmpty() ||
                emailInput.getText().isEmpty() ||
                phoneNumberInput.getText().isEmpty() ||
                addressInput.getText().isEmpty() ||
                CNICInput.getText().isEmpty() ||
                salaryInput.getText().isEmpty() ||
                hireDate.getValue() == null ||
                statusCombo.getValue() == null ||
                shiftCombo.getValue() ==null;
}
}*/

package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class UpdateEmployeeController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setStatusComboItems();
        setShiftComboItems();
        setGenderComboItems();

        // Add validation for numeric fields
        validateNumericInput(EmployeeIDInput, "Employee ID");
        validateNumericInput(CNICInput, "CNIC");
        validateNumericInput(phoneNumberInput, "Phone Number");

        // Initialize employee type dropdown
        employeeTypeCombo.setItems(FXCollections.observableArrayList(
                "Regular Employee", "Veterinarian", "Milker", "Cleaner", "Maintenance Staff", "Manager"));

        // Initially hide all specialized fields
        veterinarianFields.setVisible(false);
        milkerFields.setVisible(false);
        cleanerFields.setVisible(false);
        maintenanceFields.setVisible(false);
        managerFields.setVisible(false);

        // Add listener for employee type selection
        employeeTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            handleEmployeeTypeChange(newVal);
        });
        updateBtn.setOnMouseClicked(mouseEvent -> {
            updateEmployee(mouseEvent);
        });
    }

    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = DBConfig.getConnection();

    private String currentEmployeeType = "Regular Employee";

    @FXML
    private TextField addressInput;

    @FXML
    private TextField EmployeeIDInput;

    @FXML
    private TextField CNICInput;

    @FXML
    private ComboBox<String> statusCombo;

    @FXML
    private TextField emailInput;

    @FXML
    private TextField firstNameInput;

    @FXML
    private DatePicker hireDate;

    @FXML
    private TextField lastNameInput;

    @FXML
    private TextField phoneNumberInput;

    @FXML
    private ComboBox<String> shiftCombo;

    @FXML
    private TextField salaryInput;
    @FXML
    private ComboBox<String> genderCombo;
    @FXML
    private Button updateBtn;
    @FXML
    private ComboBox<String> employeeTypeCombo;

    // Container panes for specialized fields
    @FXML private VBox veterinarianFields;
    @FXML private VBox milkerFields;
    @FXML private VBox cleanerFields;
    @FXML private VBox maintenanceFields;
    @FXML private VBox managerFields;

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

    // Manager fields
    @FXML private TextField departmentInput;
    @FXML private CheckBox managementCertificationCheck;

    private void handleEmployeeTypeChange(String employeeType) {
        // Hide all specialized fields first
        veterinarianFields.setVisible(false);
        milkerFields.setVisible(false);
        cleanerFields.setVisible(false);
        maintenanceFields.setVisible(false);
        managerFields.setVisible(false);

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
            case "Manager":
                managerFields.setVisible(true);
                break;
            default:
                // Nothing to show for regular employee
                break;
        }
    }
    @FXML
    void updateEmployee(MouseEvent event) {
        System.out.println("STARTING UPDATE - ComboBox value: '" + employeeTypeCombo.getValue() + "'");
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

        int employeeID = Integer.parseInt(EmployeeIDInput.getText());
        boolean updateSuccess = false;

        System.out.println("BEFORE SWITCH - employeeType: '" + employeeType + "'");
        System.out.println("Is 'Veterinarian'? " + "Veterinarian".equals(employeeType));
        // Fix: Change the switch to compare with the exact case from combo
        switch(employeeType) { // Remove .trim().toLowerCase()
            // Update this part of your updateEmployee method in the controller
            case "Veterinarian":
                System.out.println("INSIDE VETERINARIAN CASE");
                System.out.println("=== CONTROLLER: ENTERING VETERINARIAN CASE ===");
                System.out.println("Employee ID from input: " + EmployeeIDInput.getText());
                System.out.println("License Number from input: " + licenseNumberInput.getText());
                System.out.println("Specialization from input: " + specializationInputVet.getText());

                try {
                    Veterinarian vet = Veterinarian.findById(employeeID);
                    System.out.println("Veterinarian found: " + (vet != null));

                    if (vet != null) {
                        System.out.println("Found vet with ID: " + vet.getEmployeeID());
                        System.out.println("Current License: " + vet.getLicenseNumber());
                        System.out.println("Current Specialization: " + vet.getSpecialization());

                        // Update base fields
                        System.out.println("Calling updateBaseEmployeeFields...");
                        updateBaseEmployeeFields(vet);
                        System.out.println("Base fields updated");

                        // Get values from inputs
                        String newLicense = licenseNumberInput.getText();
                        String newSpecialization = specializationInputVet.getText();

                        System.out.println("Setting new values:");
                        System.out.println("- License: " + newLicense);
                        System.out.println("- Specialization: " + newSpecialization);

                        // Update vet-specific fields
                        vet.setLicenseNumber(newLicense);
                        vet.setSpecialization(newSpecialization);

                        System.out.println("After setting:");
                        System.out.println("- Vet License: " + vet.getLicenseNumber());
                        System.out.println("- Vet Specialization: " + vet.getSpecialization());

                        // Call update method
                        System.out.println("Calling vet.update()...");
                        boolean updateResult = vet.update();
                        System.out.println("vet.update() returned: " + updateResult);

                        updateSuccess = updateResult;
                    } else {
                        System.out.println("ERROR: Veterinarian not found for Employee_id: " + employeeID);
                        updateSuccess = false;
                    }
                } catch (Exception e) {
                    System.out.println("EXCEPTION in veterinarian update: " + e.getMessage());
                    e.printStackTrace();
                    updateSuccess = false;
                }
                System.out.println("=== CONTROLLER: EXITING VETERINARIAN CASE ===");
                break;

            case "Milker":
                Milker milker = Milker.findById(employeeID);
                if (milker != null) {
                    updateBaseEmployeeFields(milker);
                    milker.setCowsPerShift(Integer.parseInt(cowsPerShiftInput.getText()));
                    milker.setMilkingSpeed(Integer.parseInt(milkingSpeedInput.getText()));
                    updateSuccess = milker.update();
                }
                break;

            case "Cleaner":
                Cleaner cleaner = Cleaner.findById(employeeID);
                if (cleaner != null) {
                    updateBaseEmployeeFields(cleaner);
                    cleaner.setCleaningArea(cleaningAreaInput.getText());
                    cleaner.setHazardousMaterialTraining(hazardousMaterialCheck.isSelected());
                    updateSuccess = cleaner.update();
                }
                break;

            case "Maintenance Staff":
                MaintenanceStaff staff = MaintenanceStaff.findById(employeeID);
                if (staff != null) {
                    updateBaseEmployeeFields(staff);
                    staff.setSpecialization(specializationInputMaint.getText());
                    staff.setLicensed(licensedCheck.isSelected());
                    updateSuccess = staff.update();
                }
                break;

            case "Manager":
                Manager manager = Manager.findById(employeeID);
                if (manager != null) {
                    updateBaseEmployeeFields(manager);
                    manager.setDepartment(departmentInput.getText());
                    manager.setHasManagementCertification(managementCertificationCheck.isSelected());
                    updateSuccess = manager.update();
                }
                break;

            default:
                System.out.println("INSIDE DEFAULT CASE - employeeType was: '" + employeeType + "'");
                // Regular employee
                Employee employee = getEmployee(employeeID);
                updateBaseEmployeeFields(employee);
                updateSuccess = employee.update();
                break;
        }

        if (updateSuccess) {
            displayAlert("Success", "Employee updated successfully", Alert.AlertType.INFORMATION);
            closePopUp(event);
        } else {
            displayAlert("Error", "Error while updating employee", Alert.AlertType.ERROR);
        }
    }

    private void updateBaseEmployeeFields(Employee employee) {
        System.out.println("=== updateBaseEmployeeFields START ===");

        employee.setEmployeeID(Integer.parseInt(EmployeeIDInput.getText()));
        employee.setFirstName(firstNameInput.getText());
        employee.setLastName(lastNameInput.getText());
        employee.setCNIC(Long.parseLong(CNICInput.getText()));
        employee.setEmployeeID(Integer.parseInt(EmployeeIDInput.getText()));
        employee.setAddress(addressInput.getText());
        employee.setEmail(emailInput.getText());
        employee.setContact(Integer.parseInt(phoneNumberInput.getText()));
        employee.setSalary(Float.parseFloat(salaryInput.getText()));
        employee.setStatus(statusCombo.getValue());
        employee.setShift(shiftCombo.getValue());
        employee.setGender(genderCombo.getValue());

        // Debug the hire date setting
        System.out.println("hireDate.getValue(): " + hireDate.getValue());
        if (hireDate.getValue() != null) {
            Date sqlDate = Date.valueOf(hireDate.getValue());
            System.out.println("Setting hire date to: " + sqlDate);
            employee.setHireDate(sqlDate);
        } else {
            System.out.println("hireDate is null, not setting");
        }

        System.out.println("Final employee values:");
        System.out.println("- Employee ID: " + employee.getEmployeeID());
        System.out.println("- Name: " + employee.getFirstName() + " " + employee.getLastName());
        System.out.println("- Email: " + employee.getEmail());
        System.out.println("- Status: " + employee.getStatus());
        System.out.println("- Shift: " + employee.getShift());
        System.out.println("- Gender: " + employee.getGender());
        System.out.println("- Hire Date: " + employee.getHireDate());

        System.out.println("=== updateBaseEmployeeFields END ===");
    }

    // Validate that specialized fields are filled based on employee type
    private boolean validateSpecializedFields(String employeeType) {
        System.out.println("=== validateSpecializedFields START ===");
        System.out.println("Validating for employeeType: '" + employeeType + "'");

        switch(employeeType) {
            case "Veterinarian":
                System.out.println("Validating veterinarian fields:");
                System.out.println("licenseNumberInput.getText(): '" + licenseNumberInput.getText() + "'");
                System.out.println("specializationInputVet.getText(): '" + specializationInputVet.getText() + "'");

                if (licenseNumberInput.getText().isEmpty() || specializationInputVet.getText().isEmpty()) {
                    System.out.println("Veterinarian validation FAILED");
                    displayAlert("Error", "Please fill all veterinarian fields", Alert.AlertType.ERROR);
                    return false;
                }
                System.out.println("Veterinarian validation PASSED");
                break;

            case "Milker":
                if (cowsPerShiftInput.getText().isEmpty() ||
                        milkingSpeedInput.getText().isEmpty()) {
                    displayAlert("Error", "Please fill all milker fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Cleaner":
                if (cleaningAreaInput.getText().isEmpty() ) {
                    displayAlert("Error", "Please fill all cleaner fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Maintenance Staff":
                if (specializationInputMaint.getText().isEmpty() ) {
                    displayAlert("Error", "Please fill all maintenance staff fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;

            case "Manager":
                if (departmentInput.getText().isEmpty() ) {
                    displayAlert("Error", "Please fill all manager fields", Alert.AlertType.ERROR);
                    return false;
                }
                break;
        }
        return true;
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
            Integer.parseInt(EmployeeIDInput.getText());
            
            // Validate CNIC (can be longer number)
            Long.parseLong(CNICInput.getText());
            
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

    private void updateEmployeeFields(Employee employee) {
        employee.setFirstName(firstNameInput.getText());
        employee.setLastName(lastNameInput.getText());
        employee.setCNIC(Long.parseLong(CNICInput.getText()));
        employee.setEmployeeID(Integer.parseInt(EmployeeIDInput.getText()));
        employee.setAddress(addressInput.getText());
        employee.setEmail(emailInput.getText());
        employee.setContact(Integer.parseInt(phoneNumberInput.getText()));
        employee.setSalary(Float.parseFloat(salaryInput.getText()));
        employee.setStatus(statusCombo.getValue());
        employee.setShift(shiftCombo.getValue());
        employee.setGender(genderCombo.getValue());
    }

    // Determine employee type from database
    private String determineEmployeeType(int employeeId) {
        Connection con = getConnection();
        try {
            // Check each specialized employee table
            String[] tables = {"veterinarians", "milkers", "cleaners", "maintenance_staff", "managers"};
            String[] types = {"Veterinarian", "Milker", "Cleaner", "Maintenance Staff", "Manager"};

            for (int i = 0; i < tables.length; i++) {
                String query = "SELECT COUNT(*) FROM " + tables[i] + " WHERE Employee_id = ?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, employeeId);
                ResultSet rs = ps.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {
                    return types[i];
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Regular Employee";
    }

    // Load specialized fields for each employee type
    private void loadSpecializedFields(int employeeId, String employeeType) {
        Connection con = getConnection();
        try {
            switch (employeeType) {
                case "Veterinarian":
                    Veterinarian vet = Veterinarian.findById(employeeId);
                    if (vet != null) {
                        licenseNumberInput.setText(vet.getLicenseNumber());
                        specializationInputVet.setText(vet.getSpecialization());
                    }
                    break;

                case "Milker":
                    Milker milker = Milker.findById(employeeId);
                    if (milker != null) {
                        cowsPerShiftInput.setText(String.valueOf(milker.getCowsPerShift()));
                        milkingSpeedInput.setText(String.valueOf(milker.getMilkingSpeed()));
                    }
                    break;

                case "Cleaner":
                    Cleaner cleaner = Cleaner.findById(employeeId);
                    if (cleaner != null) {
                        cleaningAreaInput.setText(cleaner.getCleaningArea());
                        hazardousMaterialCheck.setSelected(cleaner.isHazardousMaterialTraining());
                    }
                    break;

                case "Maintenance Staff":
                    MaintenanceStaff staff = MaintenanceStaff.findById(employeeId);
                    if (staff != null) {
                        specializationInputMaint.setText(staff.getSpecialization());
                        licensedCheck.setSelected(staff.isLicensed());
                    }
                    break;

                case "Manager":
                    Manager manager = Manager.findById(employeeId);
                    if (manager != null) {
                        departmentInput.setText(manager.getDepartment());
                        managementCertificationCheck.setSelected(manager.isHasManagementCertification());
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void fetchEmployee(Employee employee) {
        EmployeeIDInput.setText(String.valueOf(employee.getEmployeeID()));
        emailInput.setText(employee.getEmail());
        firstNameInput.setText(employee.getFirstName());
        lastNameInput.setText(employee.getLastName());
        salaryInput.setText(String.valueOf(employee.getSalary()));
        addressInput.setText(employee.getAddress());
        CNICInput.setText(String.valueOf(employee.getCNIC()));
        phoneNumberInput.setText(String.valueOf(employee.getContact()));
        statusCombo.setValue(employee.getStatus());
        shiftCombo.setValue(employee.getShift());
        genderCombo.setValue(employee.getGender());
        if (employee.getHireDate() != null) {
            hireDate.setValue(employee.getHireDate().toLocalDate());
        }
    }

    public void loadEmployeeData(int employeeId) {
        // Determine employee type
        String employeeType = determineEmployeeType(employeeId);
        currentEmployeeType = employeeType;
        employeeTypeCombo.setValue(employeeType);

        // Regular employee, load from base or specialized model
        Employee baseEmployee = getEmployee(employeeId);
        fetchEmployee(baseEmployee);

        // Load specialized fields if applicable
        loadSpecializedFields(employeeId, employeeType);

        // --- Add this block to ensure vet fields are loaded ---
        if (employeeType.equals("Veterinarian")) {
            Veterinarian vet = Veterinarian.findById(employeeId);
            if (vet != null) {
                licenseNumberInput.setText(String.valueOf(vet.getLicenseNumber()));
                specializationInputVet.setText(vet.getSpecialization());
            }
        }
        // For Cleaner
        if (employeeType.equals("Cleaner")) {
            Cleaner cleaner = Cleaner.findById(employeeId);
            if (cleaner != null) {
                cleaningAreaInput.setText(cleaner.getCleaningArea());
                hazardousMaterialCheck.setSelected(cleaner.isHazardousMaterialTraining());
            }
        }

        // For Maintenance Staff
        if (employeeType.equals("Maintenance Staff")) {
            MaintenanceStaff staff = MaintenanceStaff.findById(employeeId);
            if (staff != null) {
                specializationInputMaint.setText(staff.getSpecialization());
                licensedCheck.setSelected(staff.isLicensed());
            }
        }
    }
    //overloading
    public static Employee getEmployee(int employee_id) {
        Employee employee = new Employee();
        String query = "SELECT * FROM `employees` WHERE `Employee_id` = '" + employee_id + "' LIMIT 1";
        Connection con = getConnection();
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                employee.setEmployeeID(rs.getInt("Employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setContact(rs.getInt("Contact"));
                employee.setAddress(rs.getString("address"));
                employee.setCNIC(rs.getLong("CNIC"));
                employee.setGender(rs.getString("gender"));
                employee.setHireDate(rs.getDate("hire_date"));
                employee.setSalary(rs.getFloat("salary"));
                employee.setStatus(rs.getString("Status"));
                employee.setShift(rs.getString("Shift"));
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
        return employee;
    }
    public void setGenderComboItems() {
        this.genderCombo.setItems(FXCollections.observableArrayList("Male", "Female"));
    }

    public void setShiftComboItems() {
        this.shiftCombo.setItems(FXCollections.observableArrayList("Morning", "Evening", "Night"));
    }

    public void setStatusComboItems() {
        this.statusCombo.setItems(FXCollections.observableArrayList("Active", "On Leave", "Terminated"));
    }

    public boolean inputsAreEmpty() {
        boolean isEmpty = firstNameInput.getText().isEmpty() ||
                lastNameInput.getText().isEmpty() ||
                emailInput.getText().isEmpty() ||
                phoneNumberInput.getText().isEmpty() ||
                addressInput.getText().isEmpty() ||
                CNICInput.getText().isEmpty() ||
                salaryInput.getText().isEmpty() ||
                hireDate.getValue() == null ||
                statusCombo.getValue() == null ||
                shiftCombo.getValue() == null ||
                genderCombo.getValue() == null ||
                employeeTypeCombo.getValue() == null;

        System.out.println("=== inputsAreEmpty CHECK ===");
        System.out.println("firstNameInput: '" + firstNameInput.getText() + "' empty: " + firstNameInput.getText().isEmpty());
        System.out.println("lastNameInput: '" + lastNameInput.getText() + "' empty: " + lastNameInput.getText().isEmpty());
        System.out.println("emailInput: '" + emailInput.getText() + "' empty: " + emailInput.getText().isEmpty());
        System.out.println("phoneNumberInput: '" + phoneNumberInput.getText() + "' empty: " + phoneNumberInput.getText().isEmpty());
        System.out.println("addressInput: '" + addressInput.getText() + "' empty: " + addressInput.getText().isEmpty());
        System.out.println("CNICInput: '" + CNICInput.getText() + "' empty: " + CNICInput.getText().isEmpty());
        System.out.println("salaryInput: '" + salaryInput.getText() + "' empty: " + salaryInput.getText().isEmpty());
        System.out.println("hireDate.getValue(): " + hireDate.getValue());
        System.out.println("statusCombo.getValue(): " + statusCombo.getValue());
        System.out.println("shiftCombo.getValue(): " + shiftCombo.getValue());
        System.out.println("genderCombo.getValue(): " + genderCombo.getValue());
        System.out.println("employeeTypeCombo.getValue(): " + employeeTypeCombo.getValue());
        System.out.println("Result: " + isEmpty);
        System.out.println("======================");

        return isEmpty;
    }
}
