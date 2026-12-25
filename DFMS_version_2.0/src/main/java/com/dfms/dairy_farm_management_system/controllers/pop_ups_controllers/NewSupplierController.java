package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Supplier;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class NewSupplierController implements Initializable {

    @FXML
    private Label add_update;

    @FXML
    private Label head;

    @FXML
    private TextField SupplierName;

    @FXML
    private TextField phoneNumberInput;

    @FXML
    private ComboBox<String> typeCombo;

    @FXML
    private TextField emailInput;

    @FXML
    private Button add_supplier_btn;

    private int supplier_id;
    private boolean update;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setProductTypeComboItems();
        validatePhoneInput(phoneNumberInput);
    }

    private void setProductTypeComboItems() {
        typeCombo.setItems(FXCollections.observableArrayList("Feed", "Medicine", "Equipment", "Other"));
    }

    @FXML
    public void addNewSupplier(MouseEvent mouseEvent) {
        if (inputsAreEmpty()) {
            displayAlert("Error", "Please fill all the fields", Alert.AlertType.ERROR);
            return;
        }

        Supplier supplier = new Supplier();

        if (this.update) {
            supplier.setId(this.supplier_id);
            updateSupplierFields(supplier);

            if (supplier.update()) {
                displayAlert("Success", "Supplier updated successfully.", Alert.AlertType.INFORMATION);
                clear();
            } else {
                displayAlert("Warning", "Supplier not updated", Alert.AlertType.WARNING);
            }
        } else {
            updateSupplierFields(supplier);

            if (supplier.save()) {
                displayAlert("Success", "Supplier added successfully.", Alert.AlertType.INFORMATION);
                clear();
            } else {
                displayAlert("Error", "Some error happened while saving!", Alert.AlertType.ERROR);
            }
        }
    }

    private void updateSupplierFields(Supplier supplier) {
        supplier.setName(SupplierName.getText());
        supplier.setContact(phoneNumberInput.getText());
        supplier.setType(typeCombo.getValue());
        supplier.setAddress(emailInput.getText());
    }

    public void fetchSupplier(int id, String name, String type, String contact, String address) {
        this.supplier_id = id;
        head.setText("Update Supplier #" + id);
        SupplierName.setText(name);
        phoneNumberInput.setText(contact);
        emailInput.setText(address);
        typeCombo.setValue(type);
        add_supplier_btn.setText("Update");
        add_update.setText("Update");
        this.update = true;
    }

    private void clear() {
        typeCombo.getSelectionModel().clearSelection();
        SupplierName.setText("");
        phoneNumberInput.setText("");
        emailInput.setText("");
    }

    private boolean inputsAreEmpty() {
        return SupplierName.getText().isEmpty()
                || phoneNumberInput.getText().isEmpty()
                || emailInput.getText().isEmpty()
                || typeCombo.getValue() == null;
    }

    public void setUpdate(boolean b) {
        this.update = b;
    }
}

