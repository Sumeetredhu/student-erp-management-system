-- MySQL dump 10.13  Distrib 5.7.24, for osx11.1 (x86_64)
--
-- Host: localhost    Database: auth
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
-- Current Database: `auth`
--

/*!40000 DROP DATABASE IF EXISTS `auth`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `auth` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `auth`;

--
-- Table structure for table `users_auth`
--

DROP TABLE IF EXISTS `users_auth`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users_auth` (
  `user_id` varchar(30) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `role` varchar(50) DEFAULT NULL,
  `password_hash` varchar(200) DEFAULT NULL,
  `status` varchar(30) DEFAULT NULL,
  `last_login` varchar(50) DEFAULT NULL,
  `password_history` varchar(100) DEFAULT NULL,
  `failed_attempts` int DEFAULT '0',
  `lockout_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users_auth`
--

LOCK TABLES `users_auth` WRITE;
/*!40000 ALTER TABLE `users_auth` DISABLE KEYS */;
INSERT INTO `users_auth` VALUES ('a001','smit','admin','$2a$10$F6rY7yxQlA4eDSxXadonReXPG2E8prBYI5J.8X5nsoWRspZcLxpPa','active','2025-11-27 15:31:40','abc',5,'2025-11-26 09:40:15'),('garv24216','Garv Jain','student','$2a$10$nfYnu8Mfh4JSO60ypMTaUOLFtPBcB7S4gCvx2N4zMhuJ.42qNLOCK','active','2025-11-26 15:05:11',NULL,0,NULL),('INST01','Nikhil Gupta','instructor','$2a$10$Jxp1oh9btTdBCHbfL884Ieq1EL5zOelFtXItXUHlFX.Hq.VqAJgYK','active','2025-11-26 19:34:42',NULL,0,NULL),('parth24404','Parth Kumar','student','$2a$10$gR8xwyolqgGHLueLTPInX.xtfd8/tHmSGbrlJfOwwZXbqi2Ahdbta','active','2025-11-26 19:31:18',NULL,0,NULL),('yash24630','Yash Saxena','student','$2a$10$3wlWLG7Fh5biNutMgM/XL.7omxY4cwy1xKNB94qadhjxjW7bqfxPW','active','2025-11-26 19:16:17',NULL,0,NULL);
/*!40000 ALTER TABLE `users_auth` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-11-27 18:57:35
