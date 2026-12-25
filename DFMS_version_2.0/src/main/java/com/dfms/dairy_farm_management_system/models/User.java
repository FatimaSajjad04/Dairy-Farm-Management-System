package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;
public class User implements Model {
    private int userId;
    private String username;
    private String password;
    private Employee employee;
    private int employeeId;
    private Timestamp lastLogin;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public User() {
        employee = new Employee();  // Initialize the Employee object
        password = encryptPassword(DEFAULT_PASSWORD);  // Set default password
        this.createdAt = Timestamp.valueOf(LocalDateTime.now());
        this.updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }
    // Getters and setters for User fields
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = encryptPassword(password);
    }

    public Timestamp getLastLogin() {
        return lastLogin;
    }
    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
        this.employeeId = employee.getEmployeeID();
    }
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    /*public boolean validatePassword(String password) {
        return MD5(this.password, password);
    }*/
    public boolean validatePassword(String inputPassword) {
        // First try direct comparison (for plain text passwords)
        if (this.password != null && this.password.equals(inputPassword)) {
            return true;
        }
        // Then try encrypted comparison
        return this.password != null &&
                this.password.equals(encryptPassword(inputPassword));
    }

    @Override
    public boolean save() {
        if (!employee.save()) {
            return false;
        } else {
            String insertQuery = "INSERT INTO users " +
                    "(user_id,username, password, employee_id, last_login, status, created_at, updated_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?,?)";
            try {
                Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);
                preparedStatement.setInt(1, userId);  // Manually set user_id
                preparedStatement.setString(2, username);
                preparedStatement.setString(3, password);
                preparedStatement.setInt(4, employee.getEmployeeID());  // Employee ID as foreign key
                preparedStatement.setTimestamp(5, lastLogin);
                preparedStatement.setString(6, status);
                preparedStatement.setTimestamp(7, createdAt);
                preparedStatement.setTimestamp(8, updatedAt);

                return preparedStatement.executeUpdate() != 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                disconnect();
            }
        }
        return false;
    } @Override
    public boolean update() {
        String query = "UPDATE users SET" +
                " username = ?, password = ?, Employee_id = ?, last_login = ?, status = ?, updated_at = ?" +
                " WHERE user_id = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.setInt(3, employee.getEmployeeID());
            preparedStatement.setTimestamp(4, lastLogin);
            preparedStatement.setString(5, status);
            preparedStatement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            preparedStatement.setInt(7, userId);
            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
    public boolean updatePassword() {
        String query = "UPDATE users SET password = ? WHERE user_id = ?";
        try {
            PreparedStatement statement = getConnection().prepareStatement(query);

            statement.setString(1, password);
            statement.setInt(2, userId);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
    @Override
    public boolean delete() {
        String deleteQuery = "DELETE FROM users WHERE user_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);
            preparedStatement.setInt(1, userId);
            if (preparedStatement.executeUpdate() != 0) {
                // Then delete the employee record
                return employee.delete();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
    public void setEncryptedPassword(String encryptedPassword) {
        this.password = encryptedPassword;
    }
    /*public boolean validatePassword(String inputPassword) {
        // Direct plain-text comparison (since you're using "12345" and not hashing yet)
        return password != null && password.equals(inputPassword);
    }*/
    public String getEmployeeFirstName() {
        if (employee != null && employee.getFirstName() != null) {
            return employee.getFirstName();
        }
        return "";  // Return empty string instead of null to avoid NPE
    }


}


