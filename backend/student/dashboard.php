<?php
// HiveHub Control System - Student Dashboard
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';
require_once '../utils/Security.php';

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
    
    // Check if user is student
    if ($userRole !== 'student') {
        Response::error('Access denied. Students only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Fetch upcoming approved events (latest 5)
    $stmt = $db->prepare("
        SELECT 
            id as event_id,
            title,
            event_date,
            location as venue,
            category,
            fee,
            current_participants
        FROM events 
        WHERE status = 'approved' 
        AND event_date >= CURDATE()
        ORDER BY event_date ASC 
        LIMIT 5
    ");
    
    $stmt->execute();
    $events = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format event dates for better readability
    foreach ($events as &$event) {
        $event['event_id'] = (int)$event['event_id'];
        $event['event_date'] = date('Y-m-d H:i:s', strtotime($event['event_date']));
        $event['formatted_date'] = date('M d, Y', strtotime($event['event_date']));
        $event['fee'] = (float)($event['fee'] ?? 0.00);
        $event['current_participants'] = (int)($event['current_participants'] ?? 0);
    }
    
    // Get user's registration count for dashboard stats
    $stmt = $db->prepare("
        SELECT COUNT(*) as registered_count 
        FROM event_registrations er
        JOIN events e ON er.event_id = e.id
        WHERE er.user_id = ? 
        AND er.status = 'registered'
        AND e.event_date >= CURDATE()
    ");
    $stmt->execute([$userId]);
    $registrationStats = $stmt->fetch(PDO::FETCH_ASSOC);
    
    // Prepare dashboard response
    $dashboardData = [
        'user_info' => [
            'user_id' => (int)$userId,
            'role' => $userRole
        ],
        'upcoming_events' => $events,
        'stats' => [
            'total_upcoming_events' => count($events),
            'my_registrations' => (int)$registrationStats['registered_count']
        ],
        'last_updated' => date('Y-m-d H:i:s')
    ];
    
    Response::success($dashboardData, 'Student dashboard loaded successfully');
    
} catch (Exception $e) {
    error_log('Dashboard Error: ' . $e->getMessage());
    Response::error('Failed to load dashboard', 500);
}
?>