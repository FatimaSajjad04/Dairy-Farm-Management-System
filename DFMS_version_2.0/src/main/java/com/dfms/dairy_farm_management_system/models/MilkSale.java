package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class MilkSale implements Model{
    private int saleId;
    private Date saleDate;
    private int clientId;
    private String clientName;
    private float quantitySold;
    private float ratePerLiter;
    private String paymentStatus = "Pending";
    private int soldBy;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public MilkSale() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        this.createdAt = now;
        this.updatedAt = now;
    }

    // Getters and Setters

    public int getId() {
        return saleId;
    }

    public void setId(int saleId) {
        this.saleId = saleId;
    }

    public Date getSale_date() {
        return saleDate;
    }

    public void setSaleDate(Date saleDate) {
        this.saleDate = saleDate;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
        this.clientName = fetchClientName();
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    private String fetchClientName() {
        String query = "SELECT nameClient FROM client WHERE client_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public float getQuantity() {
        return quantitySold;
    }

    public void setQuantity(float quantitySold) {
        this.quantitySold = quantitySold;
    }

    public float getRatePerLiter() {
        return ratePerLiter;
    }

    public void setRatePerLiter(float ratePerLiter) {
        this.ratePerLiter = ratePerLiter;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public int getSoldBy() {
        return soldBy;
    }

    public void setSoldBy(int soldBy) {
        this.soldBy = soldBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public float getTotalPrice() {
        return quantitySold * ratePerLiter;
    }

    public Date getSaleDate() {
        return saleDate;
    }

    @Override
    public boolean save() {
        String query = "INSERT INTO MilkSales (saleDate, clientId, clientName, quantitySold, ratePerLiter, paymentStatus, soldBy, createdAt, updatedAt) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, saleDate);
            stmt.setInt(2, clientId);
            stmt.setString(3, clientName);
            stmt.setFloat(4, quantitySold);
            stmt.setFloat(5, ratePerLiter);
            stmt.setString(6, paymentStatus);
            stmt.setInt(7, soldBy);
            stmt.setTimestamp(8, createdAt);
            stmt.setTimestamp(9, updatedAt);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update() {
        String query = "UPDATE MilkSales SET saleDate = ?, clientId = ?, clientName = ?, quantitySold = ?, ratePerLiter = ?, " +
                "paymentStatus = ?, soldBy = ?, updatedAt = ? WHERE saleId = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, saleDate);
            stmt.setInt(2, clientId);
            stmt.setString(3, clientName);
            stmt.setFloat(4, quantitySold);
            stmt.setFloat(5, ratePerLiter);
            stmt.setString(6, paymentStatus);
            stmt.setInt(7, soldBy);
            stmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(9, saleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete() {
        String query = "DELETE FROM MilkSales WHERE saleId = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, saleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
