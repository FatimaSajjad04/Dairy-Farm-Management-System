package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.MilkSale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class MilkSalesPopupController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            this.setClientsList();
            paymentStatusCombo.setItems(paymentStatusList);
            paymentStatusCombo.setValue("Pending"); // Set default value
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        validateDecimalInput(priceOfSale);
        validateDecimalInput(quantityInput);
    }

    @FXML
    ComboBox<String> clientsCombo;
    @FXML
    ComboBox<String> paymentStatusCombo;
    @FXML
    DatePicker operationDate;
    @FXML
    TextField quantityInput;
    @FXML
    TextField priceOfSale;

    ObservableList<String> clientsList;
    ObservableList<String> paymentStatusList = FXCollections.observableArrayList("Paid", "Pending");

    HashMap<String, Integer> clients = new HashMap<>();

    PreparedStatement statement = null;
    ResultSet resultSet = null;

    @FXML
    private Button add_update;

    @FXML
    private Label header;

    @FXML
    private Label key;
    private int MilkSale_ID;

    public void setClientsList() throws SQLException {
        ObservableList<String> client = FXCollections.observableArrayList();

        String select_query = "SELECT nameClient, id FROM Client";

        statement = DBConfig.getConnection().prepareStatement(select_query);
        resultSet = statement.executeQuery();
        while (resultSet.next()) {
            clients.put(resultSet.getString("nameClient"), resultSet.getInt("id"));
            client.add(resultSet.getString("nameClient"));
        }

        clientsCombo.setItems(client);
    }

    private boolean update;

    public void setUpdate(boolean b) {
        this.update = b;
    }

    @FXML
    public void addMilkSale(MouseEvent mouseEvent) {
        MilkSale milkSale = new MilkSale();
        if (this.update) {
            if (clientsCombo.getValue() == null || quantityInput.getText().isEmpty() || priceOfSale.getText().isEmpty() ||
                    operationDate.getValue() == null || paymentStatusCombo.getValue() == null) {
                displayAlert("Error", "Please Fill all fields", Alert.AlertType.ERROR);
            } else if (Float.parseFloat(priceOfSale.getText()) == 0) {
                displayAlert("Error", "Price can't be null", Alert.AlertType.ERROR);
            } else {
                milkSale.setId(this.MilkSale_ID);
                milkSale.setQuantity(Float.parseFloat(quantityInput.getText()));
                milkSale.setRatePerLiter(Float.parseFloat(priceOfSale.getText()));
                milkSale.setClientId(clients.get(clientsCombo.getValue()));
                milkSale.setSaleDate(Date.valueOf(operationDate.getValue()));
                milkSale.setPaymentStatus(paymentStatusCombo.getValue());
                if (milkSale.update()) {
                    clear();
                    closePopUp(mouseEvent);
                    displayAlert("Success", "Milk Sale Updated successfully", Alert.AlertType.INFORMATION);
                } else {
                    displayAlert("Error", "Error while updating!!!", Alert.AlertType.ERROR);
                }
            }
        } else {
            if (clientsCombo.getValue() == null || quantityInput.getText().isEmpty() || priceOfSale.getText().isEmpty() ||
                    operationDate.getValue() == null || paymentStatusCombo.getValue() == null) {
                displayAlert("Error", "Please Fill all fields", Alert.AlertType.ERROR);
            } else if (Float.parseFloat(priceOfSale.getText()) == 0 || Float.parseFloat(quantityInput.getText()) == 0) {
                displayAlert("Error", "Price or quantity cannot be null", Alert.AlertType.ERROR);
            } else {
                milkSale.setQuantity(Float.parseFloat(quantityInput.getText()));
                milkSale.setRatePerLiter(Float.parseFloat(priceOfSale.getText()));
                milkSale.setClientId(clients.get(clientsCombo.getValue()));
                milkSale.setSaleDate(Date.valueOf(operationDate.getValue()));
                milkSale.setPaymentStatus(paymentStatusCombo.getValue());
                if (milkSale.save()) {
                    clear();
                    closePopUp(mouseEvent);
                    displayAlert("Success", "Sale added successfully", Alert.AlertType.INFORMATION);
                } else {
                    displayAlert("Error", "Error while saving!!!", Alert.AlertType.ERROR);
                }
            }
        }
    }

    public void fetchMilkSale(MilkSale milkSale) {
        this.MilkSale_ID = milkSale.getId();
        header.setText("Update Milk Sale");
        this.quantityInput.setText(String.valueOf(milkSale.getQuantity()));
        this.clientsCombo.setValue(milkSale.getClientName());
        this.priceOfSale.setText(String.valueOf(milkSale.getRatePerLiter()));
        this.operationDate.setValue(LocalDate.parse(milkSale.getSaleDate().toString()));
        this.paymentStatusCombo.setValue(milkSale.getPaymentStatus());
        key.setText("Update");
        add_update.setText("Update");
    }

    private void clear() {
        quantityInput.clear();
        clientsCombo.getSelectionModel().clearSelection();
        priceOfSale.clear();
        operationDate.setValue(null);
        paymentStatusCombo.setValue("Pending");
        add_update.setDisable(false);
    }

    public MilkSale getSale(int milkSale_ID) {
        MilkSale milkSale = new MilkSale();
        String query = "SELECT * FROM `MilkSales` WHERE saleId = ? LIMIT 1";
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, milkSale_ID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                milkSale.setId(rs.getInt("saleId"));
                milkSale.setQuantity(rs.getFloat("quantitySold"));
                milkSale.setRatePerLiter(rs.getFloat("ratePerLiter"));
                milkSale.setClientId(rs.getInt("clientId"));
                milkSale.setSaleDate(rs.getDate("saleDate"));
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
        return milkSale;
    }
}

