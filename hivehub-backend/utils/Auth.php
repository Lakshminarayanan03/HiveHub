<?php
// HiveHub Control System - Authentication Middleware Helper

require_once __DIR__ . '/Security.php';
require_once __DIR__ . '/Response.php';

class Auth {
    /**
     * Authenticate request and return user data
     */
    public static function authenticate($requiredRole = null) {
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
        
        $payload = Security::verifyToken($token);
        
        if (!$payload) {
            Response::error('Invalid or expired token', 401);
        }
        
        // Use 'id' from the token payload (standardized)
        $userId = $payload['id'] ?? null;
        
        if ($requiredRole && $payload['role'] !== $requiredRole) {
            Response::error('Access denied. ' . ucfirst($requiredRole) . 's only.', 403);
        }
        
        return $payload;
    }
}
?>
