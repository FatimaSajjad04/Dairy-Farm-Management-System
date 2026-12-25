package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.EmployeeDetailsController;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.UpdateEmployeeController;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.UpdateUserController;
import com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers.UserDetailsController;
import com.dfms.dairy_farm_management_system.models.Employee;

import com.dfms.dairy_farm_management_system.models.User;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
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
import java.util.Optional;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class UsersController implements Initializable {
    private static final int COLUMNS_COUNT = 9;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //this line of code is so important for the export !!!!
        BasicConfigurator.configure();

        ObservableList<String> list = FXCollections.observableArrayList("PDF", "Excel");
        export_combo.setItems(list);
        displayUsers();
        liveSearch(search_user_input, users_table);

        //check what user select in the combo box
        export_combo.getSelectionModel().selectedItemProperty().addListener((observableValue, s, t1) -> {
            if (t1 != null) {
                if (t1.equals("PDF")) {
                    exportToPDF();
                } else {
                    exportToExcel();
                }
            }
        });
    }

    private Statement statement;
    private PreparedStatement preparedStatement;
    private Connection connection = getConnection();

    @FXML private TableView<User> users_table;
    @FXML private TableColumn<User, String> actions_col;
    @FXML private TableColumn<User, Integer> col_id;
    @FXML private TableColumn<User, String> username_col;
    @FXML private TableColumn<User, Integer> employee_id_col;
    @FXML private TableColumn<User, String> status_col;
    @FXML private Button search_btn;
    @FXML private TextField search_user_input;
    @FXML private ComboBox<String> export_combo;
    @FXML private Button openAddNewUserBtn;

    //get all the users with proper error handling for dates
    public ObservableList<User> getUsers() {
        ObservableList<User> list = FXCollections.observableArrayList();
        // Enhanced query to get employee details as well
        String query = "SELECT u.*, e.first_name, e.last_name FROM users u " +
                "LEFT JOIN employees e ON u.employee_id = e.Employee_id";

        try {
            statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                User user = new User();
                user.setUserId(resultSet.getInt("user_id"));
                user.setUsername(resultSet.getString("username"));

                // Create and set employee with ID and name
                Employee employee = new Employee();
                employee.setEmployeeID(resultSet.getInt("employee_id"));
                employee.setFirstName(resultSet.getString("first_name"));
                employee.setLastName(resultSet.getString("last_name"));
                user.setEmployee(employee);

                // Handle Timestamps with null checks
                Timestamp lastLogin = resultSet.getTimestamp("last_login");
                if (lastLogin != null) {
                    user.setLastLogin(lastLogin);
                }

                user.setStatus(resultSet.getString("status"));

                Timestamp createdAt = resultSet.getTimestamp("created_at");
                if (createdAt != null) {
                    user.setCreatedAt(createdAt);
                }

                Timestamp updatedAt = resultSet.getTimestamp("updated_at");
                if (updatedAt != null) {
                    user.setUpdatedAt(updatedAt);
                }

                list.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Failed to load users: " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return list;
    }

    //display all the users in the table
    public void displayUsers() {
        ObservableList<User> users = getUsers();
        col_id.setCellValueFactory(new PropertyValueFactory<>("userId"));
        username_col.setCellValueFactory(new PropertyValueFactory<>("username"));

        // Fixed employee_id_col to properly access employee ID
        employee_id_col.setCellValueFactory(cellData -> {
            if (cellData.getValue().getEmployee() != null) {
                return new javafx.beans.property.SimpleObjectProperty<>(
                        cellData.getValue().getEmployee().getEmployeeID()
                );
            }
            return new javafx.beans.property.SimpleObjectProperty<>(0);
        });

        status_col.setCellValueFactory(new PropertyValueFactory<>("status"));

        Callback<TableColumn<User, String>, TableCell<User, String>> cellFoctory = (TableColumn<User, String> param) -> {
            final TableCell<User, String> cell = new TableCell<User, String>() {
                Image edit_img = new Image(getClass().getResourceAsStream("/images/edit.png"));
                Image delete_img = new Image(getClass().getResourceAsStream("/images/delete.png"));
                Image view_details_img = new Image(getClass().getResourceAsStream("/images/eye.png"));
                Button edit_btn = new Button();
                Button delete_btn = new Button();
                Button view_details_btn = new Button();

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    //that cell created only on non-empty rows
                    if (empty) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        ImageView iv_view_details = new ImageView();
                        iv_view_details.setImage(view_details_img);
                        iv_view_details.setPreserveRatio(true);
                        iv_view_details.setSmooth(true);
                        iv_view_details.setCache(true);

                        view_details_btn.setGraphic(iv_view_details);
                        view_details_btn.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");

                        ImageView iv_edit = new ImageView();
                        iv_edit.setImage(edit_img);
                        iv_edit.setPreserveRatio(true);
                        iv_edit.setSmooth(true);
                        iv_edit.setCache(true);

                        edit_btn.setGraphic(iv_edit);
                        edit_btn.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");

                        ImageView iv_delete = new ImageView();
                        iv_delete.setImage(delete_img);
                        iv_delete.setPreserveRatio(true);
                        iv_delete.setSmooth(true);
                        iv_delete.setCache(true);
                        delete_btn.setGraphic(iv_delete);
                        delete_btn.setStyle("-fx-background-color: transparent;-fx-cursor: hand;-fx-size:15px;");

                        HBox managebtn = new HBox(view_details_btn, edit_btn, delete_btn);
                        managebtn.setStyle("-fx-alignment:center");
                        HBox.setMargin(iv_view_details, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_delete, new Insets(1, 1, 0, 3));
                        HBox.setMargin(iv_edit, new Insets(1, 1, 0, 3));

                        setGraphic(managebtn);

                        //delete user
                        delete_btn.setOnMouseClicked((MouseEvent event) -> {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                            alert.setTitle("Delete user");
                            alert.setHeaderText("Are you sure you want to delete this user?");
                            User user = users.get(getRowIndex(event));
                            Optional<ButtonType> result = alert.showAndWait();
                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                try {
                                    user.delete();
                                    displayUsers();
                                } catch (Exception e) {
                                    displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                }
                            }
                        });

                        //update user
                        edit_btn.setOnMouseClicked((MouseEvent event) -> {
                            User user = users.get(getRowIndex(event));

                            // Ensure the employee data is fully loaded
                            if (user.getEmployee() == null || user.getEmployee().getFirstName() == null) {
                                // Reload the complete user data before opening update dialog
                                user = loadCompleteUserFromDatabase(user.getUserId(), user.getEmployee().getEmployeeID());
                                if (user == null) {
                                    displayAlert("Error", "Failed to load user data", Alert.AlertType.ERROR);
                                    return;
                                }
                            }

                            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/update_user.fxml"));
                            Scene scene = null;
                            try {
                                scene = new Scene(fxmlLoader.load());
                                UpdateUserController controller = fxmlLoader.getController();
                                controller.initData(user);
                            } catch (IOException e) {
                                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                e.printStackTrace();
                            }
                            Stage stage = new Stage();
                            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                            stage.setTitle("Update User");
                            stage.setResizable(false);
                            stage.setScene(scene);
                            centerScreen(stage);
                            stage.show();
                        });

                        //view user details
                        view_details_btn.setOnMouseClicked((MouseEvent event) -> {
                            User user = users.get(getRowIndex(event));
                            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/dfms/dairy_farm_management_system/popups/user_details.fxml"));
                            Scene scene = null;
                            try {
                                scene = new Scene(fxmlLoader.load());
                                UserDetailsController controller = fxmlLoader.getController();
                                controller.initData(user);
                            } catch (IOException e) {
                                displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
                                e.printStackTrace();
                            }
                            Stage stage = new Stage();
                            stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                            stage.setTitle("User Details");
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
        users_table.setItems(users);
    }

    public void openAddUser(MouseEvent mouseEvent) throws IOException {
        openNewWindow("Add user", "add_new_user");
    }

    @FXML
    public void refreshTable() {
        users_table.getItems().clear();
        displayUsers();
    }
    private User loadCompleteUserFromDatabase(int userId, int employeeId) {
        User user = new User();
        String query = "SELECT u.*, e.* FROM users u " +
                "LEFT JOIN employees e ON u.Employee_id = e.Employee_id " +
                "WHERE u.user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Set user fields
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setLastLogin(rs.getTimestamp("last_login"));
                user.setStatus(rs.getString("status"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));

                // Set employee fields
                Employee employee = new Employee();
                employee.setEmployeeID(rs.getInt("Employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setGender(rs.getString("gender"));
                employee.setCNIC(rs.getLong("CNIC"));
                employee.setEmail(rs.getString("email"));
                employee.setAddress(rs.getString("address"));
                employee.setContact(rs.getInt("Contact"));
                employee.setShift(rs.getString("Shift"));
                employee.setSalary(rs.getFloat("salary"));
                employee.setStatus(rs.getString("Status"));

                if (rs.getDate("hire_date") != null) {
                    employee.setHireDate(rs.getDate("hire_date"));
                }

                user.setEmployee(employee);
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    // Fixed live search with proper null checks
    public void liveSearch(TextField search_input, TableView table) {
        search_input.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                refreshTable();
            } else {
                ObservableList<User> filteredList = FXCollections.observableArrayList();
                ObservableList<User> users = getUsers();
                for (User user : users) {
                    try {
                        String firstName = user.getEmployee() != null ? user.getEmployee().getFirstName() : "";
                        String lastName = user.getEmployee() != null ? user.getEmployee().getLastName() : "";
                        String username = user.getUsername() != null ? user.getUsername() : "";

                        if (firstName.toLowerCase().contains(newValue.toLowerCase()) ||
                                lastName.toLowerCase().contains(newValue.toLowerCase()) ||
                                username.toLowerCase().contains(newValue.toLowerCase())) {
                            filteredList.add(user);
                        }
                    } catch (Exception e) {
                        // Skip this user if there's an error
                        e.printStackTrace();
                    }
                }
                table.setItems(filteredList);
            }
        });
    }

    @FXML
    void searchUser(MouseEvent event) {
        liveSearch(this.search_user_input, users_table);
    }

    void exportToExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                Workbook workbook = new XSSFWorkbook();
                Sheet sheet = workbook.createSheet("Users");

                // Create header row
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("User ID");
                header.createCell(1).setCellValue("Username");
                header.createCell(2).setCellValue("Employee ID");
                header.createCell(3).setCellValue("Last Login");
                header.createCell(4).setCellValue("Status");
                header.createCell(5).setCellValue("Created At");
                header.createCell(6).setCellValue("Updated At");

                // Get users displayed in table
                ObservableList<User> users = users_table.getItems();

                int rowNum = 1;
                for (User user : users) {
                    Row row = sheet.createRow(rowNum++);

                    row.createCell(0).setCellValue(user.getUserId());
                    row.createCell(1).setCellValue(user.getUsername() != null ? user.getUsername() : "-");
                    row.createCell(2).setCellValue(
                            (user.getEmployee() != null && user.getEmployee().getEmployeeID() != 0)
                                    ? String.valueOf(user.getEmployee().getEmployeeID())
                                    : "-"
                    );
                    row.createCell(3).setCellValue(user.getLastLogin() != null ? user.getLastLogin().toString() : "-");
                    row.createCell(4).setCellValue(user.getStatus() != null ? user.getStatus() : "-");
                    row.createCell(5).setCellValue(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "-");
                    row.createCell(6).setCellValue(user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : "-");
                }

                // Auto-size columns for better visibility
                for (int i = 0; i < 7; i++) {
                    sheet.autoSizeColumn(i);
                }

                FileOutputStream fileOutputStream = new FileOutputStream(file);
                workbook.write(fileOutputStream);
                workbook.close();

                displayAlert("Success", "Users exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", "Failed to export users: " + e.getMessage(), Alert.AlertType.ERROR);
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
                document.setPageSize(PageSize.A4.rotate());

                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                try {
                    Paragraph title = new Paragraph("Users List", FontFactory.getFont(FontFactory.COURIER_BOLD, 20, BaseColor.BLACK));
                    Paragraph text = new Paragraph("This is the list of the users", FontFactory.getFont(FontFactory.COURIER, 14, BaseColor.BLACK));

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

                PdfPTable table = new PdfPTable(7); // 7 columns for user data

                table.setWidthPercentage(100);
                table.setSpacingBefore(11f);
                table.setSpacingAfter(11f);

                float[] colWidth = new float[7];
                for (int i = 0; i < 7; i++) {
                    colWidth[i] = 2f;
                }

                // Add table headers
                table.addCell(new PdfPCell(new Paragraph("User ID", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Username", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Employee ID", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Last Login", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Status", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Created At", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);
                table.addCell(new PdfPCell(new Paragraph("Updated At", FontFactory.getFont(FontFactory.COURIER_BOLD, 12, BaseColor.BLACK)))).setPadding(5);

                // Add padding to cells
                table.getDefaultCell().setPadding(3);
                table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
                table.getDefaultCell().setVerticalAlignment(Element.ALIGN_MIDDLE);

                // Get users displayed in table
                ObservableList<User> users = users_table.getItems();

                for (User user : users) {
                    table.addCell(new PdfPCell(new Paragraph(String.valueOf(user.getUserId())))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getUsername() != null ? user.getUsername() : "-"))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getEmployee() != null ? String.valueOf(user.getEmployee().getEmployeeID()) : "-"))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getLastLogin() != null ? user.getLastLogin().toString() : "-"))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getStatus() != null ? user.getStatus() : "-"))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "-"))).setPadding(5);
                    table.addCell(new PdfPCell(new Paragraph(user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : "-"))).setPadding(5);
                }
                document.add(table);
                document.close();
                displayAlert("Success", "Users exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                displayAlert("Error", "Failed to export to PDF: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
}