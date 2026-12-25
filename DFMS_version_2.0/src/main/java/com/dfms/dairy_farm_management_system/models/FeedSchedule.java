/*package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class FeedSchedule implements Model {
        private int scheduleId;
        private String animalId;
        private int feedId;
        private Date date;
        private String feedName;
        private double quantityGiven;
        private int employeeId;
        private String timeSlot; // "Morning", "Noon", "Evening"
        private Timestamp createdAt;
        private Timestamp updatedAt;

        public FeedSchedule() {
            createdAt = Timestamp.valueOf(LocalDateTime.now());
            updatedAt = Timestamp.valueOf(LocalDateTime.now());
        }

    public static int getLastId() {
        String query = "SELECT Scheduleid FROM feed_schedule ORDER BY created_at DESC LIMIT 1";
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

    public int getId() {
        return scheduleId;
    }

    public void setId(int id) {
        this.scheduleId = id;
    }

    public String getName() {
        return feedName;
    }

    public void setName(String name) {
        this.feedName = name;
    }

   /* public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Timestamp getCreated_at() {
        return this.createdAt;
    }

    public void setCreated_at(Timestamp created_at) {
        this.createdAt = created_at;
    }

    public Timestamp getUpdated_at() {
        return this.updatedAt;
    }

    public void setUpdated_at(Timestamp updated_at) {
        this.updatedAt = updated_at;
    }

    public ArrayList<FeedDetails> getDetails() {
        ArrayList<FeedDetails> details = new ArrayList<>();
        String query = "SELECT * FROM `FeedDetails` WHERE `routine_id` = " + scheduleId;
        try {
            ResultSet resultSet = getConnection().prepareStatement(query).executeQuery();
            while (resultSet.next()) {
                FeedDetails feedingDetails = new FeedDetails();

                feedingDetails.setId(resultSet.getInt("id"));
                feedingDetails.setFeed_id(resultSet.getInt("Feed_id"));
                feedingDetails.setQuantity(resultSet.getFloat("quantity"));
                feedingDetails.setTimeSlot(resultSet.getString("TimeSlot"));
                feedingDetails.setCreated_at(resultSet.getTimestamp("created_at"));
                feedingDetails.setUpdated_at(resultSet.getTimestamp("updated_at"));

                details.add(feedingDetails);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return details;
    }

    @Override
    public boolean save() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "INSERT INTO `feed_schedule` (Animal_id,Time_slot, created_at, updated_at) VALUES (?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);

            statement.setString(1, animalId);
            statement.setString(2, timeSlot);
            statement.setTimestamp(3, createdAt);
            statement.setTimestamp(4, updatedAt);

            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    @Override
    public boolean update() {
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE `feed_schedule` " +
                "SET Animal_id = ?, Time_slot = ?, updated_at = ?" +
                " WHERE Schedule_id = " + scheduleId;
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);

            statement.setString(1, animalId);
            statement.setString(2, timeSlot);
            statement.setTimestamp(3, updatedAt);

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
        String query = "DELETE FROM `feed_schedule` WHERE schedule_id = " + scheduleId;
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public String getAnimalId() { return animalId; }
    public void setAnimalId(String animalId) { this.animalId = animalId; }

    public int getFeedId() { return feedId; }
    public void setFeedId(int feedId) { this.feedId = feedId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public double getQuantityGiven() { return quantityGiven; }
    public void setQuantityGiven(double quantityGiven) { this.quantityGiven = quantityGiven; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    // CRUD methods

    public boolean add() {
        String query = "INSERT INTO feed_schedule (Schedule_id, Animal_id, Feed_id, Date, Quantity_given, Employee_id, Time_slot, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, scheduleId);
            statement.setString(2, animalId);
            statement.setInt(3, feedId);
            statement.setDate(4, date);
            statement.setBigDecimal(5, quantityGiven);
            statement.setInt(6, employeeId);
            statement.setString(7, timeSlot);
            statement.setTimestamp(8, createdAt);
            statement.setTimestamp(9, updatedAt);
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
        String query = "UPDATE feed_schedule SET Animal_id=?, Feed_id=?, Date=?, Quantity_given=?, Employee_id=?, Time_slot=?, updated_at=? WHERE Schedule_id=?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, animalId);
            statement.setInt(2, feedId);
            statement.setDate(3, date);
            statement.setBigDecimal(4, quantityGiven);
            statement.setInt(5, employeeId);
            statement.setString(6, timeSlot);
            statement.setTimestamp(7, updatedAt);
            statement.setInt(8, scheduleId);
            return statement.executeUpdate() != 0;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    public boolean delete() {
        String query = "DELETE FROM feed_schedule WHERE Schedule_id=?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, scheduleId);
            return statement.executeUpdate() != 0;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}*/

package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
        import java.time.LocalDateTime;
import java.util.ArrayList;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class FeedSchedule implements Model {
    private int scheduleId;
    private String animalId;
    private int feedId;
    private Date date;
    private String feedName;
    private double quantityGiven;
    private int employeeId;
    private String timeSlot; // "Morning", "Noon", "Evening"
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public FeedSchedule() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }

    public static int getLastId() {
        String query = "SELECT Schedule_id FROM feed_schedule ORDER BY created_at DESC LIMIT 1";
        try {
            ResultSet resultSet = getConnection().prepareStatement(query).executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("Schedule_id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            disconnect();
        }
        return -1;
    }

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public String getAnimalId() { return animalId; }
    public void setAnimalId(String animalId) { this.animalId = animalId; }

    public int getFeedId() { return feedId; }
    public void setFeedId(int feedId) { this.feedId = feedId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getFeedName() { return feedName; }
    public void setFeedName(String feedName) { this.feedName = feedName; }

    public double getQuantityGiven() { return quantityGiven; }
    public void setQuantityGiven(double quantityGiven) { this.quantityGiven = quantityGiven; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public ArrayList<FeedDetails> getDetails() {
        ArrayList<FeedDetails> details = new ArrayList<>();
        String query = "SELECT * FROM FeedDetails WHERE schedule_id = " + scheduleId;
        try {
            ResultSet resultSet = getConnection().prepareStatement(query).executeQuery();
            while (resultSet.next()) {
                FeedDetails feedingDetails = new FeedDetails();
                feedingDetails.setId(resultSet.getInt("id"));
                // Make sure FeedDetails has these methods:
                feedingDetails.setFeed_id(resultSet.getInt("Feed_id"));
                 feedingDetails.setQuantity(resultSet.getFloat("quantity"));
                feedingDetails.setTimeSlot(resultSet.getString("TimeSlot"));
                feedingDetails.setCreated_at(resultSet.getTimestamp("created_at"));
                feedingDetails.setUpdated_at(resultSet.getTimestamp("updated_at"));
                details.add(feedingDetails);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return details;
    }

    @Override
    public boolean save() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "INSERT INTO feed_schedule (Schedule_id, Animal_id, Feed_id, Date, Quantity_given, Employee_id, Time_slot, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, scheduleId);
            statement.setString(2, animalId);
            statement.setInt(3, feedId);
            statement.setDate(4, date);
            statement.setDouble(5, quantityGiven);
            statement.setInt(6, employeeId);
            statement.setString(7, timeSlot);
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

    @Override
    public boolean update() {
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "UPDATE feed_schedule SET Animal_id=?, Feed_id=?, Date=?, Quantity_given=?, Employee_id=?, Time_slot=?, updated_at=? WHERE Schedule_id=?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, animalId);
            statement.setInt(2, feedId);
            statement.setDate(3, date);
            statement.setDouble(4, quantityGiven);
            statement.setInt(5, employeeId);
            statement.setString(6, timeSlot);
            statement.setTimestamp(7, updatedAt);
            statement.setInt(8, scheduleId);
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
        String query = "DELETE FROM feed_schedule WHERE Schedule_id=?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, scheduleId);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    // ... existing code ...

    public boolean add() {
        createdAt = Timestamp.valueOf(LocalDateTime.now());
        updatedAt = Timestamp.valueOf(LocalDateTime.now());
        String query = "INSERT INTO feed_schedule (Schedule_id, Animal_id, Feed_id, Date, Quantity_given, Employee_id, Time_slot, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, scheduleId);
            statement.setString(2, animalId);
            statement.setInt(3, feedId);
            statement.setDate(4, date);
            statement.setDouble(5, quantityGiven);
            statement.setInt(6, employeeId);
            statement.setString(7, timeSlot);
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
    public static ArrayList<FeedSchedule> displayFeedSchedule() {
        ArrayList<FeedSchedule> schedules = new ArrayList<>();
        String query = "SELECT * FROM feed_schedule ORDER BY Schedule_id ASC";

        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                FeedSchedule schedule = new FeedSchedule();

                schedule.setScheduleId(resultSet.getInt("Schedule_id"));
                schedule.setAnimalId(resultSet.getString("Animal_id"));
                schedule.setFeedId(resultSet.getInt("Feed_id"));
                schedule.setDate(resultSet.getDate("Date"));
                schedule.setQuantityGiven(resultSet.getDouble("Quantity_given"));
                schedule.setEmployeeId(resultSet.getInt("Employee_id"));
                schedule.setTimeSlot(resultSet.getString("Time_slot"));
                schedule.setCreatedAt(resultSet.getTimestamp("created_at"));
                schedule.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Optional: Set feed name if your Feed class supports it
                // schedule.setFeedName(fetchFeedNameById(schedule.getFeedId()));

                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }

        return schedules;
    }

// ... existing code ...
}