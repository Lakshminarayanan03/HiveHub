package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val data: ProfileData? = null
)

data class ProfileData(
    val name: String,
    @SerializedName("first_name") val firstName: String? = null,
    @SerializedName("last_name") val lastName: String? = null,
    val email: String,
    val college: String?,
    val phone: String?,
    val department: String?,
    @SerializedName("year_of_study") val yearOfStudy: Int?,
    val role: String,
    @SerializedName("total_events_registered") val totalEventsRegistered: Int
)
