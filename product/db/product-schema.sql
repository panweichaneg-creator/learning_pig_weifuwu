CREATE DATABASE IF NOT EXISTS `product`
	DEFAULT CHARACTER SET utf8mb4
	DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `product`;

CREATE TABLE IF NOT EXISTS `pms_category` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`parent_id` bigint NOT NULL DEFAULT 0,
	`name` varchar(64) NOT NULL,
	`level` int NOT NULL DEFAULT 1,
	`sort` int NOT NULL DEFAULT 0,
	`status` varchar(20) NOT NULL DEFAULT 'ENABLED',
	`created_at` datetime NOT NULL,
	`updated_at` datetime NOT NULL,
	PRIMARY KEY (`id`),
	KEY `idx_category_parent` (`parent_id`),
	UNIQUE KEY `uk_category_parent_name` (`parent_id`, `name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_brand` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`name` varchar(64) NOT NULL,
	`logo_url` varchar(512) DEFAULT NULL,
	`description` varchar(512) DEFAULT NULL,
	`status` varchar(20) NOT NULL DEFAULT 'ENABLED',
	`created_at` datetime NOT NULL,
	`updated_at` datetime NOT NULL,
	PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_spu` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`spu_code` varchar(64) NOT NULL,
	`name` varchar(128) NOT NULL,
	`category_id` bigint NOT NULL,
	`brand_id` bigint DEFAULT NULL,
	`main_image` varchar(512) DEFAULT NULL,
	`description` text,
	`status` varchar(20) NOT NULL DEFAULT 'DRAFT',
	`price_min` decimal(10,2) DEFAULT NULL,
	`price_max` decimal(10,2) DEFAULT NULL,
	`created_at` datetime NOT NULL,
	`updated_at` datetime NOT NULL,
	`deleted` int NOT NULL DEFAULT 0,
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_spu_code` (`spu_code`),
	KEY `idx_spu_category` (`category_id`),
	KEY `idx_spu_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_sku` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`spu_id` bigint NOT NULL,
	`sku_code` varchar(64) NOT NULL,
	`spec_json` json DEFAULT NULL,
	`image` varchar(512) DEFAULT NULL,
	`sale_price` decimal(10,2) NOT NULL,
	`cost_price` decimal(10,2) DEFAULT NULL,
	`market_price` decimal(10,2) DEFAULT NULL,
	`weight` decimal(10,3) DEFAULT NULL,
	`barcode` varchar(64) DEFAULT NULL,
	`status` varchar(20) NOT NULL DEFAULT 'ENABLED',
	`created_at` datetime NOT NULL,
	`updated_at` datetime NOT NULL,
	`deleted` int NOT NULL DEFAULT 0,
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_sku_code` (`sku_code`),
	KEY `idx_sku_spu` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_spu_image` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`spu_id` bigint NOT NULL,
	`url` varchar(512) NOT NULL,
	`sort` int NOT NULL DEFAULT 0,
	`type` varchar(20) NOT NULL DEFAULT 'BANNER',
	`created_at` datetime NOT NULL,
	PRIMARY KEY (`id`),
	KEY `idx_spu_image_spu` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_attribute` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`name` varchar(64) NOT NULL,
	`type` varchar(20) NOT NULL,
	`input_type` varchar(20) NOT NULL DEFAULT 'TEXT',
	`status` varchar(20) NOT NULL DEFAULT 'ENABLED',
	`created_at` datetime NOT NULL,
	PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_attribute_value` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`attribute_id` bigint NOT NULL,
	`value` varchar(128) NOT NULL,
	`sort` int NOT NULL DEFAULT 0,
	PRIMARY KEY (`id`),
	KEY `idx_attr_value_attr` (`attribute_id`),
	UNIQUE KEY `uk_attr_value` (`attribute_id`, `value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_spu_attribute` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`spu_id` bigint NOT NULL,
	`attribute_id` bigint NOT NULL,
	`value_ids` varchar(512) DEFAULT NULL,
	`custom_value` varchar(128) DEFAULT NULL,
	PRIMARY KEY (`id`),
	KEY `idx_spu_attr_spu` (`spu_id`),
	UNIQUE KEY `uk_spu_attribute` (`spu_id`, `attribute_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pms_sku_spec` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`sku_id` bigint NOT NULL,
	`attribute_id` bigint NOT NULL,
	`value_id` bigint NOT NULL,
	PRIMARY KEY (`id`),
	UNIQUE KEY `uk_sku_spec` (`sku_id`, `attribute_id`),
	KEY `idx_sku_spec_sku` (`sku_id`),
	KEY `idx_sku_spec_attr` (`attribute_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
