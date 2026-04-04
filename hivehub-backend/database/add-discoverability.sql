-- Add discoverability setting to users table
USE hivehub_control;

ALTER TABLE users 
ADD COLUMN discoverability ENUM('all', 'connections', 'no_one') DEFAULT 'all' AFTER profile_picture;

-- Update existing users to default 'all'
UPDATE users SET discoverability = 'all' WHERE discoverability IS NULL;

SELECT 'Discoverability column added successfully' as status;
