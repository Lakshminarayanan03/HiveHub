-- HiveHub Central Control System Database Schema
-- This database serves as the central control system for the HiveHub platform

CREATE DATABASE IF NOT EXISTS hivehub_control;
USE hivehub_control;

-- Users table - Central user management across all colleges
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role ENUM('student', 'organizer', 'admin') NOT NULL DEFAULT 'student',
    status ENUM('active', 'pending', 'suspended', 'blocked') NOT NULL DEFAULT 'active',
    
    -- Profile information
    phone VARCHAR(20),
    college_name VARCHAR(255),
    department VARCHAR(100),
    year_of_study INT,
    profile_picture VARCHAR(500),
    
    -- System tracking
    last_login TIMESTAMP NULL,
    login_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Approval tracking for organizers
    approved_by INT NULL,
    approved_at TIMESTAMP NULL,
    
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_status (status),
    INDEX idx_college (college_name),
    FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Events table - Central event management
CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    organizer_id INT NOT NULL,
    
    -- Event details
    category VARCHAR(100),
    event_type ENUM('fest', 'workshop', 'seminar', 'competition', 'cultural', 'technical', 'sports') NOT NULL,
    location VARCHAR(255),
    fee DECIMAL(10,2) DEFAULT 0.00,
    venue_details TEXT,
    event_date DATETIME NOT NULL,
    end_date DATETIME,
    registration_start DATETIME,
    registration_deadline DATETIME,
    
    -- Capacity management
    max_participants INT DEFAULT NULL,
    current_participants INT DEFAULT 0,
    waiting_list_count INT DEFAULT 0,
    
    -- Approval workflow
    status ENUM('draft', 'pending', 'approved', 'rejected', 'cancelled', 'completed') NOT NULL DEFAULT 'draft',
    approval_notes TEXT,
    approved_by INT NULL,
    approved_at TIMESTAMP NULL,
    
    -- Event management
    is_featured BOOLEAN DEFAULT FALSE,
    is_public BOOLEAN DEFAULT TRUE,
    requires_approval BOOLEAN DEFAULT FALSE,
    
    -- Tracking
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_organizer (organizer_id),
    INDEX idx_status (status),
    INDEX idx_event_date (event_date),
    INDEX idx_category (category),
    INDEX idx_college_events (organizer_id, status)
);

-- Event registrations - Track all student registrations
CREATE TABLE event_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    user_id INT NOT NULL,
    
    -- Registration details
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('registered', 'waitlisted', 'cancelled', 'attended', 'no_show') NOT NULL DEFAULT 'registered',
    
    -- Additional information
    notes TEXT,
    special_requirements TEXT,
    
    -- Attendance tracking
    checked_in_at TIMESTAMP NULL,
    checked_in_by INT NULL,
    
    UNIQUE KEY unique_registration (event_id, user_id),
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (checked_in_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_event (event_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status)
);

-- System activity logs - Central monitoring and audit trail
CREATE TABLE system_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    action VARCHAR(100) NOT NULL,
    target_type ENUM('user', 'event', 'registration', 'system') NOT NULL,
    target_id INT NULL,
    
    -- Log details
    details JSON,
    ip_address VARCHAR(45),
    user_agent TEXT,
    
    -- Categorization
    log_level ENUM('info', 'warning', 'error', 'critical') DEFAULT 'info',
    category VARCHAR(50),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_user (user_id),
    INDEX idx_action (action),
    INDEX idx_target (target_type, target_id),
    INDEX idx_created_at (created_at),
    INDEX idx_log_level (log_level)
);

-- College management - Track different colleges/institutions
CREATE TABLE colleges (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    location VARCHAR(255),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(20),
    
    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    
    -- Statistics
    total_students INT DEFAULT 0,
    total_organizers INT DEFAULT 0,
    total_events INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_code (code),
    INDEX idx_active (is_active)
);

-- System settings - Configuration management
CREATE TABLE system_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) UNIQUE NOT NULL,
    setting_value TEXT,
    setting_type ENUM('string', 'number', 'boolean', 'json') DEFAULT 'string',
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    
    updated_by INT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_key (setting_key)
);

-- Insert default admin user (password: password123)
INSERT INTO users (email, password_hash, first_name, last_name, role, status, college_name) VALUES
('admin@hivehub.com', '$2y$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p02tr9tkzFibkk4IhDkJt1u6', 'System', 'Administrator', 'admin', 'active', 'HiveHub Control Center');

-- Insert sample colleges
INSERT INTO colleges (name, code, location, contact_email) VALUES
('ABC University', 'ABC', 'Mumbai, Maharashtra', 'admin@abc.edu'),
('XYZ College', 'XYZ', 'Delhi, Delhi', 'admin@xyz.edu'),
('PQR Institute', 'PQR', 'Bangalore, Karnataka', 'admin@pqr.edu');

-- Insert test users (password: password123)
INSERT INTO users (email, password_hash, first_name, last_name, role, status, college_name, department) VALUES
('student@hivehub.com', '$2y$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p02tr9tkzFibkk4IhDkJt1u6', 'John', 'Student', 'student', 'active', 'ABC University', 'Computer Science'),
('organizer@hivehub.com', '$2y$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p02tr9tkzFibkk4IhDkJt1u6', 'Jane', 'Organizer', 'organizer', 'active', 'XYZ College', 'Event Management'),
('organizer2@hivehub.com', '$2y$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p02tr9tkzFibkk4IhDkJt1u6', 'Mike', 'Organizer', 'organizer', 'pending', 'PQR Institute', 'Cultural Committee');

-- Insert default system settings
INSERT INTO system_settings (setting_key, setting_value, setting_type, description, is_public) VALUES
('system_name', 'HiveHub Control System', 'string', 'System display name', true),
('max_events_per_organizer', '10', 'number', 'Maximum events an organizer can create', false),
('auto_approve_events', 'false', 'boolean', 'Automatically approve events', false),
('registration_buffer_hours', '24', 'number', 'Hours before event when registration closes', true);

-- Test password for all users: password123

-- Insert sample events with fees for testing
INSERT INTO events (title, description, organizer_id, category, event_type, location, fee, event_date, status, created_at) VALUES
('Tech Conference 2026', 'Annual technology conference featuring latest trends in AI and Web Development', 2, 'technical', 'seminar', 'Main Auditorium', 75.00, '2026-03-15 10:00:00', 'approved', NOW()),
('Cultural Fest 2026', 'Celebrate diversity with music, dance, and art performances', 2, 'cultural', 'fest', 'Campus Ground', 50.00, '2026-02-20 18:00:00', 'approved', NOW()),
('Web Development Workshop', 'Hands-on workshop covering React, Node.js, and modern web technologies', 2, 'technical', 'workshop', 'Computer Lab 1', 100.00, '2026-02-10 14:00:00', 'approved', NOW()),
('Sports Championship', 'Inter-college sports competition with multiple events', 2, 'sports', 'competition', 'Sports Complex', 25.00, '2026-04-05 09:00:00', 'pending', NOW()),
('Free Coding Bootcamp', 'Introduction to programming - completely free for students', 2, 'technical', 'workshop', 'Computer Lab 2', 0.00, '2026-01-30 10:00:00', 'approved', NOW());