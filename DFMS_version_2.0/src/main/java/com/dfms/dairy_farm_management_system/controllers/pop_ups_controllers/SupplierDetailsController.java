package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.models.Client;
import com.dfms.dairy_farm_management_system.models.Supplier;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class SupplierDetailsController implements Initializable {
    @FXML
    private Label header;

    @FXML
    private Label name;

    @FXML
    private Label type;

    @FXML
    private Label email;

    @FXML
    private Label phone;
    Connection connection = getConnection();
    PreparedStatement preparedStatement = null;
    ResultSet resultSet = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void fetchSupplier(Supplier supplier) {
        header.setText("Supplier : " + supplier.getName());
        name.setText(supplier.getName());
        type.setText(supplier.getType());
        phone.setText(supplier.getContact());
        email.setText(supplier.getAddress());
    }
}
