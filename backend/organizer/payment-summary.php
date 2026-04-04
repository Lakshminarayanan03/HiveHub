<?php
// HiveHub Control System - Organizer Payment Summary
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
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active organizer
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'organizer' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Calculate total revenue (using default fee of 0 since fee column doesn't exist)
    // This would be: SUM(e.fee * registration_count) if fee column existed
    $stmt = $db->prepare("
        SELECT COUNT(*) as total_registrations
        FROM event_registrations er
        JOIN events e ON er.event_id = e.id
        WHERE e.organizer_id = ? AND er.status = 'registered'
    ");
    $stmt->execute([$userId]);
    $totalRegistrations = (int)$stmt->fetch(PDO::FETCH_ASSOC)['total_registrations'];
    
    // Since fee column doesn't exist, we'll use a default fee of 0
    $totalRevenue = 0.00;
    
    // Get recent transactions (simulated since we don't have a transactions table)
    // In a real system, this would fetch from a payments/transactions table
    $stmt = $db->prepare("
        SELECT 
            e.id as event_id,
            e.title as event_title,
            er.registration_date as transaction_date,
            u.first_name,
            u.last_name,
            u.email
        FROM event_registrations er
        JOIN events e ON er.event_id = e.id
        JOIN users u ON er.user_id = u.id
        WHERE e.organizer_id = ? AND er.status = 'registered'
        ORDER BY er.registration_date DESC
        LIMIT 10
    ");
    $stmt->execute([$userId]);
    $recentTransactions = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format recent transactions
    $formattedTransactions = [];
    foreach ($recentTransactions as $transaction) {
        $formattedTransactions[] = [
            'transaction_id' => 'TXN_' . $transaction['event_id'] . '_' . strtotime($transaction['transaction_date']),
            'event_id' => (int)$transaction['event_id'],
            'event_title' => $transaction['event_title'],
            'student_name' => $transaction['first_name'] . ' ' . $transaction['last_name'],
            'student_email' => $transaction['email'],
            'amount' => 0.00, // Default since fee column doesn't exist
            'transaction_date' => date('Y-m-d H:i:s', strtotime($transaction['transaction_date'])),
            'status' => 'completed',
            'payment_method' => 'registration' // Default value
        ];
    }
    
    // Response data
    $responseData = [
        'total_revenue' => $totalRevenue,
        'recent_transactions' => $formattedTransactions,
        'summary' => [
            'total_transactions' => count($formattedTransactions),
            'total_registrations' => $totalRegistrations,
            'average_transaction_value' => $totalRegistrations > 0 ? ($totalRevenue / $totalRegistrations) : 0.00
        ]
    ];
    
    Response::success($responseData, 'Payment summary retrieved successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}