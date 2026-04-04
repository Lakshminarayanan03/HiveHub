<?php
// HiveHub Control System - Student Chat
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
    
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        $action = $_GET['action'] ?? 'conversations';
        
        if ($action === 'conversations') {
            // GET ALL CONVERSATIONS
            
            $stmt = $db->prepare("
                SELECT 
                    c.id as conversation_id,
                    c.last_message_at,
                    c.created_at,
                    CASE 
                        WHEN c.student1_id = ? THEN c.student2_id
                        ELSE c.student1_id
                    END as other_student_id,
                    CASE 
                        WHEN c.student1_id = ? THEN CONCAT(u2.first_name, ' ', u2.last_name)
                        ELSE CONCAT(u1.first_name, ' ', u1.last_name)
                    END as other_student_name,
                    CASE 
                        WHEN c.student1_id = ? THEN u2.profile_picture
                        ELSE u1.profile_picture
                    END as other_student_picture,
                    (SELECT COUNT(*) FROM messages 
                     WHERE conversation_id = c.id 
                     AND receiver_id = ? 
                     AND is_read = 0) as unread_count,
                    (SELECT message FROM messages 
                     WHERE conversation_id = c.id 
                     ORDER BY created_at DESC LIMIT 1) as last_message
                FROM conversations c
                JOIN users u1 ON c.student1_id = u1.id
                JOIN users u2 ON c.student2_id = u2.id
                WHERE c.student1_id = ? OR c.student2_id = ?
                ORDER BY c.last_message_at DESC
            ");
            
            $stmt->execute([$userId, $userId, $userId, $userId, $userId, $userId]);
            $conversations = $stmt->fetchAll(PDO::FETCH_ASSOC);
            
            $formattedConversations = [];
            foreach ($conversations as $conv) {
                $formattedConversations[] = [
                    'conversation_id' => (int)$conv['conversation_id'],
                    'other_student' => [
                        'id' => (int)$conv['other_student_id'],
                        'name' => $conv['other_student_name'],
                        'profile_picture' => $conv['other_student_picture']
                    ],
                    'last_message' => $conv['last_message'],
                    'last_message_at' => $conv['last_message_at'],
                    'unread_count' => (int)$conv['unread_count'],
                    'created_at' => $conv['created_at']
                ];
            }
            
            Response::success([
                'conversations' => $formattedConversations,
                'total_conversations' => count($formattedConversations)
            ], 'Conversations retrieved successfully');
            
        } elseif ($action === 'messages') {
            // GET MESSAGES FOR A CONVERSATION
            
            $conversationId = $_GET['conversation_id'] ?? null;
            
            if (!$conversationId) {
                Response::error('Conversation ID is required', 400);
            }
            
            // Verify user is part of this conversation
            $stmt = $db->prepare("
                SELECT id FROM conversations 
                WHERE id = ? AND (student1_id = ? OR student2_id = ?)
            ");
            $stmt->execute([$conversationId, $userId, $userId]);
            
            if (!$stmt->fetch()) {
                Response::error('Conversation not found or access denied', 404);
            }
            
            // Get messages
            $stmt = $db->prepare("
                SELECT 
                    m.id,
                    m.sender_id,
                    m.receiver_id,
                    m.message,
                    m.is_read,
                    m.read_at,
                    m.created_at,
                    CONCAT(u.first_name, ' ', u.last_name) as sender_name
                FROM messages m
                JOIN users u ON m.sender_id = u.id
                WHERE m.conversation_id = ?
                ORDER BY m.created_at ASC
            ");
            
            $stmt->execute([$conversationId]);
            $messages = $stmt->fetchAll(PDO::FETCH_ASSOC);
            
            // Mark messages as read
            $updateStmt = $db->prepare("
                UPDATE messages 
                SET is_read = 1, read_at = NOW() 
                WHERE conversation_id = ? AND receiver_id = ? AND is_read = 0
            ");
            $updateStmt->execute([$conversationId, $userId]);
            
            $formattedMessages = [];
            foreach ($messages as $msg) {
                $formattedMessages[] = [
                    'message_id' => (int)$msg['id'],
                    'sender_id' => (int)$msg['sender_id'],
                    'receiver_id' => (int)$msg['receiver_id'],
                    'sender_name' => $msg['sender_name'],
                    'message' => $msg['message'],
                    'is_mine' => (int)$msg['sender_id'] === (int)$userId,
                    'is_read' => (bool)$msg['is_read'],
                    'read_at' => $msg['read_at'],
                    'created_at' => $msg['created_at']
                ];
            }
            
            Response::success([
                'messages' => $formattedMessages,
                'total_messages' => count($formattedMessages)
            ], 'Messages retrieved successfully');
            
        } elseif ($action === 'students') {
            // GET LIST OF STUDENTS TO CONNECT WITH (respecting discoverability)
            
            $search = $_GET['search'] ?? '';
            
            $query = "
                SELECT 
                    u.id,
                    u.email,
                    CONCAT(u.first_name, ' ', u.last_name) as name,
                    u.college_name,
                    u.department,
                    u.profile_picture,
                    u.discoverability
                FROM users u
                WHERE u.role = 'student' 
                AND u.status = 'active'
                AND u.id != ?
                AND (
                    u.discoverability = 'all'
                    OR (u.discoverability = 'connections' AND EXISTS (
                        SELECT 1 FROM conversations c 
                        WHERE (c.student1_id = ? AND c.student2_id = u.id)
                        OR (c.student1_id = u.id AND c.student2_id = ?)
                    ))
                )
            ";
            
            $params = [$userId, $userId, $userId];
            
            if ($search) {
                $query .= " AND (u.first_name LIKE ? OR u.last_name LIKE ? OR u.email LIKE ?)";
                $searchTerm = "%$search%";
                $params[] = $searchTerm;
                $params[] = $searchTerm;
                $params[] = $searchTerm;
            }
            
            $query .= " ORDER BY u.first_name ASC LIMIT 50";
            
            $stmt = $db->prepare($query);
            $stmt->execute($params);
            $students = $stmt->fetchAll(PDO::FETCH_ASSOC);
            
            $formattedStudents = [];
            foreach ($students as $student) {
                // Check if already connected
                $connStmt = $db->prepare("
                    SELECT id FROM conversations 
                    WHERE (student1_id = ? AND student2_id = ?) 
                    OR (student1_id = ? AND student2_id = ?)
                ");
                $connStmt->execute([$userId, $student['id'], $student['id'], $userId]);
                $isConnected = $connStmt->fetch() !== false;
                
                $formattedStudents[] = [
                    'id' => (int)$student['id'],
                    'name' => $student['name'],
                    'email' => $student['email'],
                    'college_name' => $student['college_name'],
                    'department' => $student['department'],
                    'profile_picture' => $student['profile_picture'],
                    'is_connected' => $isConnected,
                    'discoverability' => $student['discoverability']
                ];
            }
            
            Response::success([
                'students' => $formattedStudents,
                'total_students' => count($formattedStudents)
            ], 'Students retrieved successfully');
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
        $action = $_POST['action'] ?? json_decode(file_get_contents('php://input'), true)['action'] ?? 'send';
        $input = json_decode(file_get_contents('php://input'), true);
        
        if ($action === 'send') {
            // SEND MESSAGE
            
            if (!isset($input['receiver_id']) || !isset($input['message'])) {
                Response::error('Receiver ID and message are required', 400);
            }
            
            $receiverId = (int)$input['receiver_id'];
            $message = trim($input['message']);
            
            if (empty($message)) {
                Response::error('Message cannot be empty', 400);
            }
            
            // Verify receiver is a student
            $stmt = $db->prepare("SELECT id FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
            $stmt->execute([$receiverId]);
            if (!$stmt->fetch()) {
                Response::error('Receiver not found or not a student', 404);
            }
            
            // Get or create conversation
            $stmt = $db->prepare("
                SELECT id FROM conversations 
                WHERE (student1_id = ? AND student2_id = ?) 
                OR (student1_id = ? AND student2_id = ?)
            ");
            $stmt->execute([$userId, $receiverId, $receiverId, $userId]);
            $conversation = $stmt->fetch(PDO::FETCH_ASSOC);
            
            if (!$conversation) {
                // Create new conversation
                $stmt = $db->prepare("
                    INSERT INTO conversations (student1_id, student2_id, last_message_at) 
                    VALUES (?, ?, NOW())
                ");
                $stmt->execute([min($userId, $receiverId), max($userId, $receiverId)]);
                $conversationId = $db->lastInsertId();
            } else {
                $conversationId = $conversation['id'];
                
                // Update last message time
                $stmt = $db->prepare("UPDATE conversations SET last_message_at = NOW() WHERE id = ?");
                $stmt->execute([$conversationId]);
            }
            
            // Insert message
            $stmt = $db->prepare("
                INSERT INTO messages (conversation_id, sender_id, receiver_id, message) 
                VALUES (?, ?, ?, ?)
            ");
            
            if ($stmt->execute([$conversationId, $userId, $receiverId, $message])) {
                $messageId = $db->lastInsertId();
                
                Response::success([
                    'message_id' => (int)$messageId,
                    'conversation_id' => (int)$conversationId,
                    'sender_id' => (int)$userId,
                    'receiver_id' => $receiverId,
                    'message' => $message,
                    'created_at' => date('Y-m-d H:i:s')
                ], 'Message sent successfully', 201);
            } else {
                Response::error('Failed to send message', 500);
            }
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
