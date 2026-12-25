package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import java.math.BigDecimal;

import java.sql.*;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;


public class Animal {

    private String animalId ;
    private int breedId;
    private String type;
    private Date birth_date;
    private String gender;
    private BigDecimal weight;
    private Date purchaseDate;
    private BigDecimal purchasePrice;
    private String parentId;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Animal() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }

    public String getAnimalId() { return animalId; }
    public void setAnimalId(String animalId) { this.animalId = animalId; }

    public int getBreedId() { return breedId; }
    public void setBreedId(int breedId) { this.breedId = breedId; }
    public String getBreedName(){
        String query = "SELECT `Breed_name` FROM `Breed` WHERE `Breed_id` = " + this.breedId;
        ;
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                return resultSet.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }
    public String Type() { return type; }
    public void setType(String type) { this.type = type; }
    public String getType(){return type; }

    public Date getBirth_date() { return birth_date; }
    public void setBirth_date(Date dob) { this.birth_date = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public Date getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public String getParentId() { return parentId; }
    public void setParentId(String parentId) { this.parentId = parentId; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Animal{" +
                "animalId=" + animalId +
                ", breedId=" + breedId +
                ", type=" + type +
                ", birth date =" + birth_date +
                ", gender='" + gender + '\'' +
                ", weight=" + weight +
                ", purchaseDate=" + purchaseDate +
                ", purchasePrice=" + purchasePrice +
                ", parentId=" + parentId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public boolean add() {
        String query = "INSERT INTO Animal (Animal_id, Breed_id, Type, birth_date, Gender, Weight, Purchase_date, Purchase_price, Parent_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection connection = getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, animalId);
            statement.setInt(2, breedId);
            statement.setString(3, type);
            statement.setDate(4, birth_date);
            statement.setString(5, gender);
            statement.setBigDecimal(6, weight);
            statement.setDate(7, purchaseDate);
            statement.setBigDecimal(8, purchasePrice);
            statement.setString(9, parentId);
            statement.setTimestamp(10, createdAt);
            statement.setTimestamp(11, updatedAt);

            return statement.executeUpdate() != 0;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    public boolean update() {
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        Connection connection = getConnection();
        String query_update = "UPDATE Animal SET " +
                "`Animal_id` = ?, " +
                "`Breed_id` = ?, " +
                "`Type` = ?, " +
                "`birth_date` = ?, " +
                "`Gender` = ?, " +
                "`Weight` = ?, " +
                "`Purchase_date` = ?, " +
                "`Purchase_price` = ?, " +
                "`Parent_id` = ?, " +
                "`updated_at` = ? WHERE Animal.Animal_id = '" + animalId + "'";
        try {
            PreparedStatement statement = connection.prepareStatement(query_update);
            statement.setString(1, animalId);
            statement.setInt(2, breedId);
            statement.setString(3, type);
            statement.setDate(4, birth_date);
            statement.setString(5, gender);
            statement.setBigDecimal(6, weight);
            statement.setDate(7, purchaseDate);
            statement.setBigDecimal(8, purchasePrice);
            statement.setString(9, parentId);
            statement.setTimestamp(10, updatedAt);
           // statement.setString(11, parentId);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    public boolean delete() {
        String query = "DELETE FROM Animal WHERE Animal_id = ?";
        Connection connection = getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, animalId);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}