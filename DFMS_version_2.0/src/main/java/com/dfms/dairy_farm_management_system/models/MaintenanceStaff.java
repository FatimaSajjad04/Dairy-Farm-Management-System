package com.dfms.dairy_farm_management_system.models;

import java.sql.*;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import com.dfms.dairy_farm_management_system.connection.DBConfig;

public class MaintenanceStaff extends Employee {
    private String specialization; // electrical, plumbing, mechanical, etc.
    private boolean licensed;

    public MaintenanceStaff() {
        super();
        this.specialization = "";
        this.licensed = false;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public boolean isLicensed() {
        return licensed;
    }

    public void setLicensed(boolean licensed) {
        this.licensed = licensed;
    }

    @Override
    public boolean save() {
        // First save the employee data
        if (!super.save()) {
            return false;
        }

        // Then save the maintenance staff-specific data
        String insertQuery = "INSERT INTO `maintenance_staff` (`Employee_id`, `specialization`, `licensed`) VALUES ( ?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.setString(2, specialization);
            preparedStatement.setBoolean(3, licensed);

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
        // First update the employee data
        if (!super.update()) {
            return false;
        }

        // Then update the maintenance-specific data
        String updateQuery = "UPDATE `maintenance_staff` SET `specialization` = ?, `licensed` = ? WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setString(1, specialization);
            preparedStatement.setBoolean(2, licensed);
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
        // first delete from maintenance_staff table
        String deleteMaintenanceQuery = "DELETE FROM `maintenance_staff` WHERE `Employee_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteMaintenanceQuery);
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

    // Load a maintenance staff member by Employee_id
    public static MaintenanceStaff findById(int employeeId) {
        String query = "SELECT e.*, m.specialization, m.licensed " +
                "FROM employees e " +
                "JOIN maintenance_staff m ON e.Employee_id = m.Employee_id " +
                "WHERE e.Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, employeeId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                MaintenanceStaff staff = new MaintenanceStaff();
                // Set employee data
                staff.setEmployeeID(resultSet.getInt("Employee_id"));
                staff.setFirstName(resultSet.getString("first_name"));
                staff.setLastName(resultSet.getString("last_name"));
                staff.setGender(resultSet.getString("gender"));
                staff.setCNIC(resultSet.getLong("CNIC"));
                staff.setEmail(resultSet.getString("email"));
                staff.setAddress(resultSet.getString("address"));
                staff.setSalary(resultSet.getFloat("salary"));
                staff.setHireDate(resultSet.getDate("hire_date"));
                staff.setStatus(resultSet.getString("Status"));
                staff.setShift(resultSet.getString("Shift"));
                staff.setContact(resultSet.getInt("Contact"));
                staff.setCreatedAt(resultSet.getTimestamp("created_at"));
                staff.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set maintenance-specific data
                staff.setSpecialization(resultSet.getString("specialization"));
                staff.setLicensed(resultSet.getBoolean("licensed"));
                System.out.println("after setting");
                return staff;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    // Get all maintenance staff
    public static ResultSet getAllMaintenanceStaff() {
        String query = "SELECT e.*, m.specialization, m.licensed " +
                "FROM employees e " +
                "JOIN maintenance_staff m ON e.Employee_id = m.Employee_id";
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
        return super.toString() + " MaintenanceStaff{" +
                "specialization='" + specialization + '\'' +
                ", licensed=" + licensed +
                '}';
    }
}

