package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

// Organizer Dashboard Response
data class OrganizerDashboardResponse(
    val success: Boolean,
    val message: String,
    val data: OrganizerDashboardData?
)

data class OrganizerDashboardData(
    @SerializedName("organizer_info") val organizerInfo: OrganizerInfo,
    val statistics: OrganizerStatistics,
    @SerializedName("event_status_breakdown") val eventStatusBreakdown: EventStatusBreakdown,
    @SerializedName("upcoming_events") val upcomingEvents: List<OrganizerEvent>,
    val summary: OrganizerSummary,
    @SerializedName("last_updated") val lastUpdated: String
)

data class OrganizerInfo(
    @SerializedName("organizer_id") val organizerId: Int,
    val role: String
)

data class OrganizerStatistics(
    @SerializedName("total_events") val totalEvents: Int,
    @SerializedName("total_registrations") val totalRegistrations: Int,
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("total_announcements") val totalAnnouncements: Int
)

data class EventStatusBreakdown(
    val draft: Int,
    val pending: Int,
    val approved: Int,
    val rejected: Int,
    val cancelled: Int,
    val completed: Int
)

data class OrganizerEvent(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("date") val eventDate: String?,
    @SerializedName("formatted_date") val formattedDate: String?,
    val venue: String?,
    val status: String?,
    val category: String?,
    @SerializedName("max_participants") val maxParticipants: Int?,
    @SerializedName("current_participants") val currentParticipants: Int?,
    @SerializedName("current_registrations") val currentRegistrations: Int?
)

data class OrganizerSummary(
    @SerializedName("total_upcoming_events") val totalUpcomingEvents: Int,
    @SerializedName("events_needing_attention") val eventsNeedingAttention: Int,
    @SerializedName("active_events") val activeEvents: Int
)

// Organizer Events Response
data class OrganizerEventsResponse(
    val success: Boolean,
    val message: String,
    val data: OrganizerEventsData?
)

data class OrganizerEventsData(
    val events: List<OrganizerEvent>,
    @SerializedName("total_events") val totalEvents: Int,
    @SerializedName("status_breakdown") val statusBreakdown: EventStatusBreakdown
)

// Event Registrations Response
data class EventRegistrationsResponse(
    val success: Boolean,
    val message: String,
    val data: EventRegistrationsData?
)

data class EventRegistrationsData(
    @SerializedName("event_info") val eventInfo: EventInfo,
    val registrations: List<EventRegistration>,
    @SerializedName("total_registrations") val totalRegistrations: Int
)

data class EventInfo(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("event_date") val eventDate: String?,
    val venue: String?,
    @SerializedName("max_participants") val maxParticipants: Int?
)

data class EventRegistration(
    @SerializedName("registration_id") val registrationId: Int?,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("name") val userName: String?,
    @SerializedName("email") val userEmail: String?,
    @SerializedName("registration_date") val registrationDate: String?,
    val status: String?
)

// Payment Summary Response
data class PaymentSummaryResponse(
    val success: Boolean,
    val message: String,
    val data: PaymentSummaryData?
)

data class PaymentSummaryData(
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("recent_transactions") val recentTransactions: List<PaymentDetail>?,
    val summary: PaymentSummaryInfo?
)

data class PaymentSummaryInfo(
    @SerializedName("total_transactions") val totalTransactions: Int,
    @SerializedName("total_registrations") val totalRegistrations: Int,
    @SerializedName("average_transaction_value") val averageValue: Double
)

data class PaymentDetail(
    @SerializedName("transaction_id") val transactionId: String?,
    @SerializedName("event_id") val eventId: Int,
    @SerializedName("event_title") val eventTitle: String?,
    @SerializedName("student_name") val studentName: String?,
    @SerializedName("student_email") val studentEmail: String?,
    val amount: Double,
    @SerializedName("transaction_date") val transactionDate: String?,
    val status: String?,
    @SerializedName("payment_method") val paymentMethod: String?
)

// Event Creation
data class CreateEventRequest(
    val title: String,
    val description: String,
    @SerializedName("event_date") val eventDate: String, // YYYY-MM-DD HH:MM:SS
    val venue: String,
    val fee: Double = 0.0,
    val category: String = "general",
    @SerializedName("event_type") val eventType: String = "workshop",
    @SerializedName("max_participants") val maxParticipants: Int? = null
)

data class CreateEventResponse(
    val success: Boolean,
    val message: String,
    val data: CreateEventData?
)

data class CreateEventData(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    val status: String
)
