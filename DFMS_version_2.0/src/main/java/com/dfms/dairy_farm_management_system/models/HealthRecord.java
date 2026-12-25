package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;
import static com.dfms.dairy_farm_management_system.connection.DBConfig.getConnection;

public class HealthRecord implements Model {
    private int HealthRecord_id;
    private String Animal_id;
    private Date VisitDate;
    private String Diagnosis;
    private String Treatment;
    private Integer Employee_id;
    private Employee attendingVet; // New field to store the actual Veterinarian object
    private Date NextCheckupDate;
    private Timestamp created_at;
    private Timestamp updated_at;
    private List<Medicine> medicinesGiven;

    public HealthRecord() {
        created_at = Timestamp.valueOf(LocalDateTime.now());
        updated_at = Timestamp.valueOf(LocalDateTime.now());
        medicinesGiven = new ArrayList<>();
    }

    // Inner class to represent a medicine
    public class Medicine {
        private int MedicineGiven_id;
        private String Medicine;
        private String Dosage;

        public Medicine() {}

        public int getMedicineGiven_id() {
            return MedicineGiven_id;
        }

        public void setMedicineGiven_id(int medicineGiven_id) {
            MedicineGiven_id = medicineGiven_id;
        }

        public String getMedicine() {
            return Medicine;
        }

        public void setMedicine(String medicine) {
            Medicine = medicine;
        }

        public String getDosage() {
            return Dosage;
        }

        public void setDosage(String dosage) {
            Dosage = dosage;
        }
    }

    public int getHealthRecord_id() {
        return HealthRecord_id;
    }

    public void setHealthRecord_id(int healthRecord_id) {
        HealthRecord_id = healthRecord_id;
    }

    public String getAnimal_id() {
        return Animal_id;
    }

    public void setAnimal_id(String animal_id) {
        Animal_id = animal_id;
    }

    public Date getVisitDate() {
        return VisitDate;
    }

    public void setVisitDate(Date visitDate) {
        VisitDate = visitDate;
    }

    public String getDiagnosis() {
        return Diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        Diagnosis = diagnosis;
    }

    public String getTreatment() {
        return Treatment;
    }

    public void setTreatment(String treatment) {
        Treatment = treatment;
    }

    public Integer getEmployee_id() {
        return Employee_id;
    }

    public void setEmployee_id(Integer employee_id) {
        Employee_id = employee_id;
        // Clear the attendingVet reference if employee_id is null
        if (employee_id == null) {
            attendingVet = null;
        }
        // If we have an employee_id but no attendingVet, try to load it
        else if (attendingVet == null || attendingVet.getEmployeeID() != employee_id) {
            loadAttendingVet();
        }
    }

    // New getter for the Employee object with polymorphic return type
    public Employee getAttendingVet() {
        if (Employee_id != null && attendingVet == null) {
            loadAttendingVet();
        }
        return attendingVet;
    }

    // New setter for the Employee object that handles polymorphism
    public void setAttendingVet(Employee vet) {
        if (vet != null) {
            // Verify it's a Veterinarian
            if (vet instanceof Veterinarian) {
                attendingVet = vet;
                Employee_id = vet.getEmployeeID();
            } else {
                throw new IllegalArgumentException("Attending vet must be a Veterinarian");
            }
        } else {
            attendingVet = null;
            Employee_id = null;
        }
    }

    // Helper method to load the veterinarian object
    private void loadAttendingVet() {
        if (Employee_id != null) {
            attendingVet = Veterinarian.findById(Employee_id);
            // If not found as a Veterinarian, it might be a regular employee
            if (attendingVet == null) {
                // You could load a regular Employee here if needed
                // attendingVet = Employee.findById(Employee_id);
            }
        }
    }

    public Date getNextCheckupDate() {
        return NextCheckupDate;
    }

    public void setNextCheckupDate(Date nextCheckupDate) {
        NextCheckupDate = nextCheckupDate;
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }

    public Timestamp getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Timestamp updated_at) {
        this.updated_at = updated_at;
    }

    public List<Medicine> getMedicinesGiven() {
        return medicinesGiven;
    }

    public void setMedicinesGiven(List<Medicine> medicinesGiven) {
        this.medicinesGiven = medicinesGiven;
    }

    public void addMedicine(String medicine, String dosage) {
        Medicine med = new Medicine();
        med.setMedicine(medicine);
        med.setDosage(dosage);
        medicinesGiven.add(med);
    }
    @Override
    public boolean save() {
        String query = "INSERT INTO HealthRecords (HealthRecord_id, Animal_id, VisitDate, Diagnosis, Treatment, " +
                "Employee_id, NextCheckupDate, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection = null;
        boolean success = false;

        try {
            connection = getConnection();
            connection.setAutoCommit(false); // Start transaction

            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, HealthRecord_id);
            statement.setString(2, Animal_id);
            statement.setDate(3, VisitDate);
            statement.setString(4, Diagnosis);
            statement.setString(5, Treatment);
            if (Employee_id != null) {
                statement.setInt(6, Employee_id);
            } else {
                statement.setNull(6, Types.INTEGER);
            }
            statement.setDate(7, NextCheckupDate);
            statement.setTimestamp(8, created_at);
            statement.setTimestamp(9, updated_at);

            int healthRecordResult = statement.executeUpdate();

            if (healthRecordResult > 0) {
                String medicineQuery = "INSERT INTO MedicinesGiven (HealthRecord_id, Medicine, Dosage) VALUES (?, ?, ?)";
                PreparedStatement medicineStatement = connection.prepareStatement(medicineQuery);

                for (Medicine medicine : medicinesGiven) {
                    medicineStatement.setInt(1, HealthRecord_id);
                    medicineStatement.setString(2, medicine.getMedicine());
                    medicineStatement.setString(3, medicine.getDosage());
                    medicineStatement.addBatch();
                }

                int[] medicineResults = medicineStatement.executeBatch();
                boolean allMedicinesSaved = true;

                for (int result : medicineResults) {
                    if (result == 0) {
                        allMedicinesSaved = false;
                        break;
                    }
                }

                if (allMedicinesSaved) {
                    connection.commit();
                    success = true;
                } else {
                    connection.rollback();
                }
            } else {
                connection.rollback();
            }
        } catch (SQLException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            disconnect();
        }

        return success;
    }

    @Override
    public boolean update() {
        String query = "UPDATE HealthRecords SET Animal_id = ?, VisitDate = ?, Diagnosis = ?, Treatment = ?, " +
                "Employee_id = ?, NextCheckupDate = ?, updated_at = ? WHERE HealthRecord_id = ?";

        Connection connection = null;
        boolean success = false;

        try {
            connection = getConnection();
            connection.setAutoCommit(false); // Start transaction

            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, Animal_id);
            statement.setDate(2, VisitDate);
            statement.setString(3, Diagnosis);
            statement.setString(4, Treatment);
            if (Employee_id != null) {
                statement.setInt(5, Employee_id);
            } else {
                statement.setNull(5, Types.INTEGER);
            }
            statement.setDate(6, NextCheckupDate);
            statement.setTimestamp(7, updated_at);
            statement.setInt(8, HealthRecord_id);

            int healthRecordResult = statement.executeUpdate();

            if (healthRecordResult > 0) {
                String deleteQuery = "DELETE FROM MedicinesGiven WHERE HealthRecord_id = ?";
                PreparedStatement deleteStatement = connection.prepareStatement(deleteQuery);
                deleteStatement.setInt(1, HealthRecord_id);
                deleteStatement.executeUpdate();

                String medicineQuery = "INSERT INTO MedicinesGiven (HealthRecord_id, Medicine, Dosage) VALUES (?, ?, ?)";
                PreparedStatement medicineStatement = connection.prepareStatement(medicineQuery);

                for (Medicine medicine : medicinesGiven) {
                    medicineStatement.setInt(1, HealthRecord_id);
                    medicineStatement.setString(2, medicine.getMedicine());
                    medicineStatement.setString(3, medicine.getDosage());
                    medicineStatement.addBatch();
                }

                int[] medicineResults = medicineStatement.executeBatch();
                boolean allMedicinesSaved = true;

                for (int result : medicineResults) {
                    if (result == 0) {
                        allMedicinesSaved = false;
                        break;
                    }
                }

                if (allMedicinesSaved) {
                    connection.commit();
                    success = true;
                } else {
                    connection.rollback();
                }
            } else {
                connection.rollback();
            }
        } catch (SQLException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            disconnect();
        }

        return success;
    }

    @Override
    public boolean delete() {
        String query = "DELETE FROM HealthRecords WHERE HealthRecord_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, HealthRecord_id);
            return statement.executeUpdate() != 0;
            // Note: We don't need to delete from MedicinesGiven because of ON DELETE CASCADE
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    // Method to load a health record by ID
    public boolean loadById(int id) {
        String query = "SELECT * FROM HealthRecords WHERE HealthRecord_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, id);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                HealthRecord_id = rs.getInt("HealthRecord_id");
                Animal_id = rs.getString("Animal_id");
                VisitDate = rs.getDate("VisitDate");
                Diagnosis = rs.getString("Diagnosis");
                Treatment = rs.getString("Treatment");
                Employee_id = rs.getInt("Employee_id");
                if (rs.wasNull()) {
                    Employee_id = null;
                    attendingVet = null;
                } else {
                    // Load the vet using polymorphism
                    loadAttendingVet();
                }
                NextCheckupDate = rs.getDate("NextCheckupDate");
                created_at = rs.getTimestamp("created_at");
                updated_at = rs.getTimestamp("updated_at");

                // Load medicines
                loadMedicines();

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return false;
    }

    // Helper method to load medicines for this health record
    private void loadMedicines() {
        medicinesGiven.clear();
        String query = "SELECT * FROM MedicinesGiven WHERE HealthRecord_id = ?";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, HealthRecord_id);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Medicine medicine = new Medicine();
                medicine.setMedicineGiven_id(rs.getInt("MedicineGiven_id"));
                medicine.setMedicine(rs.getString("Medicine"));
                medicine.setDosage(rs.getString("Dosage"));
                medicinesGiven.add(medicine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
    }

    // Static method to get all health records
    public static List<HealthRecord> getAllHealthRecords() {
        List<HealthRecord> records = new ArrayList<>();
        String query = "SELECT * FROM HealthRecords ORDER BY VisitDate DESC";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                HealthRecord record = new HealthRecord();
                record.setHealthRecord_id(rs.getInt("HealthRecord_id"));
                record.setAnimal_id(rs.getString("Animal_id"));
                record.setVisitDate(rs.getDate("VisitDate"));
                record.setDiagnosis(rs.getString("Diagnosis"));
                record.setTreatment(rs.getString("Treatment"));

                Integer empId = rs.getInt("Employee_id");
                if (rs.wasNull()) {
                    record.setEmployee_id(null);
                } else {
                    record.setEmployee_id(empId);
                }

                record.setNextCheckupDate(rs.getDate("NextCheckupDate"));
                record.setCreated_at(rs.getTimestamp("created_at"));
                record.setUpdated_at(rs.getTimestamp("updated_at"));

                // Load medicines for this record
                record.loadMedicines();

                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return records;
    }

    // Get health records for a specific animal
    public static List<HealthRecord> getHealthRecordsForAnimal(String animalId) {
        List<HealthRecord> records = new ArrayList<>();
        String query = "SELECT * FROM HealthRecords WHERE Animal_id = ? ORDER BY VisitDate DESC";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, animalId);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                HealthRecord record = new HealthRecord();
                record.setHealthRecord_id(rs.getInt("HealthRecord_id"));
                record.setAnimal_id(rs.getString("Animal_id"));
                record.setVisitDate(rs.getDate("VisitDate"));
                record.setDiagnosis(rs.getString("Diagnosis"));
                record.setTreatment(rs.getString("Treatment"));

                Integer empId = rs.getInt("Employee_id");
                if (rs.wasNull()) {
                    record.setEmployee_id(null);
                } else {
                    record.setEmployee_id(empId);
                }

                record.setNextCheckupDate(rs.getDate("NextCheckupDate"));
                record.setCreated_at(rs.getTimestamp("created_at"));
                record.setUpdated_at(rs.getTimestamp("updated_at"));

                // Load medicines for this record
                record.loadMedicines();

                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return records;
    }

    // Get health records by veterinarian - demonstrating polymorphism
    public static List<HealthRecord> getHealthRecordsByVeterinarian(Employee vet) {
        if (!(vet instanceof Veterinarian)) {
            throw new IllegalArgumentException("Employee must be a Veterinarian");
        }

        List<HealthRecord> records = new ArrayList<>();
        String query = "SELECT * FROM HealthRecords WHERE Employee_id = ? ORDER BY VisitDate DESC";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, vet.getEmployeeID());
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                HealthRecord record = new HealthRecord();
                record.setHealthRecord_id(rs.getInt("HealthRecord_id"));
                record.setAnimal_id(rs.getString("Animal_id"));
                record.setVisitDate(rs.getDate("VisitDate"));
                record.setDiagnosis(rs.getString("Diagnosis"));
                record.setTreatment(rs.getString("Treatment"));
                record.setEmployee_id(vet.getEmployeeID());
                record.setAttendingVet(vet); // Set the actual vet object directly

                record.setNextCheckupDate(rs.getDate("NextCheckupDate"));
                record.setCreated_at(rs.getTimestamp("created_at"));
                record.setUpdated_at(rs.getTimestamp("updated_at"));

                // Load medicines for this record
                record.loadMedicines();

                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return records;
    }

    // Generate next available HealthRecord_id
    public static int getNextId() {
        int nextId = 1;
        String query = "SELECT MAX(HealthRecord_id) as max_id FROM HealthRecords";
        try {
            Connection connection = getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                nextId = rs.getInt("max_id") + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            disconnect();
        }
        return nextId;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("HealthRecord{")
                .append("id=").append(HealthRecord_id)
                .append(", animal=").append(Animal_id)
                .append(", date=").append(VisitDate)
                .append(", diagnosis='").append(Diagnosis).append('\'')
                .append(", treatment='").append(Treatment).append('\'');

        if (attendingVet != null) {
            if (attendingVet instanceof Veterinarian) {
                Veterinarian vet = (Veterinarian) attendingVet;
                sb.append(", vet='").append(vet.getFirstName()).append(" ").append(vet.getLastName())
                        .append(" (").append(vet.getSpecialization()).append(")'");
            } else {
                sb.append(", employee='").append(attendingVet.getFirstName()).append(" ").append(attendingVet.getLastName()).append("'");
            }
        } else if (Employee_id != null) {
            sb.append(", employeeId=").append(Employee_id);
        }

        sb.append(", nextCheckup=").append(NextCheckupDate)
                .append(", medicines=").append(medicinesGiven.size())
                .append('}');

        return sb.toString();
    }
}