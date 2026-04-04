<?php
// HiveHub Control System - Admin College Management
require_once '../config/config.php';
require_once '../config/database.php';
require_once '../utils/Response.php';

// Allow GET, POST, PUT, DELETE requests
if (!in_array($_SERVER['REQUEST_METHOD'], ['GET', 'POST', 'PUT', 'DELETE'])) {
    Response::error('Only GET, POST, PUT, and DELETE methods allowed', 405);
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
    
    // Check if user is admin
    if ($userRole !== 'admin') {
        Response::error('Access denied. Admins only.', 403);
    }
    
    // Database connection
    $db = getDB();
    
    // Verify user exists and is active admin
    $stmt = $db->prepare("SELECT id, role, status FROM users WHERE id = ? AND role = 'admin' AND status = 'active'");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if (!$user) {
        Response::error('User not found or inactive', 401);
    }
    
    // Handle different HTTP methods
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        // FETCH ALL COLLEGES
        $stmt = $db->prepare("
            SELECT 
                id,
                name,
                code,
                location,
                contact_email,
                contact_phone,
                is_active,
                total_students,
                total_organizers,
                total_events,
                created_at,
                updated_at
            FROM colleges 
            ORDER BY name ASC
        ");
        
        $stmt->execute();
        $colleges = $stmt->fetchAll(PDO::FETCH_ASSOC);
        
        // Format colleges data
        $formattedColleges = [];
        foreach ($colleges as $college) {
            $formattedColleges[] = [
                'id' => (int)$college['id'],
                'name' => $college['name'],
                'code' => $college['code'],
                'location' => $college['location'],
                'contact_email' => $college['contact_email'],
                'contact_phone' => $college['contact_phone'],
                'is_active' => (bool)$college['is_active'],
                'status' => $college['is_active'] ? 'active' : 'blocked',
                'statistics' => [
                    'total_students' => (int)$college['total_students'],
                    'total_organizers' => (int)$college['total_organizers'],
                    'total_events' => (int)$college['total_events']
                ],
                'created_at' => $college['created_at'],
                'updated_at' => $college['updated_at']
            ];
        }
        
        $responseData = [
            'colleges' => $formattedColleges,
            'total_colleges' => count($formattedColleges),
            'active_colleges' => count(array_filter($formattedColleges, function($c) { return $c['is_active']; })),
            'blocked_colleges' => count(array_filter($formattedColleges, function($c) { return !$c['is_active']; }))
        ];
        
        Response::success($responseData, 'Colleges retrieved successfully');
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
        // CREATE NEW COLLEGE
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input) {
            Response::error('Invalid JSON input', 400);
        }
        
        // Validate required fields
        $requiredFields = ['name', 'code', 'location'];
        $errors = [];
        
        foreach ($requiredFields as $field) {
            if (!isset($input[$field]) || empty(trim($input[$field]))) {
                $errors[$field] = ucfirst(str_replace('_', ' ', $field)) . ' is required';
            }
        }
        
        if (!empty($errors)) {
            Response::error('Validation failed', 422, $errors);
        }
        
        // Sanitize and prepare data
        $name = trim($input['name']);
        $code = strtoupper(trim($input['code']));
        $location = trim($input['location']);
        $contactEmail = isset($input['contact_email']) ? trim($input['contact_email']) : null;
        $contactPhone = isset($input['contact_phone']) ? trim($input['contact_phone']) : null;
        $isActive = isset($input['is_active']) ? (bool)$input['is_active'] : true;
        
        // Check if college code already exists
        $stmt = $db->prepare("SELECT id FROM colleges WHERE code = ?");
        $stmt->execute([$code]);
        if ($stmt->fetch()) {
            Response::error('College code already exists. Please use a different code.', 409);
        }
        
        // Check if college name already exists
        $stmt = $db->prepare("SELECT id FROM colleges WHERE name = ?");
        $stmt->execute([$name]);
        if ($stmt->fetch()) {
            Response::error('College name already exists. Please use a different name.', 409);
        }
        
        // Insert new college
        $stmt = $db->prepare("
            INSERT INTO colleges (name, code, location, contact_email, contact_phone, is_active, created_at, updated_at) 
            VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())
        ");
        
        if ($stmt->execute([$name, $code, $location, $contactEmail, $contactPhone, $isActive])) {
            $collegeId = $db->lastInsertId();
            
            $responseData = [
                'id' => (int)$collegeId,
                'name' => $name,
                'code' => $code,
                'location' => $location,
                'contact_email' => $contactEmail,
                'contact_phone' => $contactPhone,
                'is_active' => $isActive,
                'status' => $isActive ? 'active' : 'blocked',
                'created_at' => date('Y-m-d H:i:s')
            ];
            
            Response::success($responseData, 'College created successfully', 201);
        } else {
            Response::error('Failed to create college', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
        // UPDATE COLLEGE DETAILS
        $input = json_decode(file_get_contents('php://input'), true);
        
        if (!$input || !isset($input['id'])) {
            Response::error('College ID is required for update', 400);
        }
        
        $collegeId = (int)$input['id'];
        
        // Check if college exists
        $stmt = $db->prepare("SELECT id, name, code FROM colleges WHERE id = ?");
        $stmt->execute([$collegeId]);
        $college = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$college) {
            Response::error('College not found', 404);
        }
        
        // Prepare update fields
        $updateFields = [];
        $updateParams = [];
        
        $allowedFields = ['name', 'code', 'location', 'contact_email', 'contact_phone', 'is_active'];
        
        foreach ($allowedFields as $field) {
            if (isset($input[$field])) {
                if ($field === 'is_active') {
                    $updateFields[] = "is_active = ?";
                    $updateParams[] = (bool)$input[$field];
                } elseif ($field === 'code') {
                    $code = strtoupper(trim($input[$field]));
                    // Check if new code conflicts with existing college
                    if ($code !== $college['code']) {
                        $stmt = $db->prepare("SELECT id FROM colleges WHERE code = ? AND id != ?");
                        $stmt->execute([$code, $collegeId]);
                        if ($stmt->fetch()) {
                            Response::error('College code already exists. Please use a different code.', 409);
                        }
                    }
                    $updateFields[] = "code = ?";
                    $updateParams[] = $code;
                } else {
                    $updateFields[] = "$field = ?";
                    $updateParams[] = trim($input[$field]);
                }
            }
        }
        
        if (empty($updateFields)) {
            Response::error('No valid fields to update', 400);
        }
        
        // Add updated timestamp
        $updateFields[] = "updated_at = NOW()";
        $updateParams[] = $collegeId;
        
        // Update college
        $updateQuery = "UPDATE colleges SET " . implode(', ', $updateFields) . " WHERE id = ?";
        $stmt = $db->prepare($updateQuery);
        
        if ($stmt->execute($updateParams)) {
            // Get updated college data
            $stmt = $db->prepare("SELECT * FROM colleges WHERE id = ?");
            $stmt->execute([$collegeId]);
            $updatedCollege = $stmt->fetch(PDO::FETCH_ASSOC);
            
            $responseData = [
                'id' => (int)$updatedCollege['id'],
                'name' => $updatedCollege['name'],
                'code' => $updatedCollege['code'],
                'location' => $updatedCollege['location'],
                'contact_email' => $updatedCollege['contact_email'],
                'contact_phone' => $updatedCollege['contact_phone'],
                'is_active' => (bool)$updatedCollege['is_active'],
                'status' => $updatedCollege['is_active'] ? 'active' : 'blocked',
                'updated_at' => $updatedCollege['updated_at']
            ];
            
            Response::success($responseData, 'College updated successfully');
        } else {
            Response::error('Failed to update college', 500);
        }
        
    } elseif ($_SERVER['REQUEST_METHOD'] === 'DELETE') {
        // CHANGE COLLEGE STATUS (we'll use this to block/unblock instead of actual delete)
        $collegeId = $_GET['id'] ?? null;
        
        if (!$collegeId) {
            Response::error('College ID is required', 400);
        }
        
        $collegeId = (int)$collegeId;
        
        // Check if college exists
        $stmt = $db->prepare("SELECT id, name, is_active FROM colleges WHERE id = ?");
        $stmt->execute([$collegeId]);
        $college = $stmt->fetch(PDO::FETCH_ASSOC);
        
        if (!$college) {
            Response::error('College not found', 404);
        }
        
        // Toggle college status (active/blocked)
        $newStatus = !$college['is_active'];
        $stmt = $db->prepare("UPDATE colleges SET is_active = ?, updated_at = NOW() WHERE id = ?");
        
        if ($stmt->execute([$newStatus, $collegeId])) {
            $responseData = [
                'id' => $collegeId,
                'name' => $college['name'],
                'previous_status' => $college['is_active'] ? 'active' : 'blocked',
                'new_status' => $newStatus ? 'active' : 'blocked',
                'is_active' => $newStatus,
                'updated_at' => date('Y-m-d H:i:s')
            ];
            
            $message = $newStatus ? 'College activated successfully' : 'College blocked successfully';
            Response::success($responseData, $message);
        } else {
            Response::error('Failed to update college status', 500);
        }
    }
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}