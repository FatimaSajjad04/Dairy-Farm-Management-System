package com.dfms.dairy_farm_management_system.controllers.pop_ups_controllers;

import com.dfms.dairy_farm_management_system.Main;
import com.dfms.dairy_farm_management_system.models.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Date;
import java.util.ResourceBundle;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;
import static com.dfms.dairy_farm_management_system.helpers.Helper.*;

public class EmployeeDetailsController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initially hide all specialized sections
        veterinarianSection.setVisible(false);
        milkerSection.setVisible(false);
        cleanerSection.setVisible(false);
        maintenanceSection.setVisible(false);
        managerSection.setVisible(false);
    }

    @FXML
    private Button print_btn;

    @FXML
    private Label header;

    @FXML
    private Label address;

    @FXML
    private Label CNIC;

    @FXML
    private Label created_at;

    @FXML
    private Label employee_id;

    @FXML
    private Label shift;

    @FXML
    private Label status;

    @FXML
    private Label updated_at;

    @FXML
    private Label email;

    @FXML
    private Label first_name;

    @FXML
    private Label gender;

    @FXML
    private Label last_name;

    @FXML
    private Label phone;

    @FXML
    private Label hire_date;

    @FXML
    private Label salary;

    @FXML
    private Label employeeType;

    // Specialized sections
    @FXML private VBox veterinarianSection;
    @FXML private VBox milkerSection;
    @FXML private VBox cleanerSection;
    @FXML private VBox maintenanceSection;
    @FXML private VBox managerSection;

    // Veterinarian fields
    @FXML private Label licenseNumberLabel;
    @FXML private Label specializationVetLabel;

    // Milker fields
    @FXML private Label cowsPerShiftLabel;
    @FXML private Label milkingSpeedLabel;

    // Cleaner fields
    @FXML private Label cleaningAreaLabel;
    @FXML private Label hazardousMaterialLabel;

    // Maintenance fields
    @FXML private Label specializationMaintLabel;
    @FXML private Label licensedLabel;

    // Manager fields
    @FXML private Label departmentLabel;
    @FXML private Label hasCertificationLabel;

    private static Object current_employee = null;
    private static String current_employee_type = "Regular Employee";

    public void fetchEmployee(Employee employee) {
        // Determine employee type
        determineEmployeeType(employee.getEmployeeID());

        // Fetch base employee data
        Connection connection = getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = connection.prepareStatement("SELECT * FROM `employees` WHERE `CNIC` = ? LIMIT 1");
            preparedStatement.setString(1, String.valueOf(employee.getCNIC()));
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                header.setText(resultSet.getString("first_name") + " " + resultSet.getString("last_name"));
                employeeType.setText(current_employee_type);
                employee_id.setText(String.valueOf(resultSet.getInt("Employee_id")));
                email.setText(resultSet.getString("email"));
                first_name.setText(resultSet.getString("first_name"));
                last_name.setText(resultSet.getString("last_name"));
                salary.setText(String.valueOf(resultSet.getInt("salary")));
                address.setText(resultSet.getString("address"));
                CNIC.setText(String.valueOf(resultSet.getLong("CNIC")));
                phone.setText(String.valueOf(resultSet.getInt("Contact")));
                hire_date.setText(resultSet.getString("hire_date"));
                gender.setText(resultSet.getString("gender"));
                status.setText(resultSet.getString("Status"));
                shift.setText(resultSet.getString("Shift"));
                created_at.setText(resultSet.getString("created_at"));
                updated_at.setText(resultSet.getString("updated_at"));

                // Now fetch specialized employee data based on type
                fetchSpecializedData(employee.getEmployeeID());
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Error fetching employee details: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void determineEmployeeType(int employeeId) {
        // Determine employee type and set appropriate object
        Connection con = getConnection();
        try {
            // Check each specialized employee table
            if (Veterinarian.findById(employeeId) != null) {
                current_employee = Veterinarian.findById(employeeId);
                current_employee_type = "Veterinarian";
            } else if (Milker.findById(employeeId) != null) {
                current_employee = Milker.findById(employeeId);
                current_employee_type = "Milker";
            } else if (Cleaner.findById(employeeId) != null) {
                current_employee = Cleaner.findById(employeeId);
                current_employee_type = "Cleaner";
            } else if (MaintenanceStaff.findById(employeeId) != null) {
                current_employee = MaintenanceStaff.findById(employeeId);
                current_employee_type = "Maintenance Staff";
            } else if (Manager.findById(employeeId) != null) {
                current_employee = Manager.findById(employeeId);
                current_employee_type = "Manager";
            } else {
                UpdateEmployeeController controller = new UpdateEmployeeController();
                current_employee = controller.getEmployee(employeeId);
                current_employee_type = "Regular Employee";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void fetchSpecializedData(int employeeId) {
        // Hide all sections first
        veterinarianSection.setVisible(false);
        milkerSection.setVisible(false);
        cleanerSection.setVisible(false);
        maintenanceSection.setVisible(false);
        managerSection.setVisible(false);

        try {
            switch (current_employee_type) {
                case "Veterinarian":
                    if (current_employee instanceof Veterinarian) {
                        Veterinarian vet = (Veterinarian) current_employee;
                        licenseNumberLabel.setText(vet.getLicenseNumber());
                        specializationVetLabel.setText(vet.getSpecialization());
                        veterinarianSection.setVisible(true);
                    }
                    break;

                case "Milker":
                    if (current_employee instanceof Milker) {
                        Milker milker = (Milker) current_employee;
                        cowsPerShiftLabel.setText(String.valueOf(milker.getCowsPerShift()));
                        milkingSpeedLabel.setText(String.valueOf(milker.getMilkingSpeed()));
                        milkerSection.setVisible(true);
                    }
                    break;

                case "Cleaner":
                    if (current_employee instanceof Cleaner) {
                        Cleaner cleaner = (Cleaner) current_employee;
                        cleaningAreaLabel.setText(cleaner.getCleaningArea());
                        hazardousMaterialLabel.setText(cleaner.isHazardousMaterialTraining() ? "Yes" : "No");
                        cleanerSection.setVisible(true);
                    }
                    break;

                case "Maintenance Staff":
                    if (current_employee instanceof MaintenanceStaff) {
                        MaintenanceStaff maint = (MaintenanceStaff) current_employee;
                        specializationMaintLabel.setText(maint.getSpecialization());
                        licensedLabel.setText(maint.isLicensed() ? "Yes" : "No");
                        maintenanceSection.setVisible(true);
                    }
                    break;

                case "Manager":
                    if (current_employee instanceof Manager) {
                        Manager manager = (Manager) current_employee;
                        departmentLabel.setText(manager.getDepartment());
                        hasCertificationLabel.setText(manager.isHasManagementCertification() ? "Yes" : "No");
                        managerSection.setVisible(true);
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayAlert("Error", "Error fetching specialized employee data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void printEmployeeDetails(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();
                addMetaData(document);
                addTitlePage(document);
                addContent(document);
                addSpecializedContent(document);
                addImage(document);
                addOutro(document);
                document.close();
                displayAlert("Success", "Employee details saved successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                e.printStackTrace();
                displayAlert("Error", "Error while saving employee details", Alert.AlertType.ERROR);
            }
        }
    }

    // iText allows to add metadata to the PDF which can be viewed in your Adobe
    // Reader
    // under File -> Properties
    private static void addMetaData(Document document) {
        document.addTitle("Employee Details");
        document.addSubject("Print all employee details");
        document.addKeywords("employee, details, pdf");
        document.addAuthor("DAIRY FARM MANAGEMENT SYSTEM");
        document.addCreator("DAIRY FARM MANAGEMENT SYSTEM");
    }

    private static void addTitlePage(Document document) throws DocumentException {
        Paragraph preface = new Paragraph();
        // We add one empty line
        addEmptyLine(preface, 1);

        // Lets write a big header
        Paragraph title = new Paragraph("EMPLOYEE INFORMATION REPORT", new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, BaseColor.BLUE));
        //center the title
        title.setAlignment(Element.ALIGN_CENTER);
        preface.add(title);

        addEmptyLine(preface, 1);

        String address = "GRASS LAND DAIRY\n" +
                "Souss massa, Taroudant\n" +
                "TEL: +212 20 1234567\n" +
                "EMAIL:grass.land.dairy@gmail.com\n" +
                "DATE: " + new Date().toString();

        preface.add(new Paragraph(address, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));

        addEmptyLine(preface, 4);

        // Get the proper employee object based on type
        String employeeName = "";
        if (current_employee instanceof Employee) {
            Employee emp = (Employee) current_employee;
            employeeName = emp.getFirstName() + " " + emp.getLastName();
        }

        String intro = "Here is all the information about " + employeeName + " (" + current_employee_type + "):";
        preface.add(new Paragraph(intro, new Font(Font.FontFamily.HELVETICA, 14, Font.BOLDITALIC, BaseColor.BLACK)));

        addEmptyLine(preface, 1);

        document.add(preface);
    }

    private static void addContent(Document document) throws DocumentException {
        int MAX_LENGTH = 22;
        Paragraph preface = new Paragraph();

        // Cast to Employee to access common fields
        Employee emp = (Employee) current_employee;

        String employeeid = formatString("EmployeeID: ", MAX_LENGTH) + ": " + emp.getEmployeeID();
        String full_name = formatString("Full Name:", MAX_LENGTH) + ": " + emp.getFirstName() + " " + emp.getLastName();
        String email = formatString("Email:", MAX_LENGTH) + ": " + emp.getEmail();
        String phone = formatString("Phone:", MAX_LENGTH) + ": " + emp.getContact();
        String address = formatString("Address:", MAX_LENGTH) + ": " + emp.getAddress();
        String cnic = formatString("CNIC:", MAX_LENGTH) + ": " + emp.getCNIC();
        String hire_date = formatString("Hire Date:", MAX_LENGTH) + ": " + emp.getHireDate();
        String salary = formatString("Salary:", MAX_LENGTH) + ": " + emp.getSalary();
        String type = formatString("Employee Type:", MAX_LENGTH) + ": " + current_employee_type;

        preface.add(new Paragraph(employeeid, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(full_name, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(email, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(phone, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(address, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(cnic, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(salary, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(hire_date, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(type, new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));

        // Add common employee fields
        preface.add(new Paragraph(formatString("Gender:", MAX_LENGTH) + ": " + emp.getGender(),
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(formatString("Status:", MAX_LENGTH) + ": " + emp.getStatus(),
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(formatString("Shift:", MAX_LENGTH) + ": " + emp.getShift(),
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(formatString("Created At:", MAX_LENGTH) + ": " + emp.getCreatedAt().toString(),
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));
        preface.add(new Paragraph(formatString("Updated At:", MAX_LENGTH) + ": " + emp.getUpdatedAt().toString(),
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK)));

        // Add the content to the document
        document.add(preface);
    }

    private static void addSpecializedContent(Document document) throws DocumentException {
        int MAX_LENGTH = 22;
        Paragraph preface = new Paragraph();
        Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.DARK_GRAY);
        Font contentFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);

        // Add specialized fields based on employee type
        switch (current_employee_type) {
            case "Veterinarian":
                Veterinarian vet = (Veterinarian) current_employee;
                preface.add(new Paragraph("VETERINARIAN DETAILS", sectionFont));
                addEmptyLine(preface, 1);
                preface.add(new Paragraph(formatString("License Number:", MAX_LENGTH) + ": " + vet.getLicenseNumber(), contentFont));
                preface.add(new Paragraph(formatString("Specialization:", MAX_LENGTH) + ": " + vet.getSpecialization(), contentFont));
                break;

            case "Milker":
                Milker milker = (Milker) current_employee;
                preface.add(new Paragraph("MILKER DETAILS", sectionFont));
                addEmptyLine(preface, 1);
                preface.add(new Paragraph(formatString("Cows Per Shift:", MAX_LENGTH) + ": " + milker.getCowsPerShift(), contentFont));
                preface.add(new Paragraph(formatString("Milking Speed:", MAX_LENGTH) + ": " + milker.getMilkingSpeed() + " liters/hour", contentFont));
                break;

            case "Cleaner":
                Cleaner cleaner = (Cleaner) current_employee;
                preface.add(new Paragraph("CLEANER DETAILS", sectionFont));
                addEmptyLine(preface, 1);
                preface.add(new Paragraph(formatString("Cleaning Area:", MAX_LENGTH) + ": " + cleaner.getCleaningArea(), contentFont));
                preface.add(new Paragraph(formatString("Hazardous Material Training:", MAX_LENGTH) + ": " +
                        (cleaner.isHazardousMaterialTraining() ? "Yes" : "No"), contentFont));
                break;

            case "Maintenance Staff":
                MaintenanceStaff staff = (MaintenanceStaff) current_employee;
                preface.add(new Paragraph("MAINTENANCE STAFF DETAILS", sectionFont));
                addEmptyLine(preface, 1);
                preface.add(new Paragraph(formatString("Specialization:", MAX_LENGTH) + ": " + staff.getSpecialization(), contentFont));
                preface.add(new Paragraph(formatString("Licensed:", MAX_LENGTH) + ": " + (staff.isLicensed() ? "Yes" : "No"), contentFont));
                break;

            case "Manager":
                Manager manager = (Manager) current_employee;
                preface.add(new Paragraph("MANAGER DETAILS", sectionFont));
                addEmptyLine(preface, 1);
                preface.add(new Paragraph(formatString("Department:", MAX_LENGTH) + ": " + manager.getDepartment(), contentFont));
                preface.add(new Paragraph(formatString("Management Certification:", MAX_LENGTH) + ": " +
                        (manager.isHasManagementCertification() ? "Yes" : "No"), contentFont));
                break;

            default:
                // No specialized content for regular employee
                break;
        }

        if (current_employee_type != "Regular Employee") {
            document.add(preface);
        }
    }

    private static void addImage(Document document) {
        Image image = null;
        try {
            image = Image.getInstance(Main.class.getResource("/images/logo.png"));
            image.scaleAbsolute(100, 100);

            //put the image at the end of the document
            image.setAbsolutePosition(450, 650);
            document.add(image);
        } catch (IOException | DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    private static void addOutro(Document document) throws DocumentException {
        Paragraph preface = new Paragraph();
        addEmptyLine(preface, 1);
        String outro = "Thank you for using our application\n" +
                "For more information please contact us at grass.land.dairy@gmail.com";
        preface.add(new Paragraph(outro, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK)));
        addEmptyLine(preface, 1);
        document.add(preface);
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }

    // Format string to add spaces until it reaches the specified length
    private static String formatString(String text, int length) {
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < length) {
            sb.append(" ");
        }
        return sb.toString();
    }

    //print the employee details
    public void printEmployeeToConsole(Employee employee) {
        System.out.println("Employee Details");
        System.out.println("Employee Type: " + current_employee_type);
        System.out.println("EmployeeID: " + employee.getEmployeeID());
        System.out.println("First Name: " + employee.getFirstName());
        System.out.println("Last Name: " + employee.getLastName());
        System.out.println("Email: " + employee.getEmail());
        System.out.println("Phone: " + employee.getContact());
        System.out.println("Address: " + employee.getAddress());
        System.out.println("CNIC: " + employee.getCNIC());
        System.out.println("Salary: " + employee.getSalary());

        // Print specialized fields based on employee type
        switch (current_employee_type) {
            case "Veterinarian":
                Veterinarian vet = (Veterinarian) current_employee;
                System.out.println("License Number: " + vet.getLicenseNumber());
                System.out.println("Specialization: " + vet.getSpecialization());
                break;

            case "Milker":
                Milker milker = (Milker) current_employee;
                System.out.println("Cows Per Shift: " + milker.getCowsPerShift());
                System.out.println("Milking Speed: " + milker.getMilkingSpeed());
                break;

            case "Cleaner":
                Cleaner cleaner = (Cleaner) current_employee;
                System.out.println("Cleaning Area: " + cleaner.getCleaningArea());
                System.out.println("Hazardous Material Training: " + (cleaner.isHazardousMaterialTraining() ? "Yes" : "No"));
                break;

            case "Maintenance Staff":
                MaintenanceStaff staff = (MaintenanceStaff) current_employee;
                System.out.println("Specialization: " + staff.getSpecialization());
                System.out.println("Licensed: " + (staff.isLicensed() ? "Yes" : "No"));
                break;

            case "Manager":
                Manager manager = (Manager) current_employee;
                System.out.println("Department: " + manager.getDepartment());
                System.out.println("Management Certification: " + (manager.isHasManagementCertification() ? "Yes" : "No"));
                break;
        }
    }
}

