<?php
// HiveHub Control System - Student Discover Events (Simplified)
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
    
    // Get query parameters for filtering
    $search = $_GET['search'] ?? null;
    $category = $_GET['category'] ?? null;
    
    // Build the query with filters - fetch all approved events
    $whereConditions = ["e.status = 'approved'"];
    $params = [];
    
    // Optional search by event title
    if ($search) {
        $whereConditions[] = "e.title LIKE ?";
        $params[] = "%$search%";
    }
    
    // Optional filter by category
    if ($category) {
        $whereConditions[] = "e.category = ?";
        $params[] = $category;
    }
    
    $whereClause = implode(' AND ', $whereConditions);
    
    // Query with filters - fetch all approved events sorted by event date
    $query = "
        SELECT 
            e.id as event_id,
            e.title,
            e.description as short_description,
            e.event_date,
            e.location as venue,
            e.category,
            e.fee,
            e.current_participants,
            e.max_participants,
            CONCAT(u.first_name, ' ', u.last_name) as organizer_name
        FROM events e
        LEFT JOIN users u ON e.organizer_id = u.id
        WHERE $whereClause
        ORDER BY e.event_date ASC
    ";
    
    $stmt = $db->prepare($query);
    $stmt->execute($params);
    $events = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format the events data
    $formattedEvents = [];
    foreach ($events as $event) {
        $formattedEvents[] = [
            'event_id' => (int)$event['event_id'],
            'title' => $event['title'],
            'short_description' => $event['short_description'],
            'event_date' => date('Y-m-d H:i:s', strtotime($event['event_date'])),
            'formatted_date' => date('M d, Y', strtotime($event['event_date'])),
            'venue' => $event['venue'],
            'organizer_name' => $event['organizer_name'],
            'fee' => (float)($event['fee'] ?? 0.00),
            'current_participants' => (int)($event['current_participants'] ?? 0),
            'max_participants' => $event['max_participants'] ? (int)$event['max_participants'] : null,
            'category' => $event['category']
        ];
    }
    
    // Response data
    $responseData = [
        'events' => $formattedEvents,
        'total_events' => count($formattedEvents),
        'filters_applied' => [
            'search' => $search,
            'category' => $category
        ]
    ];
    
    Response::success($responseData, 'Events discovered successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>