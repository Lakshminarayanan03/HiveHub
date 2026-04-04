package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class DiscoverResponse(
    val success: Boolean,
    val message: String,
    val data: DiscoverData?
)

data class DiscoverData(
    val events: List<DiscoverEvent>,
    @SerializedName("total_events") val totalEvents: Int
)

data class DiscoverEvent(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("short_description") val shortDescription: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("formatted_date") val formattedDate: String? = null,
    val venue: String,
    @SerializedName("organizer_name") val organizerName: String,
    val fee: Double,
    val category: String,
    @SerializedName("current_participants") val currentParticipants: Int,
    @SerializedName("max_participants") val maxParticipants: Int?
)
