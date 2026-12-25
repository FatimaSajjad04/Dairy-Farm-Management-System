package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.AnimalDetailsController;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.NewAnimalController;
import com.dfms.dairy_farm_management_system.models.Animal;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;
import java.math.BigDecimal;

public class ManageAnimalController implements Initializable {
    @FXML
    private TableView<Animal> animals;

    @FXML
    private TableColumn<Animal, String> colAnimalId;
    @FXML
    private TableColumn<Animal, Integer> colBreedId;
    @FXML
    private TableColumn<Animal, String> colType;
    @FXML
    private TableColumn<Animal, Date> colBirthDate;
    @FXML
    private TableColumn<Animal, String> colGender;
    @FXML
    private TableColumn<Animal, BigDecimal> colWeight;
    @FXML
    private TableColumn<Animal, Date> colPurchaseDate;
    @FXML
    private TableColumn<Animal, BigDecimal> colPurchasePrice;
    @FXML
    private TableColumn<Animal, String> colParentId;
    @FXML
    private TableColumn<Animal, String> colActions;

    @FXML
    private ComboBox<String> export_combo;
    @FXML
    private TextField textField_search;
    @FXML
    private Button addNewRace_btn;
    private Connection connection = getConnection();
    private PreparedStatement preparedStatement;
    private Statement statement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            displayAnimals();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
        ObservableList<String> list = FXCollections.observableArrayList("PDF", "Excel");
        export_combo.setItems(list);
        handleSearch();
        export_combo.getSelectionModel().selectedItemProperty().addListener((observableValue, s, t1) -> {
            if (t1.equals("PDF")) {
                exportToPDF();
            } else {
                exportToExcel();
            }
        });
    }

    public ObservableList<Animal> getAnimals() {
        ObservableList<Animal> listAnimal = FXCollections.observableArrayList();
        String select_query = "SELECT * FROM Animal";
        try (PreparedStatement statement = connection.prepareStatement(select_query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Animal animal = new Animal();
                animal.setAnimalId(resultSet.getString("Animal_id"));
                animal.setBreedId(resultSet.getInt("Breed_id"));
                animal.setType(resultSet.getString("Type"));
                animal.setBirth_date(resultSet.getDate("birth_date"));
                animal.setGender(resultSet.getString("Gender"));
                animal.setWeight(resultSet.getBigDecimal("Weight"));
                animal.setPurchaseDate(resultSet.getDate("Purchase_date"));
                animal.setPurchasePrice(resultSet.getBigDecimal("Purchase_price"));
                animal.setParentId(resultSet.getString("Parent_id"));
                animal.setCreatedAt(resultSet.getTimestamp("created_at"));
                animal.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                listAnimal.add(animal);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return listAnimal;
    }

    public void refreshTableAnimal() {
        animals.setItems(getAnimals());
    }

    public void displayAnimals() throws SQLException {
        ObservableList<Animal> list = getAnimals();
        colAnimalId.setCellValueFactory(new PropertyValueFactory<>("animalId"));
        colBreedId.setCellValueFactory(new PropertyValueFactory<>("breedId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colBirthDate.setCellValueFactory(new PropertyValueFactory<>("birth_date"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colWeight.setCellValueFactory(new PropertyValueFactory<>("weight"));
        colPurchaseDate.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));
        colPurchasePrice.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));
        colParentId.setCellValueFactory(new PropertyValueFactory<>("parentId"));

        Callback<TableColumn<Animal, String>, TableCell<Animal, String>> cellFactory = (TableColumn<Animal, String> param) -> {
            final TableCell<Animal, String> cell = new TableCell<Animal, String>() {
                Image edit_img = new Image(getClass().getResourceAsStream("/images/edit.png"));
                Image delete_img = new Image(getClass().getResourceAsStream("/images/delete.png"));
                Image view_details_img = new Image(getClass().getResourceAsStream("/images/eye.png"));

                @Override
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        ImageView iv_view_details = new ImageView(view_details_img);
                        iv_view_details.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_view_details.setPreserveRatio(true);
                        iv_view_details.setSmooth(true);
                        iv_view_details.setCache(true);

                        ImageView iv_edit = new ImageView(edit_img);
                        iv_edit.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_edit.setPreserveRatio(true);
                        iv_edit.setSmooth(true);
                        iv_edit.setCache(true);

                        ImageView iv_delete = new ImageView(delete_img);
                        iv_delete.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_delete.setPreserveRatio(true);
                        iv_delete.setSmooth(true);
                        iv_delete.setCache(true);

                        HBox managebtn = new HBox(iv_view_details, iv_edit, iv_delete);
                        managebtn.setStyle("-fx-alignment:center");
                        HBox.setMargin(iv_view_details, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_delete, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_edit, new Insets(1, 1, 0, 3));

                        setGraphic(managebtn);

                        iv_delete.setOnMouseClicked((MouseEvent event) -> {
                            Animal animal = animals.getSelectionModel().getSelectedItem();
                            if (animal != null) {
                                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                                alert.setTitle("Delete Confirmation");
                                alert.setHeaderText("Are you sure you want to delete this Animal?");
                                Optional<ButtonType> result = alert.showAndWait();
                                if (result.isPresent() && result.get() == ButtonType.OK) {
                                    animal.delete();
                                    refreshTableAnimal();
                                    Alert alertInfo = new Alert(Alert.AlertType.INFORMATION);
                                    alertInfo.setTitle("Delete Animal");
                                    alertInfo.setHeaderText("Animal deleted successfully");
                                    alertInfo.showAndWait();
                                }
                            } else {
                                displayAlert("Error", "Please select an animal to delete", Alert.AlertType.ERROR);
                            }
                        });

                        iv_view_details.setOnMouseClicked((MouseEvent event) -> {
                            Animal animal = animals.getSelectionModel().getSelectedItem();
                            if (animal != null) {
                                FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/animal_details.fxml"));
                                Scene scene = null;
                                try {
                                    scene = new Scene(fxmlLoader.load());
                                    AnimalDetailsController controller = fxmlLoader.getController();
                                    controller.fetchAnimal(animal.getAnimalId(), animal.getBreedId(), animal.getBirth_date(), animal.getGender(), animal.getWeight(), animal.getPurchaseDate(), animal.getParentId());
                                    Stage stage = new Stage();
                                    stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                                    stage.setTitle("Animal Details");
                                    stage.setResizable(false);
                                    stage.setScene(scene);
                                    centerScreen(stage);
                                    stage.show();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                }
                            } else {
                                displayAlert("Error", "Please select an animal to view", Alert.AlertType.ERROR);
                            }
                        });

                        iv_edit.setOnMouseClicked((MouseEvent event) -> {
                            Animal animal = animals.getSelectionModel().getSelectedItem();
                            if (animal != null) {
                                FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/add_new_animal.fxml"));
                                Scene scene = null;
                                try {
                                    scene = new Scene(fxmlLoader.load());
                                    NewAnimalController newAnimalController = fxmlLoader.getController();
                                    newAnimalController.setUpdate(true);
                                    newAnimalController.fetchAnimal(animal.getAnimalId(), animal.getBreedName(), animal.getBirth_date(), animal.getGender(), animal.getType(), animal.getPurchaseDate(), animal.getWeight(), animal.getPurchasePrice(), animal.getParentId());

                                    Stage stage = new Stage();
                                    stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                                    stage.setTitle("Update Animal");
                                    stage.setResizable(false);
                                    stage.setScene(scene);
                                    centerScreen(stage);
                                    stage.show();
                                } catch (IOException e) {
                                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                    e.printStackTrace();
                                }
                            } else {
                                displayAlert("Error", "Please select an animal to edit", Alert.AlertType.ERROR);
                            }
                        });
                    }
                }
            };
            return cell;
        };

        colActions.setCellFactory(cellFactory);
        animals.setItems(list);
    }

    @FXML
    public void openAddNewAnimal(MouseEvent mouseEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/add_new_animal.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = new Stage();
        stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
        stage.setTitle("Add New Animal");
        stage.setResizable(false);
        stage.setScene(scene);
        centerScreen(stage);
        stage.show();
    }

    // Utility method to show alerts
    private void showAlert(String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void handleExportSelect() {
        String selectedExportOption = export_combo.getSelectionModel().getSelectedItem();

        if (selectedExportOption != null) {
            switch (selectedExportOption) {
                case "CSV":
                    exportToCSV();
                    break;
                case "PDF":
                    exportToPDF();
                    break;
                case "Excel":
                    exportToExcel();
                    break;
                default:
                    break;
            }
        } else {
            showAlert("No export option selected!", Alert.AlertType.WARNING);
        }
    }

    // Example export to CSV
    private void exportToCSV() {
        // Implement your logic to export the animals data to a CSV file
        // You can use a library like OpenCSV or simple file I/O for this.
        showAlert("CSV export not implemented yet.", Alert.AlertType.INFORMATION);
    }

    public void handleSearch() {
        ObservableList<Animal> listAnimal = getAnimals();
        FilteredList<Animal> filteredData = new FilteredList<>(listAnimal, p -> true);
        textField_search.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(animal -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                if (animal.getType() != null && animal.getType().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (animal.getAnimalId() != null && animal.getAnimalId().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (animal.getGender() != null && animal.getGender().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });
        SortedList<Animal> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(animals.comparatorProperty());
        animals.setItems(sortedData);
    }

    public void exportToPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                PdfPTable table = new PdfPTable(9); // Number of columns
                table.addCell("ID");
                table.addCell("Type");
                table.addCell("Breed");
                table.addCell("Birth Date");
                table.addCell("Gender");
                table.addCell("Weight");
                table.addCell("Purchase Date");
                table.addCell("Purchase Price");
                table.addCell("Parent ID");

                for (Animal animal : animals.getItems()) {
                    table.addCell(animal.getAnimalId() != null ? animal.getAnimalId() : "");
                    table.addCell(animal.getType() != null ? animal.getType() : "");
                    table.addCell(String.valueOf(animal.getBreedId()));
                    table.addCell(animal.getBirth_date() != null ? animal.getBirth_date().toString() : "");
                    table.addCell(animal.getGender() != null ? animal.getGender() : "");
                    table.addCell(animal.getWeight() != null ? animal.getWeight().toString() : "");
                    table.addCell(animal.getPurchaseDate() != null ? animal.getPurchaseDate().toString() : "");
                    table.addCell(animal.getPurchasePrice() != null ? animal.getPurchasePrice().toString() : "");
                    table.addCell(animal.getParentId() != null ? animal.getParentId() : "");
                }

                document.add(table);
                document.close();

                displayAlert("Success", "Animals exported successfully to PDF", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    void exportToExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Excel Files", ".xlsx"), new FileChooser.ExtensionFilter("CSV Files", ".csv"));
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                Workbook workbook = new XSSFWorkbook();
                Sheet sheet = workbook.createSheet("Animals");
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("Animal ID");
                header.createCell(1).setCellValue("Breed ID");
                header.createCell(2).setCellValue("Type");
                header.createCell(3).setCellValue("Birth Date");
                header.createCell(4).setCellValue("Gender");
                header.createCell(5).setCellValue("Weight");
                header.createCell(6).setCellValue("Purchase Date");
                header.createCell(7).setCellValue("Purchase Price");
                header.createCell(8).setCellValue("Parent ID");

                ObservableList<Animal> list = animals.getItems();

                for (Animal animal : list) {
                    Row row = sheet.createRow(list.indexOf(animal) + 1);
                    row.createCell(0).setCellValue(animal.getAnimalId() != null ? animal.getAnimalId() : "-");
                    row.createCell(1).setCellValue(animal.getBreedId());
                    row.createCell(2).setCellValue(animal.getType() != null ? animal.getType() : "-");
                    row.createCell(3).setCellValue(animal.getBirth_date() != null ? animal.getBirth_date().toString() : "-");
                    row.createCell(4).setCellValue(animal.getGender() != null ? animal.getGender() : "-");
                    row.createCell(5).setCellValue(animal.getWeight() != null ? animal.getWeight().toString() : "-");
                    row.createCell(6).setCellValue(animal.getPurchaseDate() != null ? animal.getPurchaseDate().toString() : "-");
                    row.createCell(7).setCellValue(animal.getPurchasePrice() != null ? animal.getPurchasePrice().toString() : "-");
                    row.createCell(8).setCellValue(animal.getParentId() != null ? animal.getParentId() : "-");
                }

                FileOutputStream fileOutputStream = new FileOutputStream(file);
                workbook.write(fileOutputStream);
                fileOutputStream.close();
                workbook.close();

                displayAlert("Success", "Animals exported successfully to Excel", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    public void refreshTable(MouseEvent mouseEvent) {
        refreshTableAnimal();
    }

    @FXML
    void openAddNewRace(MouseEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/add_new_breed.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = new Stage();
        stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
        stage.setTitle("Add New Race");
        stage.setResizable(false);
        stage.setScene(scene);
        centerScreen(stage);
        stage.show();
    }
}