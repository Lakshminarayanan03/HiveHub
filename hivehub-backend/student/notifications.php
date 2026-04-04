<?php
// HiveHub Control System - Student Notifications
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET requests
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
    
    // Decode token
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
    $stmt = $db->prepare("SELECT id FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
    $stmt->execute([$userId]);
    if (!$stmt->fetch()) {
        Response::error('User not found or inactive', 401);
    }
    
    // Get all notifications (announcements + chat messages)
    $notifications = [];
    
    // 1. Get unread announcements
    $announcementStmt = $db->prepare("
        SELECT 
            a.id,
            a.event_id,
            a.title,
            a.message,
            a.priority,
            a.created_at,
            e.title as event_title,
            CONCAT(u.first_name, ' ', u.last_name) as organizer_name,
            'announcement' as notification_type
        FROM announcements a
        JOIN events e ON a.event_id = e.id
        JOIN users u ON a.organizer_id = u.id
        JOIN event_registrations er ON er.event_id = a.event_id AND er.user_id = ?
        LEFT JOIN announcement_reads ar ON ar.announcement_id = a.id AND ar.user_id = ?
        WHERE a.is_active = 1
            AND ar.id IS NULL
            AND (
                a.target_audience = 'all' 
                OR (a.target_audience = 'registered' AND er.status = 'registered')
                OR (a.target_audience = 'waitlisted' AND er.status = 'waitlisted')
            )
        ORDER BY a.created_at DESC
        LIMIT 20
    ");
    
    $announcementStmt->execute([$userId, $userId]);
    $announcements = $announcementStmt->fetchAll(PDO::FETCH_ASSOC);
    
    foreach ($announcements as $ann) {
        $notifications[] = [
            'id' => 'announcement_' . $ann['id'],
            'type' => 'announcement',
            'title' => $ann['title'],
            'message' => substr($ann['message'], 0, 100) . (strlen($ann['message']) > 100 ? '...' : ''),
            'full_message' => $ann['message'],
            'priority' => $ann['priority'],
            'event_title' => $ann['event_title'],
            'event_id' => (int)$ann['event_id'],
            'from' => $ann['organizer_name'],
            'created_at' => $ann['created_at'],
            'timestamp' => strtotime($ann['created_at']),
            'time_ago' => getTimeAgo($ann['created_at']),
            'is_read' => false,
            'action_url' => '/student/announcements.php?event_id=' . $ann['event_id']
        ];
    }
    
    // 2. Get unread chat messages
    $messageStmt = $db->prepare("
        SELECT 
            m.id,
            m.conversation_id,
            m.sender_id,
            m.message,
            m.created_at,
            CONCAT(u.first_name, ' ', u.last_name) as sender_name,
            u.profile_picture as sender_picture,
            'chat' as notification_type
        FROM messages m
        JOIN users u ON m.sender_id = u.id
        WHERE m.receiver_id = ? 
            AND m.is_read = 0
        ORDER BY m.created_at DESC
        LIMIT 20
    ");
    
    $messageStmt->execute([$userId]);
    $messages = $messageStmt->fetchAll(PDO::FETCH_ASSOC);
    
    foreach ($messages as $msg) {
        $notifications[] = [
            'id' => 'message_' . $msg['id'],
            'type' => 'chat',
            'title' => 'New message from ' . $msg['sender_name'],
            'message' => substr($msg['message'], 0, 100) . (strlen($msg['message']) > 100 ? '...' : ''),
            'full_message' => $msg['message'],
            'priority' => 'normal',
            'conversation_id' => (int)$msg['conversation_id'],
            'sender_id' => (int)$msg['sender_id'],
            'from' => $msg['sender_name'],
            'sender_picture' => $msg['sender_picture'],
            'created_at' => $msg['created_at'],
            'timestamp' => strtotime($msg['created_at']),
            'time_ago' => getTimeAgo($msg['created_at']),
            'is_read' => false,
            'action_url' => '/student/chat.php?action=messages&conversation_id=' . $msg['conversation_id']
        ];
    }
    
    // Sort all notifications by timestamp (newest first)
    usort($notifications, function($a, $b) {
        return $b['timestamp'] - $a['timestamp'];
    });
    
    // Calculate counts
    $totalNotifications = count($notifications);
    $unreadAnnouncements = count($announcements);
    $unreadMessages = count($messages);
    
    // Get badge counts for different priorities
    $urgentCount = count(array_filter($notifications, function($n) {
        return $n['priority'] === 'urgent';
    }));
    
    $highCount = count(array_filter($notifications, function($n) {
        return $n['priority'] === 'high';
    }));
    
    $responseData = [
        'notifications' => $notifications,
        'summary' => [
            'total_unread' => $totalNotifications,
            'unread_announcements' => $unreadAnnouncements,
            'unread_messages' => $unreadMessages,
            'urgent_count' => $urgentCount,
            'high_priority_count' => $highCount
        ],
        'last_checked' => date('Y-m-d H:i:s')
    ];
    
    Response::success($responseData, 'Notifications retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}

function getTimeAgo($timestamp) {
    $time = strtotime($timestamp);
    $diff = time() - $time;
    
    if ($diff < 60) return 'Just now';
    if ($diff < 3600) return floor($diff / 60) . ' min ago';
    if ($diff < 86400) return floor($diff / 3600) . ' hr ago';
    if ($diff < 604800) return floor($diff / 86400) . ' days ago';
    
    return date('M d', $time);
}
?>
