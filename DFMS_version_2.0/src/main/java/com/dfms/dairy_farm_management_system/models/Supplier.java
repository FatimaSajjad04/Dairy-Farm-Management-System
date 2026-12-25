package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class Supplier extends BaseModelClass implements Model {
    private int supplier_id;
    private String supplier_name;
    private String productType;
    private String contact_number; // Renamed to match schema
    private String address;
    private Timestamp created_at;
    private Timestamp updated_at;

    public int getId() {
        return supplier_id;
    }

    public void setId(int supplier_id) {
        this.supplier_id = supplier_id;
    }

    public String getName() {
        return supplier_name;
    }

    public void setName(String supplier_name) {
        this.supplier_name = supplier_name;
    }

    public String getType() {
        return productType;
    }

    public void setType(String productType) {
        this.productType = productType;
    }

    public String getContact() {
        return contact_number;
    }

    public void setContact(String contact_number) {
        this.contact_number = contact_number;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return created_at;
    }

    public void setCreatedAt(Timestamp created_at) {
        this.created_at = created_at;
    }

    public Timestamp getUpdatedAt() {
        return updated_at;
    }

    public void setUpdatedAt(Timestamp updated_at) {
        this.updated_at = updated_at;
    }

    @Override
    public boolean save() {
        String query = "INSERT INTO `supplier` (supplier_name, productType, contact_number, address, created_at, updated_at) VALUES(?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);

            // Set timestamps
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            created_at = now;
            updated_at = now;

            statement.setString(1, supplier_name);
            statement.setString(2, productType);
            statement.setString(3, contact_number);
            statement.setString(4, address);
            statement.setTimestamp(5, created_at);
            statement.setTimestamp(6, updated_at);

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return false;
            }

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                supplier_id = generatedKeys.getInt(1);
            }

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    @Override
    public boolean update() {
        updated_at = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE `supplier` SET " +
                "`supplier_name` = ?," +
                "`productType` = ?," +
                "`contact_number` = ?," +
                "`address` = ?," +
                "`updated_at` = ?" +
                " WHERE `supplier_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, supplier_name);
            statement.setString(2, productType);
            statement.setString(3, contact_number);
            statement.setString(4, address);
            statement.setTimestamp(5, updated_at);
            statement.setInt(6, supplier_id);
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
        String query = "DELETE FROM `supplier` WHERE `supplier_id` = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, supplier_id);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}
