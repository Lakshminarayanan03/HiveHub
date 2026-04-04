<?php
// HiveHub Control System - Admin Dashboard
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Only allow GET requests
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    Response::error('Only GET method allowed', 405);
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
    
    // Count total users
    $stmt = $db->prepare("SELECT COUNT(*) as total_users FROM users");
    $stmt->execute();
    $totalUsers = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_users'];
    
    // Count users by role
    $stmt = $db->prepare("
        SELECT 
            role,
            COUNT(*) as count
        FROM users 
        GROUP BY role
    ");
    $stmt->execute();
    $usersByRole = [];
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $usersByRole[$row['role']] = (int)$row['count'];
    }
    
    // Count active events
    $stmt = $db->prepare("SELECT COUNT(*) as active_events FROM events WHERE status = 'approved'");
    $stmt->execute();
    $activeEvents = (int)$stmt->fetch(PDO::FETCH_ASSOC)['active_events'];
    
    // Count events by status
    $stmt = $db->prepare("
        SELECT 
            status,
            COUNT(*) as count
        FROM events 
        GROUP BY status
    ");
    $stmt->execute();
    $eventsByStatus = [];
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $eventsByStatus[$row['status']] = (int)$row['count'];
    }
    
    // Calculate total revenue from all events
    $stmt = $db->prepare("
        SELECT 
            SUM(e.fee * registration_counts.count) as total_revenue
        FROM events e
        JOIN (
            SELECT 
                event_id,
                COUNT(*) as count
            FROM event_registrations 
            WHERE status = 'registered'
            GROUP BY event_id
        ) registration_counts ON e.id = registration_counts.event_id
        WHERE e.status = 'approved'
    ");
    $stmt->execute();
    $totalRevenue = (float)($stmt->fetch(PDO::FETCH_ASSOC)['total_revenue'] ?? 0.00);
    
    // Count affiliated colleges
    $stmt = $db->prepare("SELECT COUNT(*) as total_colleges FROM colleges WHERE is_active = 1");
    $stmt->execute();
    $affiliatedColleges = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_colleges'];
    
    // Get college statistics
    $stmt = $db->prepare("
        SELECT 
            name,
            total_students,
            total_organizers,
            total_events
        FROM colleges 
        WHERE is_active = 1
        ORDER BY (total_students + total_organizers) DESC
        LIMIT 5
    ");
    $stmt->execute();
    $topColleges = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Fetch recent activities - Latest registrations
    $stmt = $db->prepare("
        SELECT 
            'registration' as activity_type,
            CONCAT(u.first_name, ' ', u.last_name) as user_name,
            u.email as user_email,
            e.title as event_title,
            er.registration_date as activity_date,
            'registered for event' as activity_description
        FROM event_registrations er
        JOIN users u ON er.user_id = u.id
        JOIN events e ON er.event_id = e.id
        WHERE er.status = 'registered'
        ORDER BY er.registration_date DESC
        LIMIT 10
    ");
    $stmt->execute();
    $recentRegistrations = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Fetch recent activities - Event approvals
    $stmt = $db->prepare("
        SELECT 
            'approval' as activity_type,
            e.title as event_title,
            CONCAT(organizer.first_name, ' ', organizer.last_name) as organizer_name,
            CONCAT(admin.first_name, ' ', admin.last_name) as approved_by,
            e.approved_at as activity_date,
            CASE 
                WHEN e.status = 'approved' THEN 'event approved'
                WHEN e.status = 'rejected' THEN 'event rejected'
                ELSE 'event status changed'
            END as activity_description
        FROM events e
        JOIN users organizer ON e.organizer_id = organizer.id
        LEFT JOIN users admin ON e.approved_by = admin.id
        WHERE e.approved_at IS NOT NULL
        ORDER BY e.approved_at DESC
        LIMIT 10
    ");
    $stmt->execute();
    $recentApprovals = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Combine and format recent activities
    $recentActivities = [];
    
    // Add registrations
    foreach ($recentRegistrations as $activity) {
        $recentActivities[] = [
            'type' => $activity['activity_type'],
            'description' => $activity['user_name'] . ' ' . $activity['activity_description'],
            'details' => [
                'user_name' => $activity['user_name'],
                'user_email' => $activity['user_email'],
                'event_title' => $activity['event_title']
            ],
            'timestamp' => date('Y-m-d H:i:s', strtotime($activity['activity_date'])),
            'formatted_time' => date('M d, Y h:i A', strtotime($activity['activity_date']))
        ];
    }
    
    // Add approvals
    foreach ($recentApprovals as $activity) {
        $recentActivities[] = [
            'type' => $activity['activity_type'],
            'description' => $activity['event_title'] . ' ' . $activity['activity_description'],
            'details' => [
                'event_title' => $activity['event_title'],
                'organizer_name' => $activity['organizer_name'],
                'approved_by' => $activity['approved_by']
            ],
            'timestamp' => date('Y-m-d H:i:s', strtotime($activity['activity_date'])),
            'formatted_time' => date('M d, Y h:i A', strtotime($activity['activity_date']))
        ];
    }
    
    // Sort all activities by timestamp (most recent first)
    usort($recentActivities, function($a, $b) {
        return strtotime($b['timestamp']) - strtotime($a['timestamp']);
    });
    
    // Limit to 15 most recent activities
    $recentActivities = array_slice($recentActivities, 0, 15);
    
    // Get total registrations count
    $stmt = $db->prepare("SELECT COUNT(*) as total_registrations FROM event_registrations WHERE status = 'registered'");
    $stmt->execute();
    $totalRegistrations = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_registrations'];
    
    // Prepare admin dashboard response
    $dashboardData = [
        'admin_info' => [
            'admin_id' => (int)$userId,
            'role' => $userRole
        ],
        'system_statistics' => [
            'total_users' => $totalUsers,
            'active_events' => $activeEvents,
            'total_revenue' => $totalRevenue,
            'affiliated_colleges' => $affiliatedColleges,
            'total_registrations' => $totalRegistrations
        ],
        'user_breakdown' => [
            'students' => $usersByRole['student'] ?? 0,
            'organizers' => $usersByRole['organizer'] ?? 0,
            'admins' => $usersByRole['admin'] ?? 0
        ],
        'event_breakdown' => [
            'draft' => $eventsByStatus['draft'] ?? 0,
            'pending' => $eventsByStatus['pending'] ?? 0,
            'approved' => $eventsByStatus['approved'] ?? 0,
            'rejected' => $eventsByStatus['rejected'] ?? 0,
            'cancelled' => $eventsByStatus['cancelled'] ?? 0,
            'completed' => $eventsByStatus['completed'] ?? 0
        ],
        'top_colleges' => $topColleges,
        'recent_activities' => $recentActivities,
        'summary' => [
            'pending_approvals' => $eventsByStatus['pending'] ?? 0,
            'recent_activity_count' => count($recentActivities),
            'system_health' => 'operational',
            'needs_attention' => ($eventsByStatus['pending'] ?? 0) > 0 ? 'pending_approvals' : 'none'
        ],
        'last_updated' => date('Y-m-d H:i:s')
    ];
    
    Response::success($dashboardData, 'Admin dashboard loaded successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}