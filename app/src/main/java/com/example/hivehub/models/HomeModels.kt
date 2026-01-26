package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class HomeResponse(
    val success: Boolean,
    val message: String,
    val data: HomeData?
)

data class HomeData(
    @SerializedName("user_info") val userInfo: UserInfo,
    @SerializedName("upcoming_events") val upcomingEvents: List<DashboardEvent>,
    val stats: HomeStats
)

data class UserInfo(
    @SerializedName("user_id") val userId: Int,
    val role: String
)

data class DashboardEvent(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("formatted_date") val formattedDate: String,
    val venue: String,
    val category: String,
    val fee: Double,
    @SerializedName("current_participants") val currentParticipants: Int
)

data class HomeStats(
    @SerializedName("total_upcoming_events") val totalUpcomingEvents: Int,
    @SerializedName("my_registrations") val myRegistrations: Int
)
