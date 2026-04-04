<?php
// HiveHub Control System - Admin User Management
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
    
    // Check if user is admin
    if ($userRole !== 'admin') {
        Response::error('Access denied. Admins only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active admin
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'admin' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Handle different HTTP methods
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // FETCH ALL USERS WITH OPTIONAL ROLE FILTER
        
        // Get filter parameters
        $roleFilter = $_GET['role'] ?? null;
        $statusFilter = $_GET['status'] ?? null;
        
        // Build query conditions
        $whereConditions = [];
        $params = [];
        
        // Filter by role if specified
        if ($roleFilter && in_array($roleFilter, ['student', 'organizer', 'admin'])) {
            $whereConditions[] = "role = ?";
            $params[] = $roleFilter;
        }
        
        // Filter by status if specified
        if ($statusFilter && in_array($statusFilter, ['active', 'pending', 'suspended', 'blocked'])) {
            $whereConditions[] = "status = ?";
            $params[] = $statusFilter;
        }
        
        $whereClause = !empty($whereConditions) ? 'WHERE ' . implode(' AND ', $whereConditions) : '';
        
        // Fetch users
        $query = "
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
                year_of_study,
                last_login,
                login_count,
                created_at,
                updated_at
            FROM users 
            $whereClause
            ORDER BY created_at DESC
        ";
        
        $stmt = $db->prepare($query);
        $stmt->execute($params);
        $users = $stmt->fetchAll(PDO::FETCH_ASSOC);
        
        // Format users data
        $formattedUsers = [];
        foreach ($users as $user) {
            // Get user statistics based on role
            $statistics = [];
            
            if ($user['role'] === 'student') {
                // Count registrations for students
                $statStmt = $db->prepare("SELECT COUNT(*) as count FROM event_registrations WHERE user_id = ? AND status = 'registered'");
                $statStmt->execute([$user['id']]);
                $statistics['total_registrations'] = (int)$statStmt->fetch(PDO::FETCH_ASSOC)['count'];
            } elseif ($user['role'] === 'organizer') {
                // Count events for organizers
                $statStmt = $db->prepare("SELECT COUNT(*) as count FROM events WHERE organizer_id = ?");
                $statStmt->execute([$user['id']]);
                $statistics['total_events'] = (int)$statStmt->fetch(PDO::FETCH_ASSOC)['count'];
                
                // Count approved events
                $statStmt = $db->prepare("SELECT COUNT(*) as count FROM events WHERE organizer_id = ? AND status = 'approved'");
                $statStmt->execute([$user['id']]);
                $statistics['approved_events'] = (int)$statStmt->fetch(PDO::FETCH_ASSOC)['count'];
            }
            
            $formattedUsers[] = [
                'id' => (int)$user['id'],
                'email' => $user['email'],
                'name' => $user['first_name'] . ' ' . $user['last_name'],
                'first_name' => $user['first_name'],
                'last_name' => $user['last_name'],
                'role' => $user['role'],
                'status' => $user['status'],
                'phone' => $user['phone'],
                'college_name' => $user['college_name'],
                'department' => $user['department'],
                'year_of_study' => $user['year_of_study'] ? (int)$user['year_of_study'] : null,
                'last_login' => $user['last_login'],
                'login_count' => (int)$user['login_count'],
                'statistics' => $statistics,
                'created_at' => $user['created_at'],
                'updated_at' => $user['updated_at'],
                'account_age_days' => floor((time() - strtotime($user['created_at'])) / 86400)
            ];
        }
        
        // Get summary statistics
        $totalUsers = count($formattedUsers);
        $activeUsers = count(array_filter($formattedUsers, function($u) { return $u['status'] === 'active'; }));
        $blockedUsers = count(array_filter($formattedUsers, function($u) { return in_array($u['status'], ['suspended', 'blocked']); }));
        $pendingUsers = count(array_filter($formattedUsers, function($u) { return $u['status'] === 'pending'; }));
        
        // Role breakdown
        $roleBreakdown = [
            'students' => count(array_filter($formattedUsers, function($u) { return $u['role'] === 'student'; })),
            'organizers' => count(array_filter($formattedUsers, function($u) { return $u['role'] === 'organizer'; })),
            'admins' => count(array_filter($formattedUsers, function($u) { return $u['role'] === 'admin'; }))
        ];
        
        $responseData = [
            'users' => $formattedUsers,
            'summary' => [
                'total_users' => $totalUsers,
                'active_users' => $activeUsers,
                'blocked_users' => $blockedUsers,
                'pending_users' => $pendingUsers
            ],
            'role_breakdown' => $roleBreakdown,
            'filters_applied' => [
                'role' => $roleFilter,
                'status' => $statusFilter
            ]
        ];
        
        Response::success($responseData, 'Users retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // CHANGE USER STATUS
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input || !isset($input['user_id']) || !isset($input['status'])) {
            Response::error('User ID and status are required', 400);
        }
        
        $targetUserId = (int)$input['user_id'];
        $newStatus = $input['status'];
        
        // Validate status
        $validStatuses = ['active', 'pending', 'suspended', 'blocked'];
        if (!in_array($newStatus, $validStatuses)) {
            Response::error('Invalid status. Must be: active, pending, suspended, or blocked', 400);
        }
        
        // Check if target user exists
        $stmt = $db->prepare("SELECT id, email, first_name, last_name, role, status FROM users WHERE id = ?");
        $stmt->execute([$targetUserId]);
        $targetUser = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$targetUser) {
            Response::error('User not found', 404);
        }
        
        // Prevent admin from changing their own status
        if ($targetUserId == $userId) {
            Response::error('You cannot change your own status', 403);
        }
        
        // Prevent changing status of other admins (unless you're a super admin)
        if ($targetUser['role'] === 'admin') {
            Response::error('Cannot change status of other administrators', 403);
        }
        
        // Update user status
        $stmt = $db->prepare("UPDATE users SET status = ?, updated_at = NOW() WHERE id = ?");
        
        if ($stmt->execute([$newStatus, $targetUserId])) {
            $responseData = [
                'user_id' => $targetUserId,
                'email' => $targetUser['email'],
                'name' => $targetUser['first_name'] . ' ' . $targetUser['last_name'],
                'role' => $targetUser['role'],
                'previous_status' => $targetUser['status'],
                'new_status' => $newStatus,
                'updated_at' => date('Y-m-d H:i:s'),
                'updated_by' => (int)$userId
            ];
            
            $statusMessages = [
                'active' => 'User activated successfully',
                'pending' => 'User status set to pending',
                'suspended' => 'User suspended successfully',
                'blocked' => 'User blocked successfully'
            ];
            
            $message = $statusMessages[$newStatus] ?? 'User status updated successfully';
            Response::success($responseData, $message);
        } else {
            Response::error('Failed to update user status', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}