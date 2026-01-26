package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class MyEventsResponse(
    val success: Boolean,
    val message: String,
    val data: MyEventsData?
)

data class MyEventsData(
    @SerializedName("upcoming_events") val upcomingEvents: List<MyEvent>,
    @SerializedName("past_events") val pastEvents: List<MyEvent>,
    @SerializedName("total_upcoming") val totalUpcoming: Int,
    @SerializedName("total_past") val totalPast: Int
)

data class MyEvent(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("event_date") val eventDate: String,
    val venue: String,
    @SerializedName("registration_date") val registrationDate: String,
    @SerializedName("event_status") val eventStatus: String
)
