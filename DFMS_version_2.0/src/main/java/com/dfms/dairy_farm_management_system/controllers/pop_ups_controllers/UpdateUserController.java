package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class UpdateUserController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setShiftComboItems();
        
        // Add validation for numeric fields
        validateNumericInput(cnicInput, "CNIC");
        validateNumericInput(phoneNumberInput, "Phone Number");
        validateDecimalInput(salaryInput, "Salary");
        
        updateBtn.setOnMouseClicked(mouseEvent -> {
            updateUser(mouseEvent);
        });
    }

    private PreparedStatement preparedStatement;
    private Connection connection = DBConfig.getConnection();

    @FXML private TextField addressInput;
    @FXML private TextField cnicInput;
    @FXML private TextField emailInput;
    @FXML private TextField firstNameInput;
    @FXML private TextField lastNameInput;
    @FXML private TextField phoneNumberInput;
    @FXML private TextField usernameInput;
    @FXML private TextField statusInput;
    @FXML private Button updateBtn;
    @FXML private ComboBox<String> shiftInput;
    @FXML private TextField salaryInput;

    private User currentUser;

    public void updateUser(MouseEvent event) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }

        // Validate numeric fields before proceeding
        if (!validateNumericFields()) {
            return;
        }

        // Update employee information
        if (currentUser == null || currentUser.getEmployee() == null) {
            displayAlert("Error", "No user selected to update", Alert.AlertType.ERROR);
            return;
        }

        Employee employee = currentUser.getEmployee();
        employee.setFirstName(firstNameInput.getText());
        employee.setLastName(lastNameInput.getText());
        employee.setAddress(addressInput.getText());
        employee.setEmail(emailInput.getText());
        employee.setShift(shiftInput.getValue());

        try {
            employee.setCNIC(Long.parseLong(cnicInput.getText()));
            employee.setContact(Integer.parseInt(phoneNumberInput.getText()));
            employee.setSalary(Float.parseFloat(salaryInput.getText()));
        } catch (NumberFormatException e) {
            displayAlert("Error", "CNIC, Phone Number, and Salary must be numeric", Alert.AlertType.ERROR);
            return;
        }

        // Update employee in database
        if (!employee.update()) {
            displayAlert("Error", "Error while updating employee information", Alert.AlertType.ERROR);
            return;
        }

        // Update user information
        currentUser.setUsername(usernameInput.getText());
        currentUser.setStatus(statusInput.getText());

        // Update user in database
        if (currentUser.update()) {
            displayAlert("Success", "User updated successfully", Alert.AlertType.INFORMATION);
            closePopUp(event);
        } else {
            displayAlert("Error", "Error while updating user", Alert.AlertType.ERROR);
        }
    }

    // Initialize form with current user data, loading complete employee information
    public void initData(User user) {
        this.currentUser = user;

        // Debug: Print initial user and employee info
        System.out.println("=== DEBUG: initData called ===");
        System.out.println("User ID: " + user.getUserId());
        System.out.println("Username: " + user.getUsername());
        System.out.println("Status: " + user.getStatus());

        if (user.getEmployee() != null) {
            System.out.println("Employee ID: " + user.getEmployee().getEmployeeID());
            System.out.println("First Name: " + user.getEmployee().getFirstName());
            System.out.println("Last Name: " + user.getEmployee().getLastName());
            System.out.println("Email: " + user.getEmployee().getEmail());
            System.out.println("CNIC: " + user.getEmployee().getCNIC());
            System.out.println("Contact: " + user.getEmployee().getContact());
        } else {
            System.out.println("Employee is null");
        }

        // If employee data is incomplete, load it from database
        if (user.getEmployee() == null ||
                user.getEmployee().getEmail() == null ||
                user.getEmployee().getEmail().isEmpty()) {

            System.out.println("=== DEBUG: Loading complete user data ===");
            // Load complete user and employee data from database
            User completeUser = loadCompleteUserData(user.getUserId(), user.getEmployee().getEmployeeID());
            if (completeUser != null) {
                this.currentUser = completeUser;
                user = completeUser;
                System.out.println("=== DEBUG: Complete data loaded successfully ===");
            } else {
                System.out.println("=== DEBUG: Failed to load complete data ===");
                displayAlert("Error", "Failed to load complete user data", Alert.AlertType.ERROR);
                return;
            }
        }

        if (user.getEmployee() != null) {
            Employee employee = user.getEmployee();
            firstNameInput.setText(employee.getFirstName() != null ? employee.getFirstName() : "");
            lastNameInput.setText(employee.getLastName() != null ? employee.getLastName() : "");
            cnicInput.setText(employee.getCNIC() != 0 ? String.valueOf(employee.getCNIC()) : "");
            addressInput.setText(employee.getAddress() != null ? employee.getAddress() : "");
            emailInput.setText(employee.getEmail() != null ? employee.getEmail() : "");
            phoneNumberInput.setText(employee.getContact() != 0 ? String.valueOf(employee.getContact()) : "");
            salaryInput.setText(employee.getSalary() != 0 ? String.valueOf(employee.getSalary()) : "");
            shiftInput.setValue(employee.getShift() != null ? employee.getShift() : "");

            // Debug: Print what's being set
            System.out.println("=== DEBUG: Setting UI fields ===");
            System.out.println("Email set to: " + emailInput.getText());
            System.out.println("Phone set to: " + phoneNumberInput.getText());
            System.out.println("CNIC set to: " + cnicInput.getText());
            System.out.println("Address set to: " + addressInput.getText());
            System.out.println("Salary set to: " + salaryInput.getText());
            System.out.println("Shift set to: " + shiftInput.getValue());
        } else {
            System.out.println("=== DEBUG: Employee is still null after loading ===");
            displayAlert("Error", "Employee data is unavailable", Alert.AlertType.ERROR);
        }

        // Setting user data
        usernameInput.setText(user.getUsername() != null ? user.getUsername() : "");
        statusInput.setText(user.getStatus() != null ? user.getStatus() : "");
    }

    // Method to load complete user and employee data from database
    private User loadCompleteUserData(int userId, int employeeId) {
        User user = new User();

        // First try the join query
        String query = "SELECT u.*, e.* FROM users u " +
                "LEFT JOIN employees e ON u.Employee_id = e.Employee_id " +
                "WHERE u.user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Set user fields
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setLastLogin(rs.getTimestamp("last_login"));
                user.setStatus(rs.getString("status"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));

                // Set employee fields
                Employee employee = new Employee();
                employee.setEmployeeID(rs.getInt("Employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setGender(rs.getString("gender"));
                employee.setCNIC(rs.getLong("CNIC"));
                employee.setEmail(rs.getString("email"));
                employee.setAddress(rs.getString("address"));
                employee.setContact(rs.getInt("Contact"));
                employee.setShift(rs.getString("Shift"));
                employee.setSalary(rs.getFloat("salary"));
                employee.setStatus(rs.getString("Status"));

                // Handle hire_date
                if (rs.getDate("hire_date") != null) {
                    employee.setHireDate(rs.getDate("hire_date"));
                }

                user.setEmployee(employee);

                // Debug output
                System.out.println("=== DEBUG: Loaded from database ===");
                System.out.println("Employee Email: " + employee.getEmail());
                System.out.println("Employee CNIC: " + employee.getCNIC());
                System.out.println("Employee Contact: " + employee.getContact());
                System.out.println("Employee Salary: " + employee.getSalary());
                System.out.println("Employee Shift: " + employee.getShift());

                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        // If join failed, try loading employee separately
        try {
            String userQuery = "SELECT * FROM users WHERE user_id = ?";
            try (PreparedStatement ps = connection.prepareStatement(userQuery)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setLastLogin(rs.getTimestamp("last_login"));
                    user.setStatus(rs.getString("status"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    user.setUpdatedAt(rs.getTimestamp("updated_at"));
                }
            }

            String empQuery = "SELECT * FROM employees WHERE Employee_id = ?";
            try (PreparedStatement ps = connection.prepareStatement(empQuery)) {
                ps.setInt(1, employeeId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    Employee employee = new Employee();
                    employee.setEmployeeID(rs.getInt("Employee_id"));
                    employee.setFirstName(rs.getString("first_name"));
                    employee.setLastName(rs.getString("last_name"));
                    employee.setGender(rs.getString("gender"));
                    employee.setCNIC(rs.getLong("CNIC"));
                    employee.setEmail(rs.getString("email"));
                    employee.setAddress(rs.getString("address"));
                    employee.setContact(rs.getInt("Contact"));
                    employee.setShift(rs.getString("Shift"));
                    employee.setSalary(rs.getFloat("salary"));
                    employee.setStatus(rs.getString("Status"));

                    if (rs.getDate("hire_date") != null) {
                        employee.setHireDate(rs.getDate("hire_date"));
                    }

                    user.setEmployee(employee);
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean inputsAreEmpty() {
        return firstNameInput.getText().isEmpty()
                || lastNameInput.getText().isEmpty()
                || cnicInput.getText().isEmpty()
                || addressInput.getText().isEmpty()
                || emailInput.getText().isEmpty()
                || phoneNumberInput.getText().isEmpty()
                || usernameInput.getText().isEmpty()
                || statusInput.getText().isEmpty()
                || salaryInput.getText().isEmpty()
                || shiftInput.getValue() == null;
    }

    public void setShiftComboItems() {
        this.shiftInput.setItems(FXCollections.observableArrayList("Morning", "Evening", "Night"));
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
                        // For Phone Number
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

    // Add this new validation method for decimal input (salary)
    private void validateDecimalInput(TextField textField, String fieldName) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                try {
                    Float.parseFloat(newValue);
                    textField.setStyle(""); // Clear any error styling
                } catch (NumberFormatException e) {
                    textField.setStyle("-fx-border-color: red;");
                    displayAlert("Invalid Input", 
                        fieldName + " must be a valid number", 
                        Alert.AlertType.WARNING);
                    textField.setText(oldValue); // Revert to old value
                }
            }
        });
    }

    // Add this new validation method
    private boolean validateNumericFields() {
        try {
            // Validate CNIC (can be longer number)
            Long.parseLong(cnicInput.getText());
            
            // Validate Phone Number
            Integer.parseInt(phoneNumberInput.getText());
            
            // Validate Salary (decimal)
            Float.parseFloat(salaryInput.getText());
            
            return true;
        } catch (NumberFormatException e) {
            displayAlert("Invalid Input", 
                "CNIC and Phone Number must contain only numbers, and Salary must be a valid number", 
                Alert.AlertType.ERROR);
            return false;
        }
    }
}