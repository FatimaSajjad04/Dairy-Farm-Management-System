package com.dfms.dairy_farm_management_system.models;

import com.dfms.dairy_farm_management_system.connection.DBConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.Date;

import static com.dfms.dairy_farm_management_system.connection.DBConfig.disconnect;

public class Employee implements Model {
    private String first_name;
    private String last_name;
    private String gender;
    private String address;
    private float salary;
    private Date hire_date;
    private Timestamp created_at;
    private Timestamp updated_at;
    private long CNIC;
    private String email;
    private int Contact;
    private String status;
    private String shift;
    private int Employee_id;
    private String type;
    public Employee() {
        this.created_at = Timestamp.valueOf(LocalDateTime.now());
        this.updated_at = Timestamp.valueOf(LocalDateTime.now());
    }

    public String getFirstName() {
        return first_name;
    }

    public void setFirstName(String first_name) {
        this.first_name = first_name;
    }

    public String getLastName() {
        return last_name;
    }

    public void setLastName(String last_name) {
        this.last_name = last_name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public long getCNIC() {
        return CNIC;
    }
    public void setCNIC(long CNIC) {
        this.CNIC = CNIC;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getContact() {
        return Contact;
    }

    public void setContact(int Contact) {
        this.Contact = Contact;
    }
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public float getSalary() {
        return salary;
    }

    public void setSalary(float salary) {
        this.salary = salary;
    }

    public Date getHireDate() {
        return hire_date;
    }

    public void setHireDate(Date hire_date) {
        this.hire_date = hire_date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setEmployeeID(int Employee_id) {
        this.Employee_id = Employee_id;
    }
    public int getEmployeeID() {
        return Employee_id;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }
    public Timestamp getUpdatedAt() {
        return updated_at;
    }

    public void setUpdatedAt(Timestamp updated_at) {
        this.updated_at = updated_at;
    }

    public Timestamp getCreatedAt() {
        return created_at;
    }

    public void setCreatedAt(Timestamp created_at) {
        this.created_at = created_at;
    }

    public void setType(String type) { this.type = type; }
    public String getType() { return this.type; }

    @Override
    public boolean save() {
        String insertQuery = "INSERT INTO employees (first_name, last_name, gender, Employee_id, CNIC, email, address, salary, hire_date, Status, Shift, Contact, created_at, updated_at) VALUES (?, ?, ?, ?, ?,?,?, ?, ?, ?, ?, ?,?,?)";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);

            preparedStatement.setString(1, first_name);
            preparedStatement.setString(2, last_name);

            if (gender.equalsIgnoreCase("Male")) {
                preparedStatement.setString(3, "Male");
            } else {
                preparedStatement.setString(3, "Female");
            }
            preparedStatement.setInt(4, Employee_id);
            preparedStatement.setLong(5, CNIC);
            preparedStatement.setString(6, email);
            preparedStatement.setString(7, address);
            preparedStatement.setString(8, String.valueOf(salary));
            preparedStatement.setDate(9, hire_date);
            preparedStatement.setString(10, status);
            preparedStatement.setString(11, shift);
            preparedStatement.setInt(12, Contact);
            preparedStatement.setTimestamp(13, created_at);
            preparedStatement.setTimestamp(14, updated_at);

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
        String updateQuery = "UPDATE employees SET " +
                "first_name = ?, last_name = ?, gender = ?, CNIC = ?, email = ?, address = ?, salary = ?, hire_date = ?, Status = ?, Shift = ?, Contact = ?, updated_at = ? " +
                "WHERE Employee_id = ?";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);

            preparedStatement.setString(1, first_name);
            preparedStatement.setString(2, last_name);
            preparedStatement.setString(3, gender); // Should be "Male" or "Female"
            preparedStatement.setLong(4, CNIC);
            preparedStatement.setString(5, email);
            preparedStatement.setString(6, address);
            preparedStatement.setFloat(7, salary);
            preparedStatement.setDate(8, hire_date);
            preparedStatement.setString(9, status);
            preparedStatement.setString(10, shift);
            preparedStatement.setInt(11, Contact);
            preparedStatement.setTimestamp(12, Timestamp.valueOf(java.time.LocalDateTime.now()));
            preparedStatement.setInt(13, Employee_id);

            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }

    @Override
    public boolean delete() {
        String deleteQuery = "DELETE FROM employees WHERE employees.Employee_id = '" + Employee_id + "'";
        try {
            Connection connection = DBConfig.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery);
            return preparedStatement.executeUpdate() != 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            disconnect();
        }
    }
    public static Employee getEmployeeById(int employeeId) {
        String query = "SELECT * FROM `employees` WHERE `Employee_id` = ?";
        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, employeeId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Employee employee = new Employee();
                employee.setEmployeeID(resultSet.getInt("Employee_id"));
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
                employee.setCreatedAt(resultSet.getTimestamp("created_at"));
                employee.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                return employee;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employee_id=" + Employee_id +
                ", first_name='" + first_name + '\'' +
                ", last_name='" + last_name + '\'' +
                ", gender='" + gender + '\'' +
                ", CNIC=" + CNIC +
                ", email=" + email +
                ", address='" + address + '\'' +
                ", salary=" + salary +
                ", hire_date=" + hire_date +
                ", status='" + status + '\'' +
                ", shift='" + shift + '\'' +
                ", contact=" + Contact +
                ", created_at=" + created_at +
                ", updated_at=" + updated_at +
                '}';
    }
}
