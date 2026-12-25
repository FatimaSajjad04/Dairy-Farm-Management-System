/*package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.connection.Session;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class LoginController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        username_input.setText(""); // or set to a default/test username
        password_input.setText(DEFAULT_PASSWORD);
    }

    @FXML
    private Circle close_btn;

    @FXML
    private TextField username_input;

    @FXML
    private Label forget_password;

    @FXML
    private Button login_btn;

    @FXML
    private PasswordField password_input;

    @FXML
    private void login(MouseEvent event) {
        if (username_input.getText() == null || password_input.getText() == null) {
            displayAlert("Error", "Please fill the required fields!", Alert.AlertType.ERROR);
            return;
        }

        String username = username_input.getText().trim();
        String password = password_input.getText().trim();

        User user = getUserByUsername(username);
        if (user != null && user.validatePassword(password)) {
            Session.setCurrentUser(user);
            switchToMainLayout(event);
        } else {
            displayAlert("Invalid username or password", "Please check your username and password and try again", Alert.AlertType.ERROR);
        }
    }

    @FXML
    void loginWithEnter(KeyEvent event) {
        if (event.getCode().toString().equals("ENTER")) {
            String username = username_input.getText().trim();
            String password = password_input.getText().trim();

            User user = getUserByUsername(username);
            if (user != null && user.validatePassword(password)) {
                Session.setCurrentUser(user);
                FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main_layout.fxml"));
                Stage stage = new Stage();
                Scene scene = null;
                try {
                    scene = new Scene(fxmlLoader.load());
                } catch (IOException e) {
                    e.printStackTrace();
                }
                stage.setTitle("Dairy Farm Management System");
                stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
                stage.setScene(scene);
                ((Node) event.getSource()).getScene().getWindow().hide();
                stage.show();
            } else {
                displayAlert("Invalid username or password", "Please check your username and password and try again", Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Fetches a User (and its Employee) by username.
     */
   /* private User getUserByUsername(String username) {
        String userQuery = "SELECT * FROM users WHERE username = ?";
        String employeeQuery = "SELECT * FROM employees WHERE employee_id = ?";
        User user = null;
        Connection connection = getConnection();
        try {
            PreparedStatement userStmt = connection.prepareStatement(userQuery);
            userStmt.setString(1, username);
            ResultSet userRs = userStmt.executeQuery();
            if (userRs.next()) {
                user = new User();
                user.setUserId(userRs.getInt("user_id"));
                user.setUsername(userRs.getString("username"));
                user.setEncryptedPassword(userRs.getString("password")); // Avoid double-encryption
                //user.setEmployee(userRs.getInt("employee_id"));
                user.setLastLogin(Timestamp.valueOf(userRs.getString("last_login")));
                user.setStatus(userRs.getString("status"));
                user.setCreatedAt(userRs.getTimestamp("created_at"));
                user.setUpdatedAt(userRs.getTimestamp("updated_at"));

                // Fetch and set Employee
                PreparedStatement empStmt = connection.prepareStatement(employeeQuery);
                empStmt.setInt(1, user.getEmployee().getEmployeeID());
                ResultSet empRs = empStmt.executeQuery();
                if (empRs.next()) {
                    Employee employee = new Employee();
                    employee.setEmployeeID(empRs.getInt("`Employee_id`"));
                    employee.setFirstName(empRs.getString("`first_name`"));
                    employee.setLastName(empRs.getString("`last_name`"));
                    employee.setEmail(empRs.getString("`email`"));
                    employee.setGender(empRs.getString("`gender`"));
                    employee.setContact(Integer.parseInt(empRs.getString("`Contact`")));
                    employee.setSalary(empRs.getFloat("`salary`"));
                    employee.setAddress(empRs.getString("`address`"));
                    employee.setCNIC(Integer.parseInt(empRs.getString("`CNIC`")));
                    employee.setHireDate(empRs.getDate("`hire_date`"));
                    employee.setStatus(empRs.getString("`Status`"));
                    employee.setShift(empRs.getString("`Shift`"));
                    employee.setCreatedAt(empRs.getTimestamp("`created_at`"));
                    employee.setUpdatedAt(empRs.getTimestamp("`updated_at`"));
                    user.setEmployee(employee);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return user;
    }

    @FXML
    private void exitApplication(MouseEvent event) {
        DBConfig.disconnect();
        System.exit(0);
    }

    public void switchToMainLayout(MouseEvent event) {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main_layout.fxml"));
        Stage stage = new Stage();
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }

        stage.setTitle("Dairy Farm Management System");
        stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
        stage.setScene(scene);
        ((Node) event.getSource()).getScene().getWindow().hide();
        stage.show();
    }
}
*/
package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.connection.Session;
import com.dfms.dairy_farm_management_system.models.Employee;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class LoginController implements Initializable {
    // Constants
    private static final String DEFAULT_PASSWORD = ""; // Add your default password here if needed

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        username_input.setText(""); // or set to a default/test username
        password_input.setText(DEFAULT_PASSWORD);
    }

    @FXML
    private Circle close_btn;

    @FXML
    private TextField username_input;

    @FXML
    private Label forget_password;

    @FXML
    private Button login_btn;

    @FXML
    private PasswordField password_input;

    @FXML
    private void login(MouseEvent event) {
        if (username_input.getText() == null || username_input.getText().isEmpty() ||
                password_input.getText() == null || password_input.getText().isEmpty()) {
            displayAlert("Error", "Please fill the required fields!", Alert.AlertType.ERROR);
            return;
        }

        String username = username_input.getText().trim();
        String password = password_input.getText().trim();

        User user = getUserByUsername(username);
        if (user != null && user.validatePassword(password)) {
            Session.setCurrentUser(user);
            switchToMainLayout(event);
        } else {
            displayAlert("Invalid username or password", "Please check your username and password and try again", Alert.AlertType.ERROR);
        }
    }

    @FXML
    void loginWithEnter(MouseEvent event) {
        if (event.getClass().toString().equals("ENTER")) {
            String username = username_input.getText().trim();
            String password = password_input.getText().trim();

            User user = getUserByUsername(username);
            if (user != null && user.validatePassword(password)) {
                Session.setCurrentUser(user);
                switchToMainLayout(event);
            } else {
                displayAlert("Invalid username or password", "Please check your username and password and try again", Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Fetches a User (and its Employee) by username.
     */
    private User getUserByUsername(String username) {
        String userQuery = "SELECT * FROM users WHERE username = ?";
        String employeeQuery = "SELECT * FROM employees WHERE Employee_id = ?";
        User user = null;
        Connection connection = getConnection();
        try {
            PreparedStatement userStmt = connection.prepareStatement(userQuery);
            userStmt.setString(1, username);
            ResultSet userRs = userStmt.executeQuery();
            if (userRs.next()) {
                user = new User();
                user.setUserId(userRs.getInt("user_id"));
                user.setUsername(userRs.getString("username"));
                user.setEncryptedPassword(userRs.getString("password")); // Avoid double-encryption

                // Get the employee ID from users table
                int employeeId = userRs.getInt("employee_id");

                user.setLastLogin(Timestamp.valueOf(userRs.getString("last_login")));
                user.setStatus(userRs.getString("status"));
                user.setCreatedAt(userRs.getTimestamp("created_at"));
                user.setUpdatedAt(userRs.getTimestamp("updated_at"));

                // Fetch and set Employee
                PreparedStatement empStmt = connection.prepareStatement(employeeQuery);
                empStmt.setInt(1, employeeId);
                ResultSet empRs = empStmt.executeQuery();
                if (empRs.next()) {
                    Employee employee = new Employee();
                    employee.setEmployeeID(empRs.getInt("Employee_id"));
                    employee.setFirstName(empRs.getString("first_name"));
                    employee.setLastName(empRs.getString("last_name"));
                    employee.setEmail(empRs.getString("email"));
                    employee.setGender(empRs.getString("gender"));
                    employee.setContact(empRs.getInt("Contact"));
                    employee.setSalary(empRs.getFloat("salary"));
                    employee.setAddress(empRs.getString("address"));
                    employee.setCNIC(empRs.getInt("CNIC"));
                    employee.setHireDate(empRs.getDate("hire_date"));
                    employee.setStatus(empRs.getString("Status"));
                    employee.setShift(empRs.getString("Shift"));
                    employee.setCreatedAt(empRs.getTimestamp("created_at"));
                    employee.setUpdatedAt(empRs.getTimestamp("updated_at"));
                    user.setEmployee(employee);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return user;
    }

    @FXML
    private void exitApplication(MouseEvent event) {
        DBConfig.disconnect();
        System.exit(0);
    }

    public void switchToMainLayout(MouseEvent event) {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main_layout.fxml"));
        Stage stage = new Stage();
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }

        stage.setTitle("Dairy Farm Management System");
        stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
        stage.setScene(scene);
        ((Node) event.getSource()).getScene().getWindow().hide();
        stage.show();
    }
}