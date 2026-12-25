package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Revenue;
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

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class RevenueController implements Initializable {

    @FXML
    private ComboBox<String> categoryCombo;

    @FXML
    private DatePicker revenueDate;

    @FXML
    private TextField amountInput;

    @FXML
    private ComboBox<Integer> saleIdCombo;

    @FXML
    private ComboBox<Integer> feedIdCombo;

    @FXML
    private Button add_update;

    @FXML
    private Label header;

    @FXML
    private Label key;

    private int revenueId;
    private boolean update;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadSaleIds();
        loadFeedIds();
        loadCategories();
        validateDecimalInput(amountInput);
    }

    private void loadSaleIds() {
        ObservableList<Integer> saleIds = FXCollections.observableArrayList();
        try (Connection conn = DBConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT saleId FROM milkSales")) {
            while (rs.next()) {
                saleIds.add(rs.getInt("saleId"));
            }
            saleIdCombo.setItems(saleIds);
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadFeedIds() {
        ObservableList<Integer> feedIds = FXCollections.observableArrayList();
        try (Connection conn = DBConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT Feed_id FROM FeedInventory")) {
            while (rs.next()) {
                feedIds.add(rs.getInt("Feed_id"));
            }
            feedIdCombo.setItems(feedIds);
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadCategories() {
        categoryCombo.setItems(FXCollections.observableArrayList("Milk Sale", "Feed Purchase", "Other"));
    }

    public void setUpdate(boolean update) {
        this.update = update;
    }

    @FXML
    public void handleRevenueSave(MouseEvent event) {
        if (revenueDate.getValue() == null || amountInput.getText().isEmpty() || categoryCombo.getValue() == null) {
            displayAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        float amount = Float.parseFloat(amountInput.getText());
        if (amount <= 0) {
            displayAlert("Error", "Amount must be greater than 0", Alert.AlertType.ERROR);
            return;
        }

        try {
            System.out.println("Creating new Revenue object...");
            Revenue revenue = new Revenue();
            revenue.setDate(Date.valueOf(revenueDate.getValue()).toLocalDate());
            revenue.setAmount(amount);
            revenue.setCategory(categoryCombo.getValue());
            revenue.setSaleId(saleIdCombo.getValue());  // Nullable
            revenue.setFeedId(feedIdCombo.getValue());  // Nullable

            System.out.println("Revenue object created with values:");
            System.out.println("Date: " + revenue.getDate());
            System.out.println("Amount: " + revenue.getAmount());
            System.out.println("Category: " + revenue.getCategory());
            System.out.println("Sale ID: " + revenue.getSaleId());
            System.out.println("Feed ID: " + revenue.getFeedId());

            if (update) {
                System.out.println("Updating existing revenue...");
                revenue.setRevenueId(revenueId);
                if (revenue.update()) {
                    System.out.println("Revenue updated successfully");
                    displayAlert("Success", "Revenue updated successfully", Alert.AlertType.INFORMATION);
                    closePopUp(event);
                } else {
                    System.out.println("Failed to update revenue");
                    displayAlert("Error", "Error updating revenue", Alert.AlertType.ERROR);
                }
            } else {
                System.out.println("Saving new revenue...");
                if (revenue.save()) {
                    System.out.println("Revenue saved successfully");
                    displayAlert("Success", "Revenue added successfully", Alert.AlertType.INFORMATION);
                    closePopUp(event);
                } else {
                    System.out.println("Failed to save revenue");
                    displayAlert("Error", "Error saving revenue", Alert.AlertType.ERROR);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in handleRevenueSave: " + e.getMessage());
            e.printStackTrace();
            displayAlert("Error", "An error occurred: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public void fetchRevenue(Revenue revenue) {
        this.revenueId = revenue.getRevenueId();
        header.setText("Update Revenue");
        amountInput.setText(String.valueOf(revenue.getAmount()));
        categoryCombo.setValue(revenue.getCategory());
        revenueDate.setValue(revenue.getDate());
        if (revenue.getSaleId() != null) saleIdCombo.setValue(revenue.getSaleId());
        if (revenue.getFeedId() != null) feedIdCombo.setValue(revenue.getFeedId());

        key.setText("Update");
        add_update.setText("Update");
    }

    private void clear() {
        amountInput.clear();
        categoryCombo.getSelectionModel().clearSelection();
        revenueDate.setValue(null);
        saleIdCombo.getSelectionModel().clearSelection();
        feedIdCombo.getSelectionModel().clearSelection();
        add_update.setDisable(false);
    }
}