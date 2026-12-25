// BREEDING RECORD
package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.sql.Date;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class BreedingRecord extends BaseModelClass implements Model {
    private int breeding_id;
    // Aggregation
    private Animal mother;
    private Animal father;
    private Employee handled_by;

    private boolean pregnancy_status;
    private String health_status;
    private java.sql.Date date_of_service;
    private String birthType;
    private java.sql.Date expected_delivery_date;
    private String method;
    private boolean confirmed_pregnancy; // Integrated from pregnancy table
    private Date actual_delivery_date;   // Integrated from pregnancy table

    public int getBreeding_id() {
        return breeding_id;
    }

    public void setBreeding_id(int breeding_id) {
        this.breeding_id = breeding_id;
    }

    public Animal getMother() {
        return mother;
    }

    public void setMother(Animal mother) {
        this.mother= mother;
    }

    public Animal getFather() {
        return father;
    }

    public void setFather(Animal father) {
        this.father = father;
    }

    public Employee getHandled_by() {
        return handled_by;
    }

    public void setHandled_by(Employee handled_by) {
        this.handled_by = handled_by;
    }

    public boolean getPregnancy_status() {
        return pregnancy_status;
    }

    public void setPregnancy_status(boolean pregnancy_status) {
        this.pregnancy_status = pregnancy_status;
    }

    public String getHealth_status() {
        return health_status;
    }

    public void setHealth_status(String health_status) {
        this.health_status = health_status;
    }

    public java.sql.Date getDate_of_service() {
        return date_of_service;
    }

    public void setDate_of_service(java.sql.Date date_of_service) {
        this.date_of_service = date_of_service;
    }

    public String getBirthType() {
        return birthType;
    }

    public void setBirthType(String birthType) {
        this.birthType = birthType;
    }

    public java.sql.Date getExpected_delivery_date() {
        return expected_delivery_date;
    }

    public void setExpected_delivery_date(java.sql.Date expected_delivery_date) {
        this.expected_delivery_date = expected_delivery_date;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public boolean isConfirmed_pregnancy() {
        return confirmed_pregnancy;
    }

    public void setConfirmed_pregnancy(boolean confirmed_pregnancy) {
        this.confirmed_pregnancy = confirmed_pregnancy;
    }

    public Date getActual_delivery_date() {
        return actual_delivery_date;
    }

    public void setActual_delivery_date(Date actual_delivery_date) {
        this.actual_delivery_date = actual_delivery_date;
    }

    @Override
    public boolean save() {
        String query = "INSERT INTO breeding_record (mother_id, father_id, handled_by, pregnancy_status, health_status, date_of_service, birthType, expected_delivery_date, method, confirmed_pregnancy, actual_delivery_date, created_at, updated_at) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);

            statement.setString(1, mother.getAnimalId());
            statement.setString(2, father.getAnimalId());
            statement.setInt(3, handled_by.getEmployeeID());
            statement.setBoolean(4, pregnancy_status);
            statement.setString(5, health_status);
            statement.setDate(6, date_of_service);
            statement.setString(7, birthType);
            statement.setDate(8, expected_delivery_date);
            statement.setString(9, method);
            statement.setBoolean(10, confirmed_pregnancy);
            statement.setDate(11, actual_delivery_date);
            statement.setTimestamp(12, getCreatedAt());
            statement.setTimestamp(13, getUpdatedAt());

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
        setUpdatedAt( Timestamp.valueOf(LocalDateTime.now()));
        String query = "UPDATE breeding_record SET " +
                "mother_id = ?, father_id = ?, handled_by = ?, pregnancy_status = ?, health_status = ?, date_of_service = ?, birthType = ?, expected_delivery_date = ?, method = ?, confirmed_pregnancy = ?, actual_delivery_date = ?, updated_at = ? " +
                "WHERE breeding_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);

            statement.setString(1, mother.getAnimalId());
            statement.setString(2, father.getAnimalId());
            statement.setInt(3, handled_by.getEmployeeID());
            statement.setBoolean(4, pregnancy_status);
            statement.setString(5, health_status);
            statement.setDate(6, date_of_service);
            statement.setString(7, birthType);
            statement.setDate(8, expected_delivery_date);
            statement.setString(9, method);
            statement.setBoolean(10, confirmed_pregnancy);
            statement.setDate(11, actual_delivery_date);
            statement.setTimestamp(12, getUpdatedAt());
            statement.setInt(13, breeding_id);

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
        String query = "DELETE FROM breeding_record WHERE breeding_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, breeding_id);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}


