<?php
// HiveHub - Dialogflow Chatbot Integration
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';
require_once '../utils/Env.php';

/**
 * Get access token from Google Service Account credentials
 */
function getDialogflowAccessToken($credentialsPath) {
    try {
        $credentials = json_decode(file_get_contents($credentialsPath), true);
        
        if (!$credentials || !isset($credentials['private_key']) || !isset($credentials['client_email'])) {
            return null;
        }
        
        // Create JWT
        $now = time();
        $header = json_encode(['alg' => 'RS256', 'typ' => 'JWT']);
        $payload = json_encode([
            'iss' => $credentials['client_email'],
            'scope' => 'https://www.googleapis.com/auth/dialogflow',
            'aud' => 'https://oauth2.googleapis.com/token',
            'iat' => $now,
            'exp' => $now + 3600
        ]);
        
        $base64UrlHeader = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($header));
        $base64UrlPayload = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($payload));
        
        $signature = '';
        openssl_sign(
            $base64UrlHeader . '.' . $base64UrlPayload,
            $signature,
            $credentials['private_key'],
            'SHA256'
        );
        
        $base64UrlSignature = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($signature));
        $jwt = $base64UrlHeader . '.' . $base64UrlPayload . '.' . $base64UrlSignature;
        
        // Exchange JWT for access token
        $ch = curl_init('https://oauth2.googleapis.com/token');
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, http_build_query([
            'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
            'assertion' => $jwt
        ]));
        
        $response = curl_exec($ch);
        curl_close($ch);
        
        $tokenData = json_decode($response, true);
        return $tokenData['access_token'] ?? null;
        
    } catch (Exception $e) {
        error_log("Error getting Dialogflow token: " . $e->getMessage());
        return null;
    }
}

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
    
    $db = getDB();
    
    // Verify user
    $stmt = $db->prepare("SELECT id, first_name, role FROM users WHERE id = ? AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Get input
    $input = json_decode(file_get_contents('php://input'), true);
    
    if (!$input || !isset($input['query'])) {
        Response::error('Query is required', 400);
    }
    
    $userQuery = trim($input['query']);
    $sessionId = $input['session_id'] ?? 'session_' . $userId;
    
    if (empty($userQuery)) {
        Response::error('Query cannot be empty', 400);
    }
    
    // Get Dialogflow credentials
    $projectId = Env::get('DIALOGFLOW_PROJECT_ID');
    $credentialsPath = Env::get('DIALOGFLOW_CREDENTIALS_PATH');
    
    if (!$projectId || !$credentialsPath) {
        Response::error('Chatbot not configured', 500);
    }
    
    // Build full path to credentials file
    $fullCredentialsPath = dirname(__DIR__) . '/' . $credentialsPath;
    
    if (!file_exists($fullCredentialsPath)) {
        Response::error('Chatbot credentials file not found', 500);
    }
    
    // Get access token from service account
    $accessToken = getDialogflowAccessToken($fullCredentialsPath);
    
    if (!$accessToken) {
        Response::error('Failed to get chatbot access token', 500);
    }
    
    // Prepare Dialogflow request
    $dialogflowUrl = "https://dialogflow.googleapis.com/v2/projects/{$projectId}/agent/sessions/{$sessionId}:detectIntent";
    
    $requestData = [
        'queryInput' => [
            'text' => [
                'text' => $userQuery,
                'languageCode' => 'en'
            ]
        ],
        'queryParams' => [
            'payload' => [
                'user_id' => $userId,
                'user_role' => $userRole,
                'user_name' => $user['first_name']
            ]
        ]
    ];
    
    // Call Dialogflow API
    $ch = curl_init($dialogflowUrl);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($requestData));
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        'Content-Type: application/json',
        'Authorization: Bearer ' . $accessToken
    ]);
    
    $response = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    
    if ($httpCode !== 200) {
        error_log("Dialogflow API error: " . $response);
        Response::error('Chatbot service unavailable', 500);
    }
    
    $dialogflowResponse = json_decode($response, true);
    
    // Extract response
    $queryResult = $dialogflowResponse['queryResult'] ?? [];
    $fulfillmentText = $queryResult['fulfillmentText'] ?? 'Sorry, I did not understand that.';
    $intent = $queryResult['intent']['displayName'] ?? 'Unknown';
    $confidence = $queryResult['intentDetectionConfidence'] ?? 0;
    
    // Log conversation
    $db->prepare("
        INSERT INTO chatbot_logs (user_id, user_query, bot_response, intent, confidence, created_at) 
        VALUES (?, ?, ?, ?, ?, NOW())
    ")->execute([$userId, $userQuery, $fulfillmentText, $intent, $confidence]);
    
    Response::success([
        'query' => $userQuery,
        'response' => $fulfillmentText,
        'intent' => $intent,
        'confidence' => round($confidence * 100, 2),
        'session_id' => $sessionId,
        'timestamp' => date('Y-m-d H:i:s')
    ], 'Chatbot response generated');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}
?>
