<?php
// HiveHub Control System - Admin Event Oversight
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET and PUT requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['GET', 'PUT'])) {
    Response::error('Only GET and PUT methods allowed', 405);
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
    
    // Check if user is admin
    if ($userRole !== 'admin') {
        Response::error('Access denied. Admins only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active admin
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'admin' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Handle different HTTP methods
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // FETCH EVENTS WITH OPTIONAL FILTERS
        
        // Get filter parameters
        $statusFilter = $_GET['status'] ?? null;
        $pendingOnly = $_GET['pending'] ?? null;
        
        // Build query conditions
        $whereConditions = [];
        $params = [];
        
        // If pending parameter is set, show only pending events
        if ($pendingOnly === 'true') {
            $whereConditions[] = "e.status = 'pending'";
        } elseif ($statusFilter && in_array($statusFilter, ['draft', 'pending', 'approved', 'rejected', 'cancelled', 'completed'])) {
            $whereConditions[] = "e.status = ?";
            $params[] = $statusFilter;
        }
        
        $whereClause = !empty($whereConditions) ? 'WHERE ' . implode(' AND ', $whereConditions) : '';
        
        // Fetch events with organizer information
        $query = "
            SELECT 
                e.id,
                e.title,
                e.description,
                e.category,
                e.event_type,
                e.location,
                e.fee,
                e.event_date,
                e.end_date,
                e.max_participants,
                e.status,
                e.approval_notes,
                e.created_at,
                e.updated_at,
                e.approved_at,
                CONCAT(organizer.first_name, ' ', organizer.last_name) as organizer_name,
                organizer.email as organizer_email,
                organizer.college_name as organizer_college,
                CONCAT(admin.first_name, ' ', admin.last_name) as approved_by_name
            FROM events e
            JOIN users organizer ON e.organizer_id = organizer.id
            LEFT JOIN users admin ON e.approved_by = admin.id
            $whereClause
            ORDER BY 
                CASE 
                    WHEN e.status = 'pending' THEN 1
                    WHEN e.status = 'approved' THEN 2
                    WHEN e.status = 'rejected' THEN 3
                    ELSE 4
                END,
                e.created_at DESC
        ";
        
        $stmt = $db->prepare($query);
        $stmt->execute($params);
        $events = $stmt->fetchAll(PDO::FETCH_ASSOC);
        
        // Format events data
        $formattedEvents = [];
        foreach ($events as $event) {
            // Get registration count
            $regStmt = $db->prepare("SELECT COUNT(*) as count FROM event_registrations WHERE event_id = ? AND status = 'registered'");
            $regStmt->execute([$event['id']]);
            $registrationCount = (int)$regStmt->fetch(PDO::FETCH_ASSOC)['count'];
            
            // Calculate revenue for this event
            $eventRevenue = $registrationCount * (float)$event['fee'];
            
            $formattedEvents[] = [
                'id' => (int)$event['id'],
                'event_id' => (int)$event['id'], // Add this for Android app compatibility
                'title' => $event['title'],
                'description' => $event['description'],
                'category' => $event['category'],
                'event_type' => $event['event_type'],
                'location' => $event['location'],
                'fee' => (float)$event['fee'],
                'event_date' => date('Y-m-d H:i:s', strtotime($event['event_date'])),
                'formatted_date' => date('M d, Y h:i A', strtotime($event['event_date'])),
                'end_date' => $event['end_date'] ? date('Y-m-d H:i:s', strtotime($event['end_date'])) : null,
                'max_participants' => $event['max_participants'] ? (int)$event['max_participants'] : null,
                'status' => $event['status'],
                'approval_notes' => $event['approval_notes'],
                'organizer' => [
                    'name' => $event['organizer_name'],
                    'email' => $event['organizer_email'],
                    'college' => $event['organizer_college']
                ],
                'statistics' => [
                    'total_registrations' => $registrationCount,
                    'revenue_generated' => $eventRevenue,
                    'capacity_filled' => $event['max_participants'] ? 
                        round(($registrationCount / $event['max_participants']) * 100, 1) : null
                ],
                'approval_info' => [
                    'approved_by' => $event['approved_by_name'],
                    'approved_at' => $event['approved_at'],
                    'approval_notes' => $event['approval_notes']
                ],
                'created_at' => $event['created_at'],
                'updated_at' => $event['updated_at'],
                'days_since_created' => floor((time() - strtotime($event['created_at'])) / 86400),
                'is_past' => strtotime($event['event_date']) < time(),
                'needs_attention' => $event['status'] === 'pending' && 
                    floor((time() - strtotime($event['created_at'])) / 86400) > 2
            ];
        }
        
        // Get summary statistics
        $totalEvents = count($formattedEvents);
        $pendingEvents = count(array_filter($formattedEvents, function($e) { return $e['status'] === 'pending'; }));
        $approvedEvents = count(array_filter($formattedEvents, function($e) { return $e['status'] === 'approved'; }));
        $rejectedEvents = count(array_filter($formattedEvents, function($e) { return $e['status'] === 'rejected'; }));
        $needsAttention = count(array_filter($formattedEvents, function($e) { return $e['needs_attention']; }));
        
        // Status breakdown
        $statusBreakdown = [
            'draft' => count(array_filter($formattedEvents, function($e) { return $e['status'] === 'draft'; })),
            'pending' => $pendingEvents,
            'approved' => $approvedEvents,
            'rejected' => $rejectedEvents,
            'cancelled' => count(array_filter($formattedEvents, function($e) { return $e['status'] === 'cancelled'; })),
            'completed' => count(array_filter($formattedEvents, function($e) { return $e['status'] === 'completed'; }))
        ];
        
        $responseData = [
            'events' => $formattedEvents,
            'summary' => [
                'total_events' => $totalEvents,
                'pending_approval' => $pendingEvents,
                'approved_events' => $approvedEvents,
                'rejected_events' => $rejectedEvents,
                'needs_attention' => $needsAttention
            ],
            'status_breakdown' => $statusBreakdown,
            'filters_applied' => [
                'status' => $statusFilter,
                'pending_only' => $pendingOnly === 'true'
            ]
        ];
        
        $message = $pendingOnly === 'true' ? 'Pending approval events retrieved successfully' : 'Events retrieved successfully';
        Response::success($responseData, $message);
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // APPROVE OR DECLINE EVENT
        $input = json_decode(file_get_contents('php://input'), true);
        
        // Log the received input for debugging
        error_log("Event approval request - Input: " . json_encode($input));
        
        if (!$input || !isset($input['event_id']) || !isset($input['action'])) {
            error_log("Event approval failed - Missing event_id or action");
            Response::error('Event ID and action are required', 400);
        }
        
        $eventId = (int)$input['event_id'];
        $action = $input['action'];
        $approvalNotes = $input['notes'] ?? null;
        
        error_log("Event approval - ID: $eventId, Action: $action");
        
        // Validate action
        if (!in_array($action, ['approve', 'decline'])) {
            Response::error('Invalid action. Must be "approve" or "decline"', 400);
        }
        
        // Check if event exists and is pending
        $stmt = $db->prepare("
            SELECT 
                e.id, e.title, e.status, e.organizer_id,
                CONCAT(u.first_name, ' ', u.last_name) as organizer_name,
                u.email as organizer_email
            FROM events e
            JOIN users u ON e.organizer_id = u.id
            WHERE e.id = ?
        ");
        $stmt->execute([$eventId]);
        $event = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$event) {
            error_log("Event not found - ID: $eventId");
            Response::error('Event not found', 404);
        }
        
        error_log("Event found - ID: {$event['id']}, Title: {$event['title']}, Status: {$event['status']}");
        
        if ($event['status'] !== 'pending') {
            Response::error('Only pending events can be approved or declined', 400);
        }
        
        // Determine new status
        $newStatus = $action === 'approve' ? 'approved' : 'rejected';
        
        // Update event status
        $stmt = $db->prepare("
            UPDATE events 
            SET status = ?, approved_by = ?, approved_at = NOW(), approval_notes = ?, updated_at = NOW()
            WHERE id = ?
        ");
        
        if ($stmt->execute([$newStatus, $userId, $approvalNotes, $eventId])) {
            $responseData = [
                'event_id' => $eventId,
                'title' => $event['title'],
                'previous_status' => 'pending',
                'new_status' => $newStatus,
                'action_taken' => $action,
                'approval_notes' => $approvalNotes,
                'organizer' => [
                    'name' => $event['organizer_name'],
                    'email' => $event['organizer_email']
                ],
                'approved_by' => (int)$userId,
                'approved_at' => date('Y-m-d H:i:s')
            ];
            
            $message = $action === 'approve' ? 'Event approved successfully' : 'Event declined successfully';
            Response::success($responseData, $message);
        } else {
            Response::error('Failed to update event status', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}