package com.dfms.dairy_farm_management_system.models;

import java.sql.Connection;
import java.sql.PreparedStatement;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class Breed{
    private int Breed_id;
    private static String name;

    public Breed() {

    }

    public void setId(int id) {
        this.Breed_id = id;
    }

    public static void setName(String name) {
        Breed.name = name;
    }

    public int getId() {
        return Breed_id;
    }

    public String getName() {
        return name;
    }

    public Breed(int id, String name) {
        this.Breed_id = id;
        this.name = name;
    }

    public boolean add() {
        String query = "INSERT INTO `Breed` (`Breed_name`) VALUES (?)";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, name);
            return statement.executeUpdate() != 0;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

}
