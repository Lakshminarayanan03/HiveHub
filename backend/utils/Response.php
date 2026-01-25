<?php
// HiveHub Control System - Response Handler

class Response {
    
    public static function success($data = null, $message = 'Success', $code = 200) {
        self::sendResponse(true, $message, $data, $code);
    }
    
    public static function error($message = 'Error occurred', $code = 400, $errors = null) {
        self::sendResponse(false, $message, null, $code, $errors);
    }
    
    public static function unauthorized($message = 'Unauthorized access') {
        self::sendResponse(false, $message, null, 401);
    }
    
    public static function forbidden($message = 'Access forbidden') {
        self::sendResponse(false, $message, null, 403);
    }
    
    public static function notFound($message = 'Resource not found') {
        self::sendResponse(false, $message, null, 404);
    }
    
    public static function validationError($errors, $message = 'Validation failed') {
        self::sendResponse(false, $message, null, 422, $errors);
    }
    
    public static function serverError($message = 'Internal server error') {
        self::sendResponse(false, $message, null, 500);
    }
    
    private static function sendResponse($success, $message, $data = null, $code = 200, $errors = null) {
        http_response_code($code);
        
        $response = [
            'success' => $success,
            'message' => $message,
            'timestamp' => date('Y-m-d H:i:s'),
            'system' => SYSTEM_NAME,
            'version' => API_VERSION
        ];
        
        if ($data !== null) {
            $response['data'] = $data;
        }
        
        if ($errors !== null) {
            $response['errors'] = $errors;
        }
        
        // Log the response for monitoring
        self::logResponse($response, $code);
        
        echo json_encode($response, JSON_PRETTY_PRINT);
        exit;
    }
    
    private static function logResponse($response, $code) {
        $logData = [
            'timestamp' => date('Y-m-d H:i:s'),
            'ip' => $_SERVER['REMOTE_ADDR'] ?? 'unknown',
            'method' => $_SERVER['REQUEST_METHOD'] ?? 'unknown',
            'endpoint' => $_SERVER['REQUEST_URI'] ?? 'unknown',
            'status_code' => $code,
            'success' => $response['success']
        ];
        
        // Only log errors and important events
        if (!$response['success'] || $code >= 400) {
            error_log('API Response: ' . json_encode($logData));
        }
    }
}
?>