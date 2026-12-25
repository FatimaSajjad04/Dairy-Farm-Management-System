package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class NewUserController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Add validation for numeric fields
        validateNumericInput(UserIDInput, "User ID");
        validateNumericInput(EmployeeIDInput, "Employee ID");
    }

    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = DBConfig.getConnection();

    @FXML TextField usernameInput;
    @FXML TextField passwordInput;
    @FXML TextField statusInput;
    @FXML TextField UserIDInput;
    @FXML private TextField EmployeeIDInput;

    // Add this new validation method
    private void validateNumericInput(TextField textField, String fieldName) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                try {
                    Integer.parseInt(newValue);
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

    @FXML
    public void addUser(MouseEvent mouseEvent) throws SQLException {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }

        // Validate numeric fields before proceeding
        if (!validateNumericFields()) {
            return;
        }

        int Employee_id = Integer.parseInt(this.EmployeeIDInput.getText());
        int UserID = Integer.parseInt(this.UserIDInput.getText());

        String username = this.usernameInput.getText();
        String password = this.passwordInput.getText();
        String status = this.statusInput.getText();

        // Check if employee ID exists in employees table
        if (!employeeExists(Employee_id)) {
            displayAlert("Error", "Employee ID does not exist. Please enter a valid Employee ID.", Alert.AlertType.ERROR);
            return;
        }

        if (!isUnique(Employee_id, UserID, username)) {
            displayAlert("Error", "Employee ID or UserID or username already exists", Alert.AlertType.ERROR);
            return;
        }

        // Get the existing employee instead of creating a new one
        Employee e = getExistingEmployee(Employee_id);
        if (e == null) {
            displayAlert("Error", "Could not find employee with ID: " + Employee_id, Alert.AlertType.ERROR);
            return;
        }

        User user = new User();
        user.setUserId(UserID);
        user.setUsername(username);
        user.setPassword(password);
        user.setLastLogin(Timestamp.valueOf(LocalDateTime.now()));
        user.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
        user.setStatus(status);
        user.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        user.setEmployee(e);

        // Save only the user, not the employee (since it already exists)
        if (saveUserOnly(user)) {
            displayAlert("Success", "User saved successfully", Alert.AlertType.INFORMATION);
            ((Node) (mouseEvent.getSource())).getScene().getWindow().hide();
        } else {
            displayAlert("Error", "Error while saving user", Alert.AlertType.ERROR);
        }
    }

    // Method to save only the user without trying to save the employee
    private boolean saveUserOnly(User user) {
        String insertQuery = "INSERT INTO users " +
                "(user_id, username, password, Employee_id, last_login, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {

            preparedStatement.setInt(1, user.getUserId());
            preparedStatement.setString(2, user.getUsername());
            preparedStatement.setString(3, user.getPassword());
            preparedStatement.setInt(4, user.getEmployee().getEmployeeID());
            preparedStatement.setTimestamp(5, user.getLastLogin());
            preparedStatement.setString(6, user.getStatus());
            preparedStatement.setTimestamp(7, user.getCreatedAt());
            preparedStatement.setTimestamp(8, user.getUpdatedAt());

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Method to get existing employee from database
    private Employee getExistingEmployee(int employeeId) {
        Employee employee = new Employee();
        String query = "SELECT * FROM employees WHERE Employee_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                employee.setEmployeeID(rs.getInt("Employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setGender(rs.getString("gender"));
                employee.setCNIC(rs.getLong("CNIC"));
                employee.setEmail(rs.getString("email"));
                employee.setAddress(rs.getString("address"));
                employee.setSalary(rs.getFloat("salary"));
                employee.setShift(rs.getString("Shift"));
                employee.setContact(rs.getInt("Contact"));
                employee.setStatus(rs.getString("Status"));

                if (rs.getDate("hire_date") != null) {
                    employee.setHireDate(rs.getDate("hire_date"));
                }

                return employee;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        return null;
    }

    //check if all inputs are filled
    public boolean inputsAreEmpty() {
        if (this.UserIDInput.getText().isEmpty()
                || this.usernameInput.getText().isEmpty()
                || this.passwordInput.getText().isEmpty()
                || this.EmployeeIDInput.getText().isEmpty()
                || this.statusInput.getText().isEmpty())
            return true;
        return false;
    }

    public boolean employeeExists(int employeeId) {
        String query = "SELECT * FROM `employees` WHERE `Employee_id` = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, employeeId);
            ResultSet resultSet = ps.executeQuery();
            return resultSet.next(); // Returns true if employee exists
        } catch (SQLException e) {
            displayAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    public boolean isUnique(int employeeId, int userId, String username) {
        String query = "SELECT * FROM `users` WHERE `Employee_id` = ? OR `user_id` = ? OR `username` = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, employeeId);
            ps.setInt(2, userId);
            ps.setString(3, username);
            ResultSet resultSet = ps.executeQuery();
            return !resultSet.next(); // Return true if no matching records
        } catch (SQLException e) {
            displayAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    // Add this new validation method
    private boolean validateNumericFields() {
        try {
            // Validate User ID
            Integer.parseInt(UserIDInput.getText());
            
            // Validate Employee ID
            Integer.parseInt(EmployeeIDInput.getText());
            
            return true;
        } catch (NumberFormatException e) {
            displayAlert("Invalid Input", 
                "User ID and Employee ID must contain only numbers", 
                Alert.AlertType.ERROR);
            return false;
        }
    }
}