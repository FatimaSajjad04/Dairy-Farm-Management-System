package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.MilkProduction;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.scene.Parent;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.net.URL;
import java.sql.Date;
import java.util.ResourceBundle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class MilkProductionController implements Initializable {

    @FXML private TextField morningMilkInput;
    @FXML private TextField eveningMilkInput;
    @FXML private DatePicker productionDateInput;
    @FXML private TextField employeeIdInput;
    @FXML private Label header;
    @FXML private Button addOrUpdateButton;
    @FXML private TableView<MilkProduction> milkProductionTable;
    @FXML private TableColumn<MilkProduction, Integer> idColumn;
    @FXML private TableColumn<MilkProduction, Integer> employeeIdColumn;
    @FXML private TableColumn<MilkProduction, Date> dateColumn;
    @FXML private TableColumn<MilkProduction, Float> morningColumn;
    @FXML private TableColumn<MilkProduction, Float> eveningColumn;
    @FXML private TableColumn<MilkProduction, Float> totalColumn;

    private boolean isUpdate = false;
    private int productionId = -1;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        validateDecimalInput(morningMilkInput);
        validateDecimalInput(eveningMilkInput);

        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("production_id"));
        employeeIdColumn.setCellValueFactory(new PropertyValueFactory<>("employee_id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("production_date"));
        morningColumn.setCellValueFactory(new PropertyValueFactory<>("morning_milk"));
        eveningColumn.setCellValueFactory(new PropertyValueFactory<>("evening_milk"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total_milk"));

        // Format the date column
        dateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Date date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.toString());
                }
            }
        });

        // Format float columns to show 2 decimal places
        Callback<TableColumn<MilkProduction, Float>, TableCell<MilkProduction, Float>> floatCellFactory =
                column -> new TableCell<>() {
                    @Override
                    protected void updateItem(Float value, boolean empty) {
                        super.updateItem(value, empty);
                        if (empty || value == null) {
                            setText(null);
                        } else {
                            setText(String.format("%.2f", value));
                        }
                    }
                };

        morningColumn.setCellFactory(floatCellFactory);
        eveningColumn.setCellFactory(floatCellFactory);
        totalColumn.setCellFactory(floatCellFactory);

        loadData();
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        // Reset form
        isUpdate = false;
        productionId = -1;
        header.setText("Add Milk Production");
        addOrUpdateButton.setText("Add");

        // Clear fields
        employeeIdInput.clear();
        productionDateInput.setValue(null);
        morningMilkInput.clear();
        eveningMilkInput.clear();
    }

    @FXML
    private void handleSave(ActionEvent event) {
        if (!isInputValid()) {
            displayAlert("Validation Error", "Please fill all fields correctly.", Alert.AlertType.ERROR);
            return;
        }

        try {
            MilkProduction milkProduction = new MilkProduction();
            milkProduction.setEmployee_id(Integer.parseInt(employeeIdInput.getText()));
            milkProduction.setProduction_date(Date.valueOf(productionDateInput.getValue()));
            milkProduction.setMorning_milk(Float.parseFloat(morningMilkInput.getText()));
            milkProduction.setEvening_milk(Float.parseFloat(eveningMilkInput.getText()));
            milkProduction.setTotal_milk();

            boolean success;
            if (isUpdate) {
                milkProduction.setProduction_id(productionId);
                success = milkProduction.update();
            } else {
                success = milkProduction.save();
            }

            if (success) {
                displayAlert("Success", isUpdate ? "Production record updated." : "Production record added.", Alert.AlertType.INFORMATION);
                loadData(); // Refresh the table

                // Reset form
                handleAdd(event);
            } else {
                displayAlert("Error", "Failed to save record. Please check that all values are valid.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "An error occurred: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadData() {
        Connection conn = null;
        try {
            String query = "SELECT * FROM MilkProduction ORDER BY production_date DESC";
            conn = DBConfig.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {

                milkProductionTable.getItems().clear();
                while (rs.next()) {
                    MilkProduction production = new MilkProduction();
                    production.setProduction_id(rs.getInt("production_id"));
                    production.setEmployee_id(rs.getInt("employee_id"));
                    production.setProduction_date(rs.getDate("production_date"));
                    production.setMorning_milk(rs.getFloat("morning_milk"));
                    production.setEvening_milk(rs.getFloat("evening_milk"));
                    production.setTotal_milk();
                    milkProductionTable.getItems().add(production);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load data: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean isInputValid() {
        try {
            if (employeeIdInput.getText().isEmpty() ||
                    productionDateInput.getValue() == null ||
                    morningMilkInput.getText().isEmpty() ||
                    eveningMilkInput.getText().isEmpty() ||
                    Float.parseFloat(morningMilkInput.getText()) < 0 ||
                    Float.parseFloat(eveningMilkInput.getText()) < 0) {
                return false;
            }

            // Validate employee ID exists and is a milker
            int employeeId = Integer.parseInt(employeeIdInput.getText());
            String query = "SELECT COUNT(*) FROM milkers WHERE Employee_id = ?";
            try {
                Connection conn = DBConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, employeeId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    displayAlert("Error", "Employee ID must be a milker.", Alert.AlertType.ERROR);
                    return false;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            } finally {
                DBConfig.disconnect();
            }

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}