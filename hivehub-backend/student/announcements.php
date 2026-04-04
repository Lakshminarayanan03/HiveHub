<?php
// HiveHub Control System - Student View Announcements
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET and POST requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['GET', 'POST'])) {
    Response::error('Only GET and POST methods allowed', 405);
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
    
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // GET ANNOUNCEMENTS FOR STUDENT'S REGISTERED EVENTS
        
        $eventId = $_GET['event_id'] ?? null;
        
        if ($eventId) {
            // Get announcements for specific event (only if student is registered)
            $stmt = $db->prepare("
                SELECT 
                    a.id,
                    a.event_id,
                    a.title,
                    a.message,
                    a.priority,
                    a.target_audience,
                    a.created_at,
                    a.sent_at,
                    e.title as event_title,
                    e.event_date,
                    CONCAT(u.first_name, ' ', u.last_name) as organizer_name,
                    er.status as registration_status,
                    ar.read_at,
                    CASE WHEN ar.id IS NOT NULL THEN 1 ELSE 0 END as is_read
                FROM announcements a
                JOIN events e ON a.event_id = e.id
                JOIN users u ON a.organizer_id = u.id
                JOIN event_registrations er ON er.event_id = a.event_id AND er.user_id = ?
                LEFT JOIN announcement_reads ar ON ar.announcement_id = a.id AND ar.user_id = ?
                WHERE a.event_id = ? 
                    AND a.is_active = 1
                    AND (
                        a.target_audience = 'all' 
                        OR (a.target_audience = 'registered' AND er.status = 'registered')
                        OR (a.target_audience = 'waitlisted' AND er.status = 'waitlisted')
                    )
                ORDER BY a.priority DESC, a.created_at DESC
            ");
            $stmt->execute([$userId, $userId, $eventId]);
            
        } else {
            // Get all announcements for all student's registered events
            $stmt = $db->prepare("
                SELECT 
                    a.id,
                    a.event_id,
                    a.title,
                    a.message,
                    a.priority,
                    a.target_audience,
                    a.created_at,
                    a.sent_at,
                    e.title as event_title,
                    e.event_date,
                    CONCAT(u.first_name, ' ', u.last_name) as organizer_name,
                    er.status as registration_status,
                    ar.read_at,
                    CASE WHEN ar.id IS NOT NULL THEN 1 ELSE 0 END as is_read
                FROM announcements a
                JOIN events e ON a.event_id = e.id
                JOIN users u ON a.organizer_id = u.id
                JOIN event_registrations er ON er.event_id = a.event_id AND er.user_id = ?
                LEFT JOIN announcement_reads ar ON ar.announcement_id = a.id AND ar.user_id = ?
                WHERE a.is_active = 1
                    AND (
                        a.target_audience = 'all' 
                        OR (a.target_audience = 'registered' AND er.status = 'registered')
                        OR (a.target_audience = 'waitlisted' AND er.status = 'waitlisted')
                    )
                ORDER BY a.priority DESC, a.created_at DESC
            ");
            $stmt->execute([$userId, $userId]);
        }
        
        $announcements = $stmt->fetchAll(PDO::FETCH_ASSOC);
        
        $formattedAnnouncements = [];
        $unreadCount = 0;
        
        foreach ($announcements as $ann) {
            $isRead = (bool)$ann['is_read'];
            if (!$isRead) $unreadCount++;
            
            $formattedAnnouncements[] = [
                'announcement_id' => (int)$ann['id'],
                'event_id' => (int)$ann['event_id'],
                'event_title' => $ann['event_title'],
                'event_date' => $ann['event_date'],
                'title' => $ann['title'],
                'message' => $ann['message'],
                'priority' => $ann['priority'],
                'organizer_name' => $ann['organizer_name'],
                'is_read' => $isRead,
                'read_at' => $ann['read_at'],
                'created_at' => $ann['created_at'],
                'sent_at' => $ann['sent_at'],
                'time_ago' => getTimeAgo($ann['created_at'])
            ];
        }
        
        $responseData = [
            'announcements' => $formattedAnnouncements,
            'total_announcements' => count($formattedAnnouncements),
            'unread_count' => $unreadCount
        ];
        
        Response::success($responseData, 'Announcements retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
        // MARK ANNOUNCEMENT AS READ
        
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input || !isset($input['announcement_id'])) {
            Response::error('Announcement ID is required', 400);
        }
        
        $announcementId = (int)$input['announcement_id'];
        
        // Verify student has access to this announcement (is registered for the event)
        $stmt = $db->prepare("
            SELECT a.id 
            FROM announcements a
            JOIN event_registrations er ON er.event_id = a.event_id
            WHERE a.id = ? AND er.user_id = ? AND a.is_active = 1
        ");
        $stmt->execute([$announcementId, $userId]);
        
        if (!$stmt->fetch()) {
            Response::error('Announcement not found or access denied', 404);
        }
        
        // Mark as read (insert or ignore if already read)
        $stmt = $db->prepare("
            INSERT INTO announcement_reads (announcement_id, user_id, read_at)
            VALUES (?, ?, NOW())
            ON DUPLICATE KEY UPDATE read_at = NOW()
        ");
        
        if ($stmt->execute([$announcementId, $userId])) {
            // Update read count in announcements table
            $db->prepare("
                UPDATE announcements 
                SET read_count = (SELECT COUNT(*) FROM announcement_reads WHERE announcement_id = ?)
                WHERE id = ?
            ")->execute([$announcementId, $announcementId]);
            
            Response::success([
                'announcement_id' => $announcementId,
                'marked_read' => true
            ], 'Announcement marked as read');
        } else {
            Response::error('Failed to mark announcement as read', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}

function getTimeAgo($timestamp) {
    $time = strtotime($timestamp);
    $diff = time() - $time;
    
    if ($diff < 60) return 'Just now';
    if ($diff < 3600) return floor($diff / 60) . ' minutes ago';
    if ($diff < 86400) return floor($diff / 3600) . ' hours ago';
    if ($diff < 604800) return floor($diff / 86400) . ' days ago';
    
    return date('M d, Y', $time);
}
?>
