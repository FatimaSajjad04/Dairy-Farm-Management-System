package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Timestamp;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;

public class MilkProduction implements Model {
    private int production_id;
    private int employee_id;
    private Date production_date;
    private float morning_milk;
    private float evening_milk;
    private float total_milk;
    private Timestamp created_at;
    private Timestamp updated_at;

    public MilkProduction() {
        this.created_at = new Timestamp(System.currentTimeMillis());
        this.updated_at = new Timestamp(System.currentTimeMillis());
    }

    // Getters and Setters
    public int getProduction_id() {
        return production_id;
    }

    public void setProduction_id(int production_id) {
        this.production_id = production_id;
    }

    public int getEmployee_id() {
        return employee_id;
    }

    public void setEmployee_id(int employee_id) {
        this.employee_id = employee_id;
    }

    public Date getProduction_date() {
        return production_date;
    }

    public void setProduction_date(Date production_date) {
        this.production_date = production_date;
    }

    public float getMorning_milk() {
        return morning_milk;
    }

    public void setMorning_milk(float morning_milk) {
        this.morning_milk = morning_milk;
    }

    public float getEvening_milk() {
        return evening_milk;
    }

    public void setEvening_milk(float evening_milk) {
        this.evening_milk = evening_milk;
    }

    public float getTotal_milk() {
        return total_milk;
    }

    public void setTotal_milk() {
        this.total_milk = morning_milk + evening_milk; // Total milk is the sum of morning and evening milk
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }

    public Timestamp getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Timestamp updated_at) {
        this.updated_at = updated_at;
    }

    @Override
    public boolean save() {
        String insertQuery = "INSERT INTO `MilkProduction` (employee_id, production_date, morning_milk, evening_milk, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, employee_id);
            preparedStatement.setDate(2, production_date);
            preparedStatement.setFloat(3, morning_milk);
            preparedStatement.setFloat(4, evening_milk);
            preparedStatement.setTimestamp(5, created_at);
            preparedStatement.setTimestamp(6, updated_at);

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
        String updateQuery = "UPDATE `MilkProduction` SET " +
                "employee_id = ?, " +
                "production_date = ?, " +
                "morning_milk = ?, " +
                "evening_milk = ?, " +
                "updated_at = ? " +
                "WHERE `production_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setInt(1, employee_id);
            preparedStatement.setDate(2, production_date);
            preparedStatement.setFloat(3, morning_milk);
            preparedStatement.setFloat(4, evening_milk);
            preparedStatement.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            preparedStatement.setInt(6, production_id);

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
        String deleteQuery = "DELETE FROM `MilkProduction` WHERE `production_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);
            preparedStatement.setInt(1, production_id);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    // Method to get a record by ID (optional method to fetch details)
    public static MilkProduction getById(int id) {
        String query = "SELECT * FROM `MilkProduction` WHERE `production_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, id);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                MilkProduction milkProduction = new MilkProduction();
                milkProduction.setProduction_id(resultSet.getInt("production_id"));
                milkProduction.setEmployee_id(resultSet.getInt("employee_id"));
                milkProduction.setProduction_date(resultSet.getDate("production_date"));
                milkProduction.setMorning_milk(resultSet.getFloat("morning_milk"));
                milkProduction.setEvening_milk(resultSet.getFloat("evening_milk"));
                milkProduction.setTotal_milk(); // Calculate total milk
                milkProduction.setCreated_at(resultSet.getTimestamp("created_at"));
                milkProduction.setUpdated_at(resultSet.getTimestamp("updated_at"));
                return milkProduction;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }
}

