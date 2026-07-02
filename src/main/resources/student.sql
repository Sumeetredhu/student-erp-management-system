-- MySQL dump 10.13  Distrib 5.7.24, for osx11.1 (x86_64)
--
-- Host: localhost    Database: Student
-- ------------------------------------------------------
-- Server version	9.4.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `Student`
--

/*!40000 DROP DATABASE IF EXISTS `Student`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `Student` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `Student`;

--
-- Table structure for table `courses`
--

DROP TABLE IF EXISTS `courses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `courses` (
  `course_id` varchar(30) NOT NULL,
  `title` varchar(100) DEFAULT NULL,
  `credits` int DEFAULT NULL,
  PRIMARY KEY (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `courses`
--

LOCK TABLES `courses` WRITE;
/*!40000 ALTER TABLE `courses` DISABLE KEYS */;
INSERT INTO `courses` VALUES ('COM101','Communication Skills',4),('CSE121','Discrete Mathematics (DM)',4),('CSE201','Advanced Programming',4),('CSE221','Machine Learning',4),('CSE229','Deep Learning',4),('DES102','Introduction to HCI',4),('ECE111','Digital Circuits',4),('ece250','SnS',4),('MTH101','Linear Algebra',4);
/*!40000 ALTER TABLE `courses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `enrollments`
--

DROP TABLE IF EXISTS `enrollments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `enrollments` (
  `enrollment_id` varchar(30) NOT NULL,
  `student_id` varchar(30) DEFAULT NULL,
  `section_id` varchar(30) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`enrollment_id`),
  KEY `FK_enrollement_1` (`student_id`),
  KEY `FK_enrollement_2` (`section_id`),
  CONSTRAINT `FK_enrollement_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `FK_enrollement_2` FOREIGN KEY (`section_id`) REFERENCES `sections` (`section_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `enrollments`
--

LOCK TABLES `enrollments` WRITE;
/*!40000 ALTER TABLE `enrollments` DISABLE KEYS */;
INSERT INTO `enrollments` VALUES ('E_1','garv24216','SECTION_A','Registered'),('E_2','parth24404','SECTION_A','Registered'),('E100','yash24630','SEC-B','Registered'),('ENR_a002_SECA_2024','a002','SECA_2024','Registered'),('ENR_parth24404_SEC-B','parth24404','SEC-B','Registered'),('ENR_yash24630_sec_test','yash24630','sec_test','Registered'),('ENR_yash24630_SECTION_B','yash24630','SECTION_B','Registered'),('ENR1763042939942','a002','SECB_2024','Registered'),('fresher2024','vasu24610','SECA_2024','Registered');
/*!40000 ALTER TABLE `enrollments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `grades`
--

DROP TABLE IF EXISTS `grades`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `grades` (
  `grade_id` varchar(30) NOT NULL,
  `enrollment_id` varchar(30) DEFAULT NULL,
  `component` varchar(50) DEFAULT NULL,
  `score` int DEFAULT NULL,
  `final_grade` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`grade_id`),
  KEY `FK_grades` (`enrollment_id`),
  CONSTRAINT `FK_grades` FOREIGN KEY (`enrollment_id`) REFERENCES `enrollments` (`enrollment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `grades`
--

LOCK TABLES `grades` WRITE;
/*!40000 ALTER TABLE `grades` DISABLE KEYS */;
INSERT INTO `grades` VALUES ('G_07d2caaf','E_1','quiz',87,''),('G_6afeb052','E_1','end-sem',85,''),('G_721b6c2b','E_1','midterm',90,''),('G_862d55c7','E_2','quiz',90,''),('G_d7e9b669','E_2','end-sem',90,''),('G_ecdd969b','E_2','midterm',100,''),('G_FINAL_E_1','E_1','Final',87,'B'),('G_FINAL_E_2','E_2','Final',93,'A');
/*!40000 ALTER TABLE `grades` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `instructors`
--

DROP TABLE IF EXISTS `instructors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `instructors` (
  `instructor_id` varchar(30) NOT NULL,
  `department` varchar(30) DEFAULT NULL,
  `instructor_name` varchar(50) DEFAULT NULL,
  `date_joining` varchar(50) DEFAULT NULL,
  `user_id` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`instructor_id`),
  KEY `FK_instructors` (`user_id`),
  CONSTRAINT `FK_instructors` FOREIGN KEY (`user_id`) REFERENCES `Auth`.`users_auth` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `instructors`
--

LOCK TABLES `instructors` WRITE;
/*!40000 ALTER TABLE `instructors` DISABLE KEYS */;
INSERT INTO `instructors` VALUES ('INST_001','CSE','Sambuddho Charavarty','2018-05-17','a001'),('INST01','CSE','Nikhil Gupta','2025-09-07','a001'),('pankaj','CSE','Dr. Pankaj Jalote','2010-02-02','a001'),('payalcIIITD','SSH','Dr. Payal C. Mukherjee','2022-05-20','a001'),('tammamIIITD','ECE','Dr. Tammam Tillu','2009-02-03','a001');
/*!40000 ALTER TABLE `instructors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notifications` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` varchar(50) NOT NULL,
  `message` text NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `is_read` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,'yash24630','Reminder: The server will be down for maintenance at 10 PM tonight.','2025-11-25 11:17:06',0);
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sections`
--

DROP TABLE IF EXISTS `sections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sections` (
  `section_id` varchar(30) NOT NULL,
  `course_id` varchar(30) DEFAULT NULL,
  `instructor_id` varchar(30) DEFAULT NULL,
  `day_time` varchar(30) DEFAULT NULL,
  `capacity` varchar(30) DEFAULT NULL,
  `semester` varchar(30) DEFAULT NULL,
  `year` int DEFAULT NULL,
  `drop_deadline` date DEFAULT NULL,
  PRIMARY KEY (`section_id`),
  KEY `FK_section_1` (`course_id`),
  KEY `FK_section_2` (`instructor_id`),
  CONSTRAINT `FK_section_1` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`),
  CONSTRAINT `FK_section_2` FOREIGN KEY (`instructor_id`) REFERENCES `instructors` (`instructor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sections`
--

LOCK TABLES `sections` WRITE;
/*!40000 ALTER TABLE `sections` DISABLE KEYS */;
INSERT INTO `sections` VALUES ('sec_test','COM101','payalcIIITD','MWF 11-12:30','300','Monsoon',2025,'2025-11-17'),('SEC-B','ECE111','tammamIIITD','TTh 9:00','200','Monsoon',2024,'2025-11-17'),('SECA_2024','ece250','tammamIIITd','13th August 2024','150','Monsoon 2023',2024,NULL),('SECA_2025','CSE221','pankaj','11th August 2025','220','Monsoon 2025',2025,NULL),('SECB_2024','CSE229','pankaj','14th November 2020','150','Winter 2026',2025,NULL),('SECB_2025','MTH101','tammamIIITd','24th July 20225','300','Monsoon 2025',2025,NULL),('SECTION_A','CSE121','INST01','MW 9:30-11','250','Monsoon',2025,'2025-09-30'),('SECTION_B','CSE201','INST_001','MWF 13-15','200','Fall',2025,'2025-11-25');
/*!40000 ALTER TABLE `sections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `settings`
--

DROP TABLE IF EXISTS `settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `settings` (
  `setting_id` varchar(30) NOT NULL,
  `key_data` varchar(30) DEFAULT NULL,
  `value_data` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`setting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `settings`
--

LOCK TABLES `settings` WRITE;
/*!40000 ALTER TABLE `settings` DISABLE KEYS */;
INSERT INTO `settings` VALUES ('TEST3_003','maintenance','OFF');
/*!40000 ALTER TABLE `settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `students`
--

DROP TABLE IF EXISTS `students`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `students` (
  `student_id` varchar(30) NOT NULL,
  `role_no` int DEFAULT NULL,
  `programme` varchar(30) DEFAULT NULL,
  `year` int DEFAULT NULL,
  `user_id` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`student_id`),
  KEY `FK_Students` (`user_id`),
  CONSTRAINT `FK_Students` FOREIGN KEY (`user_id`) REFERENCES `Auth`.`users_auth` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `students`
--

LOCK TABLES `students` WRITE;
/*!40000 ALTER TABLE `students` DISABLE KEYS */;
INSERT INTO `students` VALUES ('a002',2024610,'CSAI',1,'a001'),('garv24216',2024216,'CSE',2028,'a001'),('parth24404',2024404,'CSB',2028,'a001'),('sumeet24569',2024569,'CSD',2028,'a001'),('vasu24610',2024610,'CSAI',2028,'a001'),('yash24630',2024630,'CSAM',1,'a001');
/*!40000 ALTER TABLE `students` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-11-27 18:57:59
