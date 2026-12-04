-- MySQL export of cmpe343_proj1 (schema and data).
-- Import: mysql -umyuser -p1234 cmpe343_proj1 --default-character-set=utf8mb4 < sql/cmpe343_proj1_export.sql
-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: cmpe343_proj1
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `user_id` int NOT NULL,
  `product_id` int NOT NULL,
  `quantity` int NOT NULL,
  PRIMARY KEY (`user_id`,`product_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `cart_items_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `cart_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `cart_items_chk_1` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coupons`
--

DROP TABLE IF EXISTS `coupons`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupons` (
  `coupon_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `type` enum('PERCENT','FIXED') COLLATE utf8mb4_turkish_ci NOT NULL,
  `value` decimal(10,2) NOT NULL,
  `used` tinyint(1) NOT NULL DEFAULT '0',
  `earned_from_order_id` int DEFAULT NULL,
  PRIMARY KEY (`coupon_id`),
  UNIQUE KEY `earned_from_order_id` (`earned_from_order_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `coupons_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `coupons_ibfk_2` FOREIGN KEY (`earned_from_order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `coupons_chk_1` CHECK ((`value` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coupons`
--

LOCK TABLES `coupons` WRITE;
/*!40000 ALTER TABLE `coupons` DISABLE KEYS */;
/*!40000 ALTER TABLE `coupons` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_attempts`
--

DROP TABLE IF EXISTS `login_attempts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_attempts` (
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `failures` int NOT NULL DEFAULT '0',
  `locked_until` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_attempts`
--

LOCK TABLES `login_attempts` WRITE;
/*!40000 ALTER TABLE `login_attempts` DISABLE KEYS */;
/*!40000 ALTER TABLE `login_attempts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `order_id` int NOT NULL,
  `product_id` int NOT NULL,
  `product_name` varchar(150) COLLATE utf8mb4_turkish_ci NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `vat_rate` decimal(4,2) NOT NULL,
  PRIMARY KEY (`order_id`,`product_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `order_items_chk_1` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `vat_total` decimal(10,2) NOT NULL,
  `shipping_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `discount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total` decimal(10,2) NOT NULL,
  `coupon_id` int DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `user_id` (`user_id`),
  KEY `coupon_id` (`coupon_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`coupon_id`) REFERENCES `coupons` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(150) COLLATE utf8mb4_turkish_ci NOT NULL,
  `category` enum('HOME_FURNITURE','STATIONERY_OFFICE','ELECTRONICS') COLLATE utf8mb4_turkish_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `item_condition` enum('NEW','SECOND_HAND') COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'NEW',
  `vat_rate` decimal(4,2) NOT NULL,
  `stock` int NOT NULL,
  `avg_rating` decimal(3,2) NOT NULL DEFAULT '0.00',
  `rating_count` int NOT NULL DEFAULT '0',
  `seller_id` int NOT NULL,
  PRIMARY KEY (`product_id`),
  KEY `seller_id` (`seller_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `products_chk_1` CHECK ((`price` >= 0)),
  CONSTRAINT `products_chk_2` CHECK ((`vat_rate` >= 0)),
  CONSTRAINT `products_chk_3` CHECK ((`stock` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` (`product_id`, `name`, `category`, `price`, `item_condition`, `vat_rate`, `stock`, `avg_rating`, `rating_count`, `seller_id`) VALUES (1,'Oak Coffee Table','HOME_FURNITURE',1899.90,'NEW',20.00,12,0.00,0,3),(2,'3-Seater Fabric Sofa','HOME_FURNITURE',8499.00,'NEW',20.00,5,0.00,0,3),(3,'Wooden Bookshelf','HOME_FURNITURE',2299.50,'NEW',20.00,9,0.00,0,3),(4,'Memory Foam Pillow','HOME_FURNITURE',349.90,'NEW',10.00,40,0.00,0,3),(5,'Double Bed Linen Set','HOME_FURNITURE',699.00,'NEW',10.00,25,0.00,0,3),(6,'Floor Lamp','HOME_FURNITURE',549.00,'NEW',20.00,18,0.00,0,3),(7,'Dining Chair (Set of 4)','HOME_FURNITURE',3199.00,'NEW',20.00,7,0.00,0,3),(8,'Wall Mirror 60x90','HOME_FURNITURE',899.90,'NEW',20.00,14,0.00,0,3),(9,'Vintage Armchair','HOME_FURNITURE',1750.00,'SECOND_HAND',20.00,1,0.00,0,3),(10,'Shoe Cabinet','HOME_FURNITURE',1299.00,'NEW',20.00,11,0.00,0,3),(11,'Wool Carpet 160x230','HOME_FURNITURE',2599.00,'NEW',10.00,6,0.00,0,3),(12,'Kitchen Storage Jars','HOME_FURNITURE',239.90,'NEW',10.00,60,0.00,0,3),(13,'Used Writing Desk','HOME_FURNITURE',950.00,'SECOND_HAND',20.00,2,0.00,0,3),(14,'Blackout Curtain Pair','HOME_FURNITURE',779.00,'NEW',10.00,22,0.00,0,3),(15,'Bedside Table','HOME_FURNITURE',849.00,'NEW',20.00,16,0.00,0,3),(16,'A4 Copy Paper (500 sheets)','STATIONERY_OFFICE',189.90,'NEW',10.00,120,0.00,0,3),(17,'Ballpoint Pen Pack (20)','STATIONERY_OFFICE',79.90,'NEW',10.00,200,0.00,0,3),(18,'Spiral Notebook A5','STATIONERY_OFFICE',45.00,'NEW',10.00,150,0.00,0,3),(19,'Ergonomic Office Chair','STATIONERY_OFFICE',3499.00,'NEW',20.00,8,0.00,0,3),(20,'Desk Organizer','STATIONERY_OFFICE',199.50,'NEW',20.00,35,0.00,0,3),(21,'Stapler with Staples','STATIONERY_OFFICE',89.00,'NEW',20.00,70,0.00,0,3),(22,'Highlighter Set (6 colors)','STATIONERY_OFFICE',64.90,'NEW',10.00,90,0.00,0,3),(23,'Whiteboard 60x90','STATIONERY_OFFICE',459.00,'NEW',20.00,15,0.00,0,3),(24,'Used Filing Cabinet','STATIONERY_OFFICE',600.00,'SECOND_HAND',20.00,2,0.00,0,3),(25,'Desk Calculator','STATIONERY_OFFICE',129.90,'NEW',20.00,45,0.00,0,3),(26,'Ring Binder Pack (5)','STATIONERY_OFFICE',149.00,'NEW',10.00,55,0.00,0,3),(27,'Sticky Notes Pack (12)','STATIONERY_OFFICE',59.90,'NEW',10.00,130,0.00,0,3),(28,'Fountain Pen','STATIONERY_OFFICE',329.00,'NEW',20.00,20,0.00,0,3),(29,'Paper Shredder','STATIONERY_OFFICE',1899.00,'NEW',20.00,6,0.00,0,3),(30,'Laminator A4','STATIONERY_OFFICE',749.00,'NEW',20.00,10,0.00,0,3),(31,'Wireless Mouse','ELECTRONICS',299.00,'NEW',20.00,50,0.00,0,3),(32,'Mechanical Keyboard','ELECTRONICS',1499.00,'NEW',20.00,25,0.00,0,3),(33,'27\" Full HD Monitor','ELECTRONICS',5499.00,'NEW',20.00,12,0.00,0,3),(34,'Bluetooth Headphones','ELECTRONICS',1299.90,'NEW',20.00,30,0.00,0,3),(35,'USB-C Charger 65W','ELECTRONICS',449.00,'NEW',20.00,80,0.00,0,3),(36,'Portable Power Bank 20000','ELECTRONICS',699.00,'NEW',20.00,40,0.00,0,3),(37,'Webcam 1080p','ELECTRONICS',799.00,'NEW',20.00,22,0.00,0,3),(38,'Used Laptop 15\"','ELECTRONICS',9500.00,'SECOND_HAND',20.00,1,0.00,0,3),(39,'Smart Speaker','ELECTRONICS',1199.00,'NEW',20.00,18,0.00,0,3),(40,'External SSD 1TB','ELECTRONICS',2399.00,'NEW',20.00,20,0.00,0,3),(41,'Wi-Fi Router AX1800','ELECTRONICS',1349.00,'NEW',20.00,14,0.00,0,3),(42,'Tablet 10\"','ELECTRONICS',6999.00,'NEW',20.00,9,0.00,0,3),(43,'Used Smartphone','ELECTRONICS',4200.00,'SECOND_HAND',20.00,3,0.00,0,3),(44,'HDMI Cable 2m','ELECTRONICS',119.90,'NEW',20.00,100,0.00,0,3),(45,'Gaming Mouse Pad XL','ELECTRONICS',249.00,'NEW',20.00,60,0.00,0,3);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ratings`
--

DROP TABLE IF EXISTS `ratings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ratings` (
  `user_id` int NOT NULL,
  `product_id` int NOT NULL,
  `score` tinyint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`,`product_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `ratings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `ratings_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `ratings_chk_1` CHECK ((`score` between 1 and 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ratings`
--

LOCK TABLES `ratings` WRITE;
/*!40000 ALTER TABLE `ratings` DISABLE KEYS */;
/*!40000 ALTER TABLE `ratings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `undo_log`
--

DROP TABLE IF EXISTS `undo_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `undo_log` (
  `log_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `action_type` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `target_id` int DEFAULT NULL,
  `old_value` varchar(255) COLLATE utf8mb4_turkish_ci DEFAULT NULL,
  `new_value` varchar(255) COLLATE utf8mb4_turkish_ci DEFAULT NULL,
  `undone` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `undo_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `undo_log`
--

LOCK TABLES `undo_log` WRITE;
/*!40000 ALTER TABLE `undo_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `undo_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_turkish_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `surname` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `role` enum('CUSTOMER','SELLER','ADMIN') COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'CUSTOMER',
  `seller_status` enum('NONE','PENDING','APPROVED','REJECTED') COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'NONE',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` (`user_id`, `username`, `password_hash`, `name`, `surname`, `role`, `seller_status`, `created_at`) VALUES (1,'admin','pbkdf2$120000$xAdITPlNfY2jF5fD+h1Y+w==$kV0RVNMzE/XiOLJti/efMA9PD0vO+3fUiI46LU0CY90=','Ayşe','Yılmaz','ADMIN','NONE','2026-12-04 16:58:56'),(2,'cust','pbkdf2$120000$ELpQ28Fri3XYYueO+wYChg==$dUEKj54QmkjRwm4tAK1VappLHApXqmP+zmrWiVh+RXU=','Göktuğ','Ateş','CUSTOMER','NONE','2026-12-04 16:58:56'),(3,'sell','pbkdf2$120000$agrwZ12EIVeyZYjFRvwo6g==$2dj1LlvPtzFD7zFiHtKAxUd0zy2PvFzOkJXjbM4KqT0=','Çağla','Şahin','SELLER','APPROVED','2026-12-04 16:58:56');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed
