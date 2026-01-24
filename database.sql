DROP DATABASE IF EXISTS lifelink;
CREATE DATABASE lifelink;
USE lifelink;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(255),
    role VARCHAR(20) DEFAULT 'user'
);

CREATE TABLE drivers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    phone VARCHAR(15),
    status VARCHAR(20)
);

CREATE TABLE ambulances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(50),
    status VARCHAR(20)
);

CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    ambulance_id INT,
    status VARCHAR(30),
    fare INT,
    payment_status VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (ambulance_id) REFERENCES ambulances(id)
);

CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT,
    amount INT,
    razorpay_payment_id VARCHAR(100),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_name VARCHAR(100),
    rating INT,
    message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ADMIN ACCOUNT
INSERT INTO users (name,email,password,role)
VALUES ('Admin','admin@lifelink.com','admin','admin');

-- SAMPLE DATA
INSERT INTO ambulances (type,status) VALUES ('Cardiac','available');
INSERT INTO drivers (name,phone,status) VALUES ('Ravi','9999999999','available');

USE lifelink;

ALTER TABLE ambulances
ADD COLUMN latitude DOUBLE DEFAULT 12.9716,
ADD COLUMN longitude DOUBLE DEFAULT 77.5946;
