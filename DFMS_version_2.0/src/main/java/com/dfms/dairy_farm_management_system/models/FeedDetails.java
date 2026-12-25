package com.dfms.dairy_farm_management_system.models;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class FeedDetails implements Model{
    private int feed_id;
    private String feed_name;
    private int scheduleid;
    private String timeSlot;
    private float quantity;
    private Timestamp created_at;
    private Timestamp updated_at;

    public static int getLastScheduleId() {
        String query = "SELECT Schedule_id FROM FeedDetails ORDER BY created_at DESC LIMIT 1";
        try {
            ResultSet resultSet = getConnection().prepareStatement(query).executeQuery();
            while (resultSet.next()) {
                return resultSet.getInt("id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            disconnect();
        }
        return -1;
    }

    public int getScheduleid() {
        return scheduleid;
    }

    public void setId(int id) {
        this.scheduleid = id;
    }


    public void setFeed_id(int stock_id) {
        this.feed_id = stock_id;

        String query = "SELECT `FeedName` FROM `FeedInventory` WHERE `Feed_id` = ?";
        try {
            PreparedStatement statement = getConnection().prepareStatement(query);
            statement.setInt(1, stock_id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                setStock_name(resultSet.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getFeed_name() {
        return feed_name;
    }

    public void setStock_name(String stock_name) {
        this.feed_name = stock_name;
    }

    /*public int getRoutine_id() {
        return routine_id;
    }

    public void setRoutine_id(int routine_id) {
        this.routine_id = routine_id;
    }*/


    public float getQuantity() {
        return quantity;
    }

    public void setQuantity(float quantity) {
        this.quantity = quantity;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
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
        created_at = Timestamp.valueOf(LocalDateTime.now());
        updated_at = Timestamp.valueOf(LocalDateTime.now());
        String query = "INSERT INTO `FeedDetails` (Feed_id,Feedname, Schedule_id, Time_slot, quantity, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?,?)";
        try {
            PreparedStatement statement = getConnection().prepareStatement(query);

            statement.setInt(1, feed_id);
            statement.setString(2, feed_name);
            statement.setInt(3, scheduleid);
            statement.setString(4, timeSlot);
            statement.setFloat(5, quantity);
            statement.setTimestamp(6, created_at);
            statement.setTimestamp(7, updated_at);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update() {
        updated_at = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE `FeedDetails` SET Feed_id = ?, Schedule_id = ?, quantity = ?, Time_slot = ?, updated_at = ? WHERE id = " + scheduleid;
        try {
            PreparedStatement statement = getConnection().prepareStatement(query);

            statement.setInt(1, feed_id);
            statement.setInt(2, scheduleid);
            statement.setFloat(3, quantity);
            statement.setString(4, timeSlot);
            statement.setTimestamp(5, updated_at);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete() {
        String query = "DELETE FROM `FeedDetails` WHERE id = " + scheduleid;
        try {
            PreparedStatement statement = getConnection().prepareStatement(query);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
