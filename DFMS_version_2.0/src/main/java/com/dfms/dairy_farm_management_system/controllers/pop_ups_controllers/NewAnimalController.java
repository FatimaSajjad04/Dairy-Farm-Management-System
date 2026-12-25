package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Animal;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Random;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.closePopUp;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class NewAnimalController implements Initializable {
    @FXML
    private Label Add_Update;
    @FXML
    private Label Head;
    @FXML
    private ComboBox<String> typeCombo;
    @FXML
    private ComboBox<String> BreedCombo;
    @FXML
    private DatePicker birthDate;
    @FXML
    private DatePicker purchaseDate;
    @FXML
    private ComboBox<String> genderCombo;
    @FXML
    private TextField weightField;
    @FXML
    private TextField purchasePriceField;
    @FXML
    private TextField parentIdField;
    @FXML
    private Button btn_add_animal;

    PreparedStatement statement = null;
    ResultSet resultSet = null;

    String animal_ID;
    private Connection connection = DBConfig.getConnection();
    private boolean update;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setBreedComboItems();
        setTypeComboItems();
        setGenderComboItems();
    }

    public void setTypeComboItems() {
        this.typeCombo.setItems(FXCollections.observableArrayList("cow", "bull", "goat", "sheep", "calf"));
    }

    public void setGenderComboItems() {
        this.genderCombo.setItems(FXCollections.observableArrayList("male", "female"));
    }

    public HashMap<String, Integer> getBreeds() {
        HashMap<String, Integer> races = new HashMap<>();
        String query = "SELECT Breed_name, Breed_id FROM Breed";
        try {
            statement = connection.prepareStatement(query);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                races.put(resultSet.getString("Breed_name"), resultSet.getInt("Breed_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return races;
    }

    public void setBreedComboItems() {
        ObservableList<String> Breeds = FXCollections.observableArrayList();
        String[] names = getBreeds().keySet().toArray(new String[0]);
        for (String race : names) {
            Breeds.add(race);
        }
        BreedCombo.setItems(Breeds);
    }

    private void clear() {
        typeCombo.getSelectionModel().clearSelection();
        BreedCombo.getSelectionModel().clearSelection();
        genderCombo.getSelectionModel().clearSelection();
        purchaseDate.setValue(null);
        birthDate.setValue(null);
        weightField.clear();
        purchasePriceField.clear();
        parentIdField.clear();
        btn_add_animal.setDisable(false);
    }

    @FXML
    void addAnimal(MouseEvent event) {
        Animal animal = new Animal();
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }
        animal.setType(typeCombo.getValue());
        animal.setBreedId(getBreeds().get(BreedCombo.getValue()) == null ? 0 : getBreeds().get(BreedCombo.getValue()));
        animal.setBirth_date(Date.valueOf(birthDate.getValue()));
        animal.setGender(genderCombo.getValue());
        animal.setWeight(new BigDecimal(weightField.getText()));
        animal.setPurchaseDate(Date.valueOf(purchaseDate.getValue()));
        animal.setPurchasePrice(new BigDecimal(purchasePriceField.getText()));
        animal.setParentId(parentIdField.getText());

        if (this.update) {
            animal.setAnimalId(this.animal_ID);
            if (animal.update()) {
                clear();
                closePopUp(event);
                displayAlert("Success", "Animal updated successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Warning", "Animal not updated", Alert.AlertType.WARNING);
            }
        } else {
            Random random = new Random();
            String id = animal.getType() + random.nextInt(100000);
            animal.setAnimalId(id);
            if (animal.add()) {
                clear();
                closePopUp(event);
                displayAlert("Success", "New animal added successfully.", Alert.AlertType.INFORMATION);
            } else {
                displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
            }
        }
    }

    public void setUpdate(boolean b) {
        this.update = b;
    }

    public boolean inputsAreEmpty() {
        return birthDate.getValue() == null
                || typeCombo.getValue() == null
                || BreedCombo.getValue() == null
                || genderCombo.getValue() == null
                || weightField.getText().isEmpty()
                || purchaseDate.getValue() == null
                || purchasePriceField.getText().isEmpty()
                || parentIdField.getText().isEmpty();
    }

    public void fetchAnimal(String animalId, String BreedName, Date birthdate, String gender, String type, Date purchaseDate, BigDecimal weight, BigDecimal purchasePrice, String parentId) {
        this.animal_ID = animalId;
        Head.setText("Update Animal Num: " + animalId);
        birthDate.setValue(birthdate.toLocalDate());
        BreedCombo.setValue(BreedName);
        genderCombo.setValue(gender);
        typeCombo.setValue(type);
        this.purchaseDate.setValue(purchaseDate.toLocalDate());
        weightField.setText(weight.toPlainString());
        purchasePriceField.setText(purchasePrice.toPlainString());
        parentIdField.setText(parentId);
        btn_add_animal.setText("Update");
        Add_Update.setText("Update");
    }
}