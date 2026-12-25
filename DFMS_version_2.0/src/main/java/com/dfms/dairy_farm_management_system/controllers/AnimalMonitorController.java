package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.*;
import com.dfms.dairy_farm_management_system.models.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import static com.dfms.dairy_farm_management_system.helpers.Helper.*;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.*;

public class AnimalMonitorController implements Initializable {
    // Health Record tab
    @FXML private TextField healthRecordSearch;
    @FXML private Button healthRecordSearchButton;
    @FXML private Button newHealthRecordButton;
    @FXML private TableView<HealthRecord> healthRecordTable;
    @FXML private TableColumn<HealthRecord, String> AnimalIdColhr;
    @FXML private TableColumn<HealthRecord, String> diagnosisCol;
    @FXML private TableColumn<HealthRecord, String> treatmentCol;
    @FXML private TableColumn<HealthRecord, Date> visitDateCol;
    @FXML private TableColumn<HealthRecord, String> healthRecordActionsCol;

    // Breeding Record tab
    @FXML private TextField breedingRecordSearch;
    @FXML private Button breedingRecordSearchButton;
    @FXML private Button newBreedingRecordButton;
    @FXML private TableView<BreedingRecord> breedingRecordTable;
    @FXML private TableColumn<BreedingRecord, String> motherIdCol;
    @FXML private TableColumn<BreedingRecord, String> fatherIdCol;
    @FXML private TableColumn<BreedingRecord, Date> serviceDateCol;
    @FXML private TableColumn<BreedingRecord, Date> expectedDeliveryDateCol;
    @FXML private TableColumn<BreedingRecord, String> breedingTypeCol;
    @FXML private TableColumn<BreedingRecord, String> breedingRecordActionsCol;


    // Vaccination tab
    @FXML private TextField vaccineSearch;
    @FXML private Button vaccineSearchButton;
    @FXML private Button newVaccinationButton;
    @FXML private TableView<Vaccination> vaccinationTable;
    @FXML private TableColumn<Vaccination, String> AnimalIdColvc;
    @FXML private TableColumn<Vaccination, String> vaccineNameCol;
    @FXML private TableColumn<Vaccination, String> ResponsibleNameCol;
    @FXML private TableColumn<Vaccination, Date> vaccinationDateCol;
    @FXML private TableColumn<Vaccination, String> vaccinationActions;

    // Feed Schedule tab
    @FXML private Button feedScheduleSearchButton;
    @FXML private Button newFeedScheduleButton;
    @FXML private TextField feedScheduleSearch;
    @FXML private TableView<FeedSchedule> feedScheduleTable;
    @FXML private TableColumn<FeedSchedule, String> AnimalIdColfs;
    @FXML private TableColumn<FeedSchedule, String> feedNameColFS;
    @FXML private TableColumn<FeedSchedule, Date> dateColFS;
    @FXML private TableColumn<FeedSchedule, Double> quantityColFS;
    @FXML private TableColumn<FeedSchedule, String> employeeColFS;
    @FXML private TableColumn<FeedSchedule, String> timeSlotColFS;
    @FXML private TableColumn<FeedSchedule, String> feedScheduleActionsCol;

    private boolean isSearchingForRecords = false;
    private boolean isSearchingForBreedingRecords = false;
    private boolean isSearchingForVaccinations = false;
    private boolean isSearchingForFeedSchedules = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        displayHealthRecords(getHealthRecords());
        displayBreedingRecords(getBreedingRecords());
        displayVaccinations(getVaccinations());
        displayFeedSchedules(getFeedSchedules());
    }

    // Health Record methods
    public ObservableList<HealthRecord> getHealthRecords() {
        ObservableList<HealthRecord> records = FXCollections.observableArrayList();
        String query = "SELECT * FROM HealthRecords";
        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                HealthRecord record = new HealthRecord();
                record.setHealthRecord_id(resultSet.getInt("HealthRecord_id"));
                record.setAnimal_id(resultSet.getString("Animal_id"));
                record.setVisitDate(resultSet.getDate("VisitDate"));
                record.setDiagnosis(resultSet.getString("Diagnosis"));
                record.setTreatment(resultSet.getString("Treatment"));
                record.setEmployee_id(resultSet.getInt("Employee_id"));
                record.setNextCheckupDate(resultSet.getDate("NextCheckupDate"));
                record.setCreated_at(resultSet.getTimestamp("created_at"));
                record.setUpdated_at(resultSet.getTimestamp("updated_at"));
                records.add(record);
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return records;
    }

    public void displayHealthRecords(ObservableList<HealthRecord> records) {
        AnimalIdColhr.setCellValueFactory(new PropertyValueFactory<>("Animal_id"));
        diagnosisCol.setCellValueFactory(new PropertyValueFactory<>("Diagnosis"));
        treatmentCol.setCellValueFactory(new PropertyValueFactory<>("Treatment"));
        visitDateCol.setCellValueFactory(new PropertyValueFactory<>("VisitDate"));

        healthRecordActionsCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = createButton("/images/edit.png");
            private final Button deleteBtn = createButton("/images/delete.png");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);

                    deleteBtn.setOnAction(e -> {
                        HealthRecord record = getTableView().getItems().get(getIndex());
                        handleDeleteHealthRecord(record);
                    });

                    editBtn.setOnAction(e -> {
                        HealthRecord record = getTableView().getItems().get(getIndex());
                        handleEditHealthRecord(record);
                    });
                }
            }
        });

        healthRecordTable.setItems(records);
    }

    private void handleDeleteHealthRecord(HealthRecord record) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this health record?",
                ButtonType.YES, ButtonType.NO);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                record.delete();
                healthRecordTable.getItems().remove(record);
            }
        });
    }

    private void handleEditHealthRecord(HealthRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/edit_health_record.fxml")); // Corrected path
            Parent root = loader.load();

            // Pass the selected vaccination record to the controller
            HealthRecordController controller = loader.getController();
            controller.initData(record);

            // Create and display the popup
            Stage stage = new Stage();
            stage.setTitle("Edit Health Record");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            stage.setResizable(false);
            centerScreen(stage);
            stage.showAndWait();

            // Refresh the vaccination table after editing
            displayHealthRecords(getHealthRecords());
        } catch (IOException e) {
            displayAlert("Error", "Could not open vaccination editor: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }


    // Breeding Record methods
    public ObservableList<BreedingRecord> getBreedingRecords() {
        ObservableList<BreedingRecord> records = FXCollections.observableArrayList();
        String query = "SELECT br.*, e.* FROM breeding_record br " +
                "LEFT JOIN employees e ON br.handled_by = e.Employee_id";

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                BreedingRecord record = new BreedingRecord();
                Animal mother = new Animal();
                mother.setAnimalId(resultSet.getString("mother_id"));
                Animal father = new Animal();
                father.setAnimalId(resultSet.getString("father_id"));

                // Create and set employee data
                Employee employee = new Employee();
                employee.setEmployeeID(resultSet.getInt("employee_id"));
                employee.setFirstName(resultSet.getString("first_name"));
                employee.setLastName(resultSet.getString("last_name"));
                employee.setGender(resultSet.getString("gender"));
                employee.setCNIC(resultSet.getLong("CNIC"));
                employee.setEmail(resultSet.getString("email"));
                employee.setAddress(resultSet.getString("address"));
                employee.setSalary(resultSet.getFloat("salary"));
                employee.setHireDate(resultSet.getDate("hire_date"));
                employee.setStatus(resultSet.getString("Status"));
                employee.setShift(resultSet.getString("Shift"));
                employee.setContact(resultSet.getInt("Contact"));

                record.setBreeding_id(resultSet.getInt("breeding_id"));
                record.setMother(mother);
                record.setFather(father);
                record.setHandled_by(employee);
                record.setDate_of_service(resultSet.getDate("date_of_service"));
                record.setExpected_delivery_date(resultSet.getDate("expected_delivery_date"));
                record.setBirthType(resultSet.getString("birthType"));
                record.setMethod(resultSet.getString("method"));
                record.setPregnancy_status(resultSet.getBoolean("pregnancy_status"));
                record.setHealth_status(resultSet.getString("health_status"));

                records.add(record);
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return records;
    }
    @FXML
    public void openAddFeedSchedule(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/add_feed_schedule.fxml")); // Adjust path if needed
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Add New Feed Schedule");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            centerScreen(stage);
            stage.showAndWait();
            displayFeedSchedules(getFeedSchedules()); // Refresh the table after adding
        } catch (IOException e) {
            displayAlert("Error", "Could not open Add New Feed Schedule window", javafx.scene.control.Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    public void displayBreedingRecords(ObservableList<BreedingRecord> records) {
        motherIdCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMother() != null ?
                        cellData.getValue().getMother().getAnimalId() : ""));

        fatherIdCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFather() != null ?
                        cellData.getValue().getFather().getAnimalId() : ""));

        serviceDateCol.setCellValueFactory(new PropertyValueFactory<>("date_of_service"));
        expectedDeliveryDateCol.setCellValueFactory(new PropertyValueFactory<>("expected_delivery_date"));
        breedingTypeCol.setCellValueFactory(new PropertyValueFactory<>("birthType"));

        breedingRecordActionsCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = createButton("/images/edit.png");
            private final Button deleteBtn = createButton("/images/delete.png");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);

                    deleteBtn.setOnAction(e -> {
                        BreedingRecord record = getTableView().getItems().get(getIndex());
                        handleDeleteBreedingRecord(record);
                    });

                    editBtn.setOnAction(e -> {
                        BreedingRecord record = getTableView().getItems().get(getIndex());
                        handleEditBreedingRecord(record);
                    });
                }
            }
        });

        breedingRecordTable.setItems(records);
    }

    private void handleDeleteBreedingRecord(BreedingRecord record) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this breeding record?",
                ButtonType.YES, ButtonType.NO);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                record.delete();
                breedingRecordTable.getItems().remove(record);
            }
        });
    }

    private void handleEditBreedingRecord(BreedingRecord record) {
        try {
            System.out.println("DEBUG: Starting handleEditBreedingRecord");
            System.out.println("DEBUG: Record class = " + record.getClass().getName());

            URL fxmlUrl = getClass().getResource("/com/dfms/dairy_farm_management_system/popups/Update_breeding_record.fxml");
            System.out.println("DEBUG: FXML URL = " + fxmlUrl);

            if (fxmlUrl == null) {
                displayAlert("Error", "Could not find FXML file", Alert.AlertType.ERROR);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            UpdateBreedingRecordController controller = loader.getController();
            
            // Set the current record in the controller
            controller.setCurrentRecord(record);
            
            // Create and display the popup
            Stage stage = new Stage();
            stage.setTitle("Edit Breeding Record");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
            stage.setResizable(false);
            centerScreen(stage);
            stage.showAndWait();

            // Refresh the breeding records table after editing
            displayBreedingRecords(getBreedingRecords());
        } catch (Exception e) {
            System.out.println("DEBUG: Exception in handleEditBreedingRecord: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            displayAlert("Error", "Could not open breeding record editor: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Vaccination methods
    public ObservableList<Vaccination> getVaccinations() {
        ObservableList<Vaccination> vaccinations = FXCollections.observableArrayList();
        String query = "SELECT v.*, e.first_name + ' ' + e.last_name as employee_name FROM vaccination v " +
                "LEFT JOIN employees e ON v.administered_by = e.employee_id";

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                Vaccination vaccination = new Vaccination();
                vaccination.setVaccination_id(resultSet.getInt("vaccination_id"));
                vaccination.setAnimal_id(resultSet.getString("Animal_id"));
                vaccination.setVaccination_name(resultSet.getString("vaccination_name"));
                //vaccination.setAdministered_by(resultSet.getInt("administered_by"));
                vaccination.setAdministered_by(Employee.getEmployeeById(resultSet.getInt("administered_by")));
                vaccination.setVaccination_date(resultSet.getDate("vaccination_date"));
                vaccination.setDose(resultSet.getDouble("dose"));
                vaccination.setNext_due_date(resultSet.getDate("next_due_date"));
                vaccinations.add(vaccination);
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return vaccinations;
    }

    public void displayVaccinations(ObservableList<Vaccination> vaccinations) {
        AnimalIdColvc.setCellValueFactory(new PropertyValueFactory<>("Animal_id"));
        vaccineNameCol.setCellValueFactory(new PropertyValueFactory<>("vaccination_name"));
        ResponsibleNameCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getAdministered_by().getFirstName() + " " +
                                cellData.getValue().getAdministered_by().getLastName()
                ));        vaccinationDateCol.setCellValueFactory(new PropertyValueFactory<>("vaccination_date"));

        vaccinationActions.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = createButton("/images/edit.png");
            private final Button deleteBtn = createButton("/images/delete.png");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);

                    deleteBtn.setOnAction(e -> {
                        Vaccination vaccination = getTableView().getItems().get(getIndex());
                        handleDeleteVaccination(vaccination);
                    });

                    editBtn.setOnAction(e -> {
                        Vaccination vaccination = getTableView().getItems().get(getIndex());
                        handleEditVaccination(vaccination);
                    });
                }
            }
        });

        vaccinationTable.setItems(vaccinations);
    }

    private void handleDeleteVaccination(Vaccination vaccination) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this vaccination record?",
                ButtonType.YES, ButtonType.NO);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                vaccination.delete();
                vaccinationTable.getItems().remove(vaccination);
            }
        });
    }

    private void handleEditVaccination(Vaccination vaccination) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/edit_vaccination.fxml")); // Corrected path
            Parent root = loader.load();

            // Pass the selected vaccination record to the controller
            VaccinationController controller = loader.getController();
            controller.initData(vaccination);

            // Create and display the popup
            Stage stage = new Stage();
            stage.setTitle("Edit Vaccination");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            stage.setResizable(false);
            centerScreen(stage);
            stage.showAndWait();

            // Refresh the vaccination table after editing
            displayVaccinations(getVaccinations());
        } catch (IOException e) {
            displayAlert("Error", "Could not open vaccination editor: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // Feed Schedule methods
    public ObservableList<FeedSchedule> getFeedSchedules() {
        ObservableList<FeedSchedule> schedules = FXCollections.observableArrayList();
        String query = "SELECT fs.*, fi.FeedName, e.first_name + ' ' + e.last_name as employee_name " +
                "FROM feed_schedule fs " +
                "LEFT JOIN FeedInventory fi ON fs.Feed_id = fi.Feed_id " +
                "LEFT JOIN Employees e ON fs.Employee_id = e.Employee_id " +
                "ORDER BY fs.Schedule_id ASC";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                FeedSchedule schedule = new FeedSchedule();
                schedule.setScheduleId(resultSet.getInt("Schedule_id"));
                schedule.setAnimalId(resultSet.getString("Animal_id"));
                schedule.setFeedId(resultSet.getInt("Feed_id"));
                schedule.setFeedName(resultSet.getString("FeedName"));
                schedule.setDate(resultSet.getDate("Date"));
                schedule.setQuantityGiven(resultSet.getDouble("Quantity_given"));
                schedule.setEmployeeId(resultSet.getInt("Employee_id"));
                schedule.setTimeSlot(resultSet.getString("Time_slot"));
                schedule.setCreatedAt(resultSet.getTimestamp("created_at"));
                schedule.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                schedules.add(schedule);
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return schedules;
    }

    public void displayFeedSchedules(ObservableList<FeedSchedule> schedules) {
        AnimalIdColfs.setCellValueFactory(new PropertyValueFactory<>("animalId"));
        feedNameColFS.setCellValueFactory(new PropertyValueFactory<>("feedName"));
        dateColFS.setCellValueFactory(new PropertyValueFactory<>("date"));
        quantityColFS.setCellValueFactory(new PropertyValueFactory<>("quantityGiven"));
        employeeColFS.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        timeSlotColFS.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));

        feedScheduleActionsCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = createButton("/images/edit.png");
            private final Button deleteBtn = createButton("/images/delete.png");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);

                    deleteBtn.setOnAction(e -> {
                        FeedSchedule schedule = getTableView().getItems().get(getIndex());
                        handleDeleteFeedSchedule(schedule);
                    });

                    editBtn.setOnAction(e -> {
                        FeedSchedule schedule = getTableView().getItems().get(getIndex());
                        handleEditFeedSchedule(schedule);
                    });
                }
            }
        });

        feedScheduleTable.setItems(schedules);
    }

    private void handleDeleteFeedSchedule(FeedSchedule schedule) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this feed schedule?",
                ButtonType.YES, ButtonType.NO);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                schedule.delete();
                feedScheduleTable.getItems().remove(schedule);
            }
        });
    }
    @FXML
    public void openAddHealthRecord(MouseEvent event) {
        try {
            // Load the FXML file for adding a new health record
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/add_new_health_record.fxml"));
            Parent root = loader.load();

            // Create a new stage for the popup
            Stage stage = new Stage();
            stage.setTitle("Add New Health Record");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            centerScreen(stage);
            stage.showAndWait();

            // Refresh the health records table after the popup is closed
            displayHealthRecords(getHealthRecords());

        } catch (IOException e) {
            displayAlert("Error", "Could not open Add New Health Record window: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    public void openAddBreedingRecord(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/add_new_breeding_record.fxml")); // Adjust path if needed
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Add New Breeding Record");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            centerScreen(stage);
            stage.showAndWait();
            refreshData();
            // Refresh the table after adding
        } catch (IOException e) {
            displayAlert("Error", "Could not open Add New Breeding Record window", javafx.scene.control.Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    public void openAddVaccination(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dfms/dairy_farm_management_system/popups/add_new_vaccination.fxml")); // Adjust path if needed
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Add New Vaccination");
            stage.setScene(new Scene(root));
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png")); // Adjust path if needed
            centerScreen(stage);
            stage.showAndWait();
            refreshData();
            // Refresh the table after adding
        } catch (IOException e) {
            displayAlert("Error", "Could not open Add New Vaccination window", javafx.scene.control.Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    private void handleEditFeedSchedule(FeedSchedule schedule) {
        try {
            // Get the URL and check it's not null
            java.net.URL fxmlUrl = getClass().getResource("/com/dfms/dairy_farm_management_system/popups/update_feed_schedule.fxml");
            System.out.println("FXML URL: " + fxmlUrl);

            if (fxmlUrl == null) {
                displayAlert("Error", "FXML file not found!", Alert.AlertType.ERROR);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Scene scene = new Scene(loader.load());

            // Change this line:
            UpdateFeedScheduleController controller = loader.getController();
            controller.initData(schedule);  // Assuming this method exists in UpdateFeedScheduleController

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
            stage.setResizable(false);
            centerScreen(stage);
            stage.showAndWait();

            displayFeedSchedules(getFeedSchedules());
        } catch (IOException e) {
            displayAlert("Error", "Could not open feed schedule editor: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }


    //             FXMLLoader loader = new FXMLLoader(getClass().getResource("resources/com/dfms/dairy_farm_management_system/popups/update_feed_schedule.fxml")); // Corrected path
    // Utility methods
    private Button createButton(String imagePath) {
        Button button = new Button();
        button.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

        ImageView imageView = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
        imageView.setFitHeight(16);
        imageView.setFitWidth(16);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        button.setGraphic(imageView);
        return button;
    }

    // Search methods
    @FXML
    public void searchHealthRecords() {
        String searchTerm = healthRecordSearch.getText().trim();
        if (!searchTerm.isEmpty()) {
            isSearchingForRecords = true;
            displayHealthRecords(searchForHealthRecords(searchTerm));
        } else {
            isSearchingForRecords = false;
            displayHealthRecords(getHealthRecords());
        }
    }

    @FXML
    public void searchBreedingRecords() {
        String searchTerm = breedingRecordSearch.getText().trim();
        if (!searchTerm.isEmpty()) {
            isSearchingForBreedingRecords = true;
            displayBreedingRecords(searchForBreedingRecords(searchTerm));
        } else {
            isSearchingForBreedingRecords = false;
            displayBreedingRecords(getBreedingRecords());
        }
    }

    @FXML
    public void searchVaccinations() {
        String searchTerm = vaccineSearch.getText().trim();
        if (!searchTerm.isEmpty()) {
            isSearchingForVaccinations = true;
            displayVaccinations(searchForVaccinations(searchTerm));
        } else {
            isSearchingForVaccinations = false;
            displayVaccinations(getVaccinations());
        }
    }

    @FXML
    public void searchFeedSchedules() {
        String searchTerm = feedScheduleSearch.getText().trim();
        if (!searchTerm.isEmpty()) {
            isSearchingForFeedSchedules = true;
            displayFeedSchedules(searchForFeedSchedules(searchTerm));
        } else {
            isSearchingForFeedSchedules = false;
            displayFeedSchedules(getFeedSchedules());
        }
    }

    // Search helper methods
    private ObservableList<HealthRecord> searchForHealthRecords(String searchTerm) {
        ObservableList<HealthRecord> records = FXCollections.observableArrayList();
        String query = "SELECT * FROM HealthRecords WHERE " +
                "Animal_id LIKE ? OR " +
                "Diagnosis LIKE ? OR " +
                "Treatment LIKE ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                HealthRecord record = new HealthRecord();
                record.setHealthRecord_id(resultSet.getInt("HealthRecord_id"));
                record.setAnimal_id(resultSet.getString("Animal_id"));
                record.setVisitDate(resultSet.getDate("VisitDate"));
                record.setDiagnosis(resultSet.getString("Diagnosis"));
                record.setTreatment(resultSet.getString("Treatment"));
                record.setEmployee_id(resultSet.getInt("Employee_id"));
                record.setNextCheckupDate(resultSet.getDate("NextCheckupDate"));
                record.setCreated_at(resultSet.getTimestamp("created_at"));
                record.setUpdated_at(resultSet.getTimestamp("updated_at"));
                records.add(record);
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return records;
    }

    private ObservableList<BreedingRecord> searchForBreedingRecords(String searchTerm) {
        ObservableList<BreedingRecord> records = FXCollections.observableArrayList();
        String query = "SELECT * FROM breeding_record WHERE " +
                "mother_id LIKE ? OR " +
                "father_id LIKE ? OR " +
                "birthType LIKE ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                BreedingRecord record = new BreedingRecord();
                Animal mother = new Animal();
                mother.setAnimalId(resultSet.getString("mother_id"));
                Animal father = new Animal();
                father.setAnimalId(resultSet.getString("father_id"));

                record.setBreeding_id(resultSet.getInt("breeding_id"));
                record.setMother(mother);
                record.setFather(father);
                record.setDate_of_service(resultSet.getDate("date_of_service"));
                record.setExpected_delivery_date(resultSet.getDate("expected_delivery_date"));
                record.setBirthType(resultSet.getString("birthType"));
                record.setMethod(resultSet.getString("method"));
                record.setPregnancy_status(resultSet.getBoolean("pregnancy_status"));
                record.setHealth_status(resultSet.getString("health_status"));

                records.add(record);
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return records;
    }

    private ObservableList<Vaccination> searchForVaccinations(String searchTerm) {
        ObservableList<Vaccination> vaccinations = FXCollections.observableArrayList();
        String query = "SELECT v.*, e.first_name + ' ' + e.last_name as employee_name FROM vaccination v " +
                "LEFT JOIN employees e ON v.administered_by = e.Employee_id " +
                "WHERE v.animal_id LIKE ? OR " +
                "v.vaccination_name LIKE ? OR " +
                "employee_name LIKE ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Vaccination vaccination = new Vaccination();
                vaccination.setVaccination_id(resultSet.getInt("vaccination_id"));
                vaccination.setAnimal_id(resultSet.getString("Animal_id"));
                vaccination.setVaccination_name(resultSet.getString("vaccination_name"));
                vaccination.setAdministered_by((Employee.getEmployeeById(resultSet.getInt("administered_by"))));;

                //vaccination.setAdministered_by(resultSet.getInt("administered_by"));
                vaccination.setVaccination_date(resultSet.getDate("vaccination_date"));
                vaccination.setDose(resultSet.getDouble("dose"));
                vaccination.setNext_due_date(resultSet.getDate("next_due_date"));
                vaccinations.add(vaccination);
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return vaccinations;
    }

    private ObservableList<FeedSchedule> searchForFeedSchedules(String searchTerm) {
        ObservableList<FeedSchedule> schedules = FXCollections.observableArrayList();
        String query = "SELECT fs.*, fi.FeedName, e.first_name + ' ' + e.last_name as employee_name " +
                "FROM feed_schedule fs " +
                "LEFT JOIN FeedInventory fi ON fs.Feed_id = fi.Feed_id " +
                "LEFT JOIN Employees e ON fs.Employee_id = e.Employee_id " +

                "WHERE fs.Animal_id LIKE ? OR " +
                "fi.FeedName LIKE ? OR " +
                "(e.first_name + ' ' + e.last_name) LIKE ? OR " +
                "fs.Time_slot LIKE ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                FeedSchedule schedule = new FeedSchedule();
                schedule.setScheduleId(resultSet.getInt("Schedule_id"));
                schedule.setAnimalId(resultSet.getString("Animal_id"));
                schedule.setFeedId(resultSet.getInt("Feed_id"));
                schedule.setFeedName(resultSet.getString("FeedName"));
                schedule.setDate(resultSet.getDate("Date"));
                schedule.setQuantityGiven(resultSet.getDouble("Quantity_given"));
                schedule.setEmployeeId(resultSet.getInt("Employee_id"));
                schedule.setTimeSlot(resultSet.getString("Time_slot"));
                schedule.setCreatedAt(resultSet.getTimestamp("created_at"));
                schedule.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            disconnect();
        }
        return schedules;
    }
    public void refreshData() {
        displayHealthRecords(getHealthRecords());
        displayBreedingRecords(getBreedingRecords());
        displayVaccinations(getVaccinations());
        displayFeedSchedules(getFeedSchedules());
    }
}