package com.example.hivehub.api

import com.example.hivehub.models.DiscoverResponse
import com.example.hivehub.models.EventDetailsResponse
import com.example.hivehub.models.HomeResponse
import com.example.hivehub.models.LoginRequest
import com.example.hivehub.models.LoginResponse
import com.example.hivehub.models.MyEventsResponse
import com.example.hivehub.models.ProfileResponse
import com.example.hivehub.models.OrganizerDashboardResponse
import com.example.hivehub.models.OrganizerEventsResponse
import com.example.hivehub.models.EventRegistrationsResponse
import com.example.hivehub.models.PaymentSummaryResponse
import com.example.hivehub.models.AdminDashboardResponse
import com.example.hivehub.models.AdminUsersResponse
import com.example.hivehub.models.AdminEventsResponse
import com.example.hivehub.models.CollegesResponse
import com.example.hivehub.models.AdminReportsResponse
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

    @POST("student/register-event.php")
    fun registerEvent(
        @Header("Authorization") token: String,
        @Body request: com.example.hivehub.models.RegisterEventRequest
    ): Call<com.example.hivehub.models.RegisterEventResponse>
    
    // Organizer endpoints
    @GET("organizer/dashboard.php")
    fun getOrganizerDashboard(@Header("Authorization") token: String): Call<OrganizerDashboardResponse>
    
    @GET("organizer/my-events.php")
    fun getOrganizerEvents(@Header("Authorization") token: String): Call<OrganizerEventsResponse>
    
    @GET("organizer/event-registrations.php")
    fun getEventRegistrations(
        @Header("Authorization") token: String,
        @Query("event_id") eventId: Int
    ): Call<EventRegistrationsResponse>
    
    @GET("organizer/payment-summary.php")
    fun getPaymentSummary(@Header("Authorization") token: String): Call<PaymentSummaryResponse>
    
    @POST("organizer/save-event.php")
    fun createEvent(
        @Header("Authorization") token: String,
        @Body request: com.example.hivehub.models.CreateEventRequest
    ): Call<com.example.hivehub.models.CreateEventResponse>
    
    // Admin endpoints
    @GET("admin/dashboard.php")
    fun getAdminDashboard(@Header("Authorization") token: String): Call<AdminDashboardResponse>
    
    @GET("admin/user-management.php")
    fun getAdminUsers(@Header("Authorization") token: String): Call<AdminUsersResponse>
    
    @GET("admin/event-oversight.php")
    fun getAdminEvents(@Header("Authorization") token: String): Call<AdminEventsResponse>
    
    @GET("admin/college-management.php")
    fun getColleges(@Header("Authorization") token: String): Call<CollegesResponse>
    
    @GET("admin/report-analysis.php")
    fun getAdminReports(@Header("Authorization") token: String): Call<AdminReportsResponse>

    @retrofit2.http.PUT("admin/event-oversight.php")
    fun approveEvent(
        @Header("Authorization") token: String,
        @Body request: com.example.hivehub.models.ApproveEventRequest
    ): Call<com.example.hivehub.models.ApproveEventResponse>
}
