package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Animal;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.ResourceBundle;
import java.time.LocalDate;

public class AnimalDetailsController implements Initializable {
    @FXML
    private Label header;

    @FXML
    private Label Animal_id;

    @FXML
    private Label birth_date;

    @FXML
    private Label Breed;

    @FXML
    private Label type;
    @FXML
    private Label Weight;


    @FXML
    private Label purchase_date;
    public static String id_animal;

//    public static void setId_animal(String id_animal) {
//        AnimalDetailsController.id_animal = id_animal;
//    }

    public static Animal animal = new Animal();

    Connection con = DBConfig.getConnection();
    PreparedStatement st = null;
    ResultSet rs = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

//    public Animal getAnimal(String id) throws SQLException {
//
//        String select_query = "SELECT a.id,a.type,a.birth_date, r.name,ro.name,a.purchase_date from routine ro,race r, animal a where a.race_id = r.id and a.routine_id=ro.id and a.id='" + id + "'";
//
//        st = con.prepareStatement(select_query);
//        rs = st.executeQuery();
//        while (rs.next()) {
//            animal.setId(rs.getString("id"));
//            animal.setType(rs.getString("type"));
//            animal.setBirth_date(rs.getDate("birth_date"));
//            animal.setRace(rs.getString("r.name"));
//            animal.setRoutine(rs.getString("ro.name"));
//            animal.setPurchase_date(rs.getDate("purchase_date"));
//        }
//        return animal;
//    }

    public void fetchAnimal(String animalId, int breedId, Date birthDate, String gender, BigDecimal weight, Date purchaseDate, String parentId) {
        header.setText("Here's all the information about Cow Num: " + animalId);
        birth_date.setText(birthDate != null ? birthDate.toString() : "N/A");
        Animal_id.setText(String.valueOf(animalId));
        Breed.setText(String.valueOf(breedId));
        Weight.setText(String.valueOf(weight) + " kg");
        type.setText(gender);
        purchase_date.setText(purchaseDate != null ? purchaseDate.toString() : "N/A");
        // Optionally, display purchasePrice and parentId if needed:
        // purchase_price.setText(String.valueOf(purchasePrice));
        // parent_id.setText(parentId != null ? parentId.toString() : "N/A");
    }


//    public void setAnimalId(String id) {
//        AnimalDetailsController.id_animal = id;
//
//    }

}
