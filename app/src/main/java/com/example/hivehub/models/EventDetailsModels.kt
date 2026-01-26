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
