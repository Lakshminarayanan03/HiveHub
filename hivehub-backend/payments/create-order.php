<?php
// HiveHub - Create Razorpay Order for Event Registration
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';
require_once '../utils/Env.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    Response::error('Only POST method allowed', 405);
}

try {
    // Get authorization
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
    
    if ($userRole !== 'student') {
        Response::error('Access denied. Students only.', 403);
    }
    
    $db = getDB();
    
    // Verify user
    $stmt = $db->prepare("SELECT id, email, first_name, last_name FROM users WHERE id = ? AND role = 'student' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Get input
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input || !isset($input['event_id'])) {
        Response::error('Event ID is required', 400);
    }
    
    $eventId = (int)$input['event_id'];
    
    // Get event details
    $stmt = $db->prepare("SELECT id, title, fee, max_participants, current_participants FROM events WHERE id = ? AND status = 'approved'");
    $stmt->execute([$eventId]);
    $event = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$event) {
        Response::error('Event not found or not available for registration', 404);
    }
    
    // Check if already registered
    $stmt = $db->prepare("SELECT id FROM event_registrations WHERE event_id = ? AND user_id = ?");
    $stmt->execute([$eventId, $userId]);
    if ($stmt->fetch()) {
        Response::error('Already registered for this event', 400);
    }
    
    // Check capacity
    if ($event['max_participants'] && $event['current_participants'] >= $event['max_participants']) {
        Response::error('Event is full', 400);
    }
    
    $amount = (float)$event['fee'];
    
    // If event is free, register directly without payment
    if ($amount == 0) {
        $stmt = $db->prepare("
            INSERT INTO event_registrations (event_id, user_id, status, payment_status, registration_date) 
            VALUES (?, ?, 'registered', 'paid', NOW())
        ");
        
        if ($stmt->execute([$eventId, $userId])) {
            // Update participant count
            $db->prepare("UPDATE events SET current_participants = current_participants + 1 WHERE id = ?")->execute([$eventId]);
            
            Response::success([
                'registration_id' => (int)$db->lastInsertId(),
                'event_id' => $eventId,
                'event_title' => $event['title'],
                'amount' => 0,
                'payment_required' => false,
                'registration_status' => 'registered',
                'status' => 'Confirmed'
            ], 'Registration successful (Free event)', 201);
        } else {
            Response::error('Failed to register', 500);
        }
    }
    
    // Create registration with PENDING status (waiting for payment)
    $stmt = $db->prepare("
        INSERT INTO event_registrations (event_id, user_id, status, payment_status, amount_paid, registration_date) 
        VALUES (?, ?, 'waitlisted', 'pending', ?, NOW())
    ");
    $stmt->execute([$eventId, $userId, $amount]);
    $registrationId = $db->lastInsertId();
    
    // Get Razorpay credentials
    $keyId = Env::get('RAZORPAY_KEY_ID');
    $keySecret = Env::get('RAZORPAY_KEY_SECRET');
    
    if (!$keyId || !$keySecret) {
        Response::error('Payment gateway not configured', 500);
    }
    
    // Create Razorpay order
    $orderData = [
        'amount' => $amount * 100, // Convert to paise
        'currency' => 'INR',
        'receipt' => 'reg_' . $registrationId,
        'notes' => [
            'event_id' => $eventId,
            'user_id' => $userId,
            'registration_id' => $registrationId,
            'event_title' => $event['title']
        ]
    ];
    
    $ch = curl_init('https://api.razorpay.com/v1/orders');
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($orderData));
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        'Content-Type: application/json',
        'Authorization: Basic ' . base64_encode($keyId . ':' . $keySecret)
    ]);
    
    $response = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    
    if ($httpCode !== 200) {
        Response::error('Failed to create payment order', 500);
    }
    
    $razorpayOrder = json_decode($response, true);
    
    // Save order details
    $stmt = $db->prepare("
        UPDATE event_registrations 
        SET razorpay_order_id = ? 
        WHERE id = ?
    ");
    $stmt->execute([$razorpayOrder['id'], $registrationId]);
    
    // Create payment record
    $stmt = $db->prepare("
        INSERT INTO payments (registration_id, event_id, user_id, razorpay_order_id, amount, currency, status) 
        VALUES (?, ?, ?, ?, ?, 'INR', 'created')
    ");
    $stmt->execute([$registrationId, $eventId, $userId, $razorpayOrder['id'], $amount]);
    
    Response::success([
        'registration_id' => (int)$registrationId,
        'event_id' => $eventId,
        'event_title' => $event['title'],
        'amount' => $amount,
        'currency' => 'INR',
        'payment_required' => true,
        'registration_status' => 'Pending',
        'razorpay_order_id' => $razorpayOrder['id'],
        'razorpay_key_id' => $keyId,
        'user_details' => [
            'name' => $user['first_name'] . ' ' . $user['last_name'],
            'email' => $user['email']
        ]
    ], 'Payment order created successfully. Status: Pending', 201);
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
