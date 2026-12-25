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

public class Client implements Model {
    private int id;
    private String nameClient;
    private String typeClient;
    private String email;
    private long contact;
    private Timestamp created_at;
    private Timestamp updated_at;

    public Client() {
        this.created_at = Timestamp.valueOf(LocalDateTime.now());
        this.updated_at = Timestamp.valueOf(LocalDateTime.now());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return nameClient;
    }

    public void setName(String name) {
        this.nameClient = name;
    }

    public String getType() {
        return typeClient;
    }

    public void setType(String type) {
        this.typeClient = type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getContact() {
        return contact;
    }

    public void setContact(long contact) {
        this.contact = contact;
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
        String query = "INSERT INTO `Client` (nameClient, typeClient, email, contact, created_at, updated_at) VALUES(?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            if (connection == null) {
                System.err.println("Failed to get database connection");
                return false;
            }

            PreparedStatement statement = connection.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);
            System.out.println("Executing save with values: " +
                    "nameClient=" + nameClient + ", " +
                    "typeClient=" + typeClient + ", " +
                    "email=" + email + ", " +
                    "contact=" + contact + ", " +
                    "created_at=" + created_at + ", " +
                    "updated_at=" + updated_at);

            statement.setString(1, nameClient);
            statement.setString(2, typeClient);
            statement.setString(3, email);
            statement.setLong(4, contact);
            statement.setTimestamp(5, created_at);
            statement.setTimestamp(6, updated_at);

            int affectedRows = statement.executeUpdate();
            System.out.println("Affected rows: " + affectedRows);

            if (affectedRows == 0) {
                System.err.println("No rows were affected by the insert");
                return false;
            }

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                id = generatedKeys.getInt(1);
                System.out.println("Generated ID: " + id);
            } else {
                System.err.println("No ID was generated");
            }

            return true;
        } catch (SQLException e) {
            System.err.println("SQL Error while saving client: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error while saving client: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    @Override
    public boolean update() {
        updated_at = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE `Client` SET " +
                "`nameClient` = ?," +
                "`typeClient` = ?," +
                "`email` = ?," +
                "`contact` = ?," +
                "`updated_at` = ?" +
                " WHERE `id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, nameClient);
            statement.setString(2, typeClient);
            statement.setString(3, email);
            statement.setLong(4, contact);
            statement.setTimestamp(5, updated_at);
            statement.setInt(6, id);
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
        String query = "DELETE FROM `Client` WHERE `id` = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, id);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}