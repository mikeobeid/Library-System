-- MySQL dump 10.13  Distrib 8.0.40, for macos14 (arm64)
--
-- Host: localhost    Database: Library
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `Books`
--

DROP TABLE IF EXISTS `Books`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Books` (
  `book_id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `author` varchar(100) NOT NULL,
  `subject` varchar(100) NOT NULL,
  `availability` enum('Available','Borrowed','Reserved') DEFAULT 'Available',
  `copies` int NOT NULL DEFAULT '0',
  `total_copies` int NOT NULL DEFAULT '0',
  `location` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`book_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Books`
--

LOCK TABLES `Books` WRITE;
/*!40000 ALTER TABLE `Books` DISABLE KEYS */;
INSERT INTO `Books` VALUES (1,'Harry Potter','J.K. Rowling','Fantasy','Available',1,2,'B1S1'),(2,'The Hobbit','J.R.R. Tolkien','Adventure','Borrowed',0,6,'B2S3'),(3,'To Kill a Mockingbird','Harper Lee','Fiction','Available',1,5,'B3S2'),(4,'1984','George Orwell','Dystopian','Available',1,4,'B4S1'),(5,'Pride and Prejudice','Jane Austen','Romance','Available',3,3,'B5S3');
/*!40000 ALTER TABLE `Books` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `BorrowingHistory`
--

DROP TABLE IF EXISTS `BorrowingHistory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `BorrowingHistory` (
  `history_id` int NOT NULL AUTO_INCREMENT,
  `subscriber_id` int NOT NULL,
  `librarian_id` int DEFAULT NULL,
  `book_id` int NOT NULL,
  `borrow_date` date NOT NULL,
  `return_date` date DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `notes` text,
  PRIMARY KEY (`history_id`),
  KEY `fk_borrowinghistory_subscriber` (`subscriber_id`),
  KEY `fk_borrowinghistory_book` (`book_id`),
  KEY `FK_librarian_id` (`librarian_id`),
  CONSTRAINT `fk_borrowinghistory_book` FOREIGN KEY (`book_id`) REFERENCES `Books` (`book_id`),
  CONSTRAINT `fk_borrowinghistory_subscriber` FOREIGN KEY (`subscriber_id`) REFERENCES `Subscribers` (`subscriber_id`),
  CONSTRAINT `FK_librarian_id` FOREIGN KEY (`librarian_id`) REFERENCES `LibrarianLogin` (`librarian_id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `BorrowingHistory`
--

LOCK TABLES `BorrowingHistory` WRITE;
/*!40000 ALTER TABLE `BorrowingHistory` DISABLE KEYS */;
INSERT INTO `BorrowingHistory` VALUES (1,1,1,2,'2025-01-25','2025-01-26','2025-01-29','Book ID \'2\' borrowed.\n'),(2,1,1,2,'2025-01-25','2025-01-25','2025-01-30','Book ID \'2\' borrowed.\n'),(3,1,1,1,'2025-01-25','2025-02-09','2025-01-30','Book ID \'1\' borrowed.\n'),(4,1,1,5,'2025-01-25','2025-01-27','2025-02-06','Book ID \'5\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\n'),(5,2,1,1,'2025-01-25','2025-01-27','2025-02-01','Book ID \'1\' borrowed.'),(6,2,1,2,'2025-01-25','2025-01-29','2025-01-30','Book ID \'2\' borrowed.\n'),(7,2,1,3,'2025-01-25','2025-01-27','2025-02-01','Book ID \'3\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\n'),(8,2,1,1,'2025-01-26','2025-01-27','2025-02-01','Book ID \'1\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\n'),(9,2,1,1,'2025-01-26','2025-01-28','2025-02-01','Book ID \'1\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-26\'.\n'),(10,3,1,1,'2025-01-26','2025-02-01','2025-01-30','Book ID \'1\' borrowed.\n'),(11,3,1,1,'2025-01-26','2025-01-31','2025-01-30','Book ID \'1\' borrowed.\n'),(12,3,1,1,'2025-01-26','2025-02-06','2025-01-30','Book ID \'1\' borrowed.\n'),(13,2,1,1,'2025-01-27','2025-02-02','2025-02-01','Book ID \'1\' borrowed.\n'),(14,10,1,1,'2025-01-27','2025-01-28','2025-02-10','Book ID \'1\' borrowed.\n'),(15,10,1,2,'2025-01-27',NULL,'2025-01-28','Book ID \'2\' borrowed.\n'),(16,5,1,5,'2025-01-27','2025-01-29','2025-02-11','Book ID \'5\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-27\'.\n'),(17,10,1,4,'2025-01-27','2025-01-28','2025-02-01','Book ID \'4\' borrowed.\nExtended by librarian \'Alice Bibliophile\' on date \'2025-01-27\'.\n'),(18,5,1,5,'2025-01-27','2025-01-29','2025-01-31','Book ID \'5\' borrowed.\n'),(19,5,1,3,'2025-01-27','2025-01-28','2025-01-31','Book ID \'3\' borrowed.\n'),(20,5,1,5,'2025-01-27','2025-01-28','2025-01-31','Book ID \'5\' borrowed.\nReturned book with ID \'5\' on 2025-01-28.\n'),(21,5,1,5,'2025-01-27','2025-01-28','2025-02-02','Book ID \'5\' borrowed.\nReturned book with ID \'5\' on 2025-01-28 by Alice Bibliophile\n'),(22,5,1,5,'2025-01-27','2025-02-04','2025-02-01','Book ID \'5\' borrowed.\nReturned book with ID \'5\' on 2025-02-04 by Alice Bibliophile\n'),(23,6,1,5,'2025-01-27','2025-02-05','2025-02-01','Book ID \'5\' borrowed.\nReturned book with ID \'5\' on 2025-02-05 with delay of 5 days by Alice Bibliophile\nReturned book with ID \'5\' on 2025-02-05 by Alice Bibliophile\n'),(24,6,1,5,'2025-01-27','2025-02-04','2025-02-01','Book ID \'5\' borrowed.\nReturned book with ID \'5\' on 2025-02-04 with delay of 4 days by Alice Bibliophile\n');
/*!40000 ALTER TABLE `BorrowingHistory` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `update_book_availability_on_borrowing_insert` AFTER INSERT ON `borrowinghistory` FOR EACH ROW BEGIN
    UPDATE Books
    SET availability = 'Borrowed'
    WHERE book_id = NEW.book_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `update_book_availability_on_borrowing_update` AFTER UPDATE ON `borrowinghistory` FOR EACH ROW BEGIN
    IF NEW.return_date IS NOT NULL THEN
        UPDATE Books
        SET availability = 'Available'
        WHERE book_id = NEW.book_id
          AND NOT EXISTS (
              SELECT 1 FROM BorrowingHistory
              WHERE book_id = NEW.book_id AND return_date IS NULL
          );
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `LibrarianLogin`
--

DROP TABLE IF EXISTS `LibrarianLogin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `LibrarianLogin` (
  `librarian_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `notifications` text,
  PRIMARY KEY (`librarian_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `LibrarianLogin`
--

LOCK TABLES `LibrarianLogin` WRITE;
/*!40000 ALTER TABLE `LibrarianLogin` DISABLE KEYS */;
INSERT INTO `LibrarianLogin` VALUES (1,'lib1','123','Librarnian@email.com','Alice Bibliophile','0520000001','The borrowing period for Book ID: 5 by Subscriber ID: 5 has been extended to 2025-02-10.\nThe borrowing period for Book ID: 4 by Subscriber ID: 10 has been extended to 2025-01-31.\n'),(2,'lib2','123','bob@library.com','Bob Archive','0520000000',NULL);
/*!40000 ALTER TABLE `LibrarianLogin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Reservations`
--

DROP TABLE IF EXISTS `Reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Reservations` (
  `reservation_id` int NOT NULL AUTO_INCREMENT,
  `subscriber_id` int NOT NULL,
  `book_id` int NOT NULL,
  `reservation_date` date NOT NULL,
  `expiration_date` date NOT NULL,
  `status` enum('ACTIVE','CANCELED','FULFILLED') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`reservation_id`),
  KEY `subscriber_id` (`subscriber_id`),
  KEY `book_id` (`book_id`),
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`subscriber_id`) REFERENCES `Subscribers` (`subscriber_id`) ON DELETE CASCADE,
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `Books` (`book_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Reservations`
--

LOCK TABLES `Reservations` WRITE;
/*!40000 ALTER TABLE `Reservations` DISABLE KEYS */;
INSERT INTO `Reservations` VALUES (1,2,2,'2025-01-25','2025-01-28','ACTIVE'),(2,1,1,'2025-01-27','2025-01-29','ACTIVE');
/*!40000 ALTER TABLE `Reservations` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `update_book_availability_on_reservation_insert` AFTER INSERT ON `reservations` FOR EACH ROW BEGIN
    UPDATE Books
    SET availability = 'Reserved'
    WHERE book_id = NEW.book_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `update_book_availability_on_reservation_delete` AFTER DELETE ON `reservations` FOR EACH ROW BEGIN
    UPDATE Books
    SET availability = 'Available'
    WHERE book_id = OLD.book_id
      AND NOT EXISTS (
          SELECT 1 FROM Reservations WHERE book_id = OLD.book_id AND status = 'ACTIVE'
      );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `SubscriberLogin`
--

DROP TABLE IF EXISTS `SubscriberLogin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `SubscriberLogin` (
  `subscriber_id` int NOT NULL,
  `username` varchar(50) NOT NULL,
  `card_number` varchar(50) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `phone_number` varchar(15) NOT NULL,
  PRIMARY KEY (`username`),
  UNIQUE KEY `username` (`username`),
  KEY `fk_subscriber_id` (`subscriber_id`),
  CONSTRAINT `fk_subscriber_id` FOREIGN KEY (`subscriber_id`) REFERENCES `Subscribers` (`subscriber_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `SubscriberLogin`
--

LOCK TABLES `SubscriberLogin` WRITE;
/*!40000 ALTER TABLE `SubscriberLogin` DISABLE KEYS */;
INSERT INTO `SubscriberLogin` VALUES (6,'mike','MIKE123','123','mike@gmail.com','mike obeid','0527517282'),(10,'sasa1','1007','sasa2','samer.halabi@gmail.com','samer halaby','0546470791'),(1,'sub1','CARD1001','123','captain@librarypirates.com','Captain Bookbeard','1234567890'),(2,'sub2','CARD1002','123','wizard@bookmagic.com','The Borrowing Wizard','0987654321'),(3,'sub3','CARD1003','123','turner@page.com','Ms. Page Turner','5551234567');
/*!40000 ALTER TABLE `SubscriberLogin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Subscribers`
--

DROP TABLE IF EXISTS `Subscribers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Subscribers` (
  `subscriber_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `notification_preference` enum('Email','SMS') DEFAULT 'Email',
  `card_number` varchar(50) NOT NULL,
  `notes` text,
  `status` enum('Active','Frozen') DEFAULT 'Active',
  `freeze_until` date DEFAULT NULL,
  `notifications` text,
  PRIMARY KEY (`subscriber_id`),
  UNIQUE KEY `card_number` (`card_number`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Subscribers`
--

LOCK TABLES `Subscribers` WRITE;
/*!40000 ALTER TABLE `Subscribers` DISABLE KEYS */;
INSERT INTO `Subscribers` VALUES (1,'Captain Bookbeard','captin@library.com','0527517282','Email','1001',NULL,'Active','2025-02-26','Returned book with ID \'1\' on 2025-02-10.\nAccount frozen for 1 month due to overdue return of book ID \'1\' on 2025-01-26.\nYou have successfully reserved the book (ID: 1).\nThe book ID \'1\' you reserved is now available. Please pick it up within 2 days.\n'),(2,'The Borrowing Wizard','wizard@bookmagic.com','0987654321','SMS','1002',NULL,'Active',NULL,'The book ID \'2\' you reserved is now available. Please pick it up within 2 days.\nThe book ID \'2\' you reserved is now available. Please pick it up within 2 days.\n'),(3,'Ms. Page Turner','turner@page.com','5551234567','Email','1003',NULL,'Frozen','2025-02-26','Account frozen for 1 month due to overdue return of book ID \'1\' on 2025-01-26.\n'),(4,'Professor Papyrus','papyrus@ancienttexts.com','4449876543','Email','1004',NULL,'Frozen','2025-02-22',NULL),(5,'Mr. Hardcover','hardcover@librarytales.com','3334567890','SMS','1005','Book ID \'3\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-01-28.\nBook ID \'5\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-01-28.\nBook ID \'5\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-01-28.\nBook ID \'5\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-02-04.\n','Active','2025-02-02',NULL),(6,'mike obeid','mike@gmail.com','0527517282','Email','1006','Book ID \'5\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-02-05.\nBook ID \'5\' borrowed.\n\nReturned book by librarian \'Alice Bibliophile\' on 2025-02-04.\n','Active',NULL,NULL),(10,'samer halaby','sasa.halabi@gmail.com','0544332212','Email','1007',NULL,'Active',NULL,'\nReminder: Your borrowed book (ID: 2) is due tomorrow (2025-01-28).');
/*!40000 ALTER TABLE `Subscribers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'Library'
--
/*!50106 SET @save_time_zone= @@TIME_ZONE */ ;
/*!50106 DROP EVENT IF EXISTS `delete_expired_reservations` */;
DELIMITER ;;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;;
/*!50003 SET character_set_client  = utf8mb4 */ ;;
/*!50003 SET character_set_results = utf8mb4 */ ;;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;;
/*!50003 SET @saved_time_zone      = @@time_zone */ ;;
/*!50003 SET time_zone             = 'SYSTEM' */ ;;
/*!50106 CREATE*/ /*!50117 DEFINER=`root`@`localhost`*/ /*!50106 EVENT `delete_expired_reservations` ON SCHEDULE EVERY 1 DAY STARTS '2025-01-17 23:32:20' ON COMPLETION NOT PRESERVE ENABLE DO BEGIN
    DELETE FROM Reservations
    WHERE expiration_date < CURDATE();
END */ ;;
/*!50003 SET time_zone             = @saved_time_zone */ ;;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;;
/*!50003 SET character_set_client  = @saved_cs_client */ ;;
/*!50003 SET character_set_results = @saved_cs_results */ ;;
/*!50003 SET collation_connection  = @saved_col_connection */ ;;
/*!50106 DROP EVENT IF EXISTS `NotifySubscribers` */;;
DELIMITER ;;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;;
/*!50003 SET character_set_client  = utf8mb4 */ ;;
/*!50003 SET character_set_results = utf8mb4 */ ;;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;;
/*!50003 SET @saved_time_zone      = @@time_zone */ ;;
/*!50003 SET time_zone             = 'SYSTEM' */ ;;
/*!50106 CREATE*/ /*!50117 DEFINER=`root`@`localhost`*/ /*!50106 EVENT `NotifySubscribers` ON SCHEDULE EVERY 1 DAY STARTS '2025-01-15 17:21:09' ON COMPLETION NOT PRESERVE ENABLE DO UPDATE Subscribers s
JOIN BorrowingHistory bh ON s.subscriber_id = bh.subscriber_id
SET s.notifications = CONCAT(
    COALESCE(s.notifications, ''), 
    '\nReminder: Your borrowed book (ID: ', bh.book_id, ') is due tomorrow (', DATE_FORMAT(bh.due_date, '%Y-%m-%d'), ').'
)
WHERE bh.due_date = CURDATE() + INTERVAL 1 DAY
  AND bh.return_date IS NULL */ ;;
/*!50003 SET time_zone             = @saved_time_zone */ ;;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;;
/*!50003 SET character_set_client  = @saved_cs_client */ ;;
/*!50003 SET character_set_results = @saved_cs_results */ ;;
/*!50003 SET collation_connection  = @saved_col_connection */ ;;
DELIMITER ;
/*!50106 SET TIME_ZONE= @save_time_zone */ ;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-01-27 21:48:25
