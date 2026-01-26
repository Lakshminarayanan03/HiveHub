<?php
// HiveHub Control System - Student Event Registration (Simplified)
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
    
    // Database connection
    $db = getDB();
    
    // Get input data
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input || !isset($input['event_id'])) {
        Response::error('Event ID is required', 400);
    }
    
    $eventId = (int)$input['event_id'];
    
    // Ensure event exists and status is approved
    $stmt = $db->prepare("SELECT id, title, status FROM events WHERE id = ? AND status = 'approved'");
    $stmt->execute([$eventId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$event) {
        Response::error('Event not found or not approved', 404);
    }
    
    // Prevent duplicate registrations
    $stmt = $db->prepare("SELECT id FROM event_registrations WHERE event_id = ? AND user_id = ? AND status = 'registered'");
    $stmt->execute([$eventId, $userId]);
    
    if ($stmt->fetch()) {
        Response::error('Already registered for this event', 409);
    }
    
    // Insert registration into registrations table with timestamp
    $stmt = $db->prepare("
        INSERT INTO event_registrations (event_id, user_id, status, registration_date) 
        VALUES (?, ?, 'registered', NOW())
    ");
    
    if ($stmt->execute([$eventId, $userId])) {
        $responseData = [
            'event_id' => $eventId,
            'user_id' => (int)$userId,
            'registration_status' => 'registered',
            'registration_timestamp' => date('Y-m-d H:i:s')
        ];
        
        Response::success($responseData, 'Successfully registered for event!', 201);
    } else {
        Response::error('Registration failed. Please try again.', 500);
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>