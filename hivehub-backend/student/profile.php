<?php
// HiveHub Control System - Student Profile
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET and PUT requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['GET', 'PUT'])) {
    Response::error('Only GET and PUT methods allowed', 405);
}

try {
    // Get and validate authorization header
    $headers = getallheaders();
    $token = null;
    
    if (isset($headers['Authorization'])) {
        $authHeader = $headers['Authorization'];
        if (preg_match('/Bearer\s+(.*)$/i', $authHeader, $matches)) {
            $token = $matches[1];
        }
    }
    
    if (!$token) {
        Response::error('Authorization token required', 401);
    }
    
    // Decode token to get user info
    $tokenData = base64_decode($token);
    $tokenParts = explode(':', $tokenData);
    
    if (count($tokenParts) < 3) {
        Response::error('Invalid token format', 401);
    }
    
    $userId = $tokenParts[0];
    $userRole = $tokenParts[2];
    
    // Check if user is student
    if ($userRole !== 'student') {
        Response::error('Access denied. Students only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // GET USER PROFILE
        
        // Verify user exists and is active student
        $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
        $stmt->execute([$userId]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$user) {
            Response::error('User not found or inactive', 401);
        }
        
        // Fetch user details from users table
        $stmt = $db->prepare("
            SELECT 
                first_name,
                last_name,
                CONCAT(first_name, ' ', last_name) as name,
                email,
                college_name as college,
                department,
                phone,
                year_of_study,
                profile_picture,
                discoverability,
                role
            FROM users 
            WHERE id = ?
        ");
        $stmt->execute([$userId]);
        $userDetails = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$userDetails) {
            Response::error('User details not found', 404);
        }
        
        // Count total registered events for the student
        $stmt = $db->prepare("
            SELECT COUNT(*) as total_events_registered
            FROM event_registrations 
            WHERE user_id = ? AND status = 'registered'
        ");
        $stmt->execute([$userId]);
        $eventCount = $stmt->fetch(PDO::FETCH_ASSOC);
        
        // Prepare response data
        $profileData = [
            'name' => $userDetails['name'],
            'first_name' => $userDetails['first_name'],
            'last_name' => $userDetails['last_name'],
            'email' => $userDetails['email'],
            'college' => $userDetails['college'],
            'department' => $userDetails['department'],
            'phone' => $userDetails['phone'],
            'year_of_study' => $userDetails['year_of_study'] ? (int)$userDetails['year_of_study'] : null,
            'profile_picture' => $userDetails['profile_picture'],
            'discoverability' => $userDetails['discoverability'] ?? 'all',
            'role' => $userDetails['role'],
            'total_events_registered' => (int)$eventCount['total_events_registered']
        ];
        
        Response::success($profileData, 'Profile retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // UPDATE USER PROFILE
        
        // Verify user exists and is active student
        $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
        $stmt->execute([$userId]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$user) {
            Response::error('User not found or inactive', 401);
        }
        
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input) {
            Response::error('Invalid JSON input', 400);
        }
        
        // Validate required fields
        $requiredFields = ['first_name', 'last_name'];
        $errors = [];
        
        foreach ($requiredFields as $field) {
            if (!isset($input[$field]) || empty(trim($input[$field]))) {
                $errors[$field] = ucfirst(str_replace('_', ' ', $field)) . ' is required';
            }
        }
        
        // Validate phone if provided
        if (isset($input['phone']) && !empty($input['phone'])) {
            if (!preg_match('/^[0-9+\-\s()]{10,15}$/', $input['phone'])) {
                $errors['phone'] = 'Invalid phone number format';
            }
        }
        
        if (!empty($errors)) {
            Response::error('Validation failed', 422, $errors);
        }
        
        // Prepare update data
        $updateFields = [];
        $updateParams = [];
        
        $allowedFields = ['first_name', 'last_name', 'phone', 'college_name', 'department', 'year_of_study', 'profile_picture', 'discoverability'];
        
        foreach ($allowedFields as $field) {
            if (isset($input[$field])) {
                // Validate discoverability value
                if ($field === 'discoverability') {
                    $validOptions = ['all', 'connections', 'no_one'];
                    if (!in_array($input[$field], $validOptions)) {
                        Response::error('Invalid discoverability option. Must be: all, connections, or no_one', 400);
                    }
                }
                
                $updateFields[] = "$field = ?";
                $updateParams[] = $input[$field];
            }
        }
        
        if (empty($updateFields)) {
            Response::error('No valid fields to update', 400);
        }
        
        // Add updated_at timestamp
        $updateFields[] = "updated_at = NOW()";
        $updateParams[] = $userId;
        
        // Update user profile
        $updateQuery = "UPDATE users SET " . implode(', ', $updateFields) . " WHERE id = ?";
        $stmt = $db->prepare($updateQuery);
        
        if ($stmt->execute($updateParams)) {
            // Get updated user data
            $stmt = $db->prepare("
                SELECT 
                    CONCAT(first_name, ' ', last_name) as name,
                    email,
                    college_name as college,
                    role,
                    updated_at
                FROM users 
                WHERE id = ?
            ");
            $stmt->execute([$userId]);
            $updatedUser = $stmt->fetch(PDO::FETCH_ASSOC);
            
            $responseData = [
                'name' => $updatedUser['name'],
                'email' => $updatedUser['email'],
                'college' => $updatedUser['college'],
                'role' => $updatedUser['role'],
                'last_updated' => date('M d, Y h:i A', strtotime($updatedUser['updated_at']))
            ];
            
            Response::success($responseData, 'Profile updated successfully');
        } else {
            Response::error('Failed to update profile', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}