package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.models.ProductionStorage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

public class ProductionStorageController {
    @FXML
    private TableView<ProductionStorage> tableView;
    @FXML
    private TableColumn<ProductionStorage, Integer> productionIdColumn;
    @FXML
    private TableColumn<ProductionStorage, Integer> storageIdColumn;
    @FXML
    private TableColumn<ProductionStorage, Float> quantityTransferredColumn;
    @FXML
    private TableColumn<ProductionStorage, String> transferDateColumn;

    @FXML
    private TextField productionIdField;
    @FXML
    private TextField storageIdField;
    @FXML
    private TextField quantityTransferredField;
    @FXML
    private DatePicker transferDatePicker;

    private final ObservableList<ProductionStorage> storageList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        productionIdColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getProduction_id()).asObject());
        storageIdColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getStorage_id()).asObject());
        quantityTransferredColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleFloatProperty(data.getValue().getQuantity_transferred()).asObject());
        transferDateColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTransfer_date().toString()));

        tableView.setItems(storageList);
        loadAllProductionStorage();
    }

    private void loadAllProductionStorage() {
        // You need a method in the model to fetch all records from DB
        storageList.clear();
        // e.g., storageList.addAll(ProductionStorage.getAll());
    }

    @FXML
    private void handleAdd() {
        ProductionStorage ps = new ProductionStorage();
        try {
            ps.setProduction_id(Integer.parseInt(productionIdField.getText()));
            ps.setStorage_id(Integer.parseInt(storageIdField.getText()));
            ps.setQuantity_transferred(Float.parseFloat(quantityTransferredField.getText()));
            if (transferDatePicker.getValue() != null) {
                ps.setTransfer_date(java.sql.Timestamp.valueOf(transferDatePicker.getValue().atStartOfDay()));
            }

            if (ps.save()) {
                storageList.add(ps);
                clearFields();
            } else {
                showAlert("Save Failed", "Could not save the production storage entry.");
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Please enter valid numeric values.");
        }
    }

    @FXML
    private void handleUpdate() {
        ProductionStorage selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                selected.setQuantity_transferred(Float.parseFloat(quantityTransferredField.getText()));
                if (transferDatePicker.getValue() != null) {
                    selected.setTransfer_date(java.sql.Timestamp.valueOf(transferDatePicker.getValue().atStartOfDay()));
                }

                if (selected.update()) {
                    tableView.refresh();
                    clearFields();
                } else {
                    showAlert("Update Failed", "Could not update the production storage entry.");
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter valid numeric values.");
            }
        } else {
            showAlert("No Selection", "Please select an entry to update.");
        }
    }

    @FXML
    private void handleDelete() {
        ProductionStorage selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.delete()) {
                storageList.remove(selected);
                clearFields();
            } else {
                showAlert("Delete Failed", "Could not delete the selected entry.");
            }
        } else {
            showAlert("No Selection", "Please select an entry to delete.");
        }
    }

    @FXML
    private void handleRowSelect(MouseEvent event) {
        ProductionStorage selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            productionIdField.setText(String.valueOf(selected.getProduction_id()));
            storageIdField.setText(String.valueOf(selected.getStorage_id()));
            quantityTransferredField.setText(String.valueOf(selected.getQuantity_transferred()));
            transferDatePicker.setValue(selected.getTransfer_date().toLocalDateTime().toLocalDate());
        }
    }

    @FXML
    public void clearFields() {
        productionIdField.clear();
        storageIdField.clear();
        quantityTransferredField.clear();
        transferDatePicker.setValue(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

