<?php
// HiveHub Control System - Organizer Dashboard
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
    
    // Check if user is organizer
    if ($userRole !== 'organizer') {
        Response::error('Access denied. Organizers only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active organizer
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'organizer' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Count total events created by organizer
    $stmt = $db->prepare("SELECT COUNT(*) as total_events FROM events WHERE organizer_id = ?");
    $stmt->execute([$userId]);
    $totalEvents = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_events'];
    
    // Count total registrations for organizer events
    $stmt = $db->prepare("
        SELECT COUNT(*) as total_registrations 
        FROM event_registrations er
        JOIN events e ON er.event_id = e.id
        WHERE e.organizer_id = ? AND er.status = 'registered'
    ");
    $stmt->execute([$userId]);
    $totalRegistrations = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_registrations'];
    
    // Calculate total revenue (using default fee of 0 since fee column doesn't exist)
    // This would be: SUM(e.fee * registration_count) if fee column existed
    $totalRevenue = 0.00; // Default since fee column doesn't exist in current schema
    
    // Count total announcements (using 0 since announcements table doesn't exist)
    $totalAnnouncements = 0; // Default since announcements table doesn't exist
    
    // Fetch upcoming events created by organizer
    $stmt = $db->prepare("
        SELECT 
            id as event_id,
            title,
            event_date,
            location as venue,
            status,
            category,
            max_participants,
            current_participants
        FROM events 
        WHERE organizer_id = ? 
        AND event_date >= CURDATE()
        ORDER BY event_date ASC
        LIMIT 5
    ");
    $stmt->execute([$userId]);
    $upcomingEvents = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format upcoming events
    foreach ($upcomingEvents as &$event) {
        $event['event_id'] = (int)$event['event_id'];
        $event['event_date'] = date('Y-m-d H:i:s', strtotime($event['event_date']));
        $event['formatted_date'] = date('M d, Y', strtotime($event['event_date']));
        $event['max_participants'] = $event['max_participants'] ? (int)$event['max_participants'] : null;
        $event['current_participants'] = (int)$event['current_participants'];
        
        // Get actual registration count for this event
        $regStmt = $db->prepare("SELECT COUNT(*) as count FROM event_registrations WHERE event_id = ? AND status = 'registered'");
        $regStmt->execute([$event['event_id']]);
        $event['current_registrations'] = (int)$regStmt->fetch(PDO::FETCH_ASSOC)['count'];
    }
    
    // Get event status breakdown
    $stmt = $db->prepare("
        SELECT 
            status,
            COUNT(*) as count
        FROM events 
        WHERE organizer_id = ?
        GROUP BY status
    ");
    $stmt->execute([$userId]);
    $statusBreakdown = [];
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $statusBreakdown[$row['status']] = (int)$row['count'];
    }
    
    // Prepare dashboard response
    $dashboardData = [
        'organizer_info' => [
            'organizer_id' => (int)$userId,
            'role' => $userRole
        ],
        'statistics' => [
            'total_events' => $totalEvents,
            'total_registrations' => $totalRegistrations,
            'total_revenue' => $totalRevenue,
            'total_announcements' => $totalAnnouncements
        ],
        'event_status_breakdown' => [
            'draft' => $statusBreakdown['draft'] ?? 0,
            'pending' => $statusBreakdown['pending'] ?? 0,
            'approved' => $statusBreakdown['approved'] ?? 0,
            'rejected' => $statusBreakdown['rejected'] ?? 0,
            'cancelled' => $statusBreakdown['cancelled'] ?? 0,
            'completed' => $statusBreakdown['completed'] ?? 0
        ],
        'upcoming_events' => $upcomingEvents,
        'summary' => [
            'total_upcoming_events' => count($upcomingEvents),
            'events_needing_attention' => $statusBreakdown['pending'] ?? 0,
            'active_events' => $statusBreakdown['approved'] ?? 0
        ],
        'last_updated' => date('Y-m-d H:i:s')
    ];
    
    Response::success($dashboardData, 'Organizer dashboard loaded successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}