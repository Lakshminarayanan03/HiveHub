<?php
// HiveHub Control System - User Registration
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';
require_once '../utils/Security.php';

// Only allow POST requests
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    Response::error('Only POST method allowed', 405);
}

try {
    // Get and validate input
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input) {
        Response::error('Invalid JSON input');
    }
    
    // Validate required fields
    $required_fields = ['email', 'password', 'first_name', 'last_name', 'role', 'college_name'];
    $errors = [];
    
    foreach ($required_fields as $field) {
        if (empty($input[$field])) {
            $errors[$field] = ucfirst(str_replace('_', ' ', $field)) . ' is required';
        }
    }
    
    if (!empty($errors)) {
        Response::validationError($errors);
    }
    
    // Sanitize input
    $email = Security::sanitizeInput($input['email']);
    $password = $input['password'];
    $first_name = Security::sanitizeInput($input['first_name']);
    $last_name = Security::sanitizeInput($input['last_name']);
    $role = $input['role'];
    $college_name = Security::sanitizeInput($input['college_name']);
    $department = Security::sanitizeInput($input['department'] ?? '');
    $year_of_study = isset($input['year_of_study']) ? (int)$input['year_of_study'] : null;
    $phone = Security::sanitizeInput($input['phone'] ?? '');
    
    // Validate email format
    if (!Security::validateEmail($email)) {
        Response::validationError(['email' => 'Invalid email format']);
    }
    
    // Validate password strength
    if (!Security::validatePassword($password)) {
        Response::validationError(['password' => 'Password must be at least 6 characters with letters and numbers']);
    }
    
    // Validate role
    $valid_roles = [ROLE_STUDENT, ROLE_ORGANIZER, ROLE_ADMIN];
    if (!in_array($role, $valid_roles)) {
        Response::validationError(['role' => 'Invalid role. Must be: student, organizer, or admin']);
    }
    
    // Validate year of study for students
    if ($role === ROLE_STUDENT && $year_of_study && ($year_of_study < 1 || $year_of_study > 6)) {
        Response::validationError(['year_of_study' => 'Year of study must be between 1 and 6']);
    }
    
    // Database connection
    $db = getDB();
    
    // Check if email already exists
    $stmt = $db->prepare("SELECT id FROM users WHERE email = ?");
    $stmt->execute([$email]);
    
    if ($stmt->fetch()) {
        Response::error('Email already registered. Please use a different email or try logging in.', 409);
    }
    
    // Check if college exists, if not create it
    $stmt = $db->prepare("SELECT id FROM colleges WHERE name = ?");
    $stmt->execute([$college_name]);
    $college = $stmt->fetch();
    
    if (!$college) {
        // Create new college entry
        $college_code = strtoupper(substr(preg_replace('/[^A-Za-z]/', '', $college_name), 0, 3));
        $stmt = $db->prepare("INSERT INTO colleges (name, code, is_active) VALUES (?, ?, 1)");
        $stmt->execute([$college_name, $college_code]);
    }
    
    // Hash password
    $hashed_password = Security::hashPassword($password);
    
    // Determine account status based on role
    $status = STATUS_ACTIVE;
    if ($role === ROLE_ORGANIZER && ORGANIZER_APPROVAL_REQUIRED) {
        $status = STATUS_PENDING;
    }
    
    // Insert new user
    $stmt = $db->prepare("
        INSERT INTO users (
            email, password_hash, first_name, last_name, role, status, 
            college_name, department, year_of_study, phone
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    ");
    
    $stmt->execute([
        $email, $hashed_password, $first_name, $last_name, $role, $status,
        $college_name, $department, $year_of_study, $phone
    ]);
    
    $user_id = $db->lastInsertId();
    
    // Log registration activity
    Security::logActivity($user_id, 'user_registration', [
        'role' => $role,
        'status' => $status,
        'college' => $college_name,
        'ip' => $_SERVER['REMOTE_ADDR'] ?? 'unknown'
    ]);
    
    // Update college statistics
    $stat_field = $role === ROLE_STUDENT ? 'total_students' : 'total_organizers';
    $stmt = $db->prepare("UPDATE colleges SET {$stat_field} = {$stat_field} + 1 WHERE name = ?");
    $stmt->execute([$college_name]);
    
    // Prepare response based on status
    $responseData = [
        'user' => [
            'id' => $user_id,
            'email' => $email,
            'first_name' => $first_name,
            'last_name' => $last_name,
            'full_name' => $first_name . ' ' . $last_name,
            'role' => $role,
            'status' => $status,
            'college_name' => $college_name,
            'department' => $department,
            'year_of_study' => $year_of_study,
            'phone' => $phone
        ],
        'account_status' => [
            'is_active' => $status === STATUS_ACTIVE,
            'requires_approval' => $status === STATUS_PENDING,
            'can_login' => $status === STATUS_ACTIVE
        ],
        'next_steps' => getRegistrationNextSteps($role, $status),
        'system_info' => [
            'role_description' => getRoleDescription($role),
            'features_available' => getAvailableFeatures($role, $status)
        ]
    ];
    
    // Add navigation and permissions if account is active
    if ($status === STATUS_ACTIVE) {
        $responseData['system_info']['navigation_menu'] = getRoleNavigation($role);
        $responseData['system_info']['permissions'] = getRolePermissions($role);
    }
    
    $message = getRegistrationMessage($role, $status);
    $code = $status === STATUS_ACTIVE ? 201 : 202; // 202 for pending approval
    
    Response::success($responseData, $message, $code);
    
} catch (Exception $e) {
    error_log('Registration Error: ' . $e->getMessage());
    Response::serverError('Registration failed. Please try again.');
}

// Helper functions
function getRegistrationMessage($role, $status) {
    if ($status === STATUS_PENDING) {
        return "Registration successful! Your {$role} account is pending admin approval. You'll receive an email once approved.";
    }
    
    $roleMessages = [
        ROLE_STUDENT => 'Welcome to HiveHub! Your student account is ready. You can now browse and register for events.',
        ROLE_ORGANIZER => 'Welcome to HiveHub! Your organizer account is active. You can now create and manage events.',
        ROLE_ADMIN => 'Admin account created successfully. You have full system access.'
    ];
    
    return $roleMessages[$role] ?? 'Registration successful!';
}

function getRegistrationNextSteps($role, $status) {
    if ($status === STATUS_PENDING) {
        return [
            'primary_action' => 'wait_for_approval',
            'message' => 'Your organizer account is under review by our admin team.',
            'estimated_time' => '24-48 hours',
            'what_happens_next' => [
                'Admin will review your organizer application',
                'You will receive an email notification once approved',
                'After approval, you can login and start creating events'
            ],
            'contact_support' => 'admin@hivehub.com'
        ];
    }
    
    $nextSteps = [
        ROLE_STUDENT => [
            'primary_action' => 'login_and_explore',
            'message' => 'Your account is ready! Start exploring events at your college.',
            'suggested_actions' => [
                'Complete your profile information',
                'Browse upcoming events in your area',
                'Register for events that interest you',
                'Set up event notifications'
            ]
        ],
        ROLE_ORGANIZER => [
            'primary_action' => 'create_first_event',
            'message' => 'Ready to organize your first event!',
            'suggested_actions' => [
                'Complete your organizer profile',
                'Create your first event',
                'Learn about event promotion tools',
                'Set up registration management'
            ]
        ],
        ROLE_ADMIN => [
            'primary_action' => 'access_admin_panel',
            'message' => 'Admin access granted. Review system status.',
            'suggested_actions' => [
                'Review pending organizer approvals',
                'Check system analytics',
                'Configure system settings',
                'Review recent activity logs'
            ]
        ]
    ];
    
    return $nextSteps[$role] ?? [];
}

function getRoleDescription($role) {
    $descriptions = [
        ROLE_STUDENT => 'Students can discover, register for, and attend events across their college and other participating institutions.',
        ROLE_ORGANIZER => 'Organizers can create, manage, and promote events. They have tools to handle registrations, track attendance, and analyze event performance.',
        ROLE_ADMIN => 'Administrators have full system access to manage users, approve events, monitor system activity, and configure platform settings.'
    ];
    
    return $descriptions[$role] ?? '';
}

function getAvailableFeatures($role, $status) {
    if ($status !== STATUS_ACTIVE) {
        return ['account_pending' => 'Most features will be available after account approval'];
    }
    
    $features = [
        ROLE_STUDENT => [
            'Event Discovery' => 'Browse events across all participating colleges',
            'Easy Registration' => 'One-click registration for events',
            'Personal Dashboard' => 'Track your registrations and upcoming events',
            'Notifications' => 'Get reminders about events you\'re registered for',
            'QR Check-in' => 'Quick check-in at events using QR codes'
        ],
        ROLE_ORGANIZER => [
            'Event Creation' => 'Create and customize events with detailed information',
            'Registration Management' => 'Handle attendee registrations and waiting lists',
            'Analytics Dashboard' => 'Track event performance and attendance',
            'Communication Tools' => 'Send updates and notifications to attendees',
            'Check-in System' => 'Manage event check-ins and attendance tracking',
            'Data Export' => 'Export attendee data for external use'
        ],
        ROLE_ADMIN => [
            'User Management' => 'Manage all users across the platform',
            'Event Oversight' => 'Review and approve events before publication',
            'System Analytics' => 'Comprehensive platform usage statistics',
            'College Management' => 'Manage participating colleges and institutions',
            'Audit Logs' => 'Complete activity tracking and security monitoring',
            'System Configuration' => 'Configure platform settings and policies'
        ]
    ];
    
    return $features[$role] ?? [];
}

// Include the same helper functions from login.php for consistency
function getRoleNavigation($role) {
    $navigation = [
        ROLE_STUDENT => [
            'dashboard' => '/student/dashboard',
            'browse_events' => '/student/events',
            'my_registrations' => '/student/registrations',
            'profile' => '/student/profile',
            'notifications' => '/student/notifications'
        ],
        ROLE_ORGANIZER => [
            'dashboard' => '/organizer/dashboard',
            'my_events' => '/organizer/events',
            'create_event' => '/organizer/create-event',
            'registrations' => '/organizer/registrations',
            'analytics' => '/organizer/analytics',
            'profile' => '/organizer/profile',
            'notifications' => '/organizer/notifications'
        ],
        ROLE_ADMIN => [
            'dashboard' => '/admin/dashboard',
            'user_management' => '/admin/users',
            'event_management' => '/admin/events',
            'pending_approvals' => '/admin/approvals',
            'college_management' => '/admin/colleges',
            'system_analytics' => '/admin/analytics',
            'audit_logs' => '/admin/logs',
            'system_settings' => '/admin/settings',
            'profile' => '/admin/profile'
        ]
    ];
    
    return $navigation[$role] ?? [];
}

function getRolePermissions($role) {
    $permissions = [
        ROLE_STUDENT => [
            'can_view_events' => true,
            'can_register_events' => true,
            'can_view_own_registrations' => true,
            'can_update_profile' => true,
            'can_create_events' => false,
            'can_manage_events' => false,
            'can_approve_events' => false,
            'can_manage_users' => false,
            'can_view_analytics' => false,
            'can_access_admin_panel' => false
        ],
        ROLE_ORGANIZER => [
            'can_view_events' => true,
            'can_register_events' => true,
            'can_view_own_registrations' => true,
            'can_update_profile' => true,
            'can_create_events' => true,
            'can_manage_own_events' => true,
            'can_view_event_analytics' => true,
            'can_manage_registrations' => true,
            'can_export_attendee_data' => true,
            'can_send_notifications' => true,
            'can_approve_events' => false,
            'can_manage_users' => false,
            'can_access_admin_panel' => false
        ],
        ROLE_ADMIN => [
            'can_view_events' => true,
            'can_register_events' => true,
            'can_view_own_registrations' => true,
            'can_update_profile' => true,
            'can_create_events' => true,
            'can_manage_all_events' => true,
            'can_approve_events' => true,
            'can_reject_events' => true,
            'can_manage_users' => true,
            'can_approve_organizers' => true,
            'can_suspend_users' => true,
            'can_view_system_analytics' => true,
            'can_manage_colleges' => true,
            'can_access_admin_panel' => true,
            'can_manage_system_settings' => true,
            'can_view_audit_logs' => true
        ]
    ];
    
    return $permissions[$role] ?? [];
}
?>