-- Script DDL para criação das tabelas

USE `db-teste-estapar`;

-- Tabela de setores da garagem
CREATE TABLE IF NOT EXISTS `sectors` (
    `sector` VARCHAR(10) NOT NULL,
    `base_price` DECIMAL(10,2) NOT NULL,
    `max_capacity` INT NOT NULL,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    PRIMARY KEY (`sector`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de vagas de estacionamento
CREATE TABLE IF NOT EXISTS `spots` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `sector` VARCHAR(10) NOT NULL,
    `lat` DOUBLE NOT NULL,
    `lng` DOUBLE NOT NULL,
    `is_occupied` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    PRIMARY KEY (`id`),
    FOREIGN KEY (`sector`) REFERENCES `sectors`(`sector`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_sector_occupied` (`sector`, `is_occupied`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de registros de estacionamento
CREATE TABLE IF NOT EXISTS `parkings` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `license_plate` VARCHAR(20) NOT NULL,
    `spot_id` INT NOT NULL,
    `sector` VARCHAR(10) NOT NULL,
    `entry_time` DATETIME NOT NULL,
    `exit_time` DATETIME NULL,
    `amount` DECIMAL(10,2) NULL,
    `price_adjustment` DECIMAL(5,2) NOT NULL DEFAULT 1.00,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    PRIMARY KEY (`id`),
    FOREIGN KEY (`spot_id`) REFERENCES `spots`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (`sector`) REFERENCES `sectors`(`sector`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_license_plate_active` (`license_plate`, `is_active`),
    INDEX `idx_entry_time` (`entry_time`),
    INDEX `idx_sector` (`sector`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de receita consolidada
CREATE TABLE IF NOT EXISTS `revenue` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `sector` VARCHAR(10) NOT NULL,
    `date` DATE NOT NULL,
    `amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `currency` VARCHAR(3) NOT NULL DEFAULT 'BRL',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    PRIMARY KEY (`id`),
    FOREIGN KEY (`sector`) REFERENCES `sectors`(`sector`) ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE KEY `uk_sector_date` (`sector`, `date`),
    INDEX `idx_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Inserção de dados iniciais
-- INSERT INTO `sectors` (`sector`, `base_price`, `max_capacity`, `created_at`, `updated_at`) VALUES
-- ('A', 10.00, 100, NOW(), NOW()),
-- ('B', 8.00, 50, NOW(), NOW());
