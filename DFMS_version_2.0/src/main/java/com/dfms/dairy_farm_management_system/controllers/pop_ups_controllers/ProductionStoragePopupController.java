package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

//package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.models.ProductionStorage;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Timestamp;
import java.time.LocalDate;

public class ProductionStoragePopupController {
    @FXML
    private TextField productionIdField;

    @FXML
    private TextField storageIdField;

    @FXML
    private TextField quantityTransferredField;

    @FXML
    private DatePicker transferDatePicker;

    private Stage dialogStage;
    private ProductionStorage productionStorage;
    private boolean isEditMode = false;
    private boolean saveClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setProductionStorage(ProductionStorage ps, boolean isEdit) {
        this.productionStorage = ps;
        this.isEditMode = isEdit;

        if (ps != null) {
            productionIdField.setText(String.valueOf(ps.getProduction_id()));
            storageIdField.setText(String.valueOf(ps.getStorage_id()));
            quantityTransferredField.setText(String.valueOf(ps.getQuantity_transferred()));
            transferDatePicker.setValue(ps.getTransfer_date().toLocalDateTime().toLocalDate());

            if (isEdit) {
                productionIdField.setDisable(true);
                storageIdField.setDisable(true);
            }
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        try {
            int prodId = Integer.parseInt(productionIdField.getText());
            int storId = Integer.parseInt(storageIdField.getText());
            float quantity = Float.parseFloat(quantityTransferredField.getText());
            LocalDate date = transferDatePicker.getValue();

            productionStorage.setProduction_id(prodId);
            productionStorage.setStorage_id(storId);
            productionStorage.setQuantity_transferred(quantity);
            productionStorage.setTransfer_date(Timestamp.valueOf(date.atStartOfDay()));

            boolean success = isEditMode ? productionStorage.update() : productionStorage.save();
            if (success) {
                saveClicked = true;
                dialogStage.close();
            } else {
                showAlert("Database Error", "Failed to save production storage entry.");
            }

        } catch (NumberFormatException e) {
            showAlert("Input Error", "Please enter valid numeric values.");
        } catch (NullPointerException e) {
            showAlert("Input Error", "Please complete all fields.");
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


