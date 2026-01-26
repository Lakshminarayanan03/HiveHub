package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class EventDetailsResponse(
    val success: Boolean,
    val message: String,
    val data: EventDetailsData?
)

data class EventDetailsData(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("full_description") val fullDescription: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("event_time") val eventTime: String,
    val venue: String,
    @SerializedName("organizer_name") val organizerName: String,
    val fee: Double,
    val instructions: String?
)

// Registration
data class RegisterEventRequest(
    @SerializedName("event_id") val eventId: Int
)

data class RegisterEventResponse(
    val success: Boolean,
    val message: String,
    val data: RegisterEventData?
)

data class RegisterEventData(
    @SerializedName("event_id") val eventId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("registration_status") val status: String
)
