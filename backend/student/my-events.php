<?php
// HiveHub Control System - Student My Events (Simplified)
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
    
    // Get registered events with join
    $query = "
        SELECT 
            e.id as event_id,
            e.title,
            e.event_date,
            e.location as venue,
            er.registration_date,
            e.status as event_status
        FROM event_registrations er
        JOIN events e ON er.event_id = e.id
        WHERE er.user_id = ? AND er.status = 'registered'
        ORDER BY e.event_date ASC
    ";
    
    $stmt = $db->prepare($query);
    $stmt->execute([$userId]);
    $registrations = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Separate upcoming and past events
    $upcomingEvents = [];
    $pastEvents = [];
    $now = time();
    
    foreach ($registrations as $event) {
        $eventDate = strtotime($event['event_date']);
        
        // Format the event data
        $formattedEvent = [
            'event_id' => (int)$event['event_id'],
            'title' => $event['title'],
            'event_date' => date('Y-m-d H:i:s', $eventDate),
            'venue' => $event['venue'],
            'registration_date' => $event['registration_date'],
            'event_status' => $event['event_status']
        ];
        
        // Separate by date
        if ($eventDate >= $now) {
            $upcomingEvents[] = $formattedEvent;
        } else {
            $pastEvents[] = $formattedEvent;
        }
    }
    
    // Prepare response
    $responseData = [
        'upcoming_events' => $upcomingEvents,
        'past_events' => $pastEvents,
        'total_upcoming' => count($upcomingEvents),
        'total_past' => count($pastEvents)
    ];
    
    Response::success($responseData, 'My events retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>