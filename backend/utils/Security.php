<?php
// HiveHub Control System - Security Utilities

class Security {
    
    public static function hashPassword($password) {
        return password_hash($password, PASSWORD_DEFAULT);
    }
    
    public static function verifyPassword($password, $hash) {
        return password_verify($password, $hash);
    }
    
    public static function generateToken($userId, $role) {
        $payload = [
            'user_id' => $userId,
            'role' => $role,
            'issued_at' => time(),
            'expires_at' => time() + SESSION_TIMEOUT,
            'system' => SYSTEM_NAME
        ];
        
        return base64_encode(json_encode($payload));
    }
    
    public static function validateToken($token) {
        try {
            $payload = json_decode(base64_decode($token), true);
            
            if (!$payload || !isset($payload['expires_at'])) {
                return false;
            }
            
            if ($payload['expires_at'] < time()) {
                return false; // Token expired
            }
            
            return $payload;
        } catch (Exception $e) {
            return false;
        }
    }
    
    public static function sanitizeInput($input) {
        if (is_array($input)) {
            return array_map([self::class, 'sanitizeInput'], $input);
        }
        
        return htmlspecialchars(trim($input), ENT_QUOTES, 'UTF-8');
    }
    
    public static function validateEmail($email) {
        return filter_var($email, FILTER_VALIDATE_EMAIL) !== false;
    }
    
    public static function validatePassword($password) {
        // At least 6 characters, 1 letter, 1 number
        return strlen($password) >= 6 && 
               preg_match('/[A-Za-z]/', $password) && 
               preg_match('/[0-9]/', $password);
    }
    
    public static function checkLoginAttempts($email) {
        // Simple file-based tracking for XAMPP
        $attemptsFile = __DIR__ . '/../logs/login_attempts.json';
        
        if (!file_exists($attemptsFile)) {
            return true; // No attempts recorded
        }
        
        $attempts = json_decode(file_get_contents($attemptsFile), true) ?: [];
        $userAttempts = $attempts[$email] ?? [];
        
        // Clean old attempts
        $cutoff = time() - LOCKOUT_TIME;
        $userAttempts = array_filter($userAttempts, function($timestamp) use ($cutoff) {
            return $timestamp > $cutoff;
        });
        
        return count($userAttempts) < MAX_LOGIN_ATTEMPTS;
    }
    
    public static function recordLoginAttempt($email, $success = false) {
        $attemptsFile = __DIR__ . '/../logs/login_attempts.json';
        $attempts = [];
        
        if (file_exists($attemptsFile)) {
            $attempts = json_decode(file_get_contents($attemptsFile), true) ?: [];
        }
        
        if ($success) {
            // Clear attempts on successful login
            unset($attempts[$email]);
        } else {
            // Record failed attempt
            if (!isset($attempts[$email])) {
                $attempts[$email] = [];
            }
            $attempts[$email][] = time();
        }
        
        // Ensure logs directory exists
        $logsDir = dirname($attemptsFile);
        if (!is_dir($logsDir)) {
            mkdir($logsDir, 0755, true);
        }
        
        file_put_contents($attemptsFile, json_encode($attempts));
    }
    
    public static function logActivity($userId, $action, $details = null) {
        $logEntry = [
            'timestamp' => date('Y-m-d H:i:s'),
            'user_id' => $userId,
            'action' => $action,
            'ip' => $_SERVER['REMOTE_ADDR'] ?? 'unknown',
            'user_agent' => $_SERVER['HTTP_USER_AGENT'] ?? 'unknown',
            'details' => $details
        ];
        
        $logFile = __DIR__ . '/../logs/activity_' . date('Y-m') . '.log';
        $logsDir = dirname($logFile);
        
        if (!is_dir($logsDir)) {
            mkdir($logsDir, 0755, true);
        }
        
        file_put_contents($logFile, json_encode($logEntry) . "\n", FILE_APPEND | LOCK_EX);
    }
}
?>