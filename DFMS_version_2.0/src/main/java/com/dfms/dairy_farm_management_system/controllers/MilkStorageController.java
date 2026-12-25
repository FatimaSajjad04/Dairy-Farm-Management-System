package com.dfms.dairy_farm_management_system.controllers;
import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.MilkStoragePopupController;
import com.dfms.dairy_farm_management_system.models.MilkStorage;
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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MilkStorageController {
    @FXML private TableView<MilkStorage> milkStorageTable;
    @FXML private TableColumn<MilkStorage, Integer> colId;
    @FXML private TableColumn<MilkStorage, String> colType;
    @FXML private TableColumn<MilkStorage, Float> colVolume;
    @FXML private TableColumn<MilkStorage, Date> colLastCleaned;
    @FXML private TableColumn<MilkStorage, String> colTank;
    @FXML private TableColumn<MilkStorage, Float> colCapacity;
    @FXML private TableColumn<MilkStorage, Float> colTemperature;

    private final ObservableList<MilkStorage> data = FXCollections.observableArrayList();

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("storage_id"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colVolume.setCellValueFactory(new PropertyValueFactory<>("currentVolume"));
        colLastCleaned.setCellValueFactory(new PropertyValueFactory<>("dateLastCleaned"));
        colTank.setCellValueFactory(new PropertyValueFactory<>("tankName"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colTemperature.setCellValueFactory(new PropertyValueFactory<>("temperature"));

        loadData();
    }

    private void loadData() {
        data.clear();
        String query = "SELECT * FROM MilkStorage";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                MilkStorage storage = new MilkStorage();
                storage.setStorage_id(resultSet.getInt("storage_id"));
                storage.setType(resultSet.getString("type"));
                storage.setCurrentVolume(resultSet.getFloat("currentVolume"));
                storage.setDateLastCleaned(resultSet.getDate("dateLastCleaned"));
                storage.setTankName(resultSet.getString("tankName"));
                storage.setCapacity(resultSet.getFloat("capacity"));
                storage.setTemperature(resultSet.getFloat("temperature"));
                data.add(storage);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConfig.disconnect();
        }

        milkStorageTable.setItems(data);
    }

    @FXML
    private void handleAdd() throws IOException {
        openPopup(null);
    }

    @FXML
    private void handleEdit() throws IOException {
        MilkStorage selected = milkStorageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a milk storage tank to edit.");
            return;
        }
        openPopup(selected);
    }

    @FXML
    private void handleDelete() {
        MilkStorage selected = milkStorageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a milk storage tank to delete.");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Milk Storage Tank");
        confirmDialog.setContentText("Are you sure you want to delete tank: " + selected.getTankName() + "?");

        if (confirmDialog.showAndWait().get() == ButtonType.OK) {
            if (selected.delete()) {
                data.remove(selected);
                showAlert("Success", "Milk storage tank deleted successfully.");
            } else {
                showAlert("Error", "Failed to delete milk storage tank.");
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void openPopup(MilkStorage storage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/MilkStoragePopup.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        MilkStoragePopupController controller = loader.getController();
        controller.setMilkStorage(storage);
        controller.setCallback(this::loadData);

        stage.show();
    }
}
