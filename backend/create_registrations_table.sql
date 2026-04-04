-- Create event_registrations table for HiveHub
-- Run this in phpMyAdmin to add the missing table

CREATE TABLE IF NOT EXISTS event_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    user_id INT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('registered', 'cancelled', 'attended', 'no_show') NOT NULL DEFAULT 'registered',
    notes TEXT,
    special_requirements TEXT,
    checked_in_at TIMESTAMP NULL,
    checked_in_by INT NULL,
    
    -- Prevent duplicate registrations
    UNIQUE KEY unique_registration (event_id, user_id),
    
    -- Foreign keys
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (checked_in_by) REFERENCES users(id) ON DELETE SET NULL,
    
    -- Indexes for performance
    INDEX idx_event (event_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_registration_date (registration_date)
);