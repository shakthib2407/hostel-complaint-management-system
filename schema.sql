-- ============================================================================
-- SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM
-- B.Tech Artificial Intelligence and Data Science Project
-- Database Schema: hostelcomplaintdb
-- Target RDBMS: MySQL 8.x
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hostelcomplaintdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hostelcomplaintdb;

-- Drop tables in reverse order of foreign key dependencies if re-creating
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS complaintstatushistory;
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- ----------------------------------------------------------------------------
-- Table: users
-- Stores both Student and Administrator accounts with secure password hashes
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL,
    student_id VARCHAR(50) NULL,              -- College Roll / Register number for students
    room_number VARCHAR(20) NULL,             -- Student room number
    hostel_block VARCHAR(20) NULL,            -- e.g. Block A, Block B, Kaveri, Ganga
    phone_number VARCHAR(20) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: departments
-- Hostel maintenance & administrative departments
-- ----------------------------------------------------------------------------
CREATE TABLE departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    head_name VARCHAR(100) NULL,
    contact_phone VARCHAR(20) NULL,
    description VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: categories
-- Standard complaint categories handled by the system
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    default_department_id INT NULL,
    description VARCHAR(255) NULL,
    CONSTRAINT fk_cat_dept FOREIGN KEY (default_department_id) 
        REFERENCES departments(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: complaints
-- Core complaints table storing student issues, ML predictions, and resolutions
-- ----------------------------------------------------------------------------
CREATE TABLE complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_code VARCHAR(30) NOT NULL UNIQUE,      -- Format: HMC-YYYY-XXXX (e.g., HMC-2026-0001)
    student_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    predicted_category VARCHAR(50) NOT NULL,         -- Machine Learning Naive Bayes prediction
    predicted_confidence DECIMAL(5, 4) DEFAULT NULL, -- ML classification posterior probability
    final_category VARCHAR(50) NOT NULL,             -- Admin validated / student final category
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM' NOT NULL,
    status ENUM('SUBMITTED', 'UNDER_REVIEW', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED') DEFAULT 'SUBMITTED' NOT NULL,
    assigned_department VARCHAR(80) NULL,
    assigned_staff VARCHAR(100) NULL,
    administrator_remarks TEXT NULL,
    resolution_details TEXT NULL,
    attachment_filename VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT fk_complaint_student FOREIGN KEY (student_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_complaint_status (status),
    INDEX idx_complaint_priority (priority),
    INDEX idx_complaint_final_category (final_category),
    INDEX idx_complaint_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: complaintstatushistory
-- Complete audit trail of complaint transitions with timestamps & admin remarks
-- ----------------------------------------------------------------------------
CREATE TABLE complaintstatushistory (
    id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    previous_status VARCHAR(50) NULL,
    new_status VARCHAR(50) NOT NULL,
    remarks TEXT NULL,
    updated_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_complaint FOREIGN KEY (complaint_id) 
        REFERENCES complaints(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_user FOREIGN KEY (updated_by) 
        REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_history_complaint (complaint_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: notifications
-- In-app student notification alerts triggered upon status changes & admin remarks
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    complaint_id INT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notification_complaint FOREIGN KEY (complaint_id) 
        REFERENCES complaints(id) ON DELETE CASCADE,
    INDEX idx_notification_user (user_id),
    INDEX idx_notification_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
