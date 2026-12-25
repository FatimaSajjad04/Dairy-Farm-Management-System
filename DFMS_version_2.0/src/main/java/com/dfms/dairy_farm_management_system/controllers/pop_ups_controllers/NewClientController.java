package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Client;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class NewClientController implements Initializable {

    @FXML
    private Label add_update;

    @FXML
    private Label head;

    @FXML
    private TextField clientName;

    @FXML
    private TextField phoneNumberInput;

    @FXML
    private ComboBox<String> typeCombo;

    @FXML
    private TextField emailInput;

    @FXML
    private Button add_client_btn;

    private int client_ID;
    private boolean update;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setTypeComboItems();
        validatePhoneInput(phoneNumberInput);
        validateEmailInput(emailInput);
    }

    private void setTypeComboItems() {
        typeCombo.setItems(FXCollections.observableArrayList("individual", "business", "government", "nonprofit"));
    }

    @FXML
    public void addNewClient(MouseEvent mouseEvent) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }

        Client client = new Client();
        client.setName(clientName.getText());
        client.setType(typeCombo.getValue());
        client.setEmail(emailInput.getText());
        try {
            client.setContact(Long.parseLong(phoneNumberInput.getText()));
        } catch (NumberFormatException e) {
            displayAlert("Error", "Invalid phone number format", Alert.AlertType.ERROR);
            return;
        }

        if (update) {
            client.setId(client_ID);
            if (client.update()) {
                displayAlert("Success", "Client updated successfully.", Alert.AlertType.INFORMATION);
                clearFields();
                closeWindow();
            } else {
                displayAlert("Warning", "Client not updated.", Alert.AlertType.WARNING);
            }
        } else {
            if (client.save()) {
                displayAlert("Success", "Client added successfully.", Alert.AlertType.INFORMATION);
                clearFields();
                closeWindow();
            } else {
                displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
            }
        }
    }

    public void fetchClient(int id, String name, String email, String phone, String type) {
        this.client_ID = id;
        this.update = true;
        head.setText("Update Client Num: " + id);
        clientName.setText(name);
        emailInput.setText(email);
        phoneNumberInput.setText(phone);
        typeCombo.setValue(type);
        add_client_btn.setText("Update");
        add_update.setText("Update");
    }

    private void clearFields() {
        clientName.clear();
        emailInput.clear();
        phoneNumberInput.clear();
        typeCombo.getSelectionModel().clearSelection();
    }

    private boolean inputsAreEmpty() {
        return clientName.getText().isEmpty()
                || phoneNumberInput.getText().isEmpty()
                || emailInput.getText().isEmpty()
                || typeCombo.getValue() == null;
    }

    private void closeWindow() {
        Stage stage = (Stage) add_client_btn.getScene().getWindow();
        stage.close();
    }

    public void setUpdate(boolean update) {
        this.update = update;
    }
}
