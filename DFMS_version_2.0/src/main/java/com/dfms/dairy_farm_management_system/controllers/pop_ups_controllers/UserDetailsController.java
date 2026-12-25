package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class UserDetailsController implements Initializable {
    @FXML private Label header;
    @FXML private Label address;
    @FXML private Label cnic;
    @FXML private Label email;
    @FXML private Label first_name;
    @FXML private Label gender;
    @FXML private Label last_name;
    @FXML private Label phone;
    @FXML private Label username;
    @FXML private Label status;
    @FXML private Label lastLogin;
    @FXML private Label userid;
    @FXML private Label employeeid;
    @FXML private Label hireDate;
    @FXML private Label salary;
    @FXML private Label shift;

    // Date formatter for consistent date display
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat dateTimeFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void initData(User user) {
        if (user == null) {
            displayAlert("Error", "No user data provided", Alert.AlertType.ERROR);
            return;
        }

        // Load complete employee data from database
        Employee employee = loadCompleteEmployeeData(user.getEmployee().getEmployeeID());
        if (employee == null) {
            displayAlert("Error", "Employee data not found", Alert.AlertType.ERROR);
            return;
        }

        // Set the complete employee data to the user
        user.setEmployee(employee);

        // Set user information with null checks
        String firstName = employee.getFirstName() != null ? employee.getFirstName() : "";
        String lastName = employee.getLastName() != null ? employee.getLastName() : "";
        header.setText(firstName + " " + lastName);

        userid.setText(String.valueOf(user.getUserId()));
        username.setText(user.getUsername() != null ? user.getUsername() : "-");
        status.setText(employee.getStatus() != null ? employee.getStatus() : "-");

        // Format the last login date properly
        if (user.getLastLogin() != null) {
            try {
                lastLogin.setText(dateTimeFormatter.format(user.getLastLogin()));
            } catch (Exception e) {
                lastLogin.setText(user.getLastLogin().toString());
            }
        } else {
            lastLogin.setText("Never logged in");
        }

        // Set employee information with proper null and default value handling
        employeeid.setText(String.valueOf(employee.getEmployeeID()));

        // Handle hire date
        if (employee.getHireDate() != null) {
            try {
                hireDate.setText(dateFormatter.format(employee.getHireDate()));
            } catch (Exception e) {
                hireDate.setText(employee.getHireDate().toString());
            }
        } else {
            hireDate.setText("null");
        }

        // Handle salary (show as 0.0 if salary is 0 or null)
        salary.setText(String.valueOf(employee.getSalary()));

        first_name.setText(employee.getFirstName() != null ? employee.getFirstName() : "-");
        last_name.setText(employee.getLastName() != null ? employee.getLastName() : "-");
        email.setText(employee.getEmail() != null ? employee.getEmail() : "-");
        address.setText(employee.getAddress() != null ? employee.getAddress() : "-");

        // Handle CNIC and phone (show as 0 if not set)
        cnic.setText(String.valueOf(employee.getCNIC()));
        phone.setText(String.valueOf(employee.getContact()));

        gender.setText(employee.getGender() != null ? employee.getGender() : "-");
        shift.setText(employee.getShift());

    }

    // Method to load complete employee data from database with correct column names
    private Employee loadCompleteEmployeeData(int employeeId) {
        Employee employee = new Employee();

        // Query with exact column names from your employees table
        String query = "SELECT Employee_id, first_name, last_name, gender, CNIC, email, " +
                "address, salary, hire_date, Status, Shift, Contact, created_at, updated_at " +
                "FROM employees WHERE Employee_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, employeeId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                // Set all employee fields with exact column names
                employee.setEmployeeID(resultSet.getInt("Employee_id"));
                employee.setFirstName(resultSet.getString("first_name"));
                employee.setLastName(resultSet.getString("last_name"));
                employee.setGender(resultSet.getString("gender"));
                employee.setCNIC(resultSet.getLong("CNIC"));
                employee.setEmail(resultSet.getString("email"));
                employee.setAddress(resultSet.getString("address"));
                employee.setSalary(resultSet.getFloat("salary"));
                employee.setShift(resultSet.getString("Shift"));
                employee.setContact(resultSet.getInt("Contact"));
                employee.setStatus(resultSet.getString("Status"));

                // Handle hire date
                if (resultSet.getDate("hire_date") != null) {
                    employee.setHireDate(resultSet.getDate("hire_date"));
                }

                // Handle created_at and updated_at if needed for Employee model
                // employee.setCreatedAt(resultSet.getTimestamp("created_at"));
                // employee.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                return employee;
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load employee data: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        return null;
    }


}