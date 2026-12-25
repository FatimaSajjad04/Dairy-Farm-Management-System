package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.*;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;

public class MilkStorage implements Model {
    private int storage_id;
    private String type; // cow, bull, calf, goat, sheep
    private float currentVolume;
    private Date dateLastCleaned;
    private String tankName;
    private float capacity;
    private float temperature;

    public float getAllMilkProduction() {
        return currentVolume;
    }

    // Getters and Setters
    public int getStorage_id() {
        return storage_id;
    }

    public void setStorage_id(int storage_id) {
        this.storage_id = storage_id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public float getCurrentVolume() {
        return currentVolume;
    }

    public void setCurrentVolume(float currentVolume) {
        this.currentVolume = currentVolume;
    }

    public Date getDateLastCleaned() {
        return dateLastCleaned;
    }

    public void setDateLastCleaned(Date dateLastCleaned) {
        this.dateLastCleaned = dateLastCleaned;
    }

    public String getTankName() {
        return tankName;
    }

    public void setTankName(String tankName) {
        this.tankName = tankName;
    }

    public float getCapacity() {
        return capacity;
    }

    public void setCapacity(float capacity) {
        this.capacity = capacity;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    @Override
    public boolean save() {
        String insertQuery = "INSERT INTO `MilkStorage` (type, currentVolume, dateLastCleaned, tankName, capacity, temperature) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setString(1, type);
            preparedStatement.setFloat(2, currentVolume);
            preparedStatement.setDate(3, dateLastCleaned);
            preparedStatement.setString(4, tankName);
            preparedStatement.setFloat(5, capacity);
            preparedStatement.setFloat(6, temperature);

            int result = preparedStatement.executeUpdate();
            if (result == 0) {
                System.err.println("No rows were affected by the insert operation");
                return false;
            }
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Error in MilkStorage.save(): " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean update() {
        String updateQuery = "UPDATE `MilkStorage` SET type = ?, currentVolume = ?, dateLastCleaned = ?, tankName = ?, capacity = ?, temperature = ? " +
                "WHERE storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setString(1, type);
            preparedStatement.setFloat(2, currentVolume);
            preparedStatement.setDate(3, dateLastCleaned);
            preparedStatement.setString(4, tankName);
            preparedStatement.setFloat(5, capacity);
            preparedStatement.setFloat(6, temperature);
            preparedStatement.setInt(7, storage_id);

            int result = preparedStatement.executeUpdate();
            if (result == 0) {
                System.err.println("No rows were affected by the update operation");
                return false;
            }
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Error in MilkStorage.update(): " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean delete() {
        String deleteQuery = "DELETE FROM `MilkStorage` WHERE Storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);
            preparedStatement.setInt(1, storage_id);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    public static MilkStorage getById(int id) {
        String query = "SELECT * FROM `MilkStorage` WHERE Storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, id);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                MilkStorage tank = new MilkStorage();
                tank.setStorage_id(resultSet.getInt("Storage_id"));
                tank.setType(resultSet.getString("Type"));
                tank.setCurrentVolume(resultSet.getFloat("CurrentVolume"));
                tank.setDateLastCleaned(resultSet.getDate("DateLastCleaned"));
                tank.setTankName(resultSet.getString("TankName"));
                tank.setCapacity(resultSet.getFloat("Capacity"));
                tank.setTemperature(resultSet.getFloat("Temperature"));
                return tank;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }
}
