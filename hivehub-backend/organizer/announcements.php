<?php
// HiveHub Control System - Organizer Announcements
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET, POST, PUT, DELETE requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['GET', 'POST', 'PUT', 'DELETE'])) {
    Response::error('Only GET, POST, PUT, and DELETE methods allowed', 405);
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
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // GET ANNOUNCEMENTS
        
        $eventId = $_GET['event_id'] ?? null;
        $announcementId = $_GET['announcement_id'] ?? null;
        
        if ($announcementId) {
            // Get single announcement details
            $stmt = $db->prepare("
                SELECT 
                    a.*,
                    e.title as event_title,
                    e.status as event_status
                FROM announcements a
                JOIN events e ON a.event_id = e.id
                WHERE a.id = ? AND a.organizer_id = ?
            ");
            $stmt->execute([$announcementId, $userId]);
            $announcement = $stmt->fetch(PDO::FETCH_ASSOC);
            
            if (!$announcement) {
                Response::error('Announcement not found', 404);
            }
            
            // Get read statistics
            $readStmt = $db->prepare("SELECT COUNT(*) as count FROM announcement_reads WHERE announcement_id = ?");
            $readStmt->execute([$announcementId]);
            $readCount = (int)$readStmt->fetch(PDO::FETCH_ASSOC)['count'];
            
            $responseData = [
                'announcement_id' => (int)$announcement['id'],
                'event_id' => (int)$announcement['event_id'],
                'event_title' => $announcement['event_title'],
                'title' => $announcement['title'],
                'message' => $announcement['message'],
                'target_audience' => $announcement['target_audience'],
                'priority' => $announcement['priority'],
                'is_active' => (bool)$announcement['is_active'],
                'total_recipients' => (int)$announcement['total_recipients'],
                'read_count' => $readCount,
                'read_percentage' => $announcement['total_recipients'] > 0 ? 
                    round(($readCount / $announcement['total_recipients']) * 100, 1) : 0,
                'created_at' => $announcement['created_at'],
                'sent_at' => $announcement['sent_at']
            ];
            
            Response::success($responseData, 'Announcement details retrieved');
            
        } elseif ($eventId) {
            // Get all announcements for a specific event
            $stmt = $db->prepare("
                SELECT 
                    a.*,
                    e.title as event_title
                FROM announcements a
                JOIN events e ON a.event_id = e.id
                WHERE a.event_id = ? AND a.organizer_id = ?
                ORDER BY a.created_at DESC
            ");
            $stmt->execute([$eventId, $userId]);
            
        } else {
            // Get all announcements for all organizer's events
            $stmt = $db->prepare("
                SELECT 
                    a.*,
                    e.title as event_title,
                    e.event_date
                FROM announcements a
                JOIN events e ON a.event_id = e.id
                WHERE a.organizer_id = ?
                ORDER BY a.created_at DESC
            ");
            $stmt->execute([$userId]);
        }
        
        $announcements = $stmt->fetchAll(PDO::FETCH_ASSOC);
        
        $formattedAnnouncements = [];
        foreach ($announcements as $ann) {
            // Get read count for each announcement
            $readStmt = $db->prepare("SELECT COUNT(*) as count FROM announcement_reads WHERE announcement_id = ?");
            $readStmt->execute([$ann['id']]);
            $readCount = (int)$readStmt->fetch(PDO::FETCH_ASSOC)['count'];
            
            $formattedAnnouncements[] = [
                'announcement_id' => (int)$ann['id'],
                'event_id' => (int)$ann['event_id'],
                'event_title' => $ann['event_title'],
                'title' => $ann['title'],
                'message' => substr($ann['message'], 0, 100) . (strlen($ann['message']) > 100 ? '...' : ''),
                'target_audience' => $ann['target_audience'],
                'priority' => $ann['priority'],
                'is_active' => (bool)$ann['is_active'],
                'total_recipients' => (int)$ann['total_recipients'],
                'read_count' => $readCount,
                'read_percentage' => $ann['total_recipients'] > 0 ? 
                    round(($readCount / $ann['total_recipients']) * 100, 1) : 0,
                'created_at' => $ann['created_at'],
                'sent_at' => $ann['sent_at']
            ];
        }
        
        $responseData = [
            'announcements' => $formattedAnnouncements,
            'total_announcements' => count($formattedAnnouncements)
        ];
        
        Response::success($responseData, 'Announcements retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
        // CREATE ANNOUNCEMENT
        
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input) {
            Response::error('Invalid JSON input', 400);
        }
        
        // Validate required fields
        if (!isset($input['event_id']) || !isset($input['title']) || !isset($input['message'])) {
            Response::error('Event ID, title, and message are required', 400);
        }
        
        $eventId = (int)$input['event_id'];
        $title = trim($input['title']);
        $message = trim($input['message']);
        $targetAudience = $input['target_audience'] ?? 'registered';
        $priority = $input['priority'] ?? 'normal';
        
        // Verify event belongs to organizer
        $stmt = $db->prepare("SELECT id, title FROM events WHERE id = ? AND organizer_id = ?");
        $stmt->execute([$eventId, $userId]);
        $event = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$event) {
            Response::error('Event not found or you do not have permission', 404);
        }
        
        // Count recipients based on target audience
        $recipientQuery = "SELECT COUNT(*) as count FROM event_registrations WHERE event_id = ?";
        if ($targetAudience === 'registered') {
            $recipientQuery .= " AND status = 'registered'";
        } elseif ($targetAudience === 'waitlisted') {
            $recipientQuery .= " AND status = 'waitlisted'";
        }
        
        $stmt = $db->prepare($recipientQuery);
        $stmt->execute([$eventId]);
        $totalRecipients = (int)$stmt->fetch(PDO::FETCH_ASSOC)['count'];
        
        // Insert announcement
        $stmt = $db->prepare("
            INSERT INTO announcements (
                event_id, organizer_id, title, message, 
                target_audience, priority, total_recipients, sent_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())
        ");
        
        if ($stmt->execute([$eventId, $userId, $title, $message, $targetAudience, $priority, $totalRecipients])) {
            $announcementId = $db->lastInsertId();
            
            $responseData = [
                'announcement_id' => (int)$announcementId,
                'event_id' => $eventId,
                'event_title' => $event['title'],
                'title' => $title,
                'message' => $message,
                'target_audience' => $targetAudience,
                'priority' => $priority,
                'total_recipients' => $totalRecipients,
                'created_at' => date('Y-m-d H:i:s')
            ];
            
            Response::success($responseData, 'Announcement created successfully', 201);
        } else {
            Response::error('Failed to create announcement', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // UPDATE ANNOUNCEMENT
        
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input || !isset($input['announcement_id'])) {
            Response::error('Announcement ID is required', 400);
        }
        
        $announcementId = (int)$input['announcement_id'];
        
        // Verify announcement belongs to organizer
        $stmt = $db->prepare("SELECT id FROM announcements WHERE id = ? AND organizer_id = ?");
        $stmt->execute([$announcementId, $userId]);
        
        if (!$stmt->fetch()) {
            Response::error('Announcement not found or permission denied', 404);
        }
        
        // Build update query
        $updateFields = [];
        $updateParams = [];
        
        if (isset($input['title'])) {
            $updateFields[] = "title = ?";
            $updateParams[] = trim($input['title']);
        }
        
        if (isset($input['message'])) {
            $updateFields[] = "message = ?";
            $updateParams[] = trim($input['message']);
        }
        
        if (isset($input['priority'])) {
            $updateFields[] = "priority = ?";
            $updateParams[] = $input['priority'];
        }
        
        if (isset($input['is_active'])) {
            $updateFields[] = "is_active = ?";
            $updateParams[] = (bool)$input['is_active'];
        }
        
        if (empty($updateFields)) {
            Response::error('No fields to update', 400);
        }
        
        $updateFields[] = "updated_at = NOW()";
        $updateParams[] = $announcementId;
        
        $updateQuery = "UPDATE announcements SET " . implode(', ', $updateFields) . " WHERE id = ?";
        $stmt = $db->prepare($updateQuery);
        
        if ($stmt->execute($updateParams)) {
            Response::success(['announcement_id' => $announcementId], 'Announcement updated successfully');
        } else {
            Response::error('Failed to update announcement', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'DELETE') {
        // DELETE ANNOUNCEMENT
        
        $announcementId = $_GET['announcement_id'] ?? null;
        
        if (!$announcementId) {
            Response::error('Announcement ID is required', 400);
        }
        
        $announcementId = (int)$announcementId;
        
        // Verify announcement belongs to organizer
        $stmt = $db->prepare("SELECT id, title FROM announcements WHERE id = ? AND organizer_id = ?");
        $stmt->execute([$announcementId, $userId]);
        $announcement = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$announcement) {
            Response::error('Announcement not found or permission denied', 404);
        }
        
        // Delete announcement
        $stmt = $db->prepare("DELETE FROM announcements WHERE id = ?");
        
        if ($stmt->execute([$announcementId])) {
            Response::success([
                'announcement_id' => $announcementId,
                'title' => $announcement['title']
            ], 'Announcement deleted successfully');
        } else {
            Response::error('Failed to delete announcement', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
