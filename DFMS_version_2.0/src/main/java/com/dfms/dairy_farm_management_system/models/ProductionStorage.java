package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.*;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;

public class ProductionStorage implements Model {
    private int production_id;
    private int storage_id;
    private float quantity_transferred;
    private Timestamp transfer_date;

    public ProductionStorage() {
        this.transfer_date = new Timestamp(System.currentTimeMillis());
    }

    // Getters and Setters
    public int getProduction_id() {
        return production_id;
    }

    public void setProduction_id(int production_id) {
        this.production_id = production_id;
    }

    public int getStorage_id() {
        return storage_id;
    }

    public void setStorage_id(int storage_id) {
        this.storage_id = storage_id;
    }

    public float getQuantity_transferred() {
        return quantity_transferred;
    }

    public void setQuantity_transferred(float quantity_transferred) {
        this.quantity_transferred = quantity_transferred;
    }

    public Timestamp getTransfer_date() {
        return transfer_date;
    }

    public void setTransfer_date(Timestamp transfer_date) {
        this.transfer_date = transfer_date;
    }

    @Override
    public boolean save() {
        String insertQuery = "INSERT INTO `Production_Storage` (Production_id, Storage_id, Quantity_transferred, Transfer_date) " +
                "VALUES (?, ?, ?, ?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, production_id);
            preparedStatement.setInt(2, storage_id);
            preparedStatement.setFloat(3, quantity_transferred);
            preparedStatement.setTimestamp(4, transfer_date);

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
        String updateQuery = "UPDATE `Production_Storage` SET Quantity_transferred = ?, Transfer_date = ? " +
                "WHERE Production_id = ? AND Storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setFloat(1, quantity_transferred);
            preparedStatement.setTimestamp(2, transfer_date);
            preparedStatement.setInt(3, production_id);
            preparedStatement.setInt(4, storage_id);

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
        String deleteQuery = "DELETE FROM `Production_Storage` WHERE Production_id = ? AND Storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);

            preparedStatement.setInt(1, production_id);
            preparedStatement.setInt(2, storage_id);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    public static ProductionStorage getById(int productionId, int storageId) {
        String query = "SELECT * FROM `Production_Storage` WHERE Production_id = ? AND Storage_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, productionId);
            preparedStatement.setInt(2, storageId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                ProductionStorage ps = new ProductionStorage();
                ps.setProduction_id(resultSet.getInt("Production_id"));
                ps.setStorage_id(resultSet.getInt("Storage_id"));
                ps.setQuantity_transferred(resultSet.getFloat("Quantity_transferred"));
                ps.setTransfer_date(resultSet.getTimestamp("Transfer_date"));
                return ps;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }
}


