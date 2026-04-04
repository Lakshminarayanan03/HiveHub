-- Announcements Table for HiveHub
-- Allows organizers to post announcements for their events

USE hivehub_control;

CREATE TABLE IF NOT EXISTS announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    organizer_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    announcement_type ENUM('general', 'update', 'reminder', 'cancellation', 'important') DEFAULT 'general',
    priority ENUM('low', 'normal', 'high', 'urgent') DEFAULT 'normal',
    
    -- Visibility control
    is_active BOOLEAN DEFAULT TRUE,
    is_pinned BOOLEAN DEFAULT FALSE,
    
    -- Scheduling
    scheduled_at TIMESTAMP NULL,
    published_at TIMESTAMP NULL,
    
    -- Tracking
    views_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_event (event_id),
    INDEX idx_organizer (organizer_id),
    INDEX idx_active (is_active),
    INDEX idx_created (created_at)
);

-- Announcement reads tracking (optional - to track which users have seen announcements)
CREATE TABLE IF NOT EXISTS announcement_reads (
    id INT AUTO_INCREMENT PRIMARY KEY,
    announcement_id INT NOT NULL,
    user_id INT NOT NULL,
    read_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE KEY unique_read (announcement_id, user_id),
    FOREIGN KEY (announcement_id) REFERENCES announcements(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_announcement (announcement_id),
    INDEX idx_user (user_id)
);

-- Insert sample announcements for testing
INSERT INTO announcements (event_id, organizer_id, title, message, announcement_type, priority, is_active, published_at) VALUES
(1, 2, 'Event Venue Changed', 'The venue for Tech Conference 2026 has been changed to Auditorium B. Please note the new location.', 'update', 'high', TRUE, NOW()),
(1, 2, 'Registration Deadline Extended', 'Good news! We have extended the registration deadline by one week. Register now!', 'general', 'normal', TRUE, NOW()),
(2, 2, 'Important: Bring Your ID', 'All participants must bring a valid ID card for entry. No exceptions.', 'important', 'urgent', TRUE, NOW());
