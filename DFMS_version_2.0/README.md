# Dairy Farm Management System

A desktop application built with Java, JavaFX, and MySQL for centralizing daily dairy-farm operations. The system gives administrators a single dashboard for monitoring milk production and storage, recording sales and revenue, managing clients and suppliers, tracking feed inventory, administering employee records and user accounts, and maintaining detailed livestock, health, breeding, and vaccination records.

## Working Demo

Watch the project demo on [YouTube](https://youtu.be/lUby4jmucPw).


https://github.com/user-attachments/assets/085098ac-1722-48d2-980e-13dc9f7eaef1






## Features

### Dashboard
- Overview of cows, bulls, calves, employees, clients, and suppliers.
- Central navigation for all farm-management modules.
- Summaries and charts for operational and sales data.

### Livestock and Breed Management
- Add, view, update, and delete animal records.
- Track animal type, breed, gender, birth date, weight, purchase date, price, and parent information.
- Manage breed records.
- Record births and breeding activity.
- View individual animal details.

### Health and Vaccination
- Create and manage animal health records.
- Record diagnoses, treatments, medicines, and next checkup dates.
- Track vaccinations, administered doses, responsible employees, and next due dates.

### Feed Management
- Maintain feed inventory with quantity, cost per unit, category, supplier, purchase date, and expiry date.
- Create and update feed schedules for individual animals.
- Track scheduled feeding times, quantity, and responsible employees.
- Monitor feed stock and purchasing information.

### Milk Production
- Record morning and evening milk quantities.
- Calculate total milk production from morning and evening entries.
- Track the employee responsible for each production record.
- Audit production changes and transfer production to storage tanks.

### Milk Storage
- Manage milk storage tanks and capacities.
- Record current milk volume, temperature, and last cleaning date.
- Categorize storage for cows, goats, sheep, bulls, and calves.
- Transfer quantities between production and storage.

### Milk Sales
- Record sales, quantity, rate per liter, payment status, client, and salesperson.
- Automatically calculate sale totals as `quantitySold × ratePerLiter`.
- Search and manage sale records.

### Revenue
- Track milk-sale and feed-related revenue entries.
- Display total revenue, sales totals, and feed costs.
- Link revenue records to sale or feed records.
- Categorize entries as milk sale, feed, or other.
- Export revenue data to PDF or Excel.

### Clients and Suppliers
- Maintain client profiles by name, type, email, and contact number.
- Manage supplier details, products, contact information, and address.
- Add, update, delete, search, and view records.
- Export client and supplier lists to PDF or Excel.

### Employee Management
- Add, update, and remove employee records.
- Track salary, shift, hire date, status, contact details, address, CNIC, and email.
- Support employee roles/types including:
  - Veterinarian
  - Milker
  - Manager
  - Cleaner
  - Maintenance staff
- Export employee records to PDF or Excel.

### Users and Security
- Create and manage application users.
- Link users to employee records.
- Track user status and last login.
- Hash passwords before storing them.
- Use session information to display the logged-in user.

### Reports and Export
- View health, breeding, vaccination, and feed-schedule reports.
- Search and filter tabular records.
- Export supported records to PDF or Excel.
- Use in-app file chooser dialogs to select export locations.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java |
| Desktop UI | JavaFX 18 |
| UI Layout | FXML and CSS |
| Database | MySQL 8 |
| JDBC | MySQL Connector/J 8.0.31 |
| Build Tool | Apache Maven |
| Spreadsheet Export | Apache POI 5.2.3 |
| PDF Export | iText 5.5.13.3 and iText 7 layout 7.2.4 |
| Testing | JUnit 4 |
| Logging | SLF4J and Log4j |
| Packaging | Java JAR / JavaFX Maven Plugin |

## Project Structure

```text
DFMS_version_2.0/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/dfms/dairy_farm_management_system/
│   │   │       ├── connection/  # Database configuration and SQL files
│   │   │       ├── controllers/ # JavaFX screens and event handling
│   │   │       ├── helpers/     # Shared UI and utility methods
│   │   │       └── models/      # Application data models
│   │   └── resources/           # FXML, CSS, images, and icons
│   └── test/                    # JUnit tests
├── dairyfarm.jar                 # Prebuilt application JAR
├── dairyfarm.sql                 # Database setup script
├── pom.xml                       # Maven dependencies and build configuration
└── Dockerfile                    # Experimental container setup
```

## Prerequisites

- Windows, Linux, or macOS
- Java 18 JDK
- Apache Maven 3.8 or later
- MySQL 8.0
- A graphical desktop environment for JavaFX

## Database Setup

1. Start the MySQL server.
2. Open MySQL Workbench or the MySQL command-line client.
3. Create the database:

   ```sql
   CREATE DATABASE dairyfarm;
   USE dairyfarm;
   ```

4. Import the prepared database dump:

   **MySQL Workbench**
   - Open `src/main/java/com/dfms/dairy_farm_management_system/connection/dairyfarm.sql`.
   - Select the `dairyfarm` schema.
   - Execute the SQL script.

   **Command line**

   ```bash
   mysql -u root -p dairyfarm < src/main/java/com/dfms/dairy_farm_management_system/connection/dairyfarm.sql
   ```

The database dump includes tables and sample data for animals, breeds, breeding and birth records, feed, health records, vaccinations, employees, clients, suppliers, milk production, storage, sales, and revenue.

## Configure the Database Connection

Open:

```text
src/main/java/com/dfms/dairy_farm_management_system/connection/DBConfig.java
```

Update the connection constants for your local MySQL installation:

```java
private static final String DB_URL =
        "jdbc:mysql://localhost:3306/dairyfarm";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```

For a new deployment, prefer a dedicated MySQL account instead of storing a database password directly in source code or committing real credentials.

## Run the Application

From the project directory:

```bash
cd DFMS_version_2.0
mvn clean javafx:run
```

To build the project:

```bash
mvn clean package
```

You can also run the included JAR after confirming that Java and the required JavaFX/JDBC dependencies are available:

```bash
java -jar dairyfarm.jar
```

## Login

The database dump contains sample application users. Check the `users` table for available usernames and statuses before signing in.

To create a clean test account:

1. Add or select an employee record.
2. Add a user linked to that employee through `Employee_id`.
3. Store the password using the application's password handling.

Because credential seeds may differ between database dumps, do not rely on a hard-coded demo username or password.

## Testing

Run the Maven test suite with:

```bash
mvn test
```

The project includes tests for helper behavior and dashboard/controller functionality.

## Docker Note

The repository includes a `Dockerfile`, but it uses a Java 11 base image while the Maven configuration is set to Java 18 and JavaFX 18. It is also configured as a desktop application image and does not provide a display server. Review and update the Dockerfile before using it as a production container setup.

## Security Recommendations

- Change database credentials before deployment.
- Use environment variables or a configuration file for database settings.
- Create a least-privilege MySQL account for the application.
- Continue replacing plain-text demo credentials with secure password hashing.
- Do not commit database passwords or other secrets.
