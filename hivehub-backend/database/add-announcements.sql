-- Add announcements table to hivehub_control database
USE hivehub_control;

-- Announcements table for organizers to send messages to event participants
CREATE TABLE IF NOT EXISTS announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    organizer_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    
    -- Targeting
    target_audience ENUM('all', 'registered', 'waitlisted') DEFAULT 'registered',
    
    -- Priority and visibility
    priority ENUM('low', 'normal', 'high', 'urgent') DEFAULT 'normal',
    is_active BOOLEAN DEFAULT TRUE,
    
    -- Tracking
    total_recipients INT DEFAULT 0,
    read_count INT DEFAULT 0,
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    scheduled_at TIMESTAMP NULL,
    sent_at TIMESTAMP NULL,
    
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_event (event_id),
    INDEX idx_organizer (organizer_id),
    INDEX idx_created (created_at),
    INDEX idx_active (is_active)
);

-- Announcement reads tracking (who has read which announcement)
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
INSERT INTO announcements (event_id, organizer_id, title, message, target_audience, priority, total_recipients, sent_at) 
SELECT 
    e.id,
    e.organizer_id,
    'Welcome to the Event!',
    'Thank you for registering. We are excited to have you join us. Please arrive 15 minutes early for check-in.',
    'registered',
    'normal',
    (SELECT COUNT(*) FROM event_registrations WHERE event_id = e.id AND status = 'registered'),
    NOW()
FROM events e
WHERE e.status = 'approved'
LIMIT 1;

-- Show results
SELECT 'Announcements table created successfully' as status;
SELECT COUNT(*) as total_announcements FROM announcements;
