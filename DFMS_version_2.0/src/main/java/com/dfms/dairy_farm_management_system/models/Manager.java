
package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import com.dfms.dairy_farm_management_system.connection.DBConfig;

public class Manager extends Employee {
    private String department;
    private boolean hasManagementCertification;

    public Manager() {
        super();
        this.department = "";
        this.hasManagementCertification = false;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public boolean isHasManagementCertification() {
        return hasManagementCertification;
    }

    public void setHasManagementCertification(boolean hasManagementCertification) {
        this.hasManagementCertification = hasManagementCertification;
    }

    @Override
    public boolean save() {
        // First save the employee data
        if (!super.save()) {
            return false;
        }

        // Then save the manager-specific data
        String insertQuery = "INSERT INTO managers (Employee_id, department, has_management_certification) VALUES (?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.setString(2, department);
            preparedStatement.setBoolean(3, hasManagementCertification);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean update() {
        // first update the employee data
        if (!super.update()) {
            return false;
        }

        // then update the manager-specific data
        String updateQuery = "UPDATE managers SET department = ?, has_management_certification = ? WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setString(1, department);
            preparedStatement.setBoolean(2, hasManagementCertification);
            preparedStatement.setInt(3, getEmployeeID());

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean delete() {
        // first delete from managers table
        String deleteManagerQuery = "DELETE FROM managers WHERE `Employee_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteManagerQuery);
            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.executeUpdate();

            // then delete from employees table
            return super.delete();
        }
        catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    // Load a manager by Employee_id
    public static Manager findById(int employeeId) {
        String query = "SELECT e.*, m.department, m.has_management_certification " +
                "FROM employees e " +
                "JOIN managers m ON e.Employee_id = m.Employee_id " +
                "WHERE e.Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, employeeId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Manager manager = new Manager();
                // Set employee data
                manager.setEmployeeID(resultSet.getInt("Employee_id"));
                manager.setFirstName(resultSet.getString("first_name"));
                manager.setLastName(resultSet.getString("last_name"));
                manager.setGender(resultSet.getString("gender"));
                manager.setCNIC(resultSet.getLong("CNIC"));
                manager.setEmail(resultSet.getString("email"));
                manager.setAddress(resultSet.getString("address"));
                manager.setSalary(resultSet.getFloat("salary"));
                manager.setHireDate(resultSet.getDate("hire_date"));
                manager.setStatus(resultSet.getString("Status"));
                manager.setShift(resultSet.getString("Shift"));
                manager.setContact(resultSet.getInt("Contact"));
                manager.setCreatedAt(resultSet.getTimestamp("created_at"));
                manager.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set manager-specific data
                manager.setDepartment(resultSet.getString("department"));
                manager.setHasManagementCertification(resultSet.getBoolean("has_management_certification"));

                return manager;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    // Get all managers
    public static ResultSet getAllManagers() {
        String query = "SELECT e.*, m.department, m.has_management_certification " +
                "FROM employees e " +
                "JOIN managers m ON e.Employee_id = m.Employee_id";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            return preparedStatement.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String toString() {
        return super.toString() + " Manager{" +
                "department='" + department + '\'' +
                ", hasManagementCertification=" + hasManagementCertification +
                '}';
    }
}

