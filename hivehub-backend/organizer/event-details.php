<?php
// HiveHub Control System - Organizer Event Details (for editing)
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
    
    // Get event ID from query parameter
    $eventId = $_GET['event_id'] ?? null;
    
    if (!$eventId) {
        Response::error('Event ID is required', 400);
    }
    
    $eventId = (int)$eventId;
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active organizer
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'organizer' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Fetch event details - only if it belongs to this organizer
    $stmt = $db->prepare("
        SELECT 
            e.id,
            e.title,
            e.description,
            e.category,
            e.event_type,
            e.location,
            e.fee,
            e.venue_details,
            e.event_date,
            e.end_date,
            e.registration_start,
            e.registration_deadline,
            e.max_participants,
            e.current_participants,
            e.status,
            e.approval_notes,
            e.is_featured,
            e.is_public,
            e.requires_approval,
            e.created_at,
            e.updated_at,
            e.approved_at,
            CONCAT(u.first_name, ' ', u.last_name) as approved_by_name
        FROM events e
        LEFT JOIN users u ON e.approved_by = u.id
        WHERE e.id = ? AND e.organizer_id = ?
    ");
    
    $stmt->execute([$eventId, $userId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$event) {
        Response::error('Event not found or you do not have permission to view this event', 404);
    }
    
    // Get registration count
    $regStmt = $db->prepare("SELECT COUNT(*) as count FROM event_registrations WHERE event_id = ? AND status = 'registered'");
    $regStmt->execute([$eventId]);
    $registrationCount = (int)$regStmt->fetch(PDO::FETCH_ASSOC)['count'];
    
    // Format event data
    $eventData = [
        'event_id' => (int)$event['id'],
        'title' => $event['title'],
        'description' => $event['description'],
        'category' => $event['category'],
        'event_type' => $event['event_type'],
        'location' => $event['location'],
        'venue_details' => $event['venue_details'],
        'fee' => (float)$event['fee'],
        'event_date' => $event['event_date'],
        'formatted_date' => date('M d, Y h:i A', strtotime($event['event_date'])),
        'end_date' => $event['end_date'],
        'registration_start' => $event['registration_start'],
        'registration_deadline' => $event['registration_deadline'],
        'max_participants' => $event['max_participants'] ? (int)$event['max_participants'] : null,
        'current_participants' => (int)$event['current_participants'],
        'total_registrations' => $registrationCount,
        'status' => $event['status'],
        'approval_notes' => $event['approval_notes'],
        'is_featured' => (bool)$event['is_featured'],
        'is_public' => (bool)$event['is_public'],
        'requires_approval' => (bool)$event['requires_approval'],
        'created_at' => $event['created_at'],
        'updated_at' => $event['updated_at'],
        'approved_at' => $event['approved_at'],
        'approved_by_name' => $event['approved_by_name'],
        'can_edit' => in_array($event['status'], ['draft', 'pending', 'rejected']),
        'can_delete' => in_array($event['status'], ['draft', 'pending', 'rejected'])
    ];
    
    Response::success($eventData, 'Event details retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
