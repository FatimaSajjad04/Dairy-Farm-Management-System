package com.dfms.dairy_farm_management_system.models;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class FeedInventory {
    private int feedId;
    private String feedName;
    private BigDecimal quantity;
    private BigDecimal costPerUnit;
    private String category;
    private int supplierId;
    private Date purchaseDate;
    private Date expiryDate;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public FeedInventory() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }

    // Getters and Setters
    public int getFeedId() { return feedId; }
    public void setFeedId(int feedId) { this.feedId = feedId; }

    public String getFeedName() { return feedName; }
    public void setFeedName(String feedName) { this.feedName = feedName; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getCostPerUnit() { return costPerUnit; }
    public void setCostPerUnit(BigDecimal costPerUnit) { this.costPerUnit = costPerUnit; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public Date getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    // CRUD Methods
    public boolean add() {
        String query = "INSERT INTO FeedInventory (FeedName, Quantity, CostPerUnit, Category, Supplier_id, PurchaseDate, ExpiryDate, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, feedName);
            statement.setBigDecimal(2, quantity);
            statement.setBigDecimal(3, costPerUnit);
            statement.setString(4, category);
            statement.setInt(5, supplierId);
            statement.setDate(6, purchaseDate);
            statement.setDate(7, expiryDate);
            statement.setTimestamp(8, createdAt);
            statement.setTimestamp(9, updatedAt);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    public boolean update() {
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE FeedInventory SET FeedName = ?, Quantity = ?, CostPerUnit = ?, Category = ?, Supplier_id = ?, PurchaseDate = ?, ExpiryDate = ?, updated_at = ? " +
                "WHERE Feed_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, feedName);
            statement.setBigDecimal(2, quantity);
            statement.setBigDecimal(3, costPerUnit);
            statement.setString(4, category);
            statement.setInt(5, supplierId);
            statement.setDate(6, purchaseDate);
            statement.setDate(7, expiryDate);
            statement.setTimestamp(8, updatedAt);
            statement.setInt(9, feedId);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    public boolean delete() {
        String query = "DELETE FROM FeedInventory WHERE Feed_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, feedId);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}