-- ================================
-- iStore Database Setup
-- MySQL-ல இந்த commands run பண்ணு
-- ================================

-- Database create பண்ண
CREATE DATABASE IF NOT EXISTS istore_db;
USE istore_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password VARCHAR(255) NOT NULL,   -- BCrypt hash stored here
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(20) NOT NULL UNIQUE,     -- IST-XXXX
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(15) NOT NULL,
    model VARCHAR(100) NOT NULL,
    amount BIGINT NOT NULL,                    -- in rupees
    payment_method VARCHAR(50),
    shipping_address TEXT,
    status ENUM('PROCESSING','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PROCESSING',
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    estimated_delivery DATETIME,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Sample data (optional - test பண்ண use பண்ணலாம்)
-- INSERT INTO users (name, email, phone, password) 
-- VALUES ('Test User', 'test@example.com', '9876543210', '$2a$10$...');

-- Verify tables
SHOW TABLES;
DESCRIBE users;
DESCRIBE orders;
