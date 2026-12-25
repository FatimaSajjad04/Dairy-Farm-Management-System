package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.MilkSalesPopupController;
import com.dfms.dairy_farm_management_system.models.MilkSale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MilkSalesController {
    @FXML private TableView<MilkSale> milkSalesTable;
    @FXML private TableColumn<MilkSale, Integer> colId;
    @FXML private TableColumn<MilkSale, String> colClient;
    @FXML private TableColumn<MilkSale, Float> colQuantity;
    @FXML private TableColumn<MilkSale, Float> colRate;
    @FXML private TableColumn<MilkSale, Float> colTotal;
    @FXML private TableColumn<MilkSale, String> colStatus;
    @FXML private TableColumn<MilkSale, java.sql.Date> colDate;

    private final ObservableList<MilkSale> data = FXCollections.observableArrayList();

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colRate.setCellValueFactory(new PropertyValueFactory<>("ratePerLiter"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));

        loadData();
    }

    private void loadData() {
        data.clear();
        String query = "SELECT ms.*, c.nameClient FROM MilkSales ms LEFT JOIN Client c ON ms.clientId = c.id";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                MilkSale sale = new MilkSale();
                sale.setId(resultSet.getInt("saleId"));
                sale.setClientId(resultSet.getInt("clientId"));
                sale.setClientName(resultSet.getString("nameClient"));
                sale.setQuantity(resultSet.getFloat("quantitySold"));
                sale.setRatePerLiter(resultSet.getFloat("ratePerLiter"));
                sale.setPaymentStatus(resultSet.getString("paymentStatus"));
                sale.setSaleDate(resultSet.getDate("saleDate"));
                sale.setSoldBy(resultSet.getInt("soldBy"));
                data.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load milk sales data: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            DBConfig.disconnect();
        }

        milkSalesTable.setItems(data);
    }

    @FXML
    private void handleAdd() throws IOException {
        openPopup(null);
    }

    @FXML
    private void handleEdit() throws IOException {
        MilkSale selectedSale = milkSalesTable.getSelectionModel().getSelectedItem();
        if (selectedSale == null) {
            showAlert("Warning", "Please select a sale to edit", Alert.AlertType.WARNING);
            return;
        }
        openPopup(selectedSale);
    }

    @FXML
    private void handleDelete() {
        MilkSale selectedSale = milkSalesTable.getSelectionModel().getSelectedItem();
        if (selectedSale == null) {
            showAlert("Warning", "Please select a sale to delete", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Milk Sale");
        confirmDialog.setContentText("Are you sure you want to delete this sale record?");

        if (confirmDialog.showAndWait().get() == ButtonType.OK) {
            if (selectedSale.delete()) {
                loadData();
                showAlert("Success", "Sale record deleted successfully", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Error", "Failed to delete sale record", Alert.AlertType.ERROR);
            }
        }
    }

    private void openPopup(MilkSale sale) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/milk_sales_popup.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = new Stage();
        stage.setTitle(sale == null ? "Add Milk Sale" : "Edit Milk Sale");
        stage.setScene(scene);

        MilkSalesPopupController controller = loader.getController();
        if (sale != null) {
            controller.setUpdate(true);
            controller.fetchMilkSale(sale);
        }

        stage.showAndWait();
        loadData();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}