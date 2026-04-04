<?php
// HiveHub Control System - Student Event Registration
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Only allow POST requests
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    Response::error('Only POST method allowed', 405);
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
    
    // Get input
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input || empty($input['event_id'])) {
        Response::error('Event ID is required');
    }
    
    $eventId = (int)$input['event_id'];
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Verify event exists and is approved
    $stmt = $db->prepare("SELECT id, title, status, max_participants, current_participants FROM events WHERE id = ? AND status = 'approved'");
    $stmt->execute([$eventId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$event) {
        Response::error('Event not found or not available for registration', 404);
    }
    
    // Check if already registered
    $stmt = $db->prepare("SELECT id FROM event_registrations WHERE event_id = ? AND user_id = ?");
    $stmt->execute([$eventId, $userId]);
    $existingRegistration = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if ($existingRegistration) {
        Response::error('Already registered for this event', 409);
    }
    
    // Check capacity
    if ($event['max_participants'] && $event['current_participants'] >= $event['max_participants']) {
        Response::error('Event is full', 409);
    }
    
    // Register for event
    $stmt = $db->prepare("INSERT INTO event_registrations (event_id, user_id, status) VALUES (?, ?, 'registered')");
    
    if ($stmt->execute([$eventId, $userId])) {
        // Update event participant count
        $stmt = $db->prepare("UPDATE events SET current_participants = current_participants + 1 WHERE id = ?");
        $stmt->execute([$eventId]);
        
        $responseData = [
            'event_id' => $eventId,
            'event_title' => $event['title'],
            'registration_date' => date('Y-m-d H:i:s'),
            'status' => 'registered'
        ];
        
        Response::success($responseData, 'Successfully registered for event');
    } else {
        Response::error('Failed to register for event', 500);
    }
    
} catch (Exception $e) {
    Response::error('Registration failed: ' . $e->getMessage(), 500);
}
?>