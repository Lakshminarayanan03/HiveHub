<?php
// HiveHub Control System - Organizer Profile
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
    
    // Check if user is organizer
    if ($userRole !== 'organizer') {
        Response::error('Access denied. Organizers only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // GET PROFILE
        
        $stmt = $db->prepare("
            SELECT 
                id,
                email,
                first_name,
                last_name,
                role,
                status,
                phone,
                college_name,
                department,
                profile_picture,
                created_at,
                last_login,
                login_count
            FROM users 
            WHERE id = ? AND role = 'organizer'
        ");
        
        $stmt->execute([$userId]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$user) {
            Response::error('User not found', 404);
        }
        
        // Get organizer statistics
        $statsStmt = $db->prepare("
            SELECT 
                COUNT(*) as total_events,
                SUM(CASE WHEN status = 'approved' THEN 1 ELSE 0 END) as approved_events,
                SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_events
            FROM events 
            WHERE organizer_id = ?
        ");
        $statsStmt->execute([$userId]);
        $stats = $statsStmt->fetch(PDO::FETCH_ASSOC);
        
        // Get total registrations across all events
        $regStmt = $db->prepare("
            SELECT COUNT(*) as total_registrations
            FROM event_registrations er
            JOIN events e ON er.event_id = e.id
            WHERE e.organizer_id = ? AND er.status = 'registered'
        ");
        $regStmt->execute([$userId]);
        $regCount = $regStmt->fetch(PDO::FETCH_ASSOC);
        
        $responseData = [
            'user_id' => (int)$user['id'],
            'email' => $user['email'],
            'first_name' => $user['first_name'],
            'last_name' => $user['last_name'],
            'full_name' => $user['first_name'] . ' ' . $user['last_name'],
            'role' => $user['role'],
            'status' => $user['status'],
            'phone' => $user['phone'],
            'college_name' => $user['college_name'],
            'department' => $user['department'],
            'profile_picture' => $user['profile_picture'],
            'created_at' => $user['created_at'],
            'last_login' => $user['last_login'],
            'login_count' => (int)$user['login_count'],
            'statistics' => [
                'total_events' => (int)$stats['total_events'],
                'approved_events' => (int)$stats['approved_events'],
                'pending_events' => (int)$stats['pending_events'],
                'total_registrations' => (int)$regCount['total_registrations']
            ]
        ];
        
        Response::success($responseData, 'Profile retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // UPDATE PROFILE
        
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input) {
            Response::error('Invalid JSON input', 400);
        }
        
        // Build update query
        $updateFields = [];
        $updateParams = [];
        
        if (isset($input['first_name'])) {
            $updateFields[] = "first_name = ?";
            $updateParams[] = trim($input['first_name']);
        }
        
        if (isset($input['last_name'])) {
            $updateFields[] = "last_name = ?";
            $updateParams[] = trim($input['last_name']);
        }
        
        if (isset($input['phone'])) {
            $updateFields[] = "phone = ?";
            $updateParams[] = trim($input['phone']);
        }
        
        if (isset($input['college_name'])) {
            $updateFields[] = "college_name = ?";
            $updateParams[] = trim($input['college_name']);
        }
        
        if (isset($input['department'])) {
            $updateFields[] = "department = ?";
            $updateParams[] = trim($input['department']);
        }
        
        if (isset($input['profile_picture'])) {
            $updateFields[] = "profile_picture = ?";
            $updateParams[] = trim($input['profile_picture']);
        }
        
        if (empty($updateFields)) {
            Response::error('No fields to update', 400);
        }
        
        $updateFields[] = "updated_at = NOW()";
        $updateParams[] = $userId;
        
        $updateQuery = "UPDATE users SET " . implode(', ', $updateFields) . " WHERE id = ?";
        $stmt = $db->prepare($updateQuery);
        
        if ($stmt->execute($updateParams)) {
            // Get updated profile
            $stmt = $db->prepare("SELECT * FROM users WHERE id = ?");
            $stmt->execute([$userId]);
            $updatedUser = $stmt->fetch(PDO::FETCH_ASSOC);
            
            $responseData = [
                'user_id' => (int)$updatedUser['id'],
                'email' => $updatedUser['email'],
                'first_name' => $updatedUser['first_name'],
                'last_name' => $updatedUser['last_name'],
                'full_name' => $updatedUser['first_name'] . ' ' . $updatedUser['last_name'],
                'phone' => $updatedUser['phone'],
                'college_name' => $updatedUser['college_name'],
                'department' => $updatedUser['department'],
                'profile_picture' => $updatedUser['profile_picture'],
                'updated_at' => $updatedUser['updated_at']
            ];
            
            Response::success($responseData, 'Profile updated successfully');
        } else {
            Response::error('Failed to update profile', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
