package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.EmployeeDetailsController;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.UpdateEmployeeController;
import com.dfms.dairy_farm_management_system.models.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import org.apache.log4j.BasicConfigurator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class EmployeesController implements Initializable {
    // Fixed column count to match actual columns
    private static int COLUMNS_COUNT = 13; // Corrected to include Employee Type column
    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = getConnection();

    // Added to track current filter and search state
    private ObservableList<Employee> allEmployees = FXCollections.observableArrayList();

    @FXML
    private TableView<Employee> employees_table;

    @FXML
    private TableColumn<Employee, String> actions_col;

    @FXML
    private TableColumn<Employee, String> col_cin;

    @FXML
    private TableColumn<Employee, String> email_col;

    @FXML
    private TableColumn<Employee, String> first_name_col;

    @FXML
    private TableColumn<Employee, String> last_name_col;

    @FXML
    private TableColumn<Employee, String> salary_col;

    @FXML
    private TableColumn<Employee, String> employee_type_col;

    @FXML
    private Button search_btn;

    @FXML
    private TextField search_employee_input;

    @FXML
    private ComboBox<String> export_combo;

    @FXML
    private ComboBox<String> filterTypeCombo;

    @FXML
    private Button openAddNewEmployeeBtn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //this line of code is so important for the export !!!!
        BasicConfigurator.configure();

        ObservableList<String> list = FXCollections.observableArrayList("PDF", "Excel");
        export_combo.setItems(list);

        // Initialize filter dropdown
        filterTypeCombo.setItems(FXCollections.observableArrayList(
                "All Employees", "Regular Employees", "Veterinarians", "Milkers",
                "Cleaners", "Maintenance Staff", "Managers"));
        filterTypeCombo.setValue("All Employees");

        // Add listener for filter changes
        filterTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            // Clear search input when filter changes
            search_employee_input.clear();
            applyFilterAndSearch();
        });

        // Setup search functionality
        setupLiveSearch();

        // Initial display
        applyFilterAndSearch();

        //check what user select in the combo box
        export_combo.getSelectionModel().selectedItemProperty().addListener((observableValue, s, t1) -> {
            if (t1.equals("PDF")) {
                exportToPDF();
            } else {
                exportToExcel();
            }
        });
    }

    // Method to determine employee type from the database
    private String determineEmployeeType(int employeeId) {
        Connection con = getConnection();
        try {
            // Check each specialized employee table
            String[] tables = {"veterinarians", "milkers", "cleaners", "maintenance_staff", "managers"};
            String[] types = {"Veterinarian", "Milker", "Cleaner", "Maintenance Staff", "Manager"};

            for (int i = 0; i < tables.length; i++) {
                String query = "SELECT COUNT(*) FROM " + tables[i] + " WHERE Employee_id = ?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, employeeId);
                ResultSet rs = ps.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {
                    return types[i];
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Regular Employee";
    }

    //get all the employees
    public ObservableList<Employee> getEmployees() {
        ObservableList<Employee> list = FXCollections.observableArrayList();
        String query;
        String filterType = filterTypeCombo.getValue();

        // Filter based on employee type
        switch (filterType) {
            case "Veterinarians":
                query = "SELECT e.* FROM employees e JOIN veterinarians v ON e.Employee_id = v.Employee_id";
                break;

            case "Milkers":
                query = "SELECT e.* FROM employees e JOIN milkers m ON e.Employee_id = m.Employee_id";
                break;

            case "Cleaners":
                query = "SELECT e.* FROM employees e JOIN cleaners c ON e.Employee_id = c.Employee_id";
                break;

            case "Maintenance Staff":
                query = "SELECT e.* FROM employees e JOIN maintenance_staff ms ON e.Employee_id = ms.Employee_id";
                break;

            case "Managers":
                query = "SELECT e.* FROM employees e JOIN managers m ON e.Employee_id = m.Employee_id";
                break;

            case "Regular Employees":
                query = "SELECT e.* FROM employees e " +
                        "WHERE e.Employee_id NOT IN (" +
                        "SELECT v.Employee_id FROM veterinarians v UNION " +
                        "SELECT m.Employee_id FROM milkers m UNION " +
                        "SELECT c.Employee_id FROM cleaners c UNION " +
                        "SELECT ms.Employee_id FROM maintenance_staff ms UNION " +
                        "SELECT mgr.Employee_id FROM managers mgr" +
                        ")";
                break;

            default: // "All Employees"
                query = "SELECT e.* FROM employees e";
                break;
        }

        try {
            statement = connection.createStatement();
            ResultSet employees = statement.executeQuery(query);
            while (employees.next()) {
                Employee employee = createEmployeeFromResultSet(employees);
                // Set type explicitly for filtered types
                if (!filterType.equals("All Employees") && !filterType.equals("Regular Employees")) {
                    employee.setType(filterType);
                } else if (filterType.equals("Regular Employees")) {
                    employee.setType("Regular Employee");
                } else {
                    employee.setType(determineEmployeeType(employee.getEmployeeID()));
                }
                list.add(employee);
            }
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        }

        // Store all employees for search functionality
        allEmployees = FXCollections.observableArrayList(list);
        return list;
    }

    // Helper method to create Employee from ResultSet
    private Employee createEmployeeFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeID(rs.getInt("Employee_id"));
        employee.setCNIC(rs.getLong("CNIC"));
        employee.setEmail(rs.getString("email"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setGender(rs.getString("gender"));
        employee.setAddress(rs.getString("address"));
        employee.setSalary(rs.getFloat("salary"));
        employee.setHireDate(rs.getDate("hire_date"));
        employee.setStatus(rs.getString("Status"));
        employee.setShift(rs.getString("Shift"));
        employee.setContact(rs.getInt("Contact"));
        employee.setCreatedAt(rs.getTimestamp("created_at"));
        employee.setUpdatedAt(rs.getTimestamp("updated_at"));
        return employee;
    }

    private Employee getEmployeeById(int employeeId) {
        Employee employee = new Employee();
        String query = "SELECT * FROM employees WHERE Employee_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, employeeId);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                employee = createEmployeeFromResultSet(resultSet);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching employee with ID " + employeeId + ": " + e.getMessage());
            e.printStackTrace();
        }

        return employee;
    }

    //display all the employees in the table
    public void displayEmployees() {
        ObservableList<Employee> employees = getEmployees();

        // Fix: col_cin should display Employee ID, not CNIC
        col_cin.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        first_name_col.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        last_name_col.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        email_col.setCellValueFactory(new PropertyValueFactory<>("email"));
        salary_col.setCellValueFactory(new PropertyValueFactory<>("salary"));

        // Add employee type column
        employee_type_col.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));

        setupActionColumn();
        employees_table.setItems(employees);
    }

    // Separate method to set up action column - cleaner code
    private void setupActionColumn() {
        Callback<TableColumn<Employee, String>, TableCell<Employee, String>> cellFoctory = (TableColumn<Employee, String> param) -> {
            final TableCell<Employee, String> cell = new TableCell<Employee, String>() {
                Image edit_img = new Image(getClass().getResourceAsStream("/images/edit.png"));
                Image delete_img = new Image(getClass().getResourceAsStream("/images/delete.png"));
                Image view_details_img = new Image(getClass().getResourceAsStream("/images/eye.png"));

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    //that cell created only on non-empty rows
                    if (empty) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        ImageView iv_view_details = new ImageView();
                        iv_view_details.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_view_details.setImage(view_details_img);
                        iv_view_details.setPreserveRatio(true);
                        iv_view_details.setSmooth(true);
                        iv_view_details.setCache(true);

                        ImageView iv_edit = new ImageView();
                        iv_edit.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_edit.setImage(edit_img);
                        iv_edit.setPreserveRatio(true);
                        iv_edit.setSmooth(true);
                        iv_edit.setCache(true);

                        ImageView iv_delete = new ImageView();
                        iv_delete.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");
                        iv_delete.setImage(delete_img);
                        iv_delete.setPreserveRatio(true);
                        iv_delete.setSmooth(true);
                        iv_delete.setCache(true);

                        HBox managebtn = new HBox(iv_view_details, iv_edit, iv_delete);
                        managebtn.setStyle("-fx-alignment:center");
                        HBox.setMargin(iv_view_details, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_delete, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_edit, new Insets(1, 1, 0, 3));

                        setGraphic(managebtn);

                        //delete employee
                        iv_delete.setOnMouseClicked((MouseEvent event) -> {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                            alert.setTitle("Delete Employee");
                            alert.setHeaderText("Are you sure you want to delete this employee?");
                            Employee employee = employees_table.getSelectionModel().getSelectedItem();
                            Optional<ButtonType> result = alert.showAndWait();
                            if (result.get() == ButtonType.OK) {
                                try {
                                    // Handle deletion based on employee type
                                    String employeeType = determineEmployeeType(employee.getEmployeeID());
                                    boolean deleteSuccess = false;

                                    switch(employeeType) {
                                        case "Veterinarian":
                                            Veterinarian vet = Veterinarian.findById(employee.getEmployeeID());
                                            if (vet != null) {
                                                deleteSuccess = vet.delete();
                                            }
                                            break;

                                        case "Milker":
                                            Milker milker = Milker.findById(employee.getEmployeeID());
                                            if (milker != null) {
                                                deleteSuccess = milker.delete();
                                            }
                                            break;

                                        case "Cleaner":
                                            Cleaner cleaner = Cleaner.findById(employee.getEmployeeID());
                                            if (cleaner != null) {
                                                deleteSuccess = cleaner.delete();
                                            }
                                            break;

                                        case "Maintenance Staff":
                                            MaintenanceStaff staff = MaintenanceStaff.findById(employee.getEmployeeID());
                                            if (staff != null) {
                                                deleteSuccess = staff.delete();
                                            }
                                            break;

                                        case "Manager":
                                            Manager manager = Manager.findById(employee.getEmployeeID());
                                            if (manager != null) {
                                                deleteSuccess = manager.delete();
                                            }
                                            break;

                                        default:
                                            deleteSuccess = employee.delete();
                                            break;
                                    }

                                    if (deleteSuccess) {
                                        displayAlert("Success", "Employee deleted successfully", Alert.AlertType.INFORMATION);
                                        applyFilterAndSearch();
                                    } else {
                                        displayAlert("Error", "Failed to delete employee", Alert.AlertType.ERROR);
                                    }
                                } catch (Exception e) {
                                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                }
                            }
                        });

                        //update employee
                        iv_edit.setOnMouseClicked((MouseEvent event) -> {
                            Employee employee = employees_table.getSelectionModel().getSelectedItem();
                            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/update_employee.fxml"));
                            Scene scene = null;
                            try {
                                scene = new Scene(fxmlLoader.load());
                                UpdateEmployeeController controller = fxmlLoader.getController();
                                // Pass employee ID to load proper specialized type
                                controller.loadEmployeeData(employee.getEmployeeID());
                            } catch (IOException e) {
                                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                e.printStackTrace();
                            }
                            Stage stage = new Stage();
                            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                            stage.setTitle("Update Employee");
                            stage.setResizable(false);
                            stage.setScene(scene);
                            centerScreen(stage);
                            stage.show();
                        });

                        //view employee details
                        iv_view_details.setOnMouseClicked((MouseEvent event) -> {
                            Employee employee = employees_table.getSelectionModel().getSelectedItem();
                            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/employee_details.fxml"));
                            Scene scene = null;
                            try {
                                scene = new Scene(fxmlLoader.load());
                                EmployeeDetailsController controller = fxmlLoader.getController();
                                controller.fetchEmployee(employee);
                            } catch (IOException e) {
                                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                e.printStackTrace();
                            }
                            Stage stage = new Stage();
                            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                            stage.setTitle("Employee Details");
                            stage.setResizable(false);
                            stage.setScene(scene);
                            centerScreen(stage);
                            stage.show();
                        });
                    }
                }
            };
            return cell;
        };
        actions_col.setCellFactory(cellFoctory);
    }

    //add new employee
    public void openAddEmployee(MouseEvent mouseEvent) throws IOException {
        openNewWindow("Add Employee", "add_new_employee");
    }

    @FXML
    public void refreshTable() {
        employees_table.getItems().clear();
        search_employee_input.clear();
        filterTypeCombo.setValue("All Employees");
        applyFilterAndSearch();
    }

    // New method to combine filter and search functionality
    private void applyFilterAndSearch() {
        // Get filtered employees based on dropdown selection
        ObservableList<Employee> filteredEmployees = getEmployees();

        // Apply search filter on top of type filter
        String searchText = search_employee_input.getText();
        if (searchText != null && !searchText.trim().isEmpty()) {
            ObservableList<Employee> searchFilteredList = FXCollections.observableArrayList();
            for (Employee employee : filteredEmployees) {
                if (isEmployeeMatchingSearch(employee, searchText)) {
                    searchFilteredList.add(employee);
                }
            }
            filteredEmployees = searchFilteredList;
        }

        displayEmployeesInTable(filteredEmployees);
    }

    // Helper method to check if employee matches search criteria
    private boolean isEmployeeMatchingSearch(Employee employee, String searchText) {
        String lowercaseSearch = searchText.toLowerCase();
        return employee.getFirstName().toLowerCase().contains(lowercaseSearch) ||
                employee.getLastName().toLowerCase().contains(lowercaseSearch) ||
                String.valueOf(employee.getEmployeeID()).contains(searchText) || // Search by Employee ID
                String.valueOf(employee.getCNIC()).contains(searchText) || // Also allow search by CNIC
                employee.getEmail().toLowerCase().contains(lowercaseSearch) ||
                determineEmployeeType(employee.getEmployeeID()).toLowerCase().contains(lowercaseSearch);
    }

    // Separate method to display employees in table
    private void displayEmployeesInTable(ObservableList<Employee> employees) {
        // Fix: col_cin should display Employee ID, not CNIC
        col_cin.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        first_name_col.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        last_name_col.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        email_col.setCellValueFactory(new PropertyValueFactory<>("email"));
        salary_col.setCellValueFactory(new PropertyValueFactory<>("salary"));

        // Add employee type column
        employee_type_col.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));

        setupActionColumn();
        employees_table.setItems(employees);
    }

    // Improved live search method
    private void setupLiveSearch() {
        search_employee_input.textProperty().addListener((observable, oldValue, newValue) -> {
            applyFilterAndSearch();
        });
    }

    @FXML
    void searchEmployee(MouseEvent event) {
        applyFilterAndSearch();
    }

    void exportToExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"), new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                Workbook workbook = new XSSFWorkbook();
                Sheet sheet = workbook.createSheet("Employees");
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("Employee ID");
                header.createCell(1).setCellValue("First Name");
                header.createCell(2).setCellValue("Last Name");
                header.createCell(3).setCellValue("Gender");
                header.createCell(4).setCellValue("CNIC");
                header.createCell(5).setCellValue("Email");
                header.createCell(6).setCellValue("Address");
                header.createCell(7).setCellValue("Salary");
                header.createCell(8).setCellValue("Hire Date");
                header.createCell(9).setCellValue("Status");
                header.createCell(10).setCellValue("Shift");
                header.createCell(11).setCellValue("Contact");
                header.createCell(12).setCellValue("Employee Type");

                //get employees displayed in table
                ObservableList<Employee> employees = employees_table.getItems();

                int rowNum = 1;
                for (Employee employee : employees) {
                    Employee emp = getEmployeeById(employee.getEmployeeID());
                    String employeeType = determineEmployeeType(employee.getEmployeeID());

                    Row row = sheet.createRow(rowNum++);

                    row.createCell(0).setCellValue(emp.getEmployeeID());
                    row.createCell(1).setCellValue(emp.getFirstName() != null ? emp.getFirstName() : "-");
                    row.createCell(2).setCellValue(emp.getLastName() != null ? emp.getLastName() : "-");
                    row.createCell(3).setCellValue(emp.getGender() != null ?
                            (emp.getGender().equals("M") ? "Male" : "Female") : "-");
                    row.createCell(4).setCellValue(emp.getCNIC());
                    row.createCell(5).setCellValue(emp.getEmail() != null ? emp.getEmail() : "-");
                    row.createCell(6).setCellValue(emp.getAddress() != null ? emp.getAddress() : "-");
                    row.createCell(7).setCellValue(emp.getSalary() != 0 ?
                            NumberFormat.getNumberInstance().format(emp.getSalary()) : "-");
                    row.createCell(8).setCellValue(emp.getHireDate() != null ? emp.getHireDate().toString() : "-");
                    row.createCell(9).setCellValue(emp.getStatus() != null ? emp.getStatus() : "-");
                    row.createCell(10).setCellValue(emp.getShift() != null ? emp.getShift() : "-");
                    row.createCell(11).setCellValue(emp.getContact());
                    row.createCell(12).setCellValue(employeeType);

                    // Add specialized employee details as appropriate
                    switch(employeeType) {
                        case "Veterinarian":
                            Veterinarian vet = Veterinarian.findById(emp.getEmployeeID());
                            if (vet != null) {
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Specialization: " + vet.getSpecialization());
                                sheet.createRow(rowNum++).createCell(0).setCellValue("License Number: " + vet.getLicenseNumber());
                            }
                            break;

                        case "Milker":
                            Milker milker = Milker.findById(emp.getEmployeeID());
                            if (milker != null) {
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Cows Per Shift: " + milker.getCowsPerShift());
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Milking Speed: " + milker.getMilkingSpeed() + " liters/hour");
                            }
                            break;

                        case "Cleaner":
                            Cleaner cleaner = Cleaner.findById(emp.getEmployeeID());
                            if (cleaner != null) {
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Cleaning Area: " + cleaner.getCleaningArea());
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Hazardous Material Training: " +
                                        (cleaner.isHazardousMaterialTraining() ? "Yes" : "No"));
                            }
                            break;

                        case "Maintenance Staff":
                            MaintenanceStaff staff = MaintenanceStaff.findById(emp.getEmployeeID());
                            if (staff != null) {
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Specialization: " + staff.getSpecialization());
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Licensed: " + (staff.isLicensed() ? "Yes" : "No"));
                            }
                            break;

                        case "Manager":
                            Manager manager = Manager.findById(emp.getEmployeeID());
                            if (manager != null) {
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Department: " + manager.getDepartment());
                                sheet.createRow(rowNum++).createCell(0).setCellValue("Management Certification: " +
                                        (manager.isHasManagementCertification() ? "Yes" : "No"));
                            }
                            break;
                    }

                    // Add a blank row between employees
                    rowNum++;
                }
                // Auto-size columns for better visibility
                for (int i = 0; i < 13; i++) {
                    sheet.autoSizeColumn(i);
                }
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                workbook.write(fileOutputStream);
                workbook.close();

                displayAlert("Success", "Employees exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    void exportToPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                Document document = new Document();
                //change document orientation to landscape
                document.setPageSize(PageSize.A4.rotate());

                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();
                try {
                    Paragraph title = new Paragraph("Employees List", FontFactory.getFont(FontFactory.COURIER_BOLD, 20, BaseColor.BLACK));
                    Paragraph text = new Paragraph("This is the list of the employees", FontFactory.getFont(FontFactory.COURIER, 14, BaseColor.BLACK));

                    //center paragraph
                    title.setAlignment(Element.ALIGN_CENTER);
                    text.setAlignment(Element.ALIGN_CENTER);
                    title.setSpacingAfter(30);
                    text.setSpacingAfter(30);

                    document.add(title);
                    document.add(text);
                } catch (Exception e) {
                    e.printStackTrace();
                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                }
                PdfPTable table = new PdfPTable(COLUMNS_COUNT);

                //change pdf orientation to landscape
                table.setWidthPercentage(100);
                table.setSpacingBefore(11f);
                table.setSpacingAfter(11f);
                float[] colWidth = new float[COLUMNS_COUNT];
                for (int i = 0; i < COLUMNS_COUNT; i++) {
                    colWidth[i] = 2f;
                }

                //add table header
                table.addCell(new PdfPCell(new Paragraph("Employee ID", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("First Name", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Last Name", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Gender", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("CNIC", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Email", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Address", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Salary", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Hire Date", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Status", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Shift", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Contact", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Employee Type", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);

                //add padding to cells
                table.getDefaultCell().setPadding(3);
                table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
                table.getDefaultCell().setVerticalAlignment(Element.ALIGN_MIDDLE);

                //get employees displayed in table
                ObservableList<Employee> employees = employees_table.getItems();

                for (Employee employee : employees) {
                    Employee emp = getEmployeeById(employee.getEmployeeID());
                    String employeeType = determineEmployeeType(employee.getEmployeeID());

                    String employeeId = emp.getEmployeeID() != 0 ? String.valueOf(emp.getEmployeeID()) : "-";
                    String firstName = emp.getFirstName() != null ? emp.getFirstName() : "-";
                    String lastName = emp.getLastName() != null ? emp.getLastName() : "-";
                    String gender = emp.getGender() != null ? emp.getGender() : "-";
                    String cnic = emp.getCNIC() != 0 ? String.valueOf(emp.getCNIC()) : "-";
                    String email = emp.getEmail() != null ? emp.getEmail() : "-";
                    String address = emp.getAddress() != null ? emp.getAddress() : "-";
                    String salary = emp.getSalary() != 0 ? NumberFormat.getNumberInstance().format(emp.getSalary()) : "-";
                    String hireDate = emp.getHireDate() != null ? emp.getHireDate().toString() : "-";
                    String status = emp.getStatus() != null ? emp.getStatus() : "-";
                    String shift = emp.getShift() != null ? emp.getShift() : "-";
                    String contact = String.valueOf(emp.getContact());

                    table.addCell(new PdfPCell(new Paragraph(employeeId))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(firstName))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(lastName))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(gender))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(cnic))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(email))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(address))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(salary))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(hireDate))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(status))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(shift))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(contact))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(employeeType))).setPadding(5);

                    // Add specialized details in separate rows after each employee as needed
                    switch(employeeType) {
                        case "Veterinarian":
                            Veterinarian vet = Veterinarian.findById(emp.getEmployeeID());
                            if (vet != null) {
                                // Create a merged cell for special details
                                PdfPCell specialCell = new PdfPCell(new Paragraph(
                                        "Specialization: " + vet.getSpecialization() +
                                                "\nLicense Number: " + vet.getLicenseNumber(),
                                        FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.DARK_GRAY)));
                                specialCell.setColspan(COLUMNS_COUNT);
                                specialCell.setPadding(5);
                                table.addCell(specialCell);
                            }
                            break;

                        case "Milker":
                            Milker milker = Milker.findById(emp.getEmployeeID());
                            if (milker != null) {
                                PdfPCell specialCell = new PdfPCell(new Paragraph(
                                        "Cows Per Shift: " + milker.getCowsPerShift() +
                                                "\nMilking Speed: " + milker.getMilkingSpeed() + " liters/hour",
                                        FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.DARK_GRAY)));
                                specialCell.setColspan(COLUMNS_COUNT);
                                specialCell.setPadding(5);
                                table.addCell(specialCell);
                            }
                            break;

                        case "Cleaner":
                            Cleaner cleaner = Cleaner.findById(emp.getEmployeeID());
                            if (cleaner != null) {
                                PdfPCell specialCell = new PdfPCell(new Paragraph(
                                        "Cleaning Area: " + cleaner.getCleaningArea() +
                                                "\nHazardous Material Training: " + (cleaner.isHazardousMaterialTraining() ? "Yes" : "No"),
                                        FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.DARK_GRAY)));
                                specialCell.setColspan(COLUMNS_COUNT);
                                specialCell.setPadding(5);
                                table.addCell(specialCell);
                            }
                            break;

                        case "Maintenance Staff":
                            MaintenanceStaff staff = MaintenanceStaff.findById(emp.getEmployeeID());
                            if (staff != null) {
                                PdfPCell specialCell = new PdfPCell(new Paragraph(
                                        "Specialization: " + staff.getSpecialization() +
                                                "\nLicensed: " + (staff.isLicensed() ? "Yes" : "No"),
                                        FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.DARK_GRAY)));
                                specialCell.setColspan(COLUMNS_COUNT);
                                specialCell.setPadding(5);
                                table.addCell(specialCell);
                            }
                            break;

                        case "Manager":
                            Manager manager = Manager.findById(emp.getEmployeeID());
                            if (manager != null) {
                                PdfPCell specialCell = new PdfPCell(new Paragraph(
                                        "Department: " + manager.getDepartment() +
                                                "\nManagement Certification: " + (manager.isHasManagementCertification() ? "Yes" : "No"),
                                        FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.DARK_GRAY)));
                                specialCell.setColspan(COLUMNS_COUNT);
                                specialCell.setPadding(5);
                                table.addCell(specialCell);
                            }
                            break;
                    }
                }

                document.add(table);
                document.close();
                displayAlert("Success", "Employees exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
}
