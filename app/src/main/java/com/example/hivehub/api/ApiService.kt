package com.example.hivehub.api

import com.example.hivehub.models.DiscoverResponse
import com.example.hivehub.models.EventDetailsResponse
import com.example.hivehub.models.HomeResponse
import com.example.hivehub.models.LoginRequest
import com.example.hivehub.models.LoginResponse
import com.example.hivehub.models.MyEventsResponse
import com.example.hivehub.models.ProfileResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login.php")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("student/profile.php")
    fun getProfile(@Header("Authorization") token: String): Call<ProfileResponse>

    @GET("student/dashboard.php")
    fun getDashboard(@Header("Authorization") token: String): Call<HomeResponse>

    @GET("student/discover.php")
    fun getEvents(
        @Header("Authorization") token: String,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): Call<DiscoverResponse>

    @GET("student/my-events.php")
    fun getMyEvents(@Header("Authorization") token: String): Call<MyEventsResponse>

    @GET("student/event-details.php")
    fun getEventDetails(
        @Header("Authorization") token: String,
        @Query("event_id") eventId: Int
    ): Call<EventDetailsResponse>
}
