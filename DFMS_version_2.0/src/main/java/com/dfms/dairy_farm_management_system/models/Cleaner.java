package com.dfms.dairy_farm_management_system.models;

import java.sql.*;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import com.dfms.dairy_farm_management_system.connection.DBConfig;

public class Cleaner extends Employee {
    private String cleaningArea; // barn, milking station, office, etc.
    private boolean hazardousMaterialTraining;

    public Cleaner() {
        super();
        this.cleaningArea = "";
        this.hazardousMaterialTraining = false;
    }

    public String getCleaningArea() {
        return cleaningArea;
    }

    public void setCleaningArea(String cleaningArea) {
        this.cleaningArea = cleaningArea;
    }

    public boolean isHazardousMaterialTraining() {
        return hazardousMaterialTraining;
    }

    public void setHazardousMaterialTraining(boolean hazardousMaterialTraining) {
        this.hazardousMaterialTraining = hazardousMaterialTraining;
    }

    @Override
    public boolean save() {
        // first save the employee data
        if (!super.save()) {
            return false;
        }

        // then save the cleaner-specific data
        String insertQuery = "INSERT INTO cleaners (Employee_id, cleaning_area, hazardous_material_training) VALUES (?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.setString(2, cleaningArea);
            preparedStatement.setBoolean(3, hazardousMaterialTraining);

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

        // Then update the cleaner-specific data
        String updateQuery = "UPDATE cleaners SET cleaning_area = ?, hazardous_material_training = ? WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setString(1, cleaningArea);
            preparedStatement.setBoolean(2, hazardousMaterialTraining);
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
        // First delete from cleaners table
        String deleteCleanerQuery = "DELETE FROM cleaners WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteCleanerQuery);
            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.executeUpdate();

            // Then delete from employees table
            return super.delete();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    // Load a cleaner by Employee_id
    public static Cleaner findById(int employeeId) {
        String query = "SELECT e.*, c.cleaning_area, c.hazardous_material_training " +
                "FROM employees e " +
                "JOIN cleaners c ON e.Employee_id = c.Employee_id " +
                "WHERE e.Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, employeeId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Cleaner cleaner = new Cleaner();
                // Set employee data
                cleaner.setEmployeeID(resultSet.getInt("Employee_id"));
                cleaner.setFirstName(resultSet.getString("first_name"));
                cleaner.setLastName(resultSet.getString("last_name"));
                cleaner.setGender(resultSet.getString("gender"));
                cleaner.setCNIC(resultSet.getLong("CNIC"));
                cleaner.setEmail(resultSet.getString("email"));
                cleaner.setAddress(resultSet.getString("address"));
                cleaner.setSalary(resultSet.getFloat("salary"));
                cleaner.setHireDate(resultSet.getDate("hire_date"));
                cleaner.setStatus(resultSet.getString("Status"));
                cleaner.setShift(resultSet.getString("Shift"));
                cleaner.setContact(resultSet.getInt("Contact"));
                cleaner.setCreatedAt(resultSet.getTimestamp("created_at"));
                cleaner.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set cleaner-specific data
                cleaner.setCleaningArea(resultSet.getString("cleaning_area"));
                cleaner.setHazardousMaterialTraining(resultSet.getBoolean("hazardous_material_training"));

                return cleaner;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    // Get all cleaners
    public static ResultSet getAllCleaners() {
        String query = "SELECT e.*, c.cleaning_area, c.hazardous_material_training " +
                "FROM employees e " +
                "JOIN cleaners c ON e.Employee_id = c.Employee_id";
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
        return super.toString() + " Cleaner{" +
                "cleaningArea='" + cleaningArea + '\'' +
                ", hazardousMaterialTraining=" + hazardousMaterialTraining  +
                '}';
    }
}

