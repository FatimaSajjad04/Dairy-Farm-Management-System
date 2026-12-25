-- drop database dairyfarm; 
-- DESCRIBE revenue;
-- SELECT * FROM MilkProduction;
Create database dairyfarm;
use dairyfarm;

CREATE TABLE Animal (
                          Animal_id varchar (30),
                          Breed_id INT(11),
                          Type enum ('cow' , 'bull', 'goat' , 'sheep', 'calf'),
                          birth_date DATE,
                          Gender enum ('male' , 'female') ,
                          Weight DECIMAL(5,2),
                          Purchase_date DATE,
                          Purchase_price DECIMAL(10,2),
                          Parent_id varchar (30),
                          created_at TIMESTAMP,
                          updated_at TIMESTAMP
);


-- Breed Table
CREATE TABLE Breed (
                         Breed_id INT PRIMARY KEY AUTO_INCREMENT,
                         Breed_name VARCHAR(100)
);
Select * from animal;
CREATE TABLE IF NOT EXISTS birth_record (
                                              birth_id int PRIMARY KEY AUTO_INCREMENT,
                                              mother_id varchar(30) NOT NULL,
    child_id varchar(30) NOT NULL,
    health_status varchar(100),
    DOB DATE,
    birthType varchar(30)
    -- CONSTRAINT birthRecordMotherFK foreign key(mother_id) references Animals(id),
    -- CONSTRAINT birthRecordChildFK foreign key(child_id) references Animals(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS breeding_record (
                                                 breeding_id INT PRIMARY KEY AUTO_INCREMENT,
                                                 mother_id VARCHAR(30) NOT NULL,
    father_id VARCHAR(30) NOT NULL,
    handled_by INT NOT NULL,
    pregnancy_status TINYINT(1),
    health_status VARCHAR(100),
    date_of_service DATE NOT NULL,
    birthType VARCHAR(30),
    expected_delivery_date DATE,
    method VARCHAR(30),
    confirmed_pregnancy TINYINT(1),
    actual_delivery_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    -- CONSTRAINT breedingRecordMotherFK FOREIGN KEY (mother_id) REFERENCES Animals(animal_id),
    -- CONSTRAINT breedingRecordFatherFK FOREIGN KEY (father_id) REFERENCES Animals(animal_id),
    -- CONSTRAINT breedingRecordHandledByFK FOREIGN KEY (handled_by) REFERENCES Employees(employee_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- INSERT INTO Employees (employee_id, name) VALUES (101, 'John Doe');

-- Sample breeding record
INSERT INTO breeding_record (
    mother_id, father_id, handled_by, pregnancy_status, health_status,
    date_of_service, birthType, expected_delivery_date, method,
    confirmed_pregnancy, actual_delivery_date, created_at, updated_at
) VALUES (
             'A001', 'A002', 101, 1, 'Healthy',
             '2025-05-01', 'Single', '2025-12-01', 'Artificial Insemination',
             1, '2025-11-28', NOW(), NOW()
         );

-- DUmmy values

-- --------------------------------------------------------

-- FeedSchedule Table
CREATE TABLE feed_schedule (
                                 Schedule_id INT PRIMARY KEY,
                                 Animal_id varchar (30),
                                 Feed_id INT,
                                 Date DATE,
                                 Quantity_given DECIMAL(5,2),
                                 Employee_id INT,
                                 Time_slot enum ('Morning', 'Noon', 'Evening'),
                                 created_at TIMESTAMP,
                                 updated_at TIMESTAMP

);

INSERT INTO Animal (Animal_id, Breed_id, Type, birth_date, Gender, Weight, Purchase_date, Purchase_price, Parent_id, created_at, updated_at) VALUES
                                                                                                                                                                         ('A001', 1, 'cow', '2022-03-15', 'female', 450.50, '2022-06-10', 75000.00, NULL, NOW(), NOW()),
                                                                                                                                                                         ('A002', 2, 'bull', '2021-11-20', 'male', 500.00, '2022-02-01', 80000.00, NULL, NOW(), NOW()),
                                                                                                                                                                         ('A003', 3, 'goat', '2023-01-10', 'female', 60.75, '2023-03-05', 15000.00, NULL, NOW(), NOW()),
                                                                                                                                                                         ('A004', 4, 'sheep', '2023-05-12', 'female', 70.00, '2023-06-01', 18000.00, NULL, NOW(), NOW()),
                                                                                                                                                                         ('A005', 1, 'calf', '2024-01-10', 'male', 120.00, NULL, NULL, 'A001', NOW(), NOW());
INSERT INTO birth_record (mother_id, child_id, health_status, DOB, birthType) VALUES
                                                                                              ('A001', 'A005', 'Healthy calf, no complications', '2024-01-10', 'Natural'),
                                                                                              ('A003', 'A006', 'Weak at birth but stable now', '2024-03-05', 'Assisted');
INSERT INTO breeding_record (mother_id, father_id, handled_by, pregnancy_status, health_status, date_of_service, birthType, expected_delivery_date, method) VALUES
                                                                                                                                                                                    ('A001', 'A002', 101, 1, 'Normal cycle, healthy signs', '2023-04-01', 'Single', '2024-01-01', 'Natural'),
                                                                                                                                                                                    ('A003', 'A002', 102, 1, 'Under observation', '2023-06-10', 'Twin', '2024-03-10', 'Artificial Insemination');

INSERT INTO feed_schedule (Schedule_id, Animal_id, Feed_id, Date, Quantity_given, Employee_id, Time_slot)
VALUES
    (201, 'A001', 1, '2025-05-01', 5.50, 1, 'Morning'),
    (202, 'A002', 2, '2025-05-01', 6.00, 2, 'Noon'),
    (203, 'A003', 3, '2025-05-01', 2.75, 3, 'Evening'),
    (204, 'A004', 2, '2025-05-01', 3.50, 1, 'Morning');
-- Table structure for table employees
--

CREATE TABLE employees (
                             Employee_id int PRIMARY KEY,
                             first_name varchar(20) NOT NULL,
                             last_name varchar(20) NOT NULL,
                             gender enum('Female','Male') NOT NULL,
                             CNIC BIGINT NOT NULL,
                             email varchar(50) NOT NULL,
                             address text DEFAULT NULL,
                             salary float NOT NULL,
                             hire_date date NOT NULL,
                             Status varchar(20) NOT NULL,
                             Shift varchar(100) NOT NULL,
                             Contact BIGINT NOT NULL,
                             created_at timestamp NOT NULL DEFAULT current_timestamp(),
                             updated_at timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO employees (
    Employee_id,first_name, last_name, gender,  CNIC, email,
    address, salary, hire_date, Status, Shift, Contact, created_at, updated_at) VALUES
                                                                                                    ( 101,'Ayesha', 'Khan', 'Female', 421017654, 9001, '123 Garden Town, Lahore', 55000.00, '2022-03-15', 'Active', 'Morning', 7001, NOW(), NOW()),
                                                                                                    (102,'Ahmed', 'Raza', 'Male',  374059823, 9002, '56 Model Town, Lahore', 47000.00, '2021-11-10', 'Active', 'Evening', 7002, NOW(), NOW()),
                                                                                                    (103,'Sana', 'Malik', 'Female', 352017621, 9003, '89 Gulberg, Lahore', 60000.00, '2023-01-05', 'Active', 'Morning', 7003, NOW(), NOW()),
                                                                                                    (104,'Usman', 'Ali', 'Male', 611019873, 9004, '17 DHA Phase 3, Lahore', 52000.00, '2020-07-22', 'Active', 'Night', 7004, NOW(), NOW()),
                                                                                                    (105,'Nida', 'Shaikh', 'Female', 421019001, 9005, '200 Shadman, Lahore', 58000.00, '2022-08-30', 'Active', 'Evening', 7005, NOW(), NOW());

create table veterinarians(
                              Employee_id INT PRIMARY KEY,
                              license_number INT,
                              specialization varchar(50)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;
create table cleaners(
                         Employee_id INT PRIMARY KEY,
                         cleaning_area INT,
                         hazardous_material_training TINYINT(1)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;
create table milkers(
                        Employee_id INT PRIMARY KEY,
                        cows_per_shift INT,
                        milking_speed INT
)ENGINE=InnoDB DEFAULT CHARSET=utf8;
create table maintenance_staff(
                                  Employee_id INT PRIMARY KEY,
                                  specialization VARCHAR(60),
                                  licensed TINYINT(1)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;

create table manager(
                        Employee_id INT PRIMARY KEY,
                        department VARCHAR(60),
                        has_management_certification TINYINT(1)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;
-- Populate veterinarians

INSERT INTO veterinarians (Employee_id, license_number, specialization) VALUES
                                                                            (101, 10001, 'Bovine Medicine'),
                                                                            (102, 10002, 'Reproductive Health'),
-- (3, 10003, 'Infectious Diseases'),
-- (4, 10004, 'Surgery'),
                                                                            (105, 10005, 'Dairy Nutrition');
INSERT INTO employees (
    Employee_id, first_name, last_name, gender, CNIC, email,
    address, salary, hire_date, Status, Shift, Contact, created_at, updated_at
) VALUES
      (106, 'Bilal', 'Qureshi', 'Male', 374051112, 9006, '12 Ferozepur Road, Lahore', 49000.00, '2021-09-12', 'Active', 'Morning', 7006, NOW(), NOW()),
      (107, 'Fatima', 'Noor', 'Female', 352019999, 9007, '22 Johar Town, Lahore', 61000.00, '2023-04-18', 'Active', 'Evening', 7007, NOW(), NOW()),
      (108, 'Hassan', 'Zahid', 'Male', 611018888, 9008, '9 Askari 10, Lahore Cantt', 53000.00, '2022-02-27', 'Active', 'Night', 7008, NOW(), NOW()),
      (109, 'Zara', 'Iqbal', 'Female', 421018001, 9009, '101 Wapda Town, Lahore', 56000.00, '2023-06-10', 'Active', 'Morning', 7009, NOW(), NOW()),
      (110, 'Tariq', 'Mehmood', 'Male', 374051234, 9010, '75 Samanabad, Lahore', 50000.00, '2020-10-25', 'Active', 'Evening', 7010, NOW(), NOW()),
      (111, 'Areeba', 'Siddiqui', 'Female', 352018765, 9011, '31 Faisal Town, Lahore', 62000.00, '2021-05-03', 'Active', 'Morning', 7011, NOW(), NOW()),
      (112, 'Salman', 'Yousaf', 'Male', 611019456, 9012, '67 Allama Iqbal Town, Lahore', 48000.00, '2022-12-12', 'Active', 'Night', 7012, NOW(), NOW()),
      (113, 'Mehwish', 'Rafiq', 'Female', 421017822, 9013, '44 Township, Lahore', 59000.00, '2023-03-08', 'Active', 'Evening', 7013, NOW(), NOW()),
      (114, 'Imran', 'Ashraf', 'Male', 374059876, 9014, '18 Mughalpura, Lahore', 54000.00, '2021-07-15', 'Active', 'Morning', 7014, NOW(), NOW()),
      (115, 'Lubna', 'Hassan', 'Female', 352019321, 9015, '39 Garden Town Extension, Lahore', 57000.00, '2022-09-22', 'Active', 'Night', 7015, NOW(), NOW());

-- Populate cleaners
INSERT INTO cleaners (Employee_id, cleaning_area, hazardous_material_training) VALUES
                                                                                   (103, 101, 1),
                                                                                   (104, 102, 0),
                                                                                   (106, 103, 1)
;

-- Populate milkers
INSERT INTO milkers (Employee_id, cows_per_shift, milking_speed) VALUES
                                                                     (107, 30, 25),
                                                                     (108, 35, 28),
                                                                     (109, 40, 24);

-- Populate maintenance_staff
INSERT INTO maintenance_staff (Employee_id, specialization, licensed) VALUES
                                                                          (110, 'Electrical Systems', 1),
                                                                          (111, 'Plumbing', 0),
                                                                          (112, 'Equipment Maintenance', 1);


-- Populate manager
INSERT INTO manager (Employee_id, department, has_management_certification) VALUES
                                                                                (113, 'Operations', 1),
                                                                                (114, 'Logistics', 1),
                                                                                (115, 'Human Resources', 0);
-- Constraints for later
-- FOREIGN KEY (Animal_id) REFERENCES Animal(Animal_id),
-- FOREIGN KEY (Feed_id) REFERENCES Feed(Feed_id),
-- FOREIGN KEY (Employee_id) REFERENCES Employee(Employee_id)
-- Did not make type table
-- Type Table



CREATE TABLE users (
                         user_id INT NOT NULL PRIMARY KEY,
                         username VARCHAR(50) NOT NULL,
                         password VARCHAR(255) NOT NULL,
                         Employee_id INT NOT NULL,  -- Foreign key
                         last_login DATETIME,
                         status VARCHAR(20),
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO users (user_id, username, password, Employee_id, last_login, status, created_at, updated_at) VALUES
                                                                                                                               (1, 'john_doe', '12345', 101, '2025-05-06 10:15:00', 'active', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                                               (2, 'jane_smith', 'password', 102, '2025-05-05 22:30:00', 'inactive', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                                               (3, 'mike_ross', 'letmein', 103, NULL, 'pending', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                                               (4, 'rachel_zane', 'rachel123', 104, '2025-05-06 08:45:00', 'active', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                                               (5, 'harvey_specter', 'harvey!', 105, '2025-05-06 12:00:00', 'banned', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Dumping data for table users
--

-- Feed Table

CREATE TABLE IF NOT EXISTS FeedInventory (
                                               Feed_id INT PRIMARY KEY AUTO_INCREMENT,
                                               FeedName VARCHAR(100) NOT NULL,
    Quantity DECIMAL(10,2),
    CostPerUnit DECIMAL(10,2),
    Category VARCHAR(50),
    Supplier_id INT,
    PurchaseDate DATE,
    ExpiryDate DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO FeedInventory (
    FeedName, Quantity, CostPerUnit, Category, Supplier_id,
    PurchaseDate, ExpiryDate
) VALUES
      ('Corn Silage', 500.00, 3.50, 'Forage', 1, '2025-04-15', '2025-07-15'),
      ('Alfalfa Hay', 300.00, 4.75, 'Forage', 2, '2025-04-20', '2025-08-01'),
      ('Soybean Meal', 200.00, 6.25, 'Protein Supplement', 1, '2025-04-25', '2025-06-30'),
      ('Mineral Mix', 50.00, 12.00, 'Supplement', 3, '2025-05-01', '2026-05-01'),
      ('Cottonseed Hulls', 150.00, 2.80, 'Fiber Source', 2, '2025-04-10', '2025-09-30');

CREATE TABLE FeedDetails (
                               Feed_id INT,
                               FeedName VARCHAR(100),
                               Schedule_id INT PRIMARY KEY,
                               Time_slot ENUM('Morning', 'Noon', 'Evening'),
                               quantity DECIMAL(5,2),
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    -- Optional foreign key:
    -- FOREIGN KEY (Schedule_id) REFERENCES FeedSchedule(Schedule_id)
);

-- Dummy Data for FeedDetails
INSERT INTO FeedDetails (Feed_id, FeedName, Schedule_id, Time_slot, quantity)
VALUES
    (1, 'Corn Meal', 101, 'Morning', 25.50),
    (2, 'Alfalfa Hay', 102, 'Noon', 30.00),
    (3, 'Soybean Meal', 103, 'Evening', 20.75);


Select * from users;
-- Clients Table
CREATE TABLE Client (
                          id INT(11) NOT NULL AUTO_INCREMENT,
                          nameClient VARCHAR(100) NOT NULL,
                          typeClient ENUM('individual', 'business', 'government', 'nonprofit') NOT NULL,
                          email VARCHAR(50),
                          contact BIGINT,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO Client (nameClient, typeClient, email, contact)
VALUES
    ('Ali Khan', 'individual', 'alikhan@gmail.com', 923001234567),
    ('Pak Dairy Pvt Ltd', 'business', 'info@pakdairy.com', 923004445566),
    ('Govt Livestock Dept', 'government', 'livestock@gov.pk', 923006667788),
    ('Animal Welfare Org', 'nonprofit', 'support@awo.org', 923009998877);

-- MilkStorage Table
CREATE TABLE MilkStorage (
                               storage_id INT(11) NOT NULL AUTO_INCREMENT,
                               type ENUM('cow','bull','calf','goat','sheep') NOT NULL,
                               currentVolume DECIMAL(10,2) DEFAULT 0,
                               dateLastCleaned DATE,
                               tankName VARCHAR(100),
                               capacity DECIMAL(10,2),
                               temperature DECIMAL(5,2),
                               PRIMARY KEY (storage_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO MilkStorage (type, currentVolume, dateLastCleaned, tankName, capacity, temperature) VALUES
                                                                                                                  ('cow', 100.00, '2025-05-01', 'Tank A', 500.00, 4.0),
                                                                                                                  ('goat', 50.00, '2025-05-02', 'Tank B', 200.00, 3.8),
                                                                                                                  ('sheep', 30.00, '2025-05-05', 'Tank C', 150.00, 3.5);

-- MilkProduction Table
CREATE TABLE MilkProduction (
                                  production_id INT(11) NOT NULL AUTO_INCREMENT,
                                  employee_id INT(11),
                                  production_date DATE NOT NULL,
                                  morning_milk DECIMAL(10,2) DEFAULT 0,
                                  evening_milk DECIMAL(10,2) DEFAULT 0,
                                  total_milk DECIMAL(10,2) GENERATED ALWAYS AS (morning_milk + evening_milk) STORED,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  PRIMARY KEY (production_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO MilkProduction (employee_id, production_date, morning_milk, evening_milk) VALUES
                                                                                                    (1, '2025-05-03', 30.5, 28.0),
                                                                                                    (2, '2025-05-03', 25.0, 27.5),
                                                                                                    (3, '2025-05-04', 35.0, 33.0),
                                                                                                    (4, '2025-05-04', 20.0, 22.5);

-- Production_Storage Table
CREATE TABLE Production_Storage (
                                      production_id INT(11) NOT NULL,
                                      storage_id INT(11) NOT NULL,
                                      quantity_transferred DECIMAL(10,2) NOT NULL,
                                      transfer_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      PRIMARY KEY (production_id, storage_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO Production_Storage (production_id, storage_id, quantity_transferred) VALUES
                                                                                             (1, 1, 58.5),
                                                                                             (2, 2, 52.5),
                                                                                             (3, 3, 68.0),
                                                                                             (4, 4, 42.5);

-- MilkSales Table
CREATE TABLE MilkSales (
                             saleId INT(11) NOT NULL AUTO_INCREMENT,
                             saleDate DATE NOT NULL,
                             clientId INT(11),
                             clientName VARCHAR(20),
                             quantitySold DECIMAL(10,2) NOT NULL,
                             ratePerLiter DECIMAL(8,2) NOT NULL,
                             Total_price DECIMAL(10,2) GENERATED ALWAYS AS (quantitySold * ratePerLiter) STORED,
                             paymentStatus VARCHAR(20) DEFAULT 'Pending',
                             soldBy INT(11),
                             createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updatedAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             PRIMARY KEY (saleId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO MilkSales (saleDate, clientId, clientName, quantitySold, ratePerLiter, paymentStatus, soldBy) VALUES
                                                                                                                              ('2025-05-04', 1, 'John Doe', 20.0, 110.00, 'Paid', 1),
                                                                                                                              ('2025-05-04', 3, 'BizCorp', 50.0, 100.00, 'Pending', 2),
                                                                                                                              ('2025-05-05', 2, 'Jane Smith', 15.0, 115.00, 'Paid', 3),
                                                                                                                              ('2025-05-05', 4, 'GovDept', 60.0, 98.00, 'Pending', 4);

-- Revenue Table
CREATE TABLE Revenue (
                           revenueId INT(11) NOT NULL AUTO_INCREMENT,
                           saleId INT(11),
                           feedId INT(11),
                           date DATE NOT NULL,
                           category VARCHAR(50),
                           amount DECIMAL(12,2) NOT NULL,
                           PRIMARY KEY (revenueId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO Revenue (saleId, feedId, date, category, amount) VALUES
                                                                             (1, 1, '2025-05-04', 'Milk', 2200.00),
                                                                             (2, 2, '2025-05-04', 'Milk', 5000.00),
                                                                             (3, 3, '2025-05-05', 'Milk', 1725.00),
                                                                             (4, 4, '2025-05-05', 'Milk', 5880.00);


CREATE TABLE IF NOT EXISTS supplier (
                                          supplier_id int PRIMARY KEY,
                                          supplier_name varchar(50) NOT NULL,
    productType varchar(30),
    contact_number int NOT NULL,
    address varchar(70),
    created_at timestamp NOT NULL DEFAULT current_timestamp(),
    updated_at timestamp NOT NULL DEFAULT current_timestamp()
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS Vaccination (
                                             vaccination_id int PRIMARY KEY,
                                             animal_id varchar(30) NOT NULL,
    vaccination_name varchar(25),
    administered_by int NOT NULL,
    dose decimal,
    vaccination_date DATE,
    next_due_date DATE
    -- CONSTRAINT vaccinationAnimalFK foreign key (animal_id) REFERENCES Animals(animal_id),
    -- CONSTRAINT vaccinationAdministeredByFK foreign key (administered_by) REFERENCES Employees(employee_id)
    )ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- feed inventory and supplier bridge table

CREATE TABLE IF NOT EXISTS feedAndSupplier(
                                                feed_id INT,
                                                supplier_id INT
    -- CONSTRAINT fsPK PRIMARY KEY(feed_id,supplier_id),
    --  CONSTRAINT fsfeedFK FOREIGN KEY (feed_id) REFERENCES feedinventory(feed_id),
    --   CONSTRAINT fssupplierFK FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE feedAndRevenue(
                                 feed_id INT,
                                 revenue_id INT
    -- CONSTRAINT frPK PRIMARY KEY(feed_id,revenue_id),
    -- CONSTRAINT frfeedFK FOREIGN KEY (feed_id) REFERENCES feedinventory(feed_id),
    -- CONSTRAINT frrevenueFK FOREIGN KEY (revenue_id) REFERENCES revenue(revenue_id)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE feedAndMilkSales(
                                   feed_id INT,
                                   sales_id INT
    -- CONSTRAINT frPK PRIMARY KEY(feed_id,sales_id),
    --   CONSTRAINT frfeedFK FOREIGN KEY (feed_id) REFERENCES feedinventory(feed_id),
    --  CONSTRAINT frrevenueFK FOREIGN KEY (sales_id) REFERENCES milk_sales(sales_id)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE animalGetsVaccination(
                                        animal_id INT,
                                        vaccination_id INT
    -- CONSTRAINT avPK PRIMARY KEY(animal_id,vaccination_id),
    -- CONSTRAINT avanimalFK FOREIGN KEY (animal_id) REFERENCES Animal(animal_id),
    -- CONSTRAINT avvaccinationFK FOREIGN KEY (vaccination_id) REFERENCES vaccination(vacciation_id)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO supplier (supplier_id, supplier_name, productType, contact_number, address)
VALUES
    (1, 'Nadeem Traders', 'Feed', 307285172, 'Lahore'),
    (2, 'Hussain Agro', 'Feed', 309734681, 'Multan'),
    (3, 'PakFeeds', 'Equipment', 308388790, 'Karachi'),
    (4, 'Kisan Supply', 'Feed', 303796700, 'Faisalabad'),
    (5, 'AgroPak', 'Medicine', 305052359, 'Rawalpindi');


INSERT INTO Vaccination (vaccination_id, animal_id, vaccination_name, administered_by, dose, vaccination_date, next_due_date)
VALUES
    (1, 'A001', 'FMD', 101, 5.0, '2021-01-16', '2023-08-11'),
    (2, 'A002', 'FMD', 102, 5.0, '2021-08-02', '2022-10-01'),
    (3, 'A003', 'FMD', 103, 5.0, '2021-02-21', '2024-06-12'),
    (4, 'A004', 'FMD', 104, 5.0, '2020-02-27', '2024-05-23'),
    (5, 'A005', 'FMD', 105, 5.0, '2020-10-15', '2023-06-27');


INSERT INTO birth_record (mother_id, child_id, health_status, DOB, birthType)
VALUES
    ('A001', 'A006', 'Healthy', '2022-03-15', 'Single'),
    ('A002', 'A007', 'Weak', '2022-06-20', 'Twins'),
    ('A003', 'A008', 'Healthy', '2022-09-10', 'Single'),
    ('A004', 'A009', 'Under Treatment', '2022-11-25', 'Single'),
    ('A005', 'A010', 'Healthy', '2023-01-05', 'Twins');


INSERT INTO breeding_record (mother_id, father_id, handled_by, pregnancy_status, health_status, date_of_service, birthType, expected_delivery_date, method)
VALUES
    ('A001', 'A011', 101, 1, 'Healthy', '2021-12-01', 'Single', '2022-09-01', 'Natural'),
    ('A002', 'A012', 102, 1, 'Healthy', '2022-01-15', 'Twins', '2022-10-15', 'Artificial Insemination'),
    ('A003', 'A013', 103, 0, 'Under Observation', '2022-03-10', 'Single', '2022-12-10', 'Natural'),
    ('A004', 'A014', 104, 1, 'Healthy', '2022-05-20', 'Single', '2023-02-20', 'Artificial Insemination'),
    ('A005', 'A015', 105, 1, 'Healthy', '2022-07-30', 'Twins', '2023-04-30', 'Natural');

-- Main HealthRecords table
CREATE TABLE HealthRecords (
                               HealthRecord_id INT PRIMARY KEY,
                               Animal_id INT NOT NULL,
                               VisitDate DATE NOT NULL,
                               Diagnosis VARCHAR(255),
                               Treatment VARCHAR(255),
                               Employee_id INT,
                               NextCheckupDate DATE,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    -- FOREIGN KEY (Animal_id) REFERENCES Animals(Animal_id),
    -- FOREIGN KEY (Employee_id) REFERENCES Employees(Employee_id)
);

-- Separate table for the multivalued MedicinesGiven attribute
CREATE TABLE MedicinesGiven (
                                MedicineGiven_id INT PRIMARY KEY AUTO_INCREMENT,
                                HealthRecord_id INT NOT NULL,
                                Medicine VARCHAR(100) NOT NULL,
                                Dosage VARCHAR(50)
    -- FOREIGN KEY (HealthRecord_id) REFERENCES HealthRecords(HealthRecord_id) ON DELETE CASCADE
);

INSERT INTO HealthRecords (HealthRecord_id, Animal_id, VisitDate, Diagnosis, Treatment, Employee_id, NextCheckupDate)
VALUES
    (1, 101, '2025-04-01', 'Mastitis', 'Antibiotic course', 5, '2025-04-15'),
    (2, 102, '2025-03-20', 'Foot rot', 'Cleaned wound and antibiotics', 4, '2025-04-05'),
    (3, 103, '2025-04-03', 'Deworming', 'Oral dewormer', 6, '2025-10-01'),
    (4, 104, '2025-03-30', 'Fever', 'Paracetamol injection', 5, '2025-04-10');

INSERT INTO MedicinesGiven (HealthRecord_id, Medicine, Dosage)
VALUES
    (1, 'Oxytetracycline', '10ml IM daily'),
    (1, 'Flunixin', '2ml IV once'),
    (2, 'Penicillin', '5ml IM twice a day'),
    (3, 'Albendazole', '1 bolus orally'),
    (4, 'Paracetamol', '15ml IV twice');