-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
-- drop database dairyfarm;
-- create database dairyfarm;
-- use dairyfarm;
-- Host: localhost    Database: dairyfarm
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `animal`
--

DROP TABLE IF EXISTS `animal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `animal` (
                          `Animal_id` varchar(30) NOT NULL,
                          `Breed_id` int DEFAULT NULL,
                          `Type` enum('cow','bull','goat','sheep','calf') DEFAULT NULL,
                          `birth_date` date DEFAULT NULL,
                          `Gender` enum('male','female') DEFAULT NULL,
                          `Weight` decimal(5,2) DEFAULT NULL,
                          `Purchase_date` date DEFAULT NULL,
                          `Purchase_price` decimal(10,2) DEFAULT NULL,
                          `Parent_id` varchar(30) DEFAULT NULL,
                          `created_at` timestamp NULL DEFAULT NULL,
                          `updated_at` timestamp NULL DEFAULT NULL,
                          PRIMARY KEY (`Animal_id`),
                          KEY `ab_fk` (`Breed_id`),
                          KEY `ap_fk` (`Parent_id`),
                          CONSTRAINT `ab_fk` FOREIGN KEY (`Breed_id`) REFERENCES `breed` (`Breed_id`),
                          CONSTRAINT `ap_fk` FOREIGN KEY (`Parent_id`) REFERENCES `animal` (`Animal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `animal`
--

LOCK TABLES `animal` WRITE;
/*!40000 ALTER TABLE `animal` DISABLE KEYS */;
INSERT INTO `animal` VALUES ('A001',1,'cow','2022-01-01','female',450.00,'2022-02-01',NULL,'A001','2025-05-13 11:38:14','2025-05-14 06:14:25'),('A002',2,'bull','2021-06-15','male',600.00,'2021-07-01',1500.00,NULL,'2025-05-13 11:38:14','2025-05-13 11:38:14'),('A003',3,'goat','2023-03-10','female',35.00,'2023-04-01',200.00,NULL,'2025-05-13 11:38:14','2025-05-13 11:38:14'),('A004',4,'sheep','2022-09-05','male',40.00,'2022-10-01',250.00,NULL,'2025-05-13 11:38:14','2025-05-13 11:38:14'),('A005',5,'calf','2024-01-20','female',100.00,'2024-02-01',500.00,'A001','2025-05-13 11:38:14','2025-05-13 11:38:14'),('A006',3,'goat','2024-02-15','female',15.00,NULL,NULL,'A003','2025-05-13 11:40:25','2025-05-13 11:40:25'),('A007',4,'sheep','2024-03-10','male',12.00,NULL,NULL,'A004','2025-05-13 11:40:25','2025-05-13 11:40:25'),('bull38720',4,'bull','2025-05-22','male',89.00,'2025-05-27',74000.00,NULL,'2025-05-13 14:29:32','2025-05-14 07:27:21'),('bull62322',4,'bull','2025-05-07','male',21.00,NULL,NULL,'A001','2025-05-14 05:58:12','2025-05-14 05:58:12'),('cow18824',1,'cow','2025-05-15','male',30.00,'2025-05-27',7899.00,NULL,'2025-05-14 06:10:02','2025-05-14 07:26:49');
/*!40000 ALTER TABLE `animal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `animalgetsvaccination`
--

DROP TABLE IF EXISTS `animalgetsvaccination`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `animalgetsvaccination` (
                                         `animal_id` varchar(500) NOT NULL,
                                         `vaccination_id` int NOT NULL,
                                         PRIMARY KEY (`animal_id`,`vaccination_id`),
                                         KEY `avvaccinationFK` (`vaccination_id`),
                                         CONSTRAINT `avanimalFK` FOREIGN KEY (`animal_id`) REFERENCES `animal` (`Animal_id`),
                                         CONSTRAINT `avvaccinationFK` FOREIGN KEY (`vaccination_id`) REFERENCES `vaccination` (`vaccination_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `animalgetsvaccination`
--

LOCK TABLES `animalgetsvaccination` WRITE;
/*!40000 ALTER TABLE `animalgetsvaccination` DISABLE KEYS */;
INSERT INTO `animalgetsvaccination` VALUES ('A004',1),('A005',2),('A006',3);
/*!40000 ALTER TABLE `animalgetsvaccination` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `birth_record`
--

DROP TABLE IF EXISTS `birth_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `birth_record` (
                                `birth_id` int NOT NULL AUTO_INCREMENT,
                                `mother_id` varchar(30) NOT NULL,
                                `child_id` varchar(30) NOT NULL,
                                `health_status` varchar(100) DEFAULT NULL,
                                `DOB` date DEFAULT NULL,
                                `birthType` varchar(30) DEFAULT NULL,
                                PRIMARY KEY (`birth_id`),
                                KEY `birthRecordMotherFK` (`mother_id`),
                                KEY `birthRecordChildFK` (`child_id`),
                                CONSTRAINT `birthRecordChildFK` FOREIGN KEY (`child_id`) REFERENCES `animal` (`Animal_id`),
                                CONSTRAINT `birthRecordMotherFK` FOREIGN KEY (`mother_id`) REFERENCES `animal` (`Animal_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `birth_record`
--

LOCK TABLES `birth_record` WRITE;
/*!40000 ALTER TABLE `birth_record` DISABLE KEYS */;
INSERT INTO `birth_record` VALUES (1,'A001','A005','Healthy','2024-01-20','Natural'),(2,'A003','A006','Healthy','2024-02-15','Natural'),(3,'A004','A007','Weak','2024-03-10','Assisted');
/*!40000 ALTER TABLE `birth_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `breed`
--

DROP TABLE IF EXISTS `breed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `breed` (
                         `Breed_id` int NOT NULL AUTO_INCREMENT,
                         `Breed_name` varchar(100) DEFAULT NULL,
                         PRIMARY KEY (`Breed_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `breed`
--

LOCK TABLES `breed` WRITE;
/*!40000 ALTER TABLE `breed` DISABLE KEYS */;
INSERT INTO `breed` VALUES (1,'Holstein'),(2,'Jersey'),(3,'Angus'),(4,'Sahiwal'),(5,'Nili-Ravi'),(6,'Ahsan'),(7,'Blue');
/*!40000 ALTER TABLE `breed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `breeding_record`
--

DROP TABLE IF EXISTS `breeding_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `breeding_record` (
                                   `breeding_id` int NOT NULL AUTO_INCREMENT,
                                   `mother_id` varchar(30) NOT NULL,
                                   `father_id` varchar(30) NOT NULL,
                                   `handled_by` int NOT NULL,
                                   `pregnancy_status` varchar(100) DEFAULT NULL,
                                   `health_status` varchar(100) DEFAULT NULL,
                                   `date_of_service` date NOT NULL,
                                   `birthType` varchar(30) DEFAULT NULL,
                                   `expected_delivery_date` date DEFAULT NULL,
                                   `method` varchar(30) DEFAULT NULL,
                                   `confirmed_pregnancy` tinyint(1) DEFAULT NULL,
                                   `actual_delivery_date` date DEFAULT NULL,
                                   `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                                   `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   PRIMARY KEY (`breeding_id`),
                                   KEY `breedingRecordMotherFK` (`mother_id`),
                                   KEY `breedingRecordFatherFK` (`father_id`),
                                   KEY `breedingRecordHandledByFK` (`handled_by`),
                                   CONSTRAINT `breedingRecordFatherFK` FOREIGN KEY (`father_id`) REFERENCES `animal` (`Animal_id`),
                                   CONSTRAINT `breedingRecordHandledByFK` FOREIGN KEY (`handled_by`) REFERENCES `employees` (`Employee_id`),
                                   CONSTRAINT `breedingRecordMotherFK` FOREIGN KEY (`mother_id`) REFERENCES `animal` (`Animal_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `breeding_record`
--

LOCK TABLES `breeding_record` WRITE;
/*!40000 ALTER TABLE `breeding_record` DISABLE KEYS */;
INSERT INTO `breeding_record` VALUES (1,'A001','A002',101,'1','Good','2023-03-29','Natural','2024-01-01','Artificial Insemination',1,'2025-05-21','2025-05-13 11:41:18','2025-05-14 07:21:54'),(2,'A002','A003',102,'1','Fair','2023-06-10','Assisted','2024-03-10','Natural',1,'2024-03-15','2025-05-13 11:41:18','2025-05-13 11:41:18'),(3,'A003','A001',103,'1','Excellent','2023-08-01','Natural','2024-06-01','AI',1,'2024-06-01','2025-05-13 11:41:18','2025-05-13 11:41:18'),(4,'A001','bull38720',103,'0','vierlnjk','2025-05-16','C section','2025-05-30','fytniou',0,NULL,'2025-05-13 17:44:49','2025-05-13 17:45:15');
/*!40000 ALTER TABLE `breeding_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cleaners`
--

DROP TABLE IF EXISTS `cleaners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cleaners` (
                            `Employee_id` int NOT NULL,
                            `cleaning_area` int DEFAULT NULL,
                            `hazardous_material_training` tinyint(1) DEFAULT NULL,
                            PRIMARY KEY (`Employee_id`),
                            CONSTRAINT `fk_cleaner_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cleaners`
--

LOCK TABLES `cleaners` WRITE;
/*!40000 ALTER TABLE `cleaners` DISABLE KEYS */;
INSERT INTO `cleaners` VALUES (103,101,1),(104,102,0);
/*!40000 ALTER TABLE `cleaners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `client`
--

DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
                          `id` int NOT NULL AUTO_INCREMENT,
                          `nameClient` varchar(100) NOT NULL,
                          `typeClient` enum('individual','business','government','nonprofit') NOT NULL,
                          `email` varchar(50) DEFAULT NULL,
                          `contact` bigint DEFAULT NULL,
                          `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `client`
--

LOCK TABLES `client` WRITE;
/*!40000 ALTER TABLE `client` DISABLE KEYS */;
INSERT INTO `client` VALUES (1,'Ali Khan','individual','alikhan@gmail.com',923001234568,'2025-05-10 08:21:02','2025-05-12 13:29:00'),(2,'Pak Dairy Pvt Ltd ','business','info@pakdairy.com',923004445566,'2025-05-10 08:21:02','2025-05-13 13:24:51'),(3,'Govt Livestock Dept','government','livestock@gov.pk',923006667788,'2025-05-10 08:21:02','2025-05-10 08:21:02'),(4,'Animal Welfare Org','nonprofit','support@awo.org',923009998877,'2025-05-10 08:21:02','2025-05-10 08:21:02'),(6,'newclient','individual','newclient@gmail.com',82579175,'2025-05-12 14:31:07','2025-05-12 14:31:07');
/*!40000 ALTER TABLE `client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `client_details_view`
--

DROP TABLE IF EXISTS `client_details_view`;
/*!50001 DROP VIEW IF EXISTS `client_details_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `client_details_view` AS SELECT
 1 AS `id`,
 1 AS `nameClient`,
 1 AS `email`,
 1 AS `typeClient`,
 1 AS `contact`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `employee_details_view`
--

DROP TABLE IF EXISTS `employee_details_view`;
/*!50001 DROP VIEW IF EXISTS `employee_details_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `employee_details_view` AS SELECT
 1 AS `Employee_id`,
 1 AS `first_name`,
 1 AS `last_name`,
 1 AS `gender`,
 1 AS `CNIC`,
 1 AS `email`,
 1 AS `address`,
 1 AS `salary`,
 1 AS `hire_date`,
 1 AS `Status`,
 1 AS `Shift`,
 1 AS `Contact`,
 1 AS `created_at`,
 1 AS `updated_at`,
 1 AS `license_number`,
 1 AS `vet_specialization`,
 1 AS `cows_per_shift`,
 1 AS `milking_speed`,
 1 AS `cleaning_area`,
 1 AS `hazardous_material_training`,
 1 AS `maintenance_specialization`,
 1 AS `licensed`,
 1 AS `department`,
 1 AS `has_management_certification`*/;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `employees`
--

DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employees` (
                             `Employee_id` int NOT NULL,
                             `first_name` varchar(20) NOT NULL,
                             `last_name` varchar(20) NOT NULL,
                             `gender` enum('Female','Male') NOT NULL,
                             `CNIC` bigint NOT NULL,
                             `email` varchar(50) NOT NULL,
                             `address` text,
                             `salary` float NOT NULL,
                             `hire_date` date NOT NULL,
                             `Status` varchar(20) NOT NULL,
                             `Shift` varchar(100) NOT NULL,
                             `Contact` int DEFAULT NULL,
                             `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             PRIMARY KEY (`Employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employees`
--

LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES (101,'Ayesha','Khan','Female',421017657,'abc@gmail.com','123 Garden Town, Lahore',55000,'2022-03-15','active','Morning',81974937,'2025-05-10 08:14:23','2025-05-14 07:43:44'),(102,'Ahmed','Raza','Male',374059823,'9002','56 Model Town, Lahore',34000,'2021-11-10','Active','Evening',7002,'2025-05-10 08:14:23','2025-05-11 15:11:28'),(103,'Sana','Malek','Female',352017621,'9003','89 Gulberg, Lahore',60000,'2023-01-05','Active','Morning',7003,'2025-05-10 08:14:23','2025-05-11 15:28:53'),(104,'Usman','Ali','Male',611019873,'9004','17 DHA Phase 3, Lahore',52000,'2020-07-22','Active','Night',7004,'2025-05-10 08:14:23','2025-05-10 08:14:23'),(105,'Nida','Shaikh','Female',421019001,'9005','200 Shadman, Lahore',59000,'2022-08-30','Active','Evening',7005,'2025-05-10 08:14:23','2025-05-11 15:14:27'),(107,'Fatima','Noor','Female',352019999,'9007','22 Johar Town, Lahore',64000,'2023-04-18','Active','Evening',7007,'2025-05-10 08:14:23','2025-05-11 13:45:15'),(108,'Hassan','Zahid','Male',611018888,'9008','9 Askari 10, Lahore Cantt',53000,'2022-02-27','Active','Night',7008,'2025-05-10 08:14:23','2025-05-10 08:14:23'),(110,'Tariq','Mehmood','Male',374051234,'9010','75 Samanabad, Lahore',60000,'2020-10-25','Active','Evening',7010,'2025-05-10 08:14:23','2025-05-11 15:51:22'),(111,'Areeba','Siddiqui','Female',352018765,'9011','31 Faisal Town, Lahore',62000,'2021-05-03','Active','Morning',7011,'2025-05-10 08:14:23','2025-05-10 08:14:23'),(112,'Salman','Yusaf','Male',6110194567,'9012','67 Allama Iqbal Town, Lahore',48000,'2022-12-12','Active','Night',7012,'2025-05-10 08:14:23','2025-05-12 13:24:07'),(113,'Mehwish','Rafiq','Female',421017822,'9013','44 Township, Lahore',60000,'2023-03-08','Active','Evening',7013,'2025-05-10 08:14:23','2025-05-11 13:46:04'),(114,'Imran','Ashraf','Male',374059876,'9014','18 Mughalpura, Lahore',58000,'2021-07-15','Active','Morning',7014,'2025-05-10 08:14:23','2025-05-11 14:34:26'),(116,'Nadia','Shah','Female',352014785,'9016','55 Model Town, Lahore',50000,'2022-08-14','inactive','Evening',7016,'2025-05-11 15:08:47','2025-05-11 20:05:24'),(117,'Usman','Khalid','Male',374051987,'9017','27 Iqbal Avenue, Lahore',52000,'2023-01-20','pending','Morning',7017,'2025-05-11 15:08:47','2025-05-14 08:12:40'),(121,'Salar','Hasan','Male',2390581974,'sally@gmail.com','hgwueyngom',80000,'2025-04-27','Active','Morning',825791827,'2025-05-12 08:27:27','2025-05-14 07:27:48');
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feed_schedule`
--

DROP TABLE IF EXISTS `feed_schedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feed_schedule` (
                                 `Schedule_id` int NOT NULL AUTO_INCREMENT,
                                 `Animal_id` varchar(30) DEFAULT NULL,
                                 `Feed_id` int DEFAULT NULL,
                                 `Date` date DEFAULT NULL,
                                 `Quantity_given` decimal(5,2) DEFAULT NULL,
                                 `Employee_id` int DEFAULT NULL,
                                 `Time_slot` enum('Morning','Noon','Evening') DEFAULT NULL,
                                 `created_at` timestamp NULL DEFAULT NULL,
                                 `updated_at` timestamp NULL DEFAULT NULL,
                                 PRIMARY KEY (`Schedule_id`),
                                 KEY `fsa_fk` (`Animal_id`),
                                 KEY `fsf_fk1` (`Feed_id`),
                                 CONSTRAINT `fsa_fk` FOREIGN KEY (`Animal_id`) REFERENCES `animal` (`Animal_id`),
                                 CONSTRAINT `fsf_fk` FOREIGN KEY (`Feed_id`) REFERENCES `feedinventory` (`Feed_id`),
                                 CONSTRAINT `fsf_fk1` FOREIGN KEY (`Feed_id`) REFERENCES `feedinventory` (`Feed_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feed_schedule`
--

LOCK TABLES `feed_schedule` WRITE;
/*!40000 ALTER TABLE `feed_schedule` DISABLE KEYS */;
INSERT INTO `feed_schedule` VALUES (1,'A001',1,'2024-06-01',5.00,101,'Morning','2025-05-14 07:46:25','2025-05-14 07:46:25'),(2,'A002',2,'2024-06-01',4.50,102,'Noon','2025-05-14 07:46:25','2025-05-14 07:46:25'),(3,'A003',3,'2024-06-01',3.00,103,'Evening','2025-05-14 07:46:25','2025-05-14 07:46:25'),(4,'A002',5,'2025-05-14',12.00,103,'Evening','2025-05-14 07:48:39','2025-05-14 07:48:46');
/*!40000 ALTER TABLE `feed_schedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedandmilksales`
--

DROP TABLE IF EXISTS `feedandmilksales`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedandmilksales` (
                                    `feed_id` int NOT NULL,
                                    `sales_id` int NOT NULL,
                                    PRIMARY KEY (`feed_id`,`sales_id`),
                                    KEY `fmssalesFK1` (`sales_id`),
                                    CONSTRAINT `fmsfeedFK` FOREIGN KEY (`feed_id`) REFERENCES `feedinventory` (`Feed_id`),
                                    CONSTRAINT `fmssalesFK1` FOREIGN KEY (`sales_id`) REFERENCES `milksales` (`saleId`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedandmilksales`
--

LOCK TABLES `feedandmilksales` WRITE;
/*!40000 ALTER TABLE `feedandmilksales` DISABLE KEYS */;
INSERT INTO `feedandmilksales` VALUES (5,10),(3,12);
/*!40000 ALTER TABLE `feedandmilksales` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedandrevenue`
--

DROP TABLE IF EXISTS `feedandrevenue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedandrevenue` (
                                  `feed_id` int NOT NULL,
                                  `revenue_id` int NOT NULL,
                                  PRIMARY KEY (`feed_id`,`revenue_id`),
                                  KEY `frrevenueFK` (`revenue_id`),
                                  CONSTRAINT `frfeedFK` FOREIGN KEY (`feed_id`) REFERENCES `feedinventory` (`Feed_id`),
                                  CONSTRAINT `frrevenueFK` FOREIGN KEY (`revenue_id`) REFERENCES `revenue` (`revenueId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedandrevenue`
--

LOCK TABLES `feedandrevenue` WRITE;
/*!40000 ALTER TABLE `feedandrevenue` DISABLE KEYS */;
INSERT INTO `feedandrevenue` VALUES (1,1),(5,2),(4,3);
/*!40000 ALTER TABLE `feedandrevenue` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedandsupplier`
--

DROP TABLE IF EXISTS `feedandsupplier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedandsupplier` (
                                   `feed_id` int NOT NULL,
                                   `supplier_id` int NOT NULL,
                                   PRIMARY KEY (`feed_id`,`supplier_id`),
                                   KEY `fssupplierFK` (`supplier_id`),
                                   CONSTRAINT `fsfeedFK` FOREIGN KEY (`feed_id`) REFERENCES `feedinventory` (`Feed_id`),
                                   CONSTRAINT `fssupplierFK` FOREIGN KEY (`supplier_id`) REFERENCES `supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedandsupplier`
--

LOCK TABLES `feedandsupplier` WRITE;
/*!40000 ALTER TABLE `feedandsupplier` DISABLE KEYS */;
INSERT INTO `feedandsupplier` VALUES (1,1),(3,2),(2,3);
/*!40000 ALTER TABLE `feedandsupplier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feeddetails`
--

DROP TABLE IF EXISTS `feeddetails`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feeddetails` (
                               `Feed_id` int NOT NULL,
                               `FeedName` varchar(100) DEFAULT NULL,
                               `Schedule_id` int DEFAULT NULL,
                               `Time_slot` enum('Morning','Noon','Evening') DEFAULT NULL,
                               `quantity` decimal(5,2) DEFAULT NULL,
                               `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                               `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                               PRIMARY KEY (`Feed_id`),
                               KEY `fd_fk` (`Schedule_id`),
                               CONSTRAINT `fd_fk` FOREIGN KEY (`Schedule_id`) REFERENCES `feed_schedule` (`Schedule_id`),
                               CONSTRAINT `feeddetails_ibfk_1` FOREIGN KEY (`Schedule_id`) REFERENCES `feed_schedule` (`Schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feeddetails`
--

LOCK TABLES `feeddetails` WRITE;
/*!40000 ALTER TABLE `feeddetails` DISABLE KEYS */;
INSERT INTO `feeddetails` VALUES (4,'Corn Meal',1,'Morning',25.50,'2025-05-14 07:47:48','2025-05-14 07:47:48'),(5,'Alfalfa Hay',2,'Noon',30.00,'2025-05-14 07:47:48','2025-05-14 07:47:48'),(6,'Soybean Meal',3,'Evening',20.75,'2025-05-14 07:47:48','2025-05-14 07:47:48');
/*!40000 ALTER TABLE `feeddetails` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedinventory`
--

DROP TABLE IF EXISTS `feedinventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedinventory` (
                                 `Feed_id` int NOT NULL AUTO_INCREMENT,
                                 `FeedName` varchar(100) NOT NULL,
                                 `Quantity` decimal(10,2) DEFAULT NULL,
                                 `CostPerUnit` decimal(10,2) DEFAULT NULL,
                                 `Category` varchar(50) DEFAULT NULL,
                                 `Supplier_id` int DEFAULT NULL,
                                 `PurchaseDate` date DEFAULT NULL,
                                 `ExpiryDate` date DEFAULT NULL,
                                 `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 PRIMARY KEY (`Feed_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedinventory`
--

LOCK TABLES `feedinventory` WRITE;
/*!40000 ALTER TABLE `feedinventory` DISABLE KEYS */;
INSERT INTO `feedinventory` VALUES (1,'Corn Silage',500.00,3.50,'Forage',1,'2025-04-15','2025-07-15','2025-05-13 11:48:48','2025-05-13 11:48:48'),(2,'Alfalfa Hay',300.00,4.75,'Forage',2,'2025-04-20','2025-08-01','2025-05-13 11:48:48','2025-05-13 11:48:48'),(3,'Soybean Meal',200.00,6.25,'Protein Supplement',1,'2025-04-25','2025-06-30','2025-05-13 11:48:48','2025-05-13 11:48:48'),(4,'Mineral Mix',50.00,12.00,'Supplement',3,'2025-05-01','2026-05-01','2025-05-13 11:48:48','2025-05-13 11:48:48'),(5,'Cottonseed Hulls',150.00,2.80,'Fiber Source',2,'2025-04-10','2025-09-30','2025-05-13 11:48:48','2025-05-13 11:48:48');
/*!40000 ALTER TABLE `feedinventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `healthrecords`
--

DROP TABLE IF EXISTS `healthrecords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `healthrecords` (
                                 `HealthRecord_id` int NOT NULL,
                                 `Animal_id` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
                                 `VisitDate` date NOT NULL,
                                 `Diagnosis` varchar(255) DEFAULT NULL,
                                 `Treatment` varchar(255) DEFAULT NULL,
                                 `Employee_id` int DEFAULT NULL,
                                 `NextCheckupDate` date DEFAULT NULL,
                                 `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 PRIMARY KEY (`HealthRecord_id`),
                                 KEY `fk_animal` (`Animal_id`),
                                 KEY `fk_employee` (`Employee_id`),
                                 CONSTRAINT `fk_animal` FOREIGN KEY (`Animal_id`) REFERENCES `animal` (`Animal_id`),
                                 CONSTRAINT `fk_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `healthrecords`
--

LOCK TABLES `healthrecords` WRITE;
/*!40000 ALTER TABLE `healthrecords` DISABLE KEYS */;
INSERT INTO `healthrecords` VALUES (1,'A001','2025-04-01','Mastitis','Antibiotic course',102,'2025-04-15','2025-05-13 17:14:22','2025-05-13 17:14:22'),(2,'A002','2025-03-20','Foot rot','Cleaned wound and antibiotics ',102,'2025-04-05','2025-05-13 17:14:22','2025-05-13 17:14:22'),(3,'A003','2025-04-03','Deworming','Oral dewormer',105,'2025-10-01','2025-05-13 17:14:22','2025-05-13 17:14:22'),(4,'A004','2025-03-30','Fever','Paracetamol injection',102,'2025-04-10','2025-05-13 17:14:22','2025-05-13 17:14:22');
/*!40000 ALTER TABLE `healthrecords` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance_staff`
--

DROP TABLE IF EXISTS `maintenance_staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_staff` (
                                     `Employee_id` int NOT NULL,
                                     `specialization` varchar(60) DEFAULT NULL,
                                     `licensed` tinyint(1) DEFAULT NULL,
                                     PRIMARY KEY (`Employee_id`),
                                     CONSTRAINT `fk_maintenance_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance_staff`
--

LOCK TABLES `maintenance_staff` WRITE;
/*!40000 ALTER TABLE `maintenance_staff` DISABLE KEYS */;
INSERT INTO `maintenance_staff` VALUES (110,'Electrical Systems',1),(111,'Plumbing',0),(112,'Equipment Maintenance',1);
/*!40000 ALTER TABLE `maintenance_staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `managers`
--

DROP TABLE IF EXISTS `managers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `managers` (
                            `Employee_id` int NOT NULL,
                            `department` varchar(60) DEFAULT NULL,
                            `has_management_certification` tinyint(1) DEFAULT NULL,
                            PRIMARY KEY (`Employee_id`),
                            CONSTRAINT `fk_manager_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `managers`
--

LOCK TABLES `managers` WRITE;
/*!40000 ALTER TABLE `managers` DISABLE KEYS */;
INSERT INTO `managers` VALUES (113,'Operations',1),(114,'Logistics',1);
/*!40000 ALTER TABLE `managers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicinesgiven`
--

DROP TABLE IF EXISTS `medicinesgiven`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medicinesgiven` (
                                  `MedicineGiven_id` int NOT NULL AUTO_INCREMENT,
                                  `HealthRecord_id` int NOT NULL,
                                  `Medicine` varchar(100) NOT NULL,
                                  `Dosage` varchar(50) DEFAULT NULL,
                                  PRIMARY KEY (`MedicineGiven_id`),
                                  KEY `fk_healthrecord` (`HealthRecord_id`),
                                  CONSTRAINT `fk_healthrecord` FOREIGN KEY (`HealthRecord_id`) REFERENCES `healthrecords` (`HealthRecord_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicinesgiven`
--

LOCK TABLES `medicinesgiven` WRITE;
/*!40000 ALTER TABLE `medicinesgiven` DISABLE KEYS */;
/*!40000 ALTER TABLE `medicinesgiven` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `milk_production_audit_log`
--

DROP TABLE IF EXISTS `milk_production_audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `milk_production_audit_log` (
                                             `log_id` int NOT NULL AUTO_INCREMENT,
                                             `production_id` int DEFAULT NULL,
                                             `action_type` enum('INSERT','UPDATE','DELETE') DEFAULT NULL,
                                             `old_morning_milk` decimal(10,2) DEFAULT NULL,
                                             `new_morning_milk` decimal(10,2) DEFAULT NULL,
                                             `old_evening_milk` decimal(10,2) DEFAULT NULL,
                                             `new_evening_milk` decimal(10,2) DEFAULT NULL,
                                             `old_total_milk` decimal(10,2) DEFAULT NULL,
                                             `new_total_milk` decimal(10,2) DEFAULT NULL,
                                             `changed_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                                             `changed_by` varchar(50) DEFAULT NULL,
                                             PRIMARY KEY (`log_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `milk_production_audit_log`
--

LOCK TABLES `milk_production_audit_log` WRITE;
/*!40000 ALTER TABLE `milk_production_audit_log` DISABLE KEYS */;
INSERT INTO `milk_production_audit_log` VALUES (1,20,'INSERT',NULL,20.00,NULL,40.00,NULL,60.00,'2025-05-14 07:02:50','root@localhost'),(2,18,'UPDATE',78.00,70.00,56.00,56.00,134.00,126.00,'2025-05-14 07:09:36','root@localhost');
/*!40000 ALTER TABLE `milk_production_audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `milkers`
--

DROP TABLE IF EXISTS `milkers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `milkers` (
                           `Employee_id` int NOT NULL,
                           `cows_per_shift` int DEFAULT NULL,
                           `milking_speed` int DEFAULT NULL,
                           PRIMARY KEY (`Employee_id`),
                           CONSTRAINT `fk_milker_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `milkers`
--

LOCK TABLES `milkers` WRITE;
/*!40000 ALTER TABLE `milkers` DISABLE KEYS */;
INSERT INTO `milkers` VALUES (107,30,25),(108,35,28);
/*!40000 ALTER TABLE `milkers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `milkproduction`
--

DROP TABLE IF EXISTS `milkproduction`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `milkproduction` (
                                  `production_id` int NOT NULL AUTO_INCREMENT,
                                  `employee_id` int DEFAULT NULL,
                                  `production_date` date NOT NULL,
                                  `morning_milk` decimal(10,2) DEFAULT '0.00',
                                  `evening_milk` decimal(10,2) DEFAULT '0.00',
                                  `total_milk` decimal(10,2) GENERATED ALWAYS AS ((`morning_milk` + `evening_milk`)) STORED,
                                  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  PRIMARY KEY (`production_id`),
                                  KEY `fk_milk_production_employee` (`employee_id`),
                                  CONSTRAINT `fk_milk_production_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `milkproduction`
--

LOCK TABLES `milkproduction` WRITE;
/*!40000 ALTER TABLE `milkproduction` DISABLE KEYS */;
INSERT INTO `milkproduction` (`production_id`, `employee_id`, `production_date`, `morning_milk`, `evening_milk`, `created_at`, `updated_at`) VALUES (13,108,'2025-05-03',30.50,28.00,'2025-05-12 14:28:24','2025-05-12 14:28:24'),(14,107,'2025-05-03',25.00,27.50,'2025-05-12 14:28:24','2025-05-12 14:28:24'),(17,107,'2025-05-01',74.00,24.00,'2025-05-12 14:29:47','2025-05-12 14:29:47'),(18,107,'2025-05-08',70.00,56.00,'2025-05-13 13:04:17','2025-05-14 07:09:37'),(19,107,'2025-05-01',47.00,87.00,'2025-05-13 14:54:33','2025-05-13 14:54:33');
/*!40000 ALTER TABLE `milkproduction` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `milksales`
--

DROP TABLE IF EXISTS `milksales`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `milksales` (
                             `saleId` int NOT NULL AUTO_INCREMENT,
                             `saleDate` date NOT NULL,
                             `clientId` int DEFAULT NULL,
                             `clientName` varchar(20) DEFAULT NULL,
                             `quantitySold` decimal(10,2) NOT NULL,
                             `ratePerLiter` decimal(8,2) NOT NULL,
                             `Total_price` decimal(10,2) GENERATED ALWAYS AS ((`quantitySold` * `ratePerLiter`)) STORED,
                             `paymentStatus` varchar(20) DEFAULT 'Pending',
                             `soldBy` int DEFAULT NULL,
                             `createdAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             `updatedAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             PRIMARY KEY (`saleId`),
                             KEY `fk_milk_sales_client` (`clientId`),
                             KEY `fk_milk_sales_employee` (`soldBy`),
                             CONSTRAINT `fk_milk_sales_client` FOREIGN KEY (`clientId`) REFERENCES `client` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `milksales`
--

LOCK TABLES `milksales` WRITE;
/*!40000 ALTER TABLE `milksales` DISABLE KEYS */;
INSERT INTO `milksales` (`saleId`, `saleDate`, `clientId`, `clientName`, `quantitySold`, `ratePerLiter`, `paymentStatus`, `soldBy`, `createdAt`, `updatedAt`) VALUES (10,'2025-05-04',1,'John Doe',20.00,110.00,'Paid',107,'2025-05-12 14:22:47','2025-05-12 14:22:47'),(11,'2025-05-04',3,'BizCorp',50.00,100.00,'Pending',121,'2025-05-12 14:22:47','2025-05-12 14:22:47'),(12,'2025-05-05',2,'Jane Smith',15.00,115.00,'Paid',68989,'2025-05-12 14:22:47','2025-05-12 14:22:47'),(26,'2025-05-14',2,NULL,1000.00,10.00,'Paid',0,'2025-05-13 19:17:30','2025-05-14 07:31:54');
/*!40000 ALTER TABLE `milksales` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `milkstorage`
--

DROP TABLE IF EXISTS `milkstorage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `milkstorage` (
                               `storage_id` int NOT NULL AUTO_INCREMENT,
                               `type` enum('cow','bull','calf','goat','sheep') NOT NULL,
                               `currentVolume` decimal(10,2) DEFAULT '0.00',
                               `dateLastCleaned` date DEFAULT NULL,
                               `tankName` varchar(100) DEFAULT NULL,
                               `capacity` decimal(10,2) DEFAULT NULL,
                               `temperature` decimal(5,2) DEFAULT NULL,
                               PRIMARY KEY (`storage_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `milkstorage`
--

LOCK TABLES `milkstorage` WRITE;
/*!40000 ALTER TABLE `milkstorage` DISABLE KEYS */;
INSERT INTO `milkstorage` VALUES (1,'cow',100.00,'2025-05-01','Tank A',500.00,4.00),(2,'goat',50.00,'2025-05-02','Tank B',200.00,3.80),(3,'sheep',30.00,'2025-05-05','Tank C',150.00,3.50),(5,'cow',60.00,'2025-05-01','Tank D',500.00,4.00);
/*!40000 ALTER TABLE `milkstorage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `production_storage`
--

DROP TABLE IF EXISTS `production_storage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `production_storage` (
                                      `production_id` int NOT NULL,
                                      `storage_id` int NOT NULL,
                                      `quantity_transferred` decimal(10,2) NOT NULL,
                                      `transfer_date` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      PRIMARY KEY (`production_id`,`storage_id`),
                                      KEY `fk_production_storage_storage` (`storage_id`),
                                      CONSTRAINT `fk_production_storage_production` FOREIGN KEY (`production_id`) REFERENCES `milkproduction` (`production_id`) ON DELETE CASCADE,
                                      CONSTRAINT `fk_production_storage_storage` FOREIGN KEY (`storage_id`) REFERENCES `milkstorage` (`storage_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `production_storage`
--

LOCK TABLES `production_storage` WRITE;
/*!40000 ALTER TABLE `production_storage` DISABLE KEYS */;
/*!40000 ALTER TABLE `production_storage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `revenue`
--

DROP TABLE IF EXISTS `revenue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `revenue` (
                           `revenueId` int NOT NULL AUTO_INCREMENT,
                           `saleId` int DEFAULT NULL,
                           `feedId` int DEFAULT NULL,
                           `date` date NOT NULL,
                           `category` varchar(50) DEFAULT NULL,
                           `amount` decimal(12,2) NOT NULL,
                           PRIMARY KEY (`revenueId`),
                           KEY `fk_revenue_sale1` (`saleId`),
                           KEY `fk_revenue_feed1` (`feedId`),
                           CONSTRAINT `fk_revenue_feed1` FOREIGN KEY (`feedId`) REFERENCES `feedinventory` (`Feed_id`) ON DELETE SET NULL,
                           CONSTRAINT `fk_revenue_sale` FOREIGN KEY (`saleId`) REFERENCES `milksales` (`saleId`) ON DELETE SET NULL,
                           CONSTRAINT `fk_revenue_sale1` FOREIGN KEY (`saleId`) REFERENCES `milksales` (`saleId`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `revenue`
--

LOCK TABLES `revenue` WRITE;
/*!40000 ALTER TABLE `revenue` DISABLE KEYS */;
INSERT INTO `revenue` VALUES (1,NULL,NULL,'2025-05-04','Milk Sale',2200.00),(2,12,NULL,'2025-05-04','Milk Sale',5000.00),(3,10,NULL,'2025-05-05','Milk Sale',1725.00),(5,NULL,2,'2025-05-07','Feed',10000.00),(6,12,NULL,'2025-05-07','Milk Sale',10000.00),(8,NULL,3,'2025-05-12','Feed',5925.00);
/*!40000 ALTER TABLE `revenue` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier`
--

DROP TABLE IF EXISTS `supplier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier` (
                            `supplier_id` int NOT NULL AUTO_INCREMENT,
                            `supplier_name` varchar(50) NOT NULL,
                            `productType` varchar(30) DEFAULT NULL,
                            `contact_number` int NOT NULL,
                            `address` varchar(70) DEFAULT NULL,
                            `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            PRIMARY KEY (`supplier_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier`
--

LOCK TABLES `supplier` WRITE;
/*!40000 ALTER TABLE `supplier` DISABLE KEYS */;
INSERT INTO `supplier` VALUES (1,'Nadeem Traders','Other',307285175,'Lahore','2025-05-10 08:21:03','2025-05-14 07:24:55'),(2,'Hussain Agro','Feed',309734681,'Multan','2025-05-10 08:21:03','2025-05-14 06:24:35'),(3,'PakFeed','Equipment',308388790,'Karachi','2025-05-10 08:21:03','2025-05-14 06:36:29'),(4,'Kisan Supply','Feed',303796700,'Faisalabad','2025-05-10 08:21:03','2025-05-10 08:21:03'),(5,'AgroPak','Medicine',305052358,'Rawalpindi','2025-05-10 08:21:03','2025-05-13 13:22:26');
/*!40000 ALTER TABLE `supplier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `supplier_details_view`
--

DROP TABLE IF EXISTS `supplier_details_view`;
/*!50001 DROP VIEW IF EXISTS `supplier_details_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `supplier_details_view` AS SELECT
 1 AS `supplier_id`,
 1 AS `supplier_name`,
 1 AS `productType`,
 1 AS `contact_number`,
 1 AS `address`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `user_details_view`
--

DROP TABLE IF EXISTS `user_details_view`;
/*!50001 DROP VIEW IF EXISTS `user_details_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `user_details_view` AS SELECT
 1 AS `user_id`,
 1 AS `username`,
 1 AS `last_login`,
 1 AS `Employee_id`,
 1 AS `first_name`,
 1 AS `last_name`,
 1 AS `gender`,
 1 AS `CNIC`,
 1 AS `email`,
 1 AS `address`,
 1 AS `salary`,
 1 AS `hire_date`,
 1 AS `Status`,
 1 AS `Shift`,
 1 AS `Contact`,
 1 AS `created_at`,
 1 AS `updated_at`*/;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
                         `user_id` int NOT NULL,
                         `username` varchar(50) NOT NULL,
                         `password` varchar(255) NOT NULL,
                         `Employee_id` int NOT NULL,
                         `last_login` datetime DEFAULT NULL,
                         `status` varchar(20) DEFAULT NULL,
                         `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                         `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (`user_id`),
                         KEY `fk_user_employee` (`Employee_id`),
                         CONSTRAINT `fk_user_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'john_doe','d92db81c5b5bbd6d68911d01a8d15e91',101,'2025-05-06 10:15:00','active','2025-05-11 15:10:28','2025-05-14 07:27:38'),(2,'jane_smith','dbe743a48d56d81c3dfaf3d7bcda8a20',116,'2025-05-05 22:30:00','inactive','2025-05-11 15:10:28','2025-05-11 20:05:24'),(3,'mike_rossi','6e356e435100c43a50bde58fc22058c7',117,NULL,'inactive','2025-05-11 15:10:28','2025-05-14 08:12:40'),(4,'baby','d9f9d2cc91a1f0e3ea7d37754c70683c',121,'2025-05-12 13:28:31','active','2025-05-12 08:28:31','2025-05-14 07:27:48');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vaccination`
--

DROP TABLE IF EXISTS `vaccination`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vaccination` (
                               `vaccination_id` int NOT NULL,
                               `animal_id` varchar(30) NOT NULL,
                               `vaccination_name` varchar(25) DEFAULT NULL,
                               `administered_by` int NOT NULL,
                               `dose` decimal(10,0) DEFAULT NULL,
                               `vaccination_date` date DEFAULT NULL,
                               `next_due_date` date DEFAULT NULL,
                               PRIMARY KEY (`vaccination_id`),
                               KEY `vaccinationAnimalFK` (`animal_id`),
                               KEY `vaccinationAdministeredByFK` (`administered_by`),
                               CONSTRAINT `vaccinationAdministeredByFK` FOREIGN KEY (`administered_by`) REFERENCES `employees` (`Employee_id`),
                               CONSTRAINT `vaccinationAnimalFK` FOREIGN KEY (`animal_id`) REFERENCES `animal` (`Animal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vaccination`
--

LOCK TABLES `vaccination` WRITE;
/*!40000 ALTER TABLE `vaccination` DISABLE KEYS */;
INSERT INTO `vaccination` VALUES (1,'A001','Brucellosis Vaccine',102,5,'2021-01-16','2023-08-11'),(2,'A002','FMD',102,5,'2021-08-02','2022-10-01'),(3,'A003','Rabies Vaccine',102,5,'2021-02-21','2024-06-12'),(6,'bull62322','Anthrax Vaccine',105,0,'2025-05-23','2025-11-23');
/*!40000 ALTER TABLE `vaccination` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `veterinarians`
--

DROP TABLE IF EXISTS `veterinarians`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `veterinarians` (
                                 `Employee_id` int NOT NULL,
                                 `license_number` varchar(50) DEFAULT NULL,
                                 `specialization` varchar(50) DEFAULT NULL,
                                 PRIMARY KEY (`Employee_id`),
                                 CONSTRAINT `fk_vet_employee` FOREIGN KEY (`Employee_id`) REFERENCES `employees` (`Employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `veterinarians`
--

LOCK TABLES `veterinarians` WRITE;
/*!40000 ALTER TABLE `veterinarians` DISABLE KEYS */;
INSERT INTO `veterinarians` VALUES (102,'10002','Reproductive Health'),(105,'10005','Dairy Nutrition');
/*!40000 ALTER TABLE `veterinarians` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Final view structure for view `client_details_view`
--

/*!50001 DROP VIEW IF EXISTS `client_details_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `client_details_view` AS select `client`.`id` AS `id`,`client`.`nameClient` AS `nameClient`,`client`.`email` AS `email`,`client`.`typeClient` AS `typeClient`,`client`.`contact` AS `contact` from `client` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `employee_details_view`
--

/*!50001 DROP VIEW IF EXISTS `employee_details_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `employee_details_view` AS select `e`.`Employee_id` AS `Employee_id`,`e`.`first_name` AS `first_name`,`e`.`last_name` AS `last_name`,`e`.`gender` AS `gender`,`e`.`CNIC` AS `CNIC`,`e`.`email` AS `email`,`e`.`address` AS `address`,`e`.`salary` AS `salary`,`e`.`hire_date` AS `hire_date`,`e`.`Status` AS `Status`,`e`.`Shift` AS `Shift`,`e`.`Contact` AS `Contact`,`e`.`created_at` AS `created_at`,`e`.`updated_at` AS `updated_at`,`v`.`license_number` AS `license_number`,`v`.`specialization` AS `vet_specialization`,`m`.`cows_per_shift` AS `cows_per_shift`,`m`.`milking_speed` AS `milking_speed`,`c`.`cleaning_area` AS `cleaning_area`,`c`.`hazardous_material_training` AS `hazardous_material_training`,`ms`.`specialization` AS `maintenance_specialization`,`ms`.`licensed` AS `licensed`,`mg`.`department` AS `department`,`mg`.`has_management_certification` AS `has_management_certification` from (((((`employees` `e` left join `veterinarians` `v` on((`e`.`Employee_id` = `v`.`Employee_id`))) left join `milkers` `m` on((`e`.`Employee_id` = `m`.`Employee_id`))) left join `cleaners` `c` on((`e`.`Employee_id` = `c`.`Employee_id`))) left join `maintenance_staff` `ms` on((`e`.`Employee_id` = `ms`.`Employee_id`))) left join `managers` `mg` on((`e`.`Employee_id` = `mg`.`Employee_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `supplier_details_view`
--

/*!50001 DROP VIEW IF EXISTS `supplier_details_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `supplier_details_view` AS select `supplier`.`supplier_id` AS `supplier_id`,`supplier`.`supplier_name` AS `supplier_name`,`supplier`.`productType` AS `productType`,`supplier`.`contact_number` AS `contact_number`,`supplier`.`address` AS `address` from `supplier` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `user_details_view`
--

/*!50001 DROP VIEW IF EXISTS `user_details_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `user_details_view` AS select `u`.`user_id` AS `user_id`,`u`.`username` AS `username`,`u`.`last_login` AS `last_login`,`e`.`Employee_id` AS `Employee_id`,`e`.`first_name` AS `first_name`,`e`.`last_name` AS `last_name`,`e`.`gender` AS `gender`,`e`.`CNIC` AS `CNIC`,`e`.`email` AS `email`,`e`.`address` AS `address`,`e`.`salary` AS `salary`,`e`.`hire_date` AS `hire_date`,`e`.`Status` AS `Status`,`e`.`Shift` AS `Shift`,`e`.`Contact` AS `Contact`,`e`.`created_at` AS `created_at`,`e`.`updated_at` AS `updated_at` from (`users` `u` join `employees` `e` on((`u`.`Employee_id` = `e`.`Employee_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-14 18:30:11
