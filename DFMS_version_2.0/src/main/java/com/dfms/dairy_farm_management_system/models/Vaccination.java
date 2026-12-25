// VACCINATION
package com.dfms.dairy_farm_management_system.models;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Calendar;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.connection.Session.getCurrentUser;

/*public class Vaccination extends BaseModelClass implements Model {
    private int id;
    private int vaccination_id;
    private String animal_id;
    // Aggregation
    private Employee administered_by; // renamed from responsible_id
    private String vaccination_name;
    //added it
    private Date next_due_date;
    private Date vaccination_date;
    private double dose;
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getNextDueDate(){
        String query = "SELECT next_due_date FROM vaccination WHERE vaccination_id = " + getVaccination_id();
        Connection connection = getConnection();
        try {
            Statement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                next_due_date = resultSet.getDate(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return next_due_date;
    }

    public void setNextDueDate(Date date){
        next_due_date = date;
    }

    public String getAnimal_id() {
        return animal_id;
    }

    public void setAnimal_id(String animal_id) {
        this.animal_id = animal_id;
    }

    public Employee getAdministered_by() {
        return administered_by;
    }

    public void setAdministered_by(Employee administered_by) {
        this.administered_by = administered_by;
    }

    public int getVaccination_id() {
        return vaccination_id;
    }

    public void setVaccination_id(int vaccination_id) {
        this.vaccination_id = vaccination_id;
    }

    /*public String getVaccination_name() {
        String name = null;
        String query = "SELECT vaccination_name FROM Vaccination WHERE  vaccination_id = " + getVaccination_id();
        Connection connection = getConnection();
        try {
            Statement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                name = resultSet.getString(1);
                setVaccination_name(name);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return vaccination_name;
    }

    public void setVaccination_name(String vaccination_name) {
        this.vaccination_name = vaccination_name;
    }

    public Date getVaccination_date() {
        return vaccination_date;
    }*/

/* public void setVaccination_date(Date vaccination_date) {
     this.vaccination_date = vaccination_date;
 }

 public double getDose() {
     return dose;
 };
 public void setDose(double dose) {
     this.dose = dose;
 }


 public Date getNext_due_date() {
     return next_due_date;
 }

 public void setNext_due_date(Date next_due_date) {
     this.next_due_date = next_due_date;
 }

 @Override
 public boolean save() {
     setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
     setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
     String query = "INSERT INTO vaccination (animal_id, administered_by, vaccination_id, vaccination_date, updated_at, created_at) VALUES(?, ?, ?, ?, ?, ?)";
     Connection connection = getConnection();
     try {
         PreparedStatement statement = connection.prepareStatement(query);
         statement.setString(1, animal_id);
         statement.setInt(2, administered_by.getEmployeeID());
         statement.setInt(3, vaccination_id);
         statement.setDate(4, vaccination_date);
         statement.setTimestamp(5, getUpdatedAt());
         statement.setTimestamp(6, getCreatedAt());

         return statement.executeUpdate() != 0;
     } catch (SQLException e) {
         e.printStackTrace();
     }
     return false;
 }

 @Override
 public boolean update() {
     setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
     String query = "UPDATE vaccination SET " +
             "animal_id = ?, administered_by = ?, vaccination_id = ?, vaccination_date = ?, updated_at = ? " +
             "WHERE vaccination_id = " + vaccination_id;
     Connection connection = getConnection();
     try {
         PreparedStatement statement = connection.prepareStatement(query);
         statement.setString(1, animal_id);
         statement.setInt(2, administered_by.getEmployeeID());
         statement.setInt(3, vaccination_id);
         statement.setDate(4, vaccination_date);
         statement.setTimestamp(5, getUpdatedAt());

         return statement.executeUpdate() != 0;
     } catch (SQLException e) {
         e.printStackTrace();
     }
     return false;
 }

 @Override
 public boolean delete() {
     String query = "DELETE FROM vaccination WHERE vaccination_id = " + vaccination_id;
     Connection connection = getConnection();
     try {
         PreparedStatement statement = connection.prepareStatement(query);
         return statement.executeUpdate() != 0;
     } catch (SQLException e) {
         e.printStackTrace();
     }
     return false;
 }
}

*/
public class Vaccination implements Model {
    private int vaccination_id;
    private String animal_id;
    private Employee administered_by;
    private String vaccination_name;
    private Date vaccination_date;
    private Date next_due_date;
    private double dose;

    // Getters and setters
    public int getVaccination_id() {
        return vaccination_id;
    }

    public void setVaccination_id(int vaccination_id) {
        this.vaccination_id = vaccination_id;
    }

    public String getAnimal_id() {
        return animal_id;
    }

    public void setAnimal_id(String animal_id) {
        this.animal_id = animal_id;
    }

    public Employee getAdministered_by() {
        return administered_by;
    }

    public void setAdministered_by(Employee administered_by) {
        this.administered_by = administered_by;
    }

    public String getVaccination_name() {
        return vaccination_name;
    }

    public void setVaccination_name(String vaccination_name) {
        this.vaccination_name = vaccination_name;
    }

    public Date getVaccination_date() {
        return vaccination_date;
    }

    public void setVaccination_date(Date vaccination_date) {
        this.vaccination_date = vaccination_date;
    }

    public Date getNext_due_date() {
        return next_due_date;
    }

    public void setNext_due_date(Date next_due_date) {
        this.next_due_date = next_due_date;
    }

    public double getDose() {
        return dose;
    }

    public void setDose(double dose) {
        this.dose = dose;
    }

    @Override
    public boolean save() {
        String query = "INSERT INTO Vaccination (vaccination_id, animal_id, vaccination_name, administered_by, dose, vaccination_date, next_due_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            // Set values in the prepared statement
            statement.setInt(1, vaccination_id);
            statement.setString(2, animal_id);
            statement.setString(3, vaccination_name);
            statement.setInt(4, administered_by.getEmployeeID());
            statement.setDouble(5, dose);
            statement.setDate(6, vaccination_date);

            // Calculate next_due_date as 6 months from vaccination_date if not set
            if (next_due_date == null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(vaccination_date);
                cal.add(Calendar.MONTH, 6);
                next_due_date = new Date(cal.getTimeInMillis());
            }
            statement.setDate(7, next_due_date);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update() {
        String query = "UPDATE Vaccination SET " +
                "animal_id = ?, " +
                "vaccination_name = ?, " +
                "administered_by = ?, " +
                "dose = ?, " +
                "vaccination_date = ?, " +
                "next_due_date = ? " +
                "WHERE vaccination_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, animal_id);
            statement.setString(2, vaccination_name);
            statement.setInt(3, administered_by.getEmployeeID());
            statement.setDouble(4, dose);
            statement.setDate(5, vaccination_date);
            statement.setDate(6, next_due_date);
            statement.setInt(7, vaccination_id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete() {
        String query = "DELETE FROM Vaccination WHERE vaccination_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, vaccination_id);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}