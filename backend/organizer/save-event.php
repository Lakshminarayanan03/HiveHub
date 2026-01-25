<?php
// HiveHub Control System - Organizer Save Event (Create/Update/Delete)
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow POST, PUT, DELETE requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['POST', 'PUT', 'DELETE'])) {
    Response::error('Only POST, PUT, and DELETE methods allowed', 405);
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
    
    // Handle different HTTP methods
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        // CREATE EVENT
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input) {
            Response::error('Invalid JSON input', 400);
        }
        
        // Validate required fields for create
        $requiredFields = ['title', 'description', 'event_date', 'venue'];
        $errors = [];
        
        foreach ($requiredFields as $field) {
            if (!isset($input[$field]) || empty(trim($input[$field]))) {
                $errors[$field] = ucfirst(str_replace('_', ' ', $field)) . ' is required';
            }
        }
        
        if (!empty($errors)) {
            Response::error('Validation failed', 422, $errors);
        }
        
        // Sanitize and prepare data
        $title = trim($input['title']);
        $description = trim($input['description']);
        $eventDate = $input['event_date'];
        $venue = trim($input['venue']);
        $fee = isset($input['fee']) ? (float)$input['fee'] : 0.00;
        $category = $input['category'] ?? 'general';
        $eventType = $input['event_type'] ?? 'workshop';
        $maxParticipants = isset($input['max_participants']) ? (int)$input['max_participants'] : null;
        
        // Validate event date format
        if (!strtotime($eventDate)) {
            Response::error('Invalid event date format. Use YYYY-MM-DD HH:MM:SS', 400);
        }
        
        // Insert event with status = pending
        $stmt = $db->prepare("
            INSERT INTO events (
                title, description, organizer_id, category, event_type, 
                location, event_date, max_participants, status, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending', NOW())
        ");
        
        if ($stmt->execute([$title, $description, $userId, $category, $eventType, $venue, $eventDate, $maxParticipants])) {
            $eventId = $db->lastInsertId();
            
            $responseData = [
                'event_id' => (int)$eventId,
                'title' => $title,
                'description' => $description,
                'event_date' => $eventDate,
                'venue' => $venue,
                'fee' => $fee,
                'status' => 'pending',
                'organizer_id' => (int)$userId,
                'created_at' => date('Y-m-d H:i:s')
            ];
            
            Response::success($responseData, 'Event created successfully and is pending approval', 201);
        } else {
            Response::error('Failed to create event', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // UPDATE EVENT
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input || !isset($input['event_id'])) {
            Response::error('Event ID is required for update', 400);
        }
        
        $eventId = (int)$input['event_id'];
        
        // Check if event exists and belongs to organizer
        $stmt = $db->prepare("SELECT id, title, organizer_id, status FROM events WHERE id = ? AND organizer_id = ?");
        $stmt->execute([$eventId, $userId]);
        $event = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$event) {
            Response::error('Event not found or you do not have permission to update this event', 404);
        }
        
        // Prepare update fields
        $updateFields = [];
        $updateParams = [];
        
        $allowedFields = ['title', 'description', 'event_date', 'venue', 'category', 'event_type', 'max_participants'];
        
        foreach ($allowedFields as $field) {
            if (isset($input[$field]) && !empty(trim($input[$field]))) {
                if ($field === 'event_date') {
                    // Validate date format
                    if (!strtotime($input[$field])) {
                        Response::error('Invalid event date format. Use YYYY-MM-DD HH:MM:SS', 400);
                    }
                    $updateFields[] = "event_date = ?";
                    $updateParams[] = $input[$field];
                } elseif ($field === 'max_participants') {
                    $updateFields[] = "max_participants = ?";
                    $updateParams[] = (int)$input[$field];
                } else {
                    $dbField = $field === 'venue' ? 'location' : $field;
                    $updateFields[] = "$dbField = ?";
                    $updateParams[] = trim($input[$field]);
                }
            }
        }
        
        if (empty($updateFields)) {
            Response::error('No valid fields to update', 400);
        }
        
        // Add updated timestamp
        $updateFields[] = "updated_at = NOW()";
        $updateParams[] = $eventId;
        
        // Update event
        $updateQuery = "UPDATE events SET " . implode(', ', $updateFields) . " WHERE id = ?";
        $stmt = $db->prepare($updateQuery);
        
        if ($stmt->execute($updateParams)) {
            // Get updated event data
            $stmt = $db->prepare("SELECT * FROM events WHERE id = ?");
            $stmt->execute([$eventId]);
            $updatedEvent = $stmt->fetch(PDO::FETCH_ASSOC);
            
            $responseData = [
                'event_id' => (int)$updatedEvent['id'],
                'title' => $updatedEvent['title'],
                'description' => $updatedEvent['description'],
                'event_date' => $updatedEvent['event_date'],
                'venue' => $updatedEvent['location'],
                'category' => $updatedEvent['category'],
                'status' => $updatedEvent['status'],
                'updated_at' => $updatedEvent['updated_at']
            ];
            
            Response::success($responseData, 'Event updated successfully');
        } else {
            Response::error('Failed to update event', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'DELETE') {
        // DELETE EVENT
        $eventId = $_GET['event_id'] ?? null;
        
        if (!$eventId) {
            Response::error('Event ID is required for delete', 400);
        }
        
        $eventId = (int)$eventId;
        
        // Check if event exists and belongs to organizer
        $stmt = $db->prepare("SELECT id, title, organizer_id FROM events WHERE id = ? AND organizer_id = ?");
        $stmt->execute([$eventId, $userId]);
        $event = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$event) {
            Response::error('Event not found or you do not have permission to delete this event', 404);
        }
        
        // Delete the event (this will cascade delete registrations due to foreign key)
        $stmt = $db->prepare("DELETE FROM events WHERE id = ?");
        
        if ($stmt->execute([$eventId])) {
            $responseData = [
                'event_id' => $eventId,
                'title' => $event['title'],
                'deleted_at' => date('Y-m-d H:i:s')
            ];
            
            Response::success($responseData, 'Event deleted successfully');
        } else {
            Response::error('Failed to delete event', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}