package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.*;
import java.time.LocalDate;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;

public class Revenue implements Model {
    private int revenueId;
    private Integer saleId;     // Nullable foreign key
    private Integer feedId;     // Nullable foreign key
    private LocalDate date;
    private String category;
    private double amount;      // Changed from BigDecimal to double

    // Constructors
    public Revenue() {}

    public Revenue(int revenueId, Integer saleId, Integer feedId, LocalDate date, String category, double amount) {
        this.revenueId = revenueId;
        this.saleId = saleId;
        this.feedId = feedId;
        this.date = date;
        this.category = category;
        this.amount = amount;
    }

    // Getters
    public int getRevenueId() { return revenueId; }
    public Integer getSaleId() { return saleId; }
    public Integer getFeedId() { return feedId; }
    public LocalDate getDate() { return date; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }

    // Setters
    public void setRevenueId(int revenueId) { this.revenueId = revenueId; }
    public void setSaleId(Integer saleId) { this.saleId = saleId; }
    public void setFeedId(Integer feedId) { this.feedId = feedId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }

    // CRUD Methods
    @Override
    public boolean save() {
        String query = "INSERT INTO Revenue (saleId, feedId, date, category, amount) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            System.out.println("Executing save query: " + query);
            System.out.println("Parameters:");
            System.out.println("saleId: " + saleId);
            System.out.println("feedId: " + feedId);
            System.out.println("date: " + date);
            System.out.println("category: " + category);
            System.out.println("amount: " + amount);

            if (saleId != null) ps.setInt(1, saleId); else ps.setNull(1, Types.INTEGER);
            if (feedId != null) ps.setInt(2, feedId); else ps.setNull(2, Types.INTEGER);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, category);
            ps.setDouble(5, amount);    // Changed from setBigDecimal to setDouble

            int result = ps.executeUpdate();
            System.out.println("Save operation result: " + result + " rows affected");
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error saving revenue: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean update() {
        String query = "UPDATE Revenue SET saleId = ?, feedId = ?, date = ?, category = ?, amount = ? WHERE revenueId = ?";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            System.out.println("Executing update query: " + query);
            System.out.println("Parameters:");
            System.out.println("saleId: " + saleId);
            System.out.println("feedId: " + feedId);
            System.out.println("date: " + date);
            System.out.println("category: " + category);
            System.out.println("amount: " + amount);
            System.out.println("revenueId: " + revenueId);

            if (saleId != null) ps.setInt(1, saleId); else ps.setNull(1, Types.INTEGER);
            if (feedId != null) ps.setInt(2, feedId); else ps.setNull(2, Types.INTEGER);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, category);
            ps.setDouble(5, amount);    // Changed from setBigDecimal to setDouble
            ps.setInt(6, revenueId);

            int result = ps.executeUpdate();
            System.out.println("Update operation result: " + result + " rows affected");
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating revenue: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean delete() {
        String query = "DELETE FROM Revenue WHERE revenueId = ?";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            System.out.println("Executing delete query: " + query);
            System.out.println("Parameters:");
            System.out.println("revenueId: " + revenueId);

            ps.setInt(1, revenueId);
            int result = ps.executeUpdate();
            System.out.println("Delete operation result: " + result + " rows affected");
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting revenue: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    public static Revenue getById(int id) {
        String query = "SELECT * FROM Revenue WHERE revenueId = ?";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Revenue revenue = new Revenue();
                revenue.setRevenueId(rs.getInt("revenueId"));
                revenue.setSaleId(rs.getObject("saleId") != null ? rs.getInt("saleId") : null);
                revenue.setFeedId(rs.getObject("feedId") != null ? rs.getInt("feedId") : null);
                revenue.setDate(rs.getDate("date").toLocalDate());
                revenue.setCategory(rs.getString("category"));
                revenue.setAmount(rs.getDouble("amount"));    // Changed from getBigDecimal to getDouble
                return revenue;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    public static double calculateTotalRevenue() {
        String query = "SELECT " +
            "(SELECT IFNULL(SUM(amount),0) FROM Revenue WHERE category IN ('Milk', 'Milk Sale')) " +
            "- (SELECT IFNULL(SUM(amount),0) FROM Revenue WHERE category = 'Feed') AS total";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total revenue: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return 0.0;
    }

    public static double calculateTotalSales() {
        String query = "SELECT SUM(amount) as total FROM Revenue WHERE category != 'Feed'";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total sales: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return 0.0;
    }

    public static double calculateTotalFeedCosts() {
        String query = "SELECT SUM(amount) as total FROM Revenue WHERE category = 'Feed'";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total feed costs: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return 0.0;
    }
}