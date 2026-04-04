<?php
// HiveHub Control System - Admin Report Analysis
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
    
    // 1. FETCH MONTHLY EVENT PARTICIPATION COUNTS
    $stmt = $db->prepare("
        SELECT 
            DATE_FORMAT(e.event_date, '%Y-%m') as month,
            DATE_FORMAT(e.event_date, '%M %Y') as month_name,
            COUNT(DISTINCT e.id) as total_events,
            COUNT(er.id) as total_registrations,
            COUNT(DISTINCT er.user_id) as unique_participants
        FROM events e
        LEFT JOIN event_registrations er ON e.id = er.event_id AND er.status = 'registered'
        WHERE e.status = 'approved' 
        AND e.event_date >= DATE_SUB(NOW(), INTERVAL 12 MONTH)
        GROUP BY DATE_FORMAT(e.event_date, '%Y-%m')
        ORDER BY month DESC
        LIMIT 12
    ");
    $stmt->execute();
    $monthlyParticipation = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format monthly participation data
    $formattedMonthlyData = [];
    foreach ($monthlyParticipation as $month) {
        $formattedMonthlyData[] = [
            'month' => $month['month'],
            'month_name' => $month['month_name'],
            'total_events' => (int)$month['total_events'],
            'total_registrations' => (int)$month['total_registrations'],
            'unique_participants' => (int)$month['unique_participants'],
            'avg_registrations_per_event' => $month['total_events'] > 0 ? 
                round($month['total_registrations'] / $month['total_events'], 1) : 0.0
        ];
    }
    
    // 2. FETCH REVENUE GROUPED BY EVENT CATEGORY
    $stmt = $db->prepare("
        SELECT 
            e.category,
            COUNT(e.id) as total_events,
            SUM(e.fee) as total_event_fees,
            AVG(e.fee) as avg_event_fee
        FROM events e
        WHERE e.status = 'approved'
        GROUP BY e.category
        ORDER BY total_event_fees DESC
    ");
    $stmt->execute();
    $categoryData = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Get registration counts and revenue for each category
    $formattedRevenueData = [];
    $totalRevenue = 0;
    
    foreach ($categoryData as $category) {
        // Get registration count for this category
        $regStmt = $db->prepare("
            SELECT COUNT(er.id) as total_registrations
            FROM event_registrations er
            JOIN events e ON er.event_id = e.id
            WHERE e.category = ? AND e.status = 'approved' AND er.status = 'registered'
        ");
        $regStmt->execute([$category['category']]);
        $regData = $regStmt->fetch(PDO::FETCH_ASSOC);
        
        // Calculate revenue for this category
        $revenueStmt = $db->prepare("
            SELECT SUM(e.fee) as category_revenue
            FROM events e
            JOIN event_registrations er ON e.id = er.event_id
            WHERE e.category = ? AND e.status = 'approved' AND er.status = 'registered'
        ");
        $revenueStmt->execute([$category['category']]);
        $revenueData = $revenueStmt->fetch(PDO::FETCH_ASSOC);
        
        $revenue = (float)($revenueData['category_revenue'] ?? 0);
        $totalRevenue += $revenue;
        $registrations = (int)($regData['total_registrations'] ?? 0);
        
        $formattedRevenueData[] = [
            'category' => $category['category'] ?? 'Uncategorized',
            'total_events' => (int)$category['total_events'],
            'total_registrations' => $registrations,
            'total_revenue' => $revenue,
            'avg_event_fee' => $category['avg_event_fee'] ? round((float)$category['avg_event_fee'], 2) : 0.00,
            'avg_registrations_per_event' => $category['total_events'] > 0 ? 
                round($registrations / $category['total_events'], 1) : 0.0,
            'revenue_percentage' => 0 // Will calculate after getting total
        ];
    }
    
    // Calculate revenue percentages
    foreach ($formattedRevenueData as &$category) {
        $category['revenue_percentage'] = $totalRevenue > 0 ? 
            round(($category['total_revenue'] / $totalRevenue) * 100, 1) : 0.0;
    }
    
    // 3. FETCH USER ENGAGEMENT STATISTICS
    
    // Define active user criteria (logged in within last 30 days)
    $activeThreshold = date('Y-m-d H:i:s', strtotime('-30 days'));
    
    // Get user engagement by role
    $stmt = $db->prepare("
        SELECT 
            role,
            COUNT(*) as total_users,
            SUM(CASE WHEN last_login >= ? OR last_login IS NULL THEN 0 ELSE 1 END) as inactive_users,
            SUM(CASE WHEN last_login >= ? THEN 1 ELSE 0 END) as active_users,
            AVG(login_count) as avg_login_count,
            MAX(last_login) as most_recent_login,
            MIN(created_at) as oldest_account
        FROM users
        WHERE status IN ('active', 'pending')
        GROUP BY role
        ORDER BY total_users DESC
    ");
    $stmt->execute([$activeThreshold, $activeThreshold]);
    $userEngagementByRole = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format user engagement data
    $formattedEngagementData = [];
    $totalUsers = 0;
    $totalActiveUsers = 0;
    $totalInactiveUsers = 0;
    
    foreach ($userEngagementByRole as $roleData) {
        $users = (int)$roleData['total_users'];
        $active = (int)$roleData['active_users'];
        $inactive = (int)$roleData['inactive_users'];
        
        $totalUsers += $users;
        $totalActiveUsers += $active;
        $totalInactiveUsers += $inactive;
        
        $formattedEngagementData[] = [
            'role' => $roleData['role'],
            'total_users' => $users,
            'active_users' => $active,
            'inactive_users' => $inactive,
            'activity_rate' => $users > 0 ? round(($active / $users) * 100, 1) : 0.0,
            'avg_login_count' => $roleData['avg_login_count'] ? 
                round((float)$roleData['avg_login_count'], 1) : 0.0,
            'most_recent_login' => $roleData['most_recent_login'],
            'oldest_account' => $roleData['oldest_account']
        ];
    }
    
    // Get additional engagement metrics
    $stmt = $db->prepare("
        SELECT 
            COUNT(DISTINCT user_id) as users_with_registrations
        FROM event_registrations 
        WHERE status = 'registered'
    ");
    $stmt->execute();
    $engagementMetrics = $stmt->fetch(PDO::FETCH_ASSOC);
    
    // Get average registrations per user
    $stmt = $db->prepare("
        SELECT AVG(reg_count) as avg_registrations_per_user
        FROM (
            SELECT COUNT(*) as reg_count
            FROM event_registrations 
            WHERE status = 'registered'
            GROUP BY user_id
        ) user_counts
    ");
    $stmt->execute();
    $avgRegData = $stmt->fetch(PDO::FETCH_ASSOC);
    $engagementMetrics['avg_registrations_per_user'] = $avgRegData['avg_registrations_per_user'];
    
    // Get college engagement statistics
    $stmt = $db->prepare("
        SELECT 
            college_name,
            COUNT(*) as total_users,
            SUM(CASE WHEN last_login >= ? THEN 1 ELSE 0 END) as active_users,
            COUNT(DISTINCT er.user_id) as users_with_registrations
        FROM users u
        LEFT JOIN event_registrations er ON u.id = er.user_id AND er.status = 'registered'
        WHERE u.status IN ('active', 'pending')
        AND u.college_name IS NOT NULL
        GROUP BY college_name
        ORDER BY active_users DESC
        LIMIT 10
    ");
    $stmt->execute([$activeThreshold]);
    $collegeEngagement = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format college engagement data
    $formattedCollegeEngagement = [];
    foreach ($collegeEngagement as $college) {
        $total = (int)$college['total_users'];
        $active = (int)$college['active_users'];
        
        $formattedCollegeEngagement[] = [
            'college_name' => $college['college_name'],
            'total_users' => $total,
            'active_users' => $active,
            'users_with_registrations' => (int)$college['users_with_registrations'],
            'activity_rate' => $total > 0 ? round(($active / $total) * 100, 1) : 0.0,
            'engagement_score' => $total > 0 ? 
                round((($active + (int)$college['users_with_registrations']) / ($total * 2)) * 100, 1) : 0.0
        ];
    }
    
    // Get recent activity trends (last 7 days)
    $stmt = $db->prepare("
        SELECT 
            DATE(er.registration_date) as date,
            COUNT(*) as daily_registrations,
            COUNT(DISTINCT er.user_id) as unique_users,
            COUNT(DISTINCT er.event_id) as events_with_registrations
        FROM event_registrations er
        WHERE er.registration_date >= DATE_SUB(NOW(), INTERVAL 7 DAY)
        AND er.status = 'registered'
        GROUP BY DATE(er.registration_date)
        ORDER BY date DESC
    ");
    $stmt->execute();
    $recentActivity = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Format recent activity data
    $formattedRecentActivity = [];
    foreach ($recentActivity as $day) {
        $formattedRecentActivity[] = [
            'date' => $day['date'],
            'formatted_date' => date('M d, Y', strtotime($day['date'])),
            'daily_registrations' => (int)$day['daily_registrations'],
            'unique_users' => (int)$day['unique_users'],
            'events_with_registrations' => (int)$day['events_with_registrations']
        ];
    }
    
    // Prepare comprehensive response
    $responseData = [
        'monthly_participation' => [
            'data' => $formattedMonthlyData,
            'summary' => [
                'total_months_analyzed' => count($formattedMonthlyData),
                'avg_events_per_month' => count($formattedMonthlyData) > 0 ? 
                    round(array_sum(array_column($formattedMonthlyData, 'total_events')) / count($formattedMonthlyData), 1) : 0,
                'avg_registrations_per_month' => count($formattedMonthlyData) > 0 ? 
                    round(array_sum(array_column($formattedMonthlyData, 'total_registrations')) / count($formattedMonthlyData), 1) : 0
            ]
        ],
        'revenue_by_category' => [
            'data' => $formattedRevenueData,
            'summary' => [
                'total_revenue' => $totalRevenue,
                'total_categories' => count($formattedRevenueData),
                'highest_revenue_category' => !empty($formattedRevenueData) ? $formattedRevenueData[0]['category'] : null,
                'avg_revenue_per_category' => count($formattedRevenueData) > 0 ? 
                    round($totalRevenue / count($formattedRevenueData), 2) : 0.00
            ]
        ],
        'user_engagement' => [
            'by_role' => $formattedEngagementData,
            'overall_summary' => [
                'total_users' => $totalUsers,
                'active_users' => $totalActiveUsers,
                'inactive_users' => $totalInactiveUsers,
                'overall_activity_rate' => $totalUsers > 0 ? round(($totalActiveUsers / $totalUsers) * 100, 1) : 0.0,
                'users_with_registrations' => (int)($engagementMetrics['users_with_registrations'] ?? 0),
                'avg_registrations_per_active_user' => $engagementMetrics['avg_registrations_per_user'] ? 
                    round((float)$engagementMetrics['avg_registrations_per_user'], 1) : 0.0
            ],
            'by_college' => $formattedCollegeEngagement,
            'recent_activity' => $formattedRecentActivity
        ],
        'report_metadata' => [
            'generated_at' => date('Y-m-d H:i:s'),
            'generated_by' => (int)$userId,
            'analysis_period' => '12 months',
            'active_user_threshold' => '30 days',
            'data_freshness' => 'real-time'
        ]
    ];
    
    Response::success($responseData, 'Report analysis generated successfully');
    
} catch (Exception $e) {
    Response::error('Error: ' . $e->getMessage(), 500);
}