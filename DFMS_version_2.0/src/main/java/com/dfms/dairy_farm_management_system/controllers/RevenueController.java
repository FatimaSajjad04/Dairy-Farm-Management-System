package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.models.Revenue;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.log4j.BasicConfigurator;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class RevenueController implements Initializable {

    @FXML private TableView<Revenue> revenueTable;
    @FXML private TableColumn<Revenue, Integer> revenueIdColumn;
    @FXML private TableColumn<Revenue, Integer> saleIdColumn;
    @FXML private TableColumn<Revenue, Integer> feedIdColumn;
    @FXML private TableColumn<Revenue, LocalDate> dateColumn;
    @FXML private TableColumn<Revenue, String> categoryColumn;
    @FXML private TableColumn<Revenue, Double> amountColumn;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalSalesLabel;
    @FXML private Label totalFeedCostsLabel;
    @FXML private TextField search_input;
    @FXML private ComboBox<String> export_combo;
    @FXML private ComboBox<Integer> saleIdComboBox;
    @FXML private ComboBox<Integer> feedIdComboBox; // Changed from TextField to ComboBox

    private static final int COLUMNS_COUNT = 4;
    private Connection connection = getConnection();
    private Statement statement;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            System.out.println("Starting Revenue view initialization...");
            BasicConfigurator.configure();

            // Initialize export combo
            ObservableList<String> list = FXCollections.observableArrayList("PDF", "Excel");
            export_combo.setItems(list);
            export_combo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    if ("PDF".equals(newVal)) exportToPDF();
                    else if ("Excel".equals(newVal)) exportToExcel();
                }
            });

            // Initialize table columns
            System.out.println("Setting up table columns...");
            revenueIdColumn.setCellValueFactory(new PropertyValueFactory<>("revenueId"));
            saleIdColumn.setCellValueFactory(new PropertyValueFactory<>("saleId"));
            feedIdColumn.setCellValueFactory(new PropertyValueFactory<>("feedId"));
            dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
            categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
            amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

            // Format date column
            dateColumn.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    if (empty || date == null) {
                        setText(null);
                    } else {
                        setText(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    }
                }
            });

            // Format amount column
            amountColumn.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(Double amount, boolean empty) {
                    super.updateItem(amount, empty);
                    if (empty || amount == null) {
                        setText(null);
                    } else {
                        setText(String.format("%.2f", amount));
                    }
                }
            });

            // Initialize category combo box
            categoryComboBox.getItems().addAll("Milk Sale", "Feed", "Other");
            categoryComboBox.setValue("Milk Sale");

            // Initialize Sale ID and Feed ID ComboBoxes
            loadSaleIds();
            loadFeedIds();

            // Add a listener to the category ComboBox
            categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if ("Feed".equals(newVal)) {
                    // If Feed is selected, enable feedIdComboBox and disable saleIdComboBox
                    feedIdComboBox.setDisable(false);
                    saleIdComboBox.setDisable(true);
                    saleIdComboBox.setValue(null);
                } else if ("Milk Sale".equals(newVal)) {
                    // If Milk Sale is selected, enable saleIdComboBox and disable feedIdComboBox
                    saleIdComboBox.setDisable(false);
                    feedIdComboBox.setDisable(true);
                    feedIdComboBox.setValue(null);
                } else {
                    // For other categories, disable both
                    saleIdComboBox.setDisable(true);
                    feedIdComboBox.setDisable(true);
                    saleIdComboBox.setValue(null);
                    feedIdComboBox.setValue(null);
                }
            });

            // Set up table selection listener
            revenueTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    saleIdComboBox.setValue(newSelection.getSaleId());
                    feedIdComboBox.setValue(newSelection.getFeedId());
                    datePicker.setValue(newSelection.getDate());
                    categoryComboBox.setValue(newSelection.getCategory());
                    amountField.setText(String.valueOf(newSelection.getAmount()));

                    // Enable/disable ComboBoxes based on category
                    String category = newSelection.getCategory();
                    if ("Feed".equals(category)) {
                        feedIdComboBox.setDisable(false);
                        saleIdComboBox.setDisable(true);
                    } else if ("Milk Sale".equals(category)) {
                        saleIdComboBox.setDisable(false);
                        feedIdComboBox.setDisable(true);
                    } else {
                        saleIdComboBox.setDisable(true);
                        feedIdComboBox.setDisable(true);
                    }
                }
            });

            // Load and display data
            System.out.println("Loading revenue data...");
            displayRevenue();

            // Setup search functionality
            System.out.println("Setting up search functionality...");
            liveSearch(search_input, revenueTable);

            System.out.println("Revenue view initialization completed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error during initialization: " + e.getMessage());
            displayAlert("Error", "Failed to initialize Revenue view: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public ObservableList<Revenue> getRevenues() {
        ObservableList<Revenue> list = FXCollections.observableArrayList();
        try {
            System.out.println("Executing revenue query...");
            String query = "SELECT * FROM revenue";
            statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);

            while (rs.next()) {
                Revenue revenue = new Revenue(
                        rs.getInt("revenueId"),
                        rs.getObject("saleId") != null ? rs.getInt("saleId") : null,
                        rs.getObject("feedId") != null ? rs.getInt("feedId") : null,
                        rs.getDate("date").toLocalDate(),
                        rs.getString("category"),
                        rs.getDouble("amount")
                );
                list.add(revenue);
                System.out.println("Added revenue: ID=" + revenue.getRevenueId() +
                        ", Category=" + revenue.getCategory() +
                        ", Amount=" + revenue.getAmount());
            }
            System.out.println("Total revenue records found: " + list.size());
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Database error: " + e.getMessage());
            displayAlert("Error", "Failed to load revenue data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return list;
    }

    public void displayRevenue() {
        try {
            System.out.println("Starting to display revenue data...");
            ObservableList<Revenue> list = getRevenues();
            System.out.println("Retrieved " + list.size() + " revenue records");

            // Set the items in the table
            revenueTable.setItems(list);

            // Add actions column with edit and delete buttons
            revenueTable.setRowFactory(tv -> {
                TableRow<Revenue> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2 && (!row.isEmpty())) {
                        Revenue revenue = row.getItem();
                        saleIdComboBox.setValue(revenue.getSaleId());
                        feedIdComboBox.setValue(revenue.getFeedId());
                        datePicker.setValue(revenue.getDate());
                        categoryComboBox.setValue(revenue.getCategory());
                        amountField.setText(String.valueOf(revenue.getAmount()));
                    }
                });
                return row;
            });

            // Update total labels
            updateTotalLabels();

            System.out.println("Revenue table display completed successfully");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error displaying revenue data: " + e.getMessage());
            displayAlert("Error", "Failed to display revenue data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public void exportToExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Revenue");
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("ID");
                header.createCell(1).setCellValue("Source");
                header.createCell(2).setCellValue("Amount");
                header.createCell(3).setCellValue("Received Date");

                ObservableList<Revenue> list = revenueTable.getItems();
                int rowNum = 1;
                for (Revenue r : list) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(r.getRevenueId());
                    row.createCell(1).setCellValue(r.getCategory());
                    row.createCell(2).setCellValue(r.getAmount());
                    row.createCell(3).setCellValue(r.getDate().toString());
                }

                try (FileOutputStream out = new FileOutputStream(file)) {
                    workbook.write(out);
                }

                displayAlert("Success", "Exported to Excel", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    public void exportToPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                Document document = new Document(PageSize.A4.rotate());
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                document.add(new Paragraph("Revenue List", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
                document.add(new Paragraph(" "));

                PdfPTable table = new PdfPTable(COLUMNS_COUNT);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);
                table.setSpacingAfter(10f);

                table.addCell("ID");
                table.addCell("Source");
                table.addCell("Amount");
                table.addCell("Received Date");

                for (Revenue r : revenueTable.getItems()) {
                    table.addCell(String.valueOf(r.getRevenueId()));
                    table.addCell(r.getCategory());
                    table.addCell(String.valueOf(r.getAmount()));
                    table.addCell(r.getDate().toString());
                }

                document.add(table);
                document.close();

                displayAlert("Success", "Exported to PDF", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    public void liveSearch(TextField input, TableView<Revenue> table) {
        input.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                table.setItems(getRevenues());
                return;
            }

            ObservableList<Revenue> filtered = FXCollections.observableArrayList();
            for (Revenue r : getRevenues()) {
                if (r.getCategory().toLowerCase().contains(newVal.toLowerCase())) {
                    filtered.add(r);
                }
            }
            table.setItems(filtered);
        });
    }

    @FXML
    public void openAddRevenue(MouseEvent event) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/revenue_popup.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Add Revenue");
            stage.setResizable(false);

            // Refresh revenue table after closing popup
            stage.setOnHidden(e -> displayRevenue());

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to open Add Revenue window: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void refreshTable() {
        revenueTable.getItems().clear();
        displayRevenue();
    }

    private void updateTotalLabels() {
        double totalRevenue = Revenue.calculateTotalRevenue();
        double totalSales = Revenue.calculateTotalSales();
        double totalFeedCosts = Revenue.calculateTotalFeedCosts();

        totalRevenueLabel.setText(String.format("Total Revenue: $%.2f", totalRevenue));
        totalSalesLabel.setText(String.format("Total Sales: $%.2f", totalSales));
        totalFeedCostsLabel.setText(String.format("Total Feed Costs: $%.2f", totalFeedCosts));
    }

    private void loadSaleIds() {
        ObservableList<Integer> saleIds = FXCollections.observableArrayList();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT saleId FROM MilkSales")) {
            while (rs.next()) {
                saleIds.add(rs.getInt("saleId"));
            }
            saleIdComboBox.setItems(saleIds);
        } catch (SQLException e) {
            displayAlert("Error", "Failed to load Sale IDs: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadFeedIds() {
        // Create a map to store the feed ID to feed name mapping
        Map<Integer, String> feedMap = new HashMap<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT Feed_id, FeedName FROM FeedInventory")) {

            while (rs.next()) {
                int feedId = rs.getInt("Feed_id");
                String feedName = rs.getString("FeedName");
                feedMap.put(feedId, feedName);
            }

            // Create a custom cell factory for the ComboBox
            feedIdComboBox.setCellFactory(param -> new ListCell<Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item + " - " + feedMap.get(item));
                    }
                }
            });

            // Set the button cell (what's displayed when an item is selected)
            feedIdComboBox.setButtonCell(new ListCell<Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item + " - " + feedMap.get(item));
                    }
                }
            });

            // Add the feed IDs to the ComboBox
            feedIdComboBox.setItems(FXCollections.observableArrayList(feedMap.keySet()));

        } catch (SQLException e) {
            displayAlert("Error", "Failed to load Feed IDs: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSave() {
        try {
            Revenue revenue = new Revenue();
            String category = categoryComboBox.getValue();

            // Handle Sale ID for Milk/Milk Sale
            if ("Milk".equalsIgnoreCase(category) || "Milk Sale".equalsIgnoreCase(category)) {
                Integer selectedSaleId = saleIdComboBox.getValue();
                if (selectedSaleId == null) {
                    showAlert("Missing Sale ID", "Please select a Sale ID for Milk Sale revenue.");
                    return;
                }
                revenue.setSaleId(selectedSaleId);
                revenue.setFeedId(null);
            }
            // Handle Feed ID for Feed category
            else if ("Feed".equalsIgnoreCase(category)) {
                Integer selectedFeedId = feedIdComboBox.getValue();
                if (selectedFeedId == null) {
                    showAlert("Missing Feed ID", "Please select a Feed ID for Feed expense.");
                    return;
                }
                revenue.setFeedId(selectedFeedId);
                revenue.setSaleId(null);
            }
            // For other categories, both can be null
            else {
                revenue.setSaleId(null);
                revenue.setFeedId(null);
            }

            // Validate date
            if (datePicker.getValue() == null) {
                showAlert("Missing Date", "Please select a date.");
                return;
            }
            revenue.setDate(datePicker.getValue());

            // Set category
            revenue.setCategory(category);

            // Validate amount
            try {
                double amount = Double.parseDouble(amountField.getText());
                revenue.setAmount(amount);
            } catch (NumberFormatException e) {
                showAlert("Invalid Amount", "Please enter a valid numeric amount.");
                return;
            }

            if (revenue.save()) {
                displayRevenue();
                clearFields();
                showAlert("Success", "Revenue entry saved successfully.");
            } else {
                showAlert("Error", "Failed to save revenue entry.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Revenue selectedRevenue = revenueTable.getSelectionModel().getSelectedItem();
        if (selectedRevenue != null) {
            try {
                String category = categoryComboBox.getValue();

                // Handle Sale ID for Milk/Milk Sale
                if ("Milk".equalsIgnoreCase(category) || "Milk Sale".equalsIgnoreCase(category)) {
                    Integer selectedSaleId = saleIdComboBox.getValue();
                    if (selectedSaleId == null) {
                        showAlert("Missing Sale ID", "Please select a Sale ID for Milk Sale revenue.");
                        return;
                    }
                    selectedRevenue.setSaleId(selectedSaleId);
                    selectedRevenue.setFeedId(null);
                }
                // Handle Feed ID for Feed category
                else if ("Feed".equalsIgnoreCase(category)) {
                    Integer selectedFeedId = feedIdComboBox.getValue();
                    if (selectedFeedId == null) {
                        showAlert("Missing Feed ID", "Please select a Feed ID for Feed expense.");
                        return;
                    }
                    selectedRevenue.setFeedId(selectedFeedId);
                    selectedRevenue.setSaleId(null);
                }
                // For other categories, both can be null
                else {
                    selectedRevenue.setSaleId(null);
                    selectedRevenue.setFeedId(null);
                }

                // Handle date
                if (datePicker.getValue() != null) {
                    selectedRevenue.setDate(datePicker.getValue());
                } else {
                    showAlert("Invalid Input", "Please select a date.");
                    return;
                }

                // Handle category
                if (category != null) {
                    selectedRevenue.setCategory(category);
                } else {
                    showAlert("Invalid Input", "Please select a category.");
                    return;
                }

                // Handle amount
                String amountText = amountField.getText();
                if (amountText != null && !amountText.isEmpty() && !amountText.equals("null")) {
                    try {
                        double amount = Double.parseDouble(amountText);
                        selectedRevenue.setAmount(amount);
                    } catch (NumberFormatException e) {
                        showAlert("Invalid Input", "Please enter a valid amount.");
                        return;
                    }
                } else {
                    showAlert("Invalid Input", "Please enter an amount.");
                    return;
                }

                if (selectedRevenue.update()) {
                    displayRevenue();
                    clearFields();
                    showAlert("Success", "Revenue updated successfully.");
                } else {
                    showAlert("Error", "Failed to update revenue.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "An error occurred while updating: " + e.getMessage());
            }
        } else {
            showAlert("No Selection", "Please select a revenue entry to update.");
        }
    }

    @FXML
    private void handleDelete() {
        Revenue selectedRevenue = revenueTable.getSelectionModel().getSelectedItem();
        if (selectedRevenue != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Revenue Entry");
            alert.setContentText("Are you sure you want to delete this revenue entry?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (selectedRevenue.delete()) {
                    displayRevenue();
                    clearFields();
                }
            }
        } else {
            showAlert("No Selection", "Please select a revenue entry to delete.");
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        revenueTable.getSelectionModel().clearSelection();
    }

    private void clearFields() {
        saleIdComboBox.setValue(null);
        feedIdComboBox.setValue(null);
        datePicker.setValue(null);
        categoryComboBox.setValue("Milk Sale");
        amountField.clear();

        // Set the appropriate enabled/disabled state based on category
        saleIdComboBox.setDisable(false);
        feedIdComboBox.setDisable(true);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/main_layout.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) revenueTable.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load dashboard: " + e.getMessage());
        }
    }
}