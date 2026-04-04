<?php
// HiveHub - Verify Razorpay Payment
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';
require_once '../utils/Env.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    Response::error('Only POST method allowed', 405);
}

try {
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
    
    $tokenData = base64_decode($token);
    $tokenParts = explode(':', $tokenData);
    
    if (count($tokenParts) < 3) {
        Response::error('Invalid token format', 401);
    }
    
    $userId = $tokenParts[0];
    
    $db = getDB();
    
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input || !isset($input['razorpay_order_id']) || !isset($input['razorpay_payment_id']) || !isset($input['razorpay_signature'])) {
        Response::error('Payment details are required', 400);
    }
    
    $orderId = $input['razorpay_order_id'];
    $paymentId = $input['razorpay_payment_id'];
    $signature = $input['razorpay_signature'];
    
    // Get registration
    $stmt = $db->prepare("SELECT id, event_id, user_id, amount_paid FROM event_registrations WHERE razorpay_order_id = ? AND user_id = ?");
    $stmt->execute([$orderId, $userId]);
    $registration = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$registration) {
        Response::error('Registration not found', 404);
    }
    
    // Verify signature
    $keySecret = Env::get('RAZORPAY_KEY_SECRET');
    $expectedSignature = hash_hmac('sha256', $orderId . '|' . $paymentId, $keySecret);
    
    if ($signature !== $expectedSignature) {
        // Update registration status to CANCELLED (payment failed)
        $db->prepare("
            UPDATE event_registrations 
            SET status = 'cancelled', payment_status = 'failed' 
            WHERE id = ?
        ")->execute([$registration['id']]);
        
        $db->prepare("
            UPDATE payments 
            SET status = 'failed', error_description = 'Invalid signature' 
            WHERE razorpay_order_id = ?
        ")->execute([$orderId]);
        
        Response::error('Payment verification failed. Registration status: Cancelled', 400);
    }
    
    // Update registration to CONFIRMED (payment successful)
    $stmt = $db->prepare("
        UPDATE event_registrations 
        SET status = 'registered',
            payment_status = 'paid', 
            razorpay_payment_id = ?, 
            razorpay_signature = ?,
            payment_date = NOW()
        WHERE id = ?
    ");
    $stmt->execute([$paymentId, $signature, $registration['id']]);
    
    // Update payment record
    $stmt = $db->prepare("
        UPDATE payments 
        SET razorpay_payment_id = ?, 
            razorpay_signature = ?, 
            status = 'captured',
            updated_at = NOW()
        WHERE razorpay_order_id = ?
    ");
    $stmt->execute([$paymentId, $signature, $orderId]);
    
    // Update event participant count
    $db->prepare("UPDATE events SET current_participants = current_participants + 1 WHERE id = ?")->execute([$registration['event_id']]);
    
    Response::success([
        'registration_id' => (int)$registration['id'],
        'event_id' => (int)$registration['event_id'],
        'registration_status' => 'Confirmed',
        'payment_status' => 'paid',
        'amount_paid' => (float)$registration['amount_paid'],
        'payment_id' => $paymentId,
        'verified_at' => date('Y-m-d H:i:s')
    ], 'Payment verified successfully. Registration status: Confirmed');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
