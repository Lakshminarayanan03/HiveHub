<?php
// HiveHub Control System - Organizer My Events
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
    
    // Fetch all events created by the organizer
    $stmt = $db->prepare("
        SELECT 
            id as event_id,
            title,
            event_date as date,
            location as venue,
            status
        FROM events 
        WHERE organizer_id = ?
        ORDER BY event_date DESC
    ");
    
    $stmt->execute([$userId]);
    $events = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format the events data
    $formattedEvents = [];
    foreach ($events as $event) {
        $formattedEvents[] = [
            'event_id' => (int)$event['event_id'],
            'title' => $event['title'],
            'date' => date('Y-m-d H:i:s', strtotime($event['date'])),
            'venue' => $event['venue'],
            'status' => $event['status']
        ];
    }
    
    // Response data
    $responseData = [
        'events' => $formattedEvents,
        'total_events' => count($formattedEvents)
    ];
    
    Response::success($responseData, 'My events retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}