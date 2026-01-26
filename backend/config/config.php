<?php
// HiveHub Central Control System Configuration

require_once __DIR__ . '/../utils/Env.php';
Env::load();

// System Configuration
define('SYSTEM_NAME', Env::get('SYSTEM_NAME', 'HiveHub Control System'));
define('API_VERSION', '1.0.0');
define('BASE_URL', Env::get('BASE_URL', 'http://localhost/hivehub-backend'));

// Security Configuration
define('JWT_SECRET', Env::get('JWT_SECRET', 'hivehub_control_secret_key_2024'));
define('SESSION_TIMEOUT', 3600); // 1 hour
define('MAX_LOGIN_ATTEMPTS', 5);
define('LOCKOUT_TIME', 900); // 15 minutes

// User Roles & Permissions
define('ROLE_STUDENT', 'student');
define('ROLE_ORGANIZER', 'organizer');
define('ROLE_ADMIN', 'admin');

// Account Status
define('STATUS_ACTIVE', 'active');
define('STATUS_PENDING', 'pending');
define('STATUS_SUSPENDED', 'suspended');
define('STATUS_BLOCKED', 'blocked');

// Event Status
define('EVENT_DRAFT', 'draft');
define('EVENT_PENDING', 'pending');
define('EVENT_APPROVED', 'approved');
define('EVENT_REJECTED', 'rejected');
define('EVENT_CANCELLED', 'cancelled');
define('EVENT_COMPLETED', 'completed');

// System Settings
define('ORGANIZER_APPROVAL_REQUIRED', true);
define('EVENT_APPROVAL_REQUIRED', true);
define('AUTO_CLEANUP_LOGS', true);
define('LOG_RETENTION_DAYS', 90);

// CORS and Headers for Mobile App Integration
if (!headers_sent()) {
    header('Access-Control-Allow-Origin: *');
    header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
    header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, X-API-Key');
    header('Content-Type: application/json; charset=utf-8');
}

// Handle preflight requests
if ($_SERVER['REQUEST_METHOD'] == 'OPTIONS') {
    http_response_code(200);
    exit(0);
}

// Error reporting for development
error_reporting(E_ALL);
ini_set('display_errors', 0); // Don't display errors to users
ini_set('log_errors', 1);
ini_set('error_log', __DIR__ . '/../logs/error.log');

// Timezone
date_default_timezone_set('Asia/Kolkata');
?>