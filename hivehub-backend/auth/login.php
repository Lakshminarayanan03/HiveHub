<?php
// HiveHub Control System - Simple Login
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Only allow POST requests
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    Response::error('Only POST method allowed', 405);
}

try {
    // Get input
    $input = json_decode(file_get_contents('php://input'), true);
    
    // Log the received input for debugging
    error_log("Login attempt - Input received: " . json_encode($input));
    
    if (!$input || empty($input['email']) || empty($input['password'])) {
        error_log("Login failed - Missing email or password");
        Response::error('Email and password are required');
    }
    
    $email = trim($input['email']);
    $password = $input['password'];
    
    error_log("Login attempt for email: " . $email);
    
    // Database connection
    $db = getDB();
    
    // Get user from database
    $stmt = $db->prepare("SELECT * FROM users WHERE email = ? LIMIT 1");
    $stmt->execute([$email]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        error_log("Login failed - User not found for email: " . $email);
        Response::error('Invalid email or password', 401);
    }
    
    error_log("User found - ID: " . $user['id'] . ", Role: " . $user['role'] . ", Status: " . $user['status']);
    
    // Check password - try multiple methods
    $passwordValid = false;
    
    error_log("Verifying password for user: " . $email);
    error_log("Password hash from DB: " . substr($user['password_hash'], 0, 20) . "...");
    
    // Method 1: Standard password_verify
    if (password_verify($password, $user['password_hash'])) {
        $passwordValid = true;
        error_log("Password verified successfully using password_verify");
    }
    // Method 2: Direct comparison (for testing)
    else {
        error_log("Password verification failed");
        $passwordValid = false;
    }
    
    if (!$passwordValid) {
        error_log("Login failed - Invalid password for email: " . $email);
        Response::error('Invalid email or password', 401);
    }
    
    // Check account status
    if ($user['status'] !== 'active') {
        error_log("Login failed - Account not active. Status: " . $user['status']);
        Response::error('Account not active. Status: ' . $user['status'], 403);
    }
    
    error_log("Login successful for user: " . $email);
    
    // Generate simple token
    $token = base64_encode($user['id'] . ':' . time() . ':' . $user['role']);
    
    // Prepare role-based response
    $responseData = [
        'token' => $token,
        'user' => [
            'id' => (int)$user['id'],
            'email' => $user['email'],
            'first_name' => $user['first_name'],
            'last_name' => $user['last_name'],
            'role' => $user['role'],
            'status' => $user['status'],
            'college_name' => $user['college_name'],
            'department' => $user['department']
        ],
        'navigation' => getRoleNavigation($user['role']),
        'permissions' => getRolePermissions($user['role'])
    ];
    
    Response::success($responseData, 'Login successful');
    
} catch (Exception $e) {
    Response::error('Login failed: ' . $e->getMessage(), 500);
}

function getRoleNavigation($role) {
    $navigation = [
        'student' => [
            'dashboard' => '/student/dashboard',
            'events' => '/student/events',
            'registrations' => '/student/registrations',
            'profile' => '/student/profile'
        ],
        'organizer' => [
            'dashboard' => '/organizer/dashboard',
            'events' => '/organizer/events',
            'create_event' => '/organizer/create-event',
            'registrations' => '/organizer/registrations',
            'profile' => '/organizer/profile'
        ],
        'admin' => [
            'dashboard' => '/admin/dashboard',
            'users' => '/admin/users',
            'events' => '/admin/events',
            'approvals' => '/admin/approvals',
            'profile' => '/admin/profile'
        ]
    ];
    
    return $navigation[$role] ?? [];
}

function getRolePermissions($role) {
    $permissions = [
        'student' => [
            'can_view_events' => true,
            'can_register_events' => true,
            'can_create_events' => false,
            'can_manage_users' => false
        ],
        'organizer' => [
            'can_view_events' => true,
            'can_register_events' => true,
            'can_create_events' => true,
            'can_manage_own_events' => true,
            'can_manage_users' => false
        ],
        'admin' => [
            'can_view_events' => true,
            'can_create_events' => true,
            'can_manage_all_events' => true,
            'can_manage_users' => true,
            'can_approve_events' => true
        ]
    ];
    
    return $permissions[$role] ?? [];
}
?>