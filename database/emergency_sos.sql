
-- EMERGENCY SOS DATABASE

-- Create Database
CREATE DATABASE IF NOT EXISTS emergency_sos;

-- Select Database
USE emergency_sos;


-- TABLE 1: USERS
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL
);


-- TABLE 2: EMERGENCY CONTACTS
CREATE TABLE IF NOT EXISTS emergency_contacts (
    contact_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    contact_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    relationship VARCHAR(50),

    FOREIGN KEY (user_id)
    REFERENCES users(user_id)
    ON DELETE CASCADE
);


-- TABLE 3: SOS ALERTS
CREATE TABLE IF NOT EXISTS sos_alerts (
    alert_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    alert_message VARCHAR(500) NOT NULL,
    location VARCHAR(255),
    alert_status VARCHAR(30) DEFAULT 'GENERATED',
    alert_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
    REFERENCES users(user_id)
    ON DELETE CASCADE
);


-- CHECK DATABASE TABLES
SHOW TABLES;
