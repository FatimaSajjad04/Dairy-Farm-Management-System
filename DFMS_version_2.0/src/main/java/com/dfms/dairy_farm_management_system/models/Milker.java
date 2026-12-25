package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import com.dfms.dairy_farm_management_system.connection.DBConfig;

public class Milker extends Employee {
    private int cowsPerShift;
    private int milkingSpeed; // Liters per hour

    public Milker() {
        super();
        this.cowsPerShift = 0;
        this.milkingSpeed = 0;
    }

    public int getCowsPerShift() {
        return cowsPerShift;
    }

    public void setCowsPerShift(int cowsPerShift) {
        this.cowsPerShift = cowsPerShift;
    }
    public int getMilkingSpeed() {
        return milkingSpeed;
    }
    public void setMilkingSpeed(int milkingSpeed) {
        this.milkingSpeed = milkingSpeed;
    }

    @Override
    public boolean save() {
        // first save the employee data
        if (!super.save()) {
            return false;
        }

        // then save the milker-specific data
        String insertQuery = "INSERT INTO milkers (Employee_id, cows_per_shift, milking_speed) VALUES ( ?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.setInt(2, cowsPerShift);
            preparedStatement.setInt(3, milkingSpeed);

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

        // Then update the milker-specific data
        String updateQuery = "UPDATE milkers SET cows_per_shift = ?, milking_speed = ? WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setInt(1, cowsPerShift);
            preparedStatement.setInt(2, milkingSpeed);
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
        // First delete from milkers table
        String deleteMilkerQuery = "DELETE FROM milkers WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteMilkerQuery);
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

    // Load a milker by Employee_id
    public static Milker findById(int employeeId) {
        String query = "SELECT e.*, m.cows_per_shift, m.milking_speed " +
                "FROM employees e " +
                "JOIN milkers m ON e.Employee_id = m.Employee_id " +
                "WHERE e.Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, employeeId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Milker milker = new Milker();
                // Set employee data
                milker.setEmployeeID(resultSet.getInt("Employee_id"));
                milker.setFirstName(resultSet.getString("first_name"));
                milker.setLastName(resultSet.getString("last_name"));
                milker.setGender(resultSet.getString("gender"));
                milker.setCNIC(resultSet.getLong("CNIC"));
                milker.setEmail(resultSet.getString("email"));
                milker.setAddress(resultSet.getString("address"));
                milker.setSalary(resultSet.getFloat("salary"));
                milker.setHireDate(resultSet.getDate("hire_date"));
                milker.setStatus(resultSet.getString("Status"));
                milker.setShift(resultSet.getString("Shift"));
                milker.setContact(resultSet.getInt("Contact"));
                milker.setCreatedAt(resultSet.getTimestamp("created_at"));
                milker.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set milker-specific data
                milker.setCowsPerShift(resultSet.getInt("cows_per_shift"));
                milker.setMilkingSpeed(resultSet.getInt("milking_speed"));

                return milker;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    // Get all milkers
    public static ResultSet getAllMilkers() {
        String query = "SELECT e.*, m.cows_per_shift, m.milking_speed " +
                "FROM employees e " +
                "JOIN milkers m ON e.Employee_id = m.Employee_id";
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
        return super.toString() + " Milker{" +
                "cowsPerShift=" + cowsPerShift +
                ", milkingSpeed=" + milkingSpeed +
                '}';
    }
}
