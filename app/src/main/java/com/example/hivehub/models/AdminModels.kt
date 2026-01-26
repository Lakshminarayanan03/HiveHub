package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

// Admin Dashboard Response
data class AdminDashboardResponse(
    val success: Boolean,
    val message: String,
    val data: AdminDashboardData?
)

data class AdminDashboardData(
    @SerializedName("admin_info") val adminInfo: AdminInfo,
    @SerializedName("system_statistics") val systemStatistics: SystemStatistics,
    @SerializedName("user_breakdown") val userBreakdown: UserBreakdown,
    @SerializedName("event_breakdown") val eventBreakdown: EventStatusBreakdown,
    @SerializedName("top_colleges") val topColleges: List<TopCollege>,
    @SerializedName("recent_activities") val recentActivities: List<RecentActivity>,
    val summary: AdminSummary,
    @SerializedName("last_updated") val lastUpdated: String
)

data class AdminInfo(
    @SerializedName("admin_id") val adminId: Int,
    val role: String
)

data class SystemStatistics(
    @SerializedName("total_users") val totalUsers: Int,
    @SerializedName("active_events") val activeEvents: Int,
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("affiliated_colleges") val affiliatedColleges: Int,
    @SerializedName("total_registrations") val totalRegistrations: Int
)

data class UserBreakdown(
    val students: Int,
    val organizers: Int,
    val admins: Int
)

data class TopCollege(
    val name: String,
    @SerializedName("total_students") val totalStudents: Int,
    @SerializedName("total_organizers") val totalOrganizers: Int,
    @SerializedName("total_events") val totalEvents: Int
)

data class RecentActivity(
    val type: String,
    val description: String,
    val details: Map<String, String>,
    val timestamp: String,
    @SerializedName("formatted_time") val formattedTime: String
)

data class AdminSummary(
    @SerializedName("pending_approvals") val pendingApprovals: Int,
    @SerializedName("recent_activity_count") val recentActivityCount: Int,
    @SerializedName("system_health") val systemHealth: String,
    @SerializedName("needs_attention") val needsAttention: String
)

// Admin Users Response
data class AdminUsersResponse(
    val success: Boolean,
    val message: String,
    val data: AdminUsersData?
)

data class AdminUsersData(
    val users: List<AdminUser>,
    @SerializedName("total_users") val totalUsers: Int,
    @SerializedName("role_breakdown") val roleBreakdown: UserBreakdown
)

data class AdminUser(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val email: String,
    val role: String,
    val status: String,
    @SerializedName("college_name") val collegeName: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("last_login") val lastLogin: String?
)

// Admin Events Response
data class AdminEventsResponse(
    val success: Boolean,
    val message: String,
    val data: AdminEventsData?
)

data class AdminEventsData(
    val events: List<AdminEvent>,
    @SerializedName("total_events") val totalEvents: Int,
    @SerializedName("status_breakdown") val statusBreakdown: EventStatusBreakdown,
    @SerializedName("pending_approvals") val pendingApprovals: Int
)

data class AdminEvent(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("formatted_date") val formattedDate: String?,
    val venue: String,
    val status: String,
    val category: String?,
    @SerializedName("organizer_name") val organizerName: String,
    @SerializedName("organizer_email") val organizerEmail: String,
    val fee: Double,
    @SerializedName("current_registrations") val currentRegistrations: Int,
    @SerializedName("max_participants") val maxParticipants: Int?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("approved_at") val approvedAt: String?,
    @SerializedName("approved_by_name") val approvedByName: String?
)

// Colleges Response
data class CollegesResponse(
    val success: Boolean,
    val message: String,
    val data: CollegesData?
)

data class CollegesData(
    val colleges: List<College>,
    @SerializedName("total_colleges") val totalColleges: Int,
    @SerializedName("active_colleges") val activeColleges: Int
)

data class College(
    @SerializedName("college_id") val collegeId: Int,
    val name: String,
    val location: String?,
    @SerializedName("total_students") val totalStudents: Int,
    @SerializedName("total_organizers") val totalOrganizers: Int,
    @SerializedName("total_events") val totalEvents: Int,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String
)

// Admin Reports Response
data class AdminReportsResponse(
    val success: Boolean,
    val message: String,
    val data: AdminReportsData?
)

data class AdminReportsData(
    @SerializedName("event_analytics") val eventAnalytics: EventAnalytics,
    @SerializedName("user_analytics") val userAnalytics: UserAnalytics,
    @SerializedName("revenue_analytics") val revenueAnalytics: RevenueAnalytics
)

data class EventAnalytics(
    @SerializedName("total_events") val totalEvents: Int,
    @SerializedName("events_by_category") val eventsByCategory: Map<String, Int>,
    @SerializedName("events_by_status") val eventsByStatus: Map<String, Int>,
    @SerializedName("average_participants") val averageParticipants: Double
)

data class UserAnalytics(
    @SerializedName("total_users") val totalUsers: Int,
    @SerializedName("users_by_role") val usersByRole: Map<String, Int>,
    @SerializedName("active_users") val activeUsers: Int,
    @SerializedName("new_users_this_month") val newUsersThisMonth: Int
)

data class RevenueAnalytics(
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("revenue_by_month") val revenueByMonth: Map<String, Double>,
    @SerializedName("average_event_revenue") val averageEventRevenue: Double
)

// Event Oversight Actions
data class ApproveEventRequest(
    @SerializedName("event_id") val eventId: Int,
    val action: String, // "approve" or "decline"
    val notes: String? = null
)

data class ApproveEventResponse(
    val success: Boolean,
    val message: String
)
