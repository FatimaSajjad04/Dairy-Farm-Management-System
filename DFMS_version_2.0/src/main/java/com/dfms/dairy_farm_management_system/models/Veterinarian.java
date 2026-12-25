package com.dfms.dairy_farm_management_system.models;

import java.sql.*;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

import com.dfms.dairy_farm_management_system.connection.DBConfig;
import com.dfms.dairy_farm_management_system.models.Employee;

public class Veterinarian extends Employee {
    private String licenseNumber;
    private String specialization; // dairy cattle, reproductive health, etc.

    public Veterinarian() {
        super();
        this.licenseNumber = "";
        this.specialization = "";
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public boolean save() {
        // First save the employee data
        if (!super.save()) {
            return false;
        }

        // Then save the veterinarian-specific data
        String insertQuery = "INSERT INTO `veterinarians` (`Employee_id`, `license_number`, `specialization`) VALUES (?, ?, ?)";
        try {
            Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.setString(2, licenseNumber);
            preparedStatement.setString(3, specialization);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean update() {
        System.out.println("!!! VETERINARIAN UPDATE METHOD CALLED !!!");
        System.out.println("=== VETERINARIAN UPDATE START ===");
        System.out.println("Employee ID: " + getEmployeeID());
        System.out.println("License Number: " + this.licenseNumber);
        System.out.println("Specialization: " + this.specialization);

        // First update the employee data
        System.out.println("Calling super.update()...");
        boolean superUpdateResult = super.update();
        System.out.println("super.update() result: " + superUpdateResult);

        if (!superUpdateResult) {
            System.out.println("Super update failed, returning false");
            return false;
        }

        // Then update the veterinarian-specific data
        String updateQuery = "UPDATE veterinarians SET license_number = ?, specialization = ? WHERE Employee_id = ?";
        System.out.println("Query: " + updateQuery);

        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = DBConfig.getConnection();
            System.out.println("Got connection: " + (connection != null));

            // First check if the veterinarian record exists
            String checkQuery = "SELECT COUNT(*) FROM veterinarians WHERE Employee_id = ?";
            PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
            checkStmt.setInt(1, getEmployeeID());
            ResultSet checkRs = checkStmt.executeQuery();
            boolean exists = false;
            if (checkRs.next()) {
                exists = checkRs.getInt(1) > 0;
            }
            checkRs.close();
            checkStmt.close();

            System.out.println("Veterinarian record exists: " + exists);

            if (!exists) {
                // If no veterinarian record exists, return false
                System.out.println("Error: No veterinarian record found for Employee_id: " + getEmployeeID());
                System.out.println("Cannot update non-existent veterinarian record");
                return false;
            }

            // Update existing record
            preparedStatement = connection.prepareStatement(updateQuery);
            preparedStatement.setString(1, this.licenseNumber);
            preparedStatement.setString(2, this.specialization);
            preparedStatement.setInt(3, getEmployeeID());

            System.out.println("Executing update statement...");
            int rowsAffected = preparedStatement.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);

            // Verify the update
            String verifyQuery = "SELECT * FROM veterinarians WHERE Employee_id = ?";
            PreparedStatement verifyStmt = connection.prepareStatement(verifyQuery);
            verifyStmt.setInt(1, getEmployeeID());
            ResultSet verifyRs = verifyStmt.executeQuery();
            if (verifyRs.next()) {
                System.out.println("Verification successful:");
                System.out.println("- Employee_id: " + verifyRs.getInt("Employee_id"));
                System.out.println("- license_number: " + verifyRs.getString("license_number"));
                System.out.println("- specialization: " + verifyRs.getString("specialization"));
            } else {
                System.out.println("Verification failed: No record found after update!");
            }
            verifyRs.close();
            verifyStmt.close();

            System.out.println("=== VETERINARIAN UPDATE END ===");
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("SQLException in veterinarian update: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            // Don't call disconnect() here to avoid conflicts
        }
    }
    @Override
    public boolean delete() {
        // First delete from veterinarians table
        String deleteVetQuery = "DELETE FROM `veterinarians` WHERE `Employee_id` = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteVetQuery);
            preparedStatement.setInt(1, getEmployeeID());
            preparedStatement.executeUpdate();

            // Then delete from employees table
            return super.delete();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    // Load a veterinarian by Employee_id
    // Update the findById method with more debugging
    public static Veterinarian findById(int employeeId) {
        System.out.println("=== VETERINARIAN FINDBYID START ===");
        System.out.println("Looking for vet with Employee_id: " + employeeId);

        try {
            Connection connection = getConnection();
            System.out.println("DB URL: " + connection.getMetaData().getURL());

            // Print all rows in veterinarians table
            try {
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM veterinarians");
                System.out.println("All veterinarians in database:");
                while (rs.next()) {
                    System.out.println("Vet row: " + rs.getInt("Employee_id") + ", " + rs.getString("license_number") + ", " + rs.getString("specialization"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            String query = "SELECT e.*, v.license_number, v.specialization " +
                    "FROM employees e " +
                    "JOIN veterinarians v ON e.Employee_id = v.Employee_id " +
                    "WHERE e.Employee_id = ?";

            System.out.println("Executing query: " + query);
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, employeeId);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                System.out.println("Found matching record!");
                Veterinarian vet = new Veterinarian();

                // Set employee data
                vet.setEmployeeID(resultSet.getInt("Employee_id"));
                vet.setFirstName(resultSet.getString("first_name"));
                vet.setLastName(resultSet.getString("last_name"));
                vet.setGender(resultSet.getString("gender"));
                vet.setCNIC(resultSet.getLong("CNIC"));
                vet.setEmail(resultSet.getString("email"));
                vet.setAddress(resultSet.getString("address"));
                vet.setSalary(resultSet.getFloat("salary"));
                vet.setHireDate(resultSet.getDate("hire_date"));
                vet.setStatus(resultSet.getString("Status"));
                vet.setShift(resultSet.getString("Shift"));
                vet.setContact(resultSet.getInt("Contact"));
                vet.setCreatedAt(resultSet.getTimestamp("created_at"));
                vet.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                // Set veterinarian-specific data
                String licenseNumber = resultSet.getString("license_number");
                String specialization = resultSet.getString("specialization");

                System.out.println("Retrieved from DB:");
                System.out.println("- License: " + licenseNumber);
                System.out.println("- Specialization: " + specialization);

                vet.setLicenseNumber(licenseNumber);
                vet.setSpecialization(specialization);

                System.out.println("Set in object:");
                System.out.println("- vet.getLicenseNumber(): " + vet.getLicenseNumber());
                System.out.println("- vet.getSpecialization(): " + vet.getSpecialization());

                System.out.println("=== VETERINARIAN FINDBYID END (FOUND) ===");
                return vet;
            } else {
                System.out.println("No matching record found!");
                System.out.println("=== VETERINARIAN FINDBYID END (NOT FOUND) ===");
            }
        } catch (SQLException e) {
            System.out.println("SQLException in findById: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return null;
    }

    // Get all veterinarians
    public static ResultSet getAllVeterinarians() {
        String query = "SELECT e.*, v.license_number, v.specialization " +
                "FROM employees e " +
                "JOIN veterinarians v ON e.Employee_id = v.Employee_id";
        try {
            Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            return preparedStatement.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String toString() {
        return super.toString() + " Veterinarian{" +
                "licenseNumber='" + licenseNumber + '\'' +
                ", specialization='" + specialization + '\'' +
                '}';
    }
}
