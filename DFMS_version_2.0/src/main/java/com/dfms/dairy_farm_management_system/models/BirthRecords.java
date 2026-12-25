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


public class BirthRecords extends BaseModelClass implements Model {
    private int birth_id;
    private Animal mother;
    private Animal child;
    private String health_status;
    private Date DOB; // Date is used since it's a DATE type in the DB
    private String birthType;

    public int getId() {
        return birth_id;
    }

    public void setId(int birth_id) {
        this.birth_id = birth_id;
    }

    public Animal getMother() {
        return mother;
    }

    public void setMother(Animal mother) {
        this.mother = mother;
    }

    public Animal getChild() {
        return child;
    }

    public void setChildId(Animal child) {
        this.child = child;
    }

    public String getHealthStatus() {
        return health_status;
    }
    public void setHealthStatus(String health_status) {
        this.health_status = health_status;
    }
    public Date getDOB() {
        return DOB;
    }
    public void setDOB(Date DOB) {
        this.DOB = DOB;
    }
    public String getBirthType() {
        return birthType;
    }
    public void setBirthType(String birthType) {
        this.birthType = birthType;
    }

    @Override
    public boolean save() {
        String query = "INSERT INTO `birth_record` (mother_id, child_id, health_status, DOB, birthType, created_at, updated_at) VALUES(?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);

            statement.setString(1, mother.getAnimalId());
            statement.setString(2, child.getAnimalId());
            statement.setString(3, health_status);
            statement.setDate(4, DOB);
            statement.setString(5, birthType);
            statement.setTimestamp(6, getCreatedAt());
            statement.setTimestamp(7, getUpdatedAt());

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
        String query = "UPDATE `birth_record` SET " +
                "`mother_id` = ?, " +
                "`child_id` = ?, " +
                "`health_status` = ?, " +
                "`DOB` = ?, " +
                "`birthType` = ?, " +
                "`updated_at` = ? " +
                "WHERE `birth_id` = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, mother.getAnimalId());
            statement.setString(2, child.getAnimalId());
            statement.setString(3, health_status);
            statement.setDate(4, DOB);
            statement.setString(5, birthType);
            statement.setTimestamp(6, getUpdatedAt());
            statement.setInt(7, birth_id);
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
        String query = "DELETE FROM `birth_record` WHERE `birth_id` = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, birth_id);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }
}



