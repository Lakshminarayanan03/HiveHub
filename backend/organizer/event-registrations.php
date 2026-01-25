<?php
// HiveHub Control System - Organizer Event Registrations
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
    
    // Get event ID from URL parameter
    $eventId = $_GET['event_id'] ?? null;
    
    if (!$eventId) {
        Response::error('Event ID is required', 400);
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
    
    // Check if event exists and belongs to organizer
    $stmt = $db->prepare("SELECT id, title, organizer_id FROM events WHERE id = ? AND organizer_id = ?");
    $stmt->execute([$eventId, $userId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$event) {
        Response::error('Event not found or you do not have permission to view registrations for this event', 404);
    }
    
    // Fetch registrations for the event
    $stmt = $db->prepare("
        SELECT 
            u.id as user_id,
            CONCAT(u.first_name, ' ', u.last_name) as name,
            u.email
        FROM event_registrations er
        JOIN users u ON er.user_id = u.id
        WHERE er.event_id = ? AND er.status = 'registered'
        ORDER BY er.registration_date ASC
    ");
    
    $stmt->execute([$eventId]);
    $registrations = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format the registrations data
    $formattedRegistrations = [];
    foreach ($registrations as $registration) {
        $formattedRegistrations[] = [
            'user_id' => (int)$registration['user_id'],
            'name' => $registration['name'],
            'email' => $registration['email']
        ];
    }
    
    // Response data
    $responseData = [
        'event_info' => [
            'event_id' => (int)$eventId,
            'title' => $event['title']
        ],
        'registrations' => $formattedRegistrations,
        'total_registrations' => count($formattedRegistrations)
    ];
    
    Response::success($responseData, 'Event registrations retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}