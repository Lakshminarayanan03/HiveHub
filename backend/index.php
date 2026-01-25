<?php
// HiveHub Control System - Simple API Gateway
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] == 'OPTIONS') {
    http_response_code(200);
    exit(0);
}

$response = [
    'success' => true,
    'message' => 'HiveHub Control System is operational',
    'data' => [
        'system' => [
            'name' => 'HiveHub Control System',
            'version' => '1.0.0',
            'status' => 'operational',
            'server' => 'XAMPP',
            'current_time' => date('Y-m-d H:i:s')
        ],
        'endpoints' => [
            'POST /auth/login.php' => 'User login',
            'POST /auth/signup.php' => 'User registration'
        ],
        'test_accounts' => [
            [
                'email' => 'student@hivehub.com',
                'password' => 'password123',
                'role' => 'student'
            ],
            [
                'email' => 'organizer@hivehub.com', 
                'password' => 'password123',
                'role' => 'organizer'
            ],
            [
                'email' => 'admin@hivehub.com',
                'password' => 'password123', 
                'role' => 'admin'
            ]
        ]
    ],
    'timestamp' => date('Y-m-d H:i:s')
];

echo json_encode($response, JSON_PRETTY_PRINT);
?>
?>