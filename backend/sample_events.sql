-- Sample Events for Student Dashboard Testing
-- First check your user IDs by running: SELECT id, email, role FROM users;
-- Then replace 'X' below with an actual user ID from your database

-- Simple approach: Use any existing user ID
INSERT INTO events (title, description, organizer_id, category, event_type, location, event_date, registration_deadline, max_participants, status, created_at) VALUES

-- Replace the organizer_id values below with actual user IDs from your database
('Tech Fest 2026', 'Annual technology festival with workshops and competitions', 1, 'Technology', 'fest', 'Main Auditorium, ABC University', '2026-02-15 10:00:00', '2026-02-10 23:59:59', 500, 'approved', NOW()),

('Cultural Night', 'Evening of music, dance and cultural performances', 1, 'Cultural', 'cultural', 'Open Ground, XYZ College', '2026-02-20 18:00:00', '2026-02-18 23:59:59', 300, 'approved', NOW()),

('AI Workshop', 'Hands-on workshop on Artificial Intelligence and Machine Learning', 1, 'Technology', 'workshop', 'Computer Lab, ABC University', '2026-02-25 14:00:00', '2026-02-23 23:59:59', 50, 'approved', NOW()),

('Sports Day', 'Inter-college sports competition', 1, 'Sports', 'sports', 'Sports Complex, PQR Institute', '2026-03-01 09:00:00', '2026-02-28 23:59:59', 200, 'approved', NOW()),

('Startup Pitch Competition', 'Students present their startup ideas to industry experts', 1, 'Business', 'competition', 'Conference Hall, XYZ College', '2026-03-05 15:00:00', '2026-03-03 23:59:59', 100, 'approved', NOW());