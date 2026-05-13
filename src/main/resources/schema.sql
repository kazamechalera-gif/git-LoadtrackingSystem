-- ============================================================
-- LoadTrackPro Database Schema
-- Run this in phpMyAdmin SQL tab
-- Default login: username=admin password=password
-- ============================================================

CREATE DATABASE IF NOT EXISTS loadtrackpro_db;
USE loadtrackpro_db;

CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN','OPERATOR') DEFAULT 'OPERATOR',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active     TINYINT(1) DEFAULT 1
);

CREATE TABLE IF NOT EXISTS load_transactions (
    txn_id           INT AUTO_INCREMENT PRIMARY KEY,
    customer_number  VARCHAR(20) NOT NULL,
    network          ENUM('Globe','Smart','TM','TNT','DITO','Sun','Others') NOT NULL,
    wallet_used      VARCHAR(20) DEFAULT 'MARIBANK',
    load_amount      DECIMAL(10,2) NOT NULL,
    cost_price       DECIMAL(10,2) NOT NULL,
    selling_price    DECIMAL(10,2) NOT NULL,
    discount_applied DECIMAL(10,2) DEFAULT 0.00,
    profit           DECIMAL(10,2) GENERATED ALWAYS AS (selling_price - cost_price) STORED,
    notes            VARCHAR(255),
    is_paid          TINYINT(1) DEFAULT 0,
    served_by        INT,
    txn_date         DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (served_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS gcash_transactions (
    txn_id        INT AUTO_INCREMENT PRIMARY KEY,
    txn_type      ENUM('CASH_IN','CASH_OUT') NOT NULL,
    customer_name VARCHAR(100),
    gcash_number  VARCHAR(20) NOT NULL,
    amount        DECIMAL(12,2) NOT NULL,
    fee_charged   DECIMAL(10,2) DEFAULT 0.00,
    fee_cost      DECIMAL(10,2) DEFAULT 0.00,
    profit        DECIMAL(10,2) GENERATED ALWAYS AS (fee_charged - fee_cost) STORED,
    notes         VARCHAR(255),
    served_by     INT,
    txn_date      DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (served_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS inventory_wallet (
    wallet_id       INT AUTO_INCREMENT PRIMARY KEY,
    wallet_type     VARCHAR(20) NOT NULL UNIQUE,
    current_balance DECIMAL(12,2) DEFAULT 0.00,
    last_updated    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by      INT,
    FOREIGN KEY (updated_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS capital_fund (
    fund_id       INT AUTO_INCREMENT PRIMARY KEY,
    description   VARCHAR(255) NOT NULL,
    amount        DECIMAL(12,2) NOT NULL,
    fund_type     ENUM('ADD','DEDUCT') NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    recorded_by   INT,
    recorded_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recorded_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS app_settings (
    setting_key   VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS wallet_alerts (
    wallet_type VARCHAR(20) NOT NULL UNIQUE,
    threshold   DECIMAL(12,2) DEFAULT 500.00,
    is_active   TINYINT(1) DEFAULT 1
);

-- Default admin user (password: password)
INSERT IGNORE INTO users (username, password_hash, full_name, role)
VALUES ('admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'System Administrator', 'ADMIN');

INSERT IGNORE INTO inventory_wallet (wallet_type, current_balance) VALUES
('MARIBANK',    0.00),
('GCASH',       0.00),
('MAYA',        0.00),
('GOTYME',      0.00),
('TRADITIONAL', 0.00);

INSERT IGNORE INTO wallet_alerts (wallet_type, threshold) VALUES
('MARIBANK',    500.00),
('GCASH',       200.00),
('MAYA',        200.00),
('GOTYME',      200.00),
('TRADITIONAL', 100.00);
