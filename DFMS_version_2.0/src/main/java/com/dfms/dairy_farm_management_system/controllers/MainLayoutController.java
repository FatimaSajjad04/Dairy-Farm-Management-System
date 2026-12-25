package com.dfms.dairy_farm_management_system.controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.connection.Session;
import com.dfms.dairy_farm_management_system.models.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.dfms.dairy_farm_management_system.helpers.Helper.centerScreen;
import static com.dfms.dairy_farm_management_system.helpers.Helper.displayAlert;

public class MainLayoutController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initNavButtons();

        String first_view = "dashboard";
        loadView(first_view);
        dashboard_btn.setStyle("-fx-background-color: #FFC700, #00A300;" +
                "-fx-background-insets: 0, 0 0 0 4;");

        nav_scroll_pane.getStyleClass().clear();

        // load user details
        getCurrentUser();

        System.out.println("Loading Sale IDs from MilkSales...");
    }

    private PreparedStatement pst;
    private Connection con = DBConfig.getConnection();
    private User user;

    @FXML
    private BorderPane borderPane;

    // Navigation buttons
    private Button dashboard_btn;
    private Button profile_btn;
    private Button employees_btn;
    private Button animal_monitor_btn;
    private Button manage_suppliers_btn;
    private Button manage_clients_suppliers_btn;
    private Button manage_animal_btn;
    private Button sales_btn;
    private Button purchase_btn;
    private Button stock_btn;
    private Button MilkClollection_btn;
    private Button manageUsersBtn;
    private Button reports_btn;

    // New buttons
    private Button revenue_btn;
    private Button milk_production_btn;
    private Button milk_storage_btn;
    private Button milk_sales_btn;

    @FXML
    private Button logout;

    @FXML
    private Label user_name;

    @FXML
    private ScrollPane nav_scroll_pane;

    @FXML
    private VBox menu;

    private Parent root = null;

    private void initNavButtons() {
        // Dashboard button
        dashboard_btn = new Button("Dashboard");
        Image dashboard_img = new Image(getClass().getResourceAsStream("/icons/dashboard.png"));
        ImageView imageView = new ImageView(dashboard_img);
        imageView.getStyleClass().add("nav_link");
        imageView.setFitWidth(32);
        imageView.setFitHeight(28);
        dashboard_btn.setGraphic(imageView);
        dashboard_btn.getStyleClass().add("nav_link");
        dashboard_btn.setPrefWidth(225);
        dashboard_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        dashboard_btn.setPrefHeight(40);
        dashboard_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        dashboard_btn.setContentDisplay(ContentDisplay.LEFT);
        dashboard_btn.setGraphicTextGap(10);
        dashboard_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        dashboard_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        dashboard_btn.setOnMouseClicked(this::loadDashboard);
        dashboard_btn.setAlignment(Pos.CENTER_LEFT);

        // Profile button
        profile_btn = new Button("Profile");
        Image profile_img = new Image(getClass().getResourceAsStream("/icons/profile.png"));
        ImageView profile_imageView = new ImageView(profile_img);
        profile_imageView.getStyleClass().add("nav_link");
        profile_imageView.setFitWidth(32);
        profile_imageView.setFitHeight(28);
        profile_btn.setGraphic(profile_imageView);
        profile_btn.getStyleClass().add("nav_link");
        profile_btn.setPrefWidth(225);
        profile_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        profile_btn.setPrefHeight(40);
        profile_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        profile_btn.setContentDisplay(ContentDisplay.LEFT);
        profile_btn.setGraphicTextGap(10);
        profile_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        profile_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        profile_btn.setOnMouseClicked(this::loadProfile);
        profile_btn.setAlignment(Pos.CENTER_LEFT);

        // Employees button
        employees_btn = new Button("Employees");
        Image employees_img = new Image(getClass().getResourceAsStream("/icons/employees.png"));
        ImageView employees_imageView = new ImageView(employees_img);
        employees_imageView.getStyleClass().add("nav_link");
        employees_imageView.setFitWidth(32);
        employees_imageView.setFitHeight(28);
        employees_btn.setGraphic(employees_imageView);
        employees_btn.getStyleClass().add("nav_link");
        employees_btn.setPrefWidth(225);
        employees_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        employees_btn.setPrefHeight(40);
        employees_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        employees_btn.setContentDisplay(ContentDisplay.LEFT);
        employees_btn.setGraphicTextGap(10);
        employees_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        employees_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        employees_btn.setOnAction(this::loadEmployees);
        employees_btn.setAlignment(Pos.CENTER_LEFT);

        // Animal Monitor button
        animal_monitor_btn = new Button("Animal Monitor");
        Image animal_monitor_img = new Image(getClass().getResourceAsStream("/icons/monitor.png"));
        ImageView animal_monitor_imageView = new ImageView(animal_monitor_img);
        animal_monitor_imageView.getStyleClass().add("nav_link");
        animal_monitor_imageView.setFitWidth(32);
        animal_monitor_imageView.setFitHeight(28);
        animal_monitor_btn.setGraphic(animal_monitor_imageView);
        animal_monitor_btn.getStyleClass().add("nav_link");
        animal_monitor_btn.setPrefWidth(225);
        animal_monitor_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        animal_monitor_btn.setPrefHeight(40);
        animal_monitor_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        animal_monitor_btn.setContentDisplay(ContentDisplay.LEFT);
        animal_monitor_btn.setGraphicTextGap(10);
        animal_monitor_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        animal_monitor_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        animal_monitor_btn.setOnAction(this::loadAnimalMonitor);
        animal_monitor_btn.setAlignment(Pos.CENTER_LEFT);

        // Manage Clients & Suppliers button
        manage_clients_suppliers_btn = new Button("Manage Clients & Suppliers");
        Image manage_clients_suppliers_img = new Image(getClass().getResourceAsStream("/icons/supplier.png"));
        ImageView manage_clients_suppliers_imageView = new ImageView(manage_clients_suppliers_img);
        manage_clients_suppliers_imageView.getStyleClass().add("nav_link");
        manage_clients_suppliers_imageView.setFitWidth(32);
        manage_clients_suppliers_imageView.setFitHeight(28);
        manage_clients_suppliers_btn.setGraphic(manage_clients_suppliers_imageView);
        manage_clients_suppliers_btn.getStyleClass().add("nav_link");
        manage_clients_suppliers_btn.setPrefWidth(225);
        manage_clients_suppliers_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        manage_clients_suppliers_btn.setPrefHeight(40);
        manage_clients_suppliers_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        manage_clients_suppliers_btn.setContentDisplay(ContentDisplay.LEFT);
        manage_clients_suppliers_btn.setGraphicTextGap(10);
        manage_clients_suppliers_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        manage_clients_suppliers_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        manage_clients_suppliers_btn.setOnAction(event -> {
            String clients_suppliers_view = "clients_suppliers";
            loadView(clients_suppliers_view);
            setActiveNavButton(manage_clients_suppliers_btn);
        });
        manage_clients_suppliers_btn.setAlignment(Pos.CENTER_LEFT);

        // Manage Suppliers button (alternative to manage_clients_suppliers_btn)
        manage_suppliers_btn = new Button("Manage Suppliers");
        Image manage_suppliers_img = new Image(getClass().getResourceAsStream("/icons/supplier.png"));
        ImageView manage_suppliers_imageView = new ImageView(manage_suppliers_img);
        manage_suppliers_imageView.getStyleClass().add("nav_link");
        manage_suppliers_imageView.setFitWidth(32);
        manage_suppliers_imageView.setFitHeight(28);
        manage_suppliers_btn.setGraphic(manage_suppliers_imageView);
        manage_suppliers_btn.getStyleClass().add("nav_link");
        manage_suppliers_btn.setPrefWidth(225);
        manage_suppliers_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        manage_suppliers_btn.setPrefHeight(40);
        manage_suppliers_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        manage_suppliers_btn.setContentDisplay(ContentDisplay.LEFT);
        manage_suppliers_btn.setGraphicTextGap(10);
        manage_suppliers_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        manage_suppliers_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        manage_suppliers_btn.setOnAction(this::loadSuppliers);
        manage_suppliers_btn.setAlignment(Pos.CENTER_LEFT);

        // Manage Animals button
        manage_animal_btn = new Button("Manage Animals");
        Image manage_animal_img = new Image(getClass().getResourceAsStream("/icons/animal.png"));
        ImageView manage_animal_imageView = new ImageView(manage_animal_img);
        manage_animal_imageView.getStyleClass().add("nav_link");
        manage_animal_imageView.setFitWidth(32);
        manage_animal_imageView.setFitHeight(28);
        manage_animal_btn.setGraphic(manage_animal_imageView);
        manage_animal_btn.getStyleClass().add("nav_link");
        manage_animal_btn.setPrefWidth(225);
        manage_animal_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        manage_animal_btn.setPrefHeight(40);
        manage_animal_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        manage_animal_btn.setContentDisplay(ContentDisplay.LEFT);
        manage_animal_btn.setGraphicTextGap(10);
        manage_animal_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        manage_animal_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        manage_animal_btn.setOnAction(this::loadManageAnimal);
        manage_animal_btn.setAlignment(Pos.CENTER_LEFT);

        // Milk Collection button
        MilkClollection_btn = new Button("Milk Collection");
        Image MilkClollection_img = new Image(getClass().getResourceAsStream("/icons/milk.png"));
        ImageView MilkClollection_imageView = new ImageView(MilkClollection_img);
        MilkClollection_imageView.getStyleClass().add("nav_link");
        MilkClollection_imageView.setFitWidth(32);
        MilkClollection_imageView.setFitHeight(28);
        MilkClollection_btn.setGraphic(MilkClollection_imageView);
        MilkClollection_btn.getStyleClass().add("nav_link");
        MilkClollection_btn.setPrefWidth(225);
        MilkClollection_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        MilkClollection_btn.setPrefHeight(40);
        MilkClollection_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        MilkClollection_btn.setContentDisplay(ContentDisplay.LEFT);
        MilkClollection_btn.setGraphicTextGap(10);
        MilkClollection_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        MilkClollection_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        MilkClollection_btn.setOnAction(this::loadMilkCollection);
        MilkClollection_btn.setAlignment(Pos.CENTER_LEFT);

        // Manage Users button
        manageUsersBtn = new Button("Manage Users");
        Image manageUsersImg = new Image(getClass().getResourceAsStream("/icons/profile.png"));
        ImageView manageUsersImageView = new ImageView(manageUsersImg);
        manageUsersImageView.getStyleClass().add("nav_link");
        manageUsersImageView.setFitWidth(32);
        manageUsersImageView.setFitHeight(28);
        manageUsersBtn.setGraphic(manageUsersImageView);
        manageUsersBtn.getStyleClass().add("nav_link");
        manageUsersBtn.setPrefWidth(225);
        manageUsersBtn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        manageUsersBtn.setPrefHeight(40);
        manageUsersBtn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        manageUsersBtn.setContentDisplay(ContentDisplay.LEFT);
        manageUsersBtn.setGraphicTextGap(10);
        manageUsersBtn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        manageUsersBtn.setOnMouseExited(this::handleNavLinkMouseExited);
        manageUsersBtn.setOnAction(this::loadManageUsers);
        manageUsersBtn.setAlignment(Pos.CENTER_LEFT);

        // Stock button
        stock_btn = new Button("Stock");
        Image stock_img = new Image(getClass().getResourceAsStream("/icons/stock.png"));
        ImageView stock_imageView = new ImageView(stock_img);
        stock_imageView.getStyleClass().add("nav_link");
        stock_imageView.setFitWidth(32);
        stock_imageView.setFitHeight(28);
        stock_btn.setGraphic(stock_imageView);
        stock_btn.getStyleClass().add("nav_link");
        stock_btn.setPrefWidth(225);
        stock_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        stock_btn.setPrefHeight(40);
        stock_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        stock_btn.setContentDisplay(ContentDisplay.LEFT);
        stock_btn.setGraphicTextGap(10);
        stock_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        stock_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        stock_btn.setOnAction(this::loadStock);
        stock_btn.setAlignment(Pos.CENTER_LEFT);

        // Reports button
        reports_btn = new Button("Reports");
        Image reports_img = new Image(getClass().getResourceAsStream("/icons/reports.png"));
        ImageView reports_imageView = new ImageView(reports_img);
        reports_imageView.getStyleClass().add("nav_link");
        reports_imageView.setFitWidth(32);
        reports_imageView.setFitHeight(28);
        reports_btn.setGraphic(reports_imageView);
        reports_btn.getStyleClass().add("nav_link");
        reports_btn.setPrefWidth(225);
        reports_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        reports_btn.setPrefHeight(40);
        reports_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        reports_btn.setContentDisplay(ContentDisplay.LEFT);
        reports_btn.setGraphicTextGap(10);
        reports_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        reports_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        reports_btn.setOnAction(this::loadReports);
        reports_btn.setAlignment(Pos.CENTER_LEFT);

        // Revenue Button
        revenue_btn = new Button("Revenue");
        Image revenue_img = new Image(getClass().getResourceAsStream("/icons/reports.png"));
        ImageView revenue_imageView = new ImageView(revenue_img);
        revenue_imageView.getStyleClass().add("nav_link");
        revenue_imageView.setFitWidth(32);
        revenue_imageView.setFitHeight(28);
        revenue_btn.setGraphic(revenue_imageView);
        revenue_btn.getStyleClass().add("nav_link");
        revenue_btn.setPrefWidth(225);
        revenue_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        revenue_btn.setPrefHeight(40);
        revenue_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        revenue_btn.setContentDisplay(ContentDisplay.LEFT);
        revenue_btn.setGraphicTextGap(10);
        revenue_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        revenue_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        revenue_btn.setOnAction(this::loadRevenue);
        revenue_btn.setAlignment(Pos.CENTER_LEFT);

        // Milk Production Button
        milk_production_btn = new Button("Milk Production");
        Image milk_production_img = new Image(getClass().getResourceAsStream("/icons/milk.png"));
        ImageView milk_production_imageView = new ImageView(milk_production_img);
        milk_production_imageView.getStyleClass().add("nav_link");
        milk_production_imageView.setFitWidth(32);
        milk_production_imageView.setFitHeight(28);
        milk_production_btn.setGraphic(milk_production_imageView);
        milk_production_btn.getStyleClass().add("nav_link");
        milk_production_btn.setPrefWidth(225);
        milk_production_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        milk_production_btn.setPrefHeight(40);
        milk_production_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        milk_production_btn.setContentDisplay(ContentDisplay.LEFT);
        milk_production_btn.setGraphicTextGap(10);
        milk_production_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        milk_production_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        milk_production_btn.setOnAction(this::loadMilkProduction);
        milk_production_btn.setAlignment(Pos.CENTER_LEFT);

        // Milk Storage Button
        milk_storage_btn = new Button("Milk Storage");
        Image milk_storage_img = new Image(getClass().getResourceAsStream("/icons/stock.png"));
        ImageView milk_storage_imageView = new ImageView(milk_storage_img);
        milk_storage_imageView.getStyleClass().add("nav_link");
        milk_storage_imageView.setFitWidth(32);
        milk_storage_imageView.setFitHeight(28);
        milk_storage_btn.setGraphic(milk_storage_imageView);
        milk_storage_btn.getStyleClass().add("nav_link");
        milk_storage_btn.setPrefWidth(225);
        milk_storage_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        milk_storage_btn.setPrefHeight(40);
        milk_storage_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        milk_storage_btn.setContentDisplay(ContentDisplay.LEFT);
        milk_storage_btn.setGraphicTextGap(10);
        milk_storage_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        milk_storage_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        milk_storage_btn.setOnAction(this::loadMilkStorage);
        milk_storage_btn.setAlignment(Pos.CENTER_LEFT);


        // Milk Sales Button
        milk_sales_btn = new Button("Milk Sales");
        Image milk_sales_img = new Image(getClass().getResourceAsStream("/icons/sales.png"));
        ImageView milk_sales_imageView = new ImageView(milk_sales_img);
        milk_sales_imageView.getStyleClass().add("nav_link");
        milk_sales_imageView.setFitWidth(32);
        milk_sales_imageView.setFitHeight(28);
        milk_sales_btn.setGraphic(milk_sales_imageView);
        milk_sales_btn.getStyleClass().add("nav_link");
        milk_sales_btn.setPrefWidth(225);
        milk_sales_btn.setMaxWidth(Region.USE_COMPUTED_SIZE);
        milk_sales_btn.setPrefHeight(40);
        milk_sales_btn.setMaxHeight(Region.USE_COMPUTED_SIZE);
        milk_sales_btn.setContentDisplay(ContentDisplay.LEFT);
        milk_sales_btn.setGraphicTextGap(10);
        milk_sales_btn.setOnMouseEntered(this::handleNavLinkMouseEntered);
        milk_sales_btn.setOnMouseExited(this::handleNavLinkMouseExited);
        milk_sales_btn.setOnAction(this::loadMilkSales);
        milk_sales_btn.setAlignment(Pos.CENTER_LEFT);

        // Logout button
        logout = new Button("Logout");
        Image logout_img = new Image(getClass().getResourceAsStream("/icons/logout.png"));
        ImageView logout_imageView = new ImageView(logout_img);
        logout_imageView.getStyleClass().add("nav_link");
        logout_imageView.setFitWidth(32);
        logout_imageView.setFitHeight(28);
        logout.setGraphic(logout_imageView);
        logout.getStyleClass().add("nav_link");
        logout.setPrefWidth(225);
        logout.setMaxWidth(Region.USE_COMPUTED_SIZE);
        logout.setPrefHeight(40);
        logout.setMaxHeight(Region.USE_COMPUTED_SIZE);
        logout.setContentDisplay(ContentDisplay.LEFT);
        logout.setGraphicTextGap(10);
        logout.setOnMouseEntered(this::handleNavLinkMouseEntered);
        logout.setOnMouseExited(this::handleNavLinkMouseExited);
        logout.setOnMouseClicked(this::logout);
        logout.setAlignment(Pos.CENTER_LEFT);

        // Clear existing buttons and add all buttons to the menu VBox
        menu.getChildren().clear();
        menu.getChildren().addAll(
                dashboard_btn,
                profile_btn,
                employees_btn,
                animal_monitor_btn,
                manage_clients_suppliers_btn,
                manage_animal_btn,
                manageUsersBtn,
                revenue_btn,
                milk_production_btn,
                milk_storage_btn,
                milk_sales_btn,
                logout
        );
    }

    // Event handlers for mouse events on navigation links
    @FXML
    private void handleNavLinkMouseEntered(MouseEvent event) {
        Button btn = (Button) event.getSource();
        if (!btn.getStyle().contains("-fx-background-color: #FFC700, #00A300;")) {
            btn.setStyle("-fx-background-color: #F5F5F5;");
        }
    }

    @FXML
    private void handleNavLinkMouseExited(MouseEvent event) {
        Button btn = (Button) event.getSource();
        if (!btn.getStyle().contains("-fx-background-color: #FFC700, #00A300;")) {
            btn.setStyle("");
        }
    }

    // Method to handle setting active button style
    private void setActiveNavButton(Button button) {
        // Reset all buttons' styles
        for (Node node : menu.getChildren()) {
            if (node instanceof Button) {
                node.setStyle("");
            }
        }
        // Set active style for the clicked button
        button.setStyle("-fx-background-color: #FFC700, #00A300;" +
                "-fx-background-insets: 0, 0 0 0 4;");
    }

    // Load view methods
    void loadStock(ActionEvent event) {
        String stock_view = "stock";
        loadView(stock_view);
        setActiveNavButton(stock_btn);
    }

    void loadAnimalMonitor(ActionEvent event) {
        String animal_monitor_view = "animal_monitor";
        loadView(animal_monitor_view);
        setActiveNavButton(animal_monitor_btn);
    }

    void loadSuppliers(ActionEvent event) {
        String suppliers_view = "suppliers";
        loadView(suppliers_view);
        setActiveNavButton(manage_suppliers_btn);
    }

    void loadDashboard(MouseEvent event) {
        String dashboard_view = "dashboard";
        loadView(dashboard_view);
        setActiveNavButton(dashboard_btn);
    }

    public void loadProfile(MouseEvent mouseEvent) {
        String profile_view = "profile";
        loadView(profile_view);
        setActiveNavButton(profile_btn);
    }

    void loadEmployees(ActionEvent event) {
        String employees_view = "employees";
        loadView(employees_view);
        setActiveNavButton(employees_btn);
    }

    void loadManageAnimal(ActionEvent event) {
        String manage_animals = "manage_animal";
        loadView(manage_animals);
        setActiveNavButton(manage_animal_btn);
    }

    void loadReports(ActionEvent event) {
        String reports_view = "reports";
        loadView(reports_view);
        setActiveNavButton(reports_btn);
    }

    void loadSales(ActionEvent event) {
        String sales_view = "sales";
        loadView(sales_view);
        setActiveNavButton(sales_btn);
    }

    void loadMilkCollection(ActionEvent event) {
        String milkcollection_view = "milk_collection";
        loadView(milkcollection_view);
        setActiveNavButton(MilkClollection_btn);
    }

    void loadPurchases(ActionEvent event) {
        String purchase_view = "purchases";
        loadView(purchase_view);
        setActiveNavButton(purchase_btn);
    }

    void loadManageUsers(ActionEvent event) {
        String manageUsersView = "users";
        loadView(manageUsersView);
        setActiveNavButton(manageUsersBtn);
    }

    // New methods for the additional buttons
    void loadRevenue(ActionEvent event) {
        String revenue_view = "revenue";
        loadView(revenue_view);
        setActiveNavButton(revenue_btn);
    }

    void loadMilkProduction(ActionEvent event) {
        String milk_production_view = "milk_production";
        loadView(milk_production_view);
        setActiveNavButton(milk_production_btn);
    }

    void loadMilkStorage(ActionEvent event) {
        String milk_storage_view = "MilkStorageController";
        loadView(milk_storage_view);
        setActiveNavButton(milk_storage_btn);
    }

    void loadMilkSales(ActionEvent event) {
        String milk_sales_view = "milk_sales";
        loadView(milk_sales_view);
        setActiveNavButton(milk_sales_btn);
    }

    // Common method to load views
    private void loadView(String fxml) {
        try {
            System.out.println("Attempting to load view: " + fxml);

            URL fxmlUrl = Main.class.getResource(fxml + ".fxml");
            System.out.println("URL: " + fxmlUrl);

            if (fxmlUrl == null) {
                System.err.println("FXML file not found: " + fxml + ".fxml");
                System.err.println("Current working directory: " + System.getProperty("user.dir"));
                System.err.println("Class path: " + System.getProperty("java.class.path"));

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Loading View");
                alert.setHeaderText("View Not Found");
                alert.setContentText("Could not find the FXML file: " + fxml + ".fxml");
                alert.showAndWait();
                return;
            }

            System.out.println("Loading FXML with FXMLLoader...");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            root = loader.load();
            System.out.println("FXML loaded successfully");

            borderPane.setCenter(root);
            System.out.println("View set in borderPane");

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading view: " + e.getMessage());

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Loading View");
            alert.setHeaderText("Could not load the requested view");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
        }
    }

    // Navigation link style methods (legacy - can be removed if using the handle methods)
    @FXML
    void navLinkMouseEntred(MouseEvent event) {
        Button button = (Button) event.getSource();
        button.setStyle("-fx-background-color: #FFC700,#00A300;" +
                "-fx-background-insets: 0, 0 0 0 4;");
    }

    @FXML
    void navLinkMouseExited(MouseEvent event) {
        Button button = (Button) event.getSource();
        if (!button.isFocused()) {
            button.setStyle("-fx-background-color: #1B2434, #1E293B;" +
                    "-fx-background-insets: 0, 0 0 1 0;");
        }
    }

    // Legacy method (can be replaced with setActiveNavButton)
    private void addActiveClassToNavLink() {
        ArrayList<Button> navLinks = menu.getChildren().stream()
                .filter(node -> node instanceof Button)
                .map(node -> (Button) node)
                .collect(Collectors.toCollection(ArrayList::new));

        //add background color to active button
        for (Button button : navLinks) {
            if (button.isFocused()) {
                button.setStyle("-fx-background-color: #FFC700, #00A300;" +
                        "-fx-background-insets: 0, 0 0 0 4;");
            } else {
                button.setStyle("-fx-background-color: #1B2434, #1E293B;" +
                        "-fx-background-insets: 0, 0 0 1 0;");
            }
        }
    }

    @FXML
    private void logout(MouseEvent event) {
        String login_view = "login_screen";
        //show alert dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("Click ok to logout");

        //logout if user clicks ok
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK) {
            Session.logoutUser();
            logoutSystem(login_view, event);
        }
    }

    //logout method
    private void logoutSystem(String view, MouseEvent event) {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource(view + ".fxml"));
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Stage stage = new Stage();
        stage.getIcons().add(new Image("file:src/main/resources/images/logo.png"));
        stage.setTitle("Dairy Farm Management System");
        stage.setResizable(false);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        centerScreen(stage);
        stage.show();
        ((Node) (event.getSource())).getScene().getWindow().hide();
    }

    //get current logged in user
    private void getCurrentUser() {
        User user = Session.getCurrentUser();
        //capitalize first letter of first name
        try {
            String first_name = user.getEmployee().getFirstName().toLowerCase();
            String first_letter = first_name.substring(0, 1).toUpperCase();
            String rest_of_name = first_name.substring(1);
            String name = first_letter + rest_of_name;
            user_name.setText(name);
        } catch (Exception e) {
            displayAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
}
