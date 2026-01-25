<?php
// HiveHub Control System - Student Event Details (Simplified)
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
    
    // Get event ID from URL parameter
    $eventId = $_GET['event_id'] ?? null;
    
    if (!$eventId) {
        Response::error('Event ID is required', 400);
    }
    
    // Database connection
    $db = getDB();
    
    // Fetch full details of the event with organizer info
    $stmt = $db->prepare("
        SELECT 
            e.id as event_id,
            e.title,
            e.description as full_description,
            e.event_date,
            e.location as venue,
            e.status,
            CONCAT(u.first_name, ' ', u.last_name) as organizer_name
        FROM events e
        LEFT JOIN users u ON e.organizer_id = u.id
        WHERE e.id = ? AND e.status = 'approved'
        LIMIT 1
    ");
    
    $stmt->execute([$eventId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    // Return error if event does not exist
    if (!$event) {
        Response::error('Event not found or not approved', 404);
    }
    
    // Format the response data
    $eventDetails = [
        'event_id' => (int)$event['event_id'],
        'title' => $event['title'],
        'full_description' => $event['full_description'],
        'event_date' => date('Y-m-d', strtotime($event['event_date'])),
        'event_time' => date('H:i:s', strtotime($event['event_date'])),
        'venue' => $event['venue'],
        'organizer_name' => $event['organizer_name'],
        'fee' => 0.00, // Default value since column doesn't exist
        'instructions' => null // Default value since column doesn't exist
    ];
    
    Response::success($eventDetails, 'Event details retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>