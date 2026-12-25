package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Breed;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class NewBreedController implements Initializable {

    @FXML
    private TextField BreedName;



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    private void clear() {

        BreedName.setText("");
    }
    @FXML
    void addNewRace(MouseEvent event) {
        Breed breed =new Breed();
        if(BreedName.getText().isEmpty())
        {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }
        breed.setName(BreedName.getText());
        Breed.setName(BreedName.getText());
        if (breed.add()) {
            clear();
            //closePopUp(event);
            displayAlert("Success", "New breed added successfully.", Alert.AlertType.INFORMATION);
        } else {
            displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
        }}
}

