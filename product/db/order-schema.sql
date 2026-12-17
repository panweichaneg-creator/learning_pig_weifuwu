CREATE DATABASE IF NOT EXISTS `pig_order`
	DEFAULT CHARACTER SET utf8mb4
	DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `pig_order`;

CREATE TABLE IF NOT EXISTS `demo_order` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`order_no` varchar(64) NOT NULL,
	`customer_name` varchar(128) NOT NULL,
	`total_amount` decimal(10,2) NOT NULL,
	`status` varchar(20) NOT NULL,
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_demo_order_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
