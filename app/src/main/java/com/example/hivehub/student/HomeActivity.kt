package com.example.hivehub.student

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.databinding.ActivityHomeBinding
import com.example.hivehub.SettingsActivity
import com.example.hivehub.utils.BottomNavigationHelper
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.HomeResponse
import com.example.hivehub.adapters.EventAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHomeBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var eventAdapter: EventAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        // Setup RecyclerView for events
        setupRecyclerView()
        
        // Add immediate debug logging
        android.util.Log.d("HomeActivity", "=== HomeActivity onCreate ===")
        val token = sharedPreferences.getString("auth_token", null)
        android.util.Log.d("HomeActivity", "Token from SharedPreferences: $token")
        
        setupClickListeners()
        loadDashboardData()
    }
    
    private fun setupRecyclerView() {
        // Initialize adapter with empty list
        eventAdapter = EventAdapter(emptyList()) { event ->
            // Handle event click - navigate to event details
            val intent = Intent(this, EventDetailsActivity::class.java)
            intent.putExtra("event_id", event.eventId)
            startActivity(intent)
        }
        
        // Setup RecyclerView with horizontal layout
        binding.rvUpcomingEvents.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = eventAdapter
        }
    }
    
    private fun loadDashboardData() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        android.util.Log.d("HomeActivity", "Retrieved secure token: ${token?.take(10)}...")
        
        if (token == null) {
            android.util.Log.e("HomeActivity", "No auth token found")
            return
        }
        
        android.util.Log.d("HomeActivity", "Making API call to dashboard with token: $token")
        
        RetrofitClient.instance.getDashboard("Bearer $token").enqueue(object : Callback<HomeResponse> {
            override fun onResponse(call: Call<HomeResponse>, response: Response<HomeResponse>) {
                android.util.Log.d("HomeActivity", "API Response received: ${response.code()}")
                android.util.Log.d("HomeActivity", "Response message: ${response.message()}")
                
                if (response.isSuccessful) {
                    val homeResponse = response.body()
                    android.util.Log.d("HomeActivity", "Response body: $homeResponse")
                    if (homeResponse?.success == true) {
                        updateUI(homeResponse)
                    } else {
                        android.util.Log.e("HomeActivity", "API returned success=false: ${homeResponse?.message}")
                    }
                } else {
                    android.util.Log.e("HomeActivity", "API Error: ${response.code()} - ${response.message()}")
                    try {
                        android.util.Log.e("HomeActivity", "Error body: ${response.errorBody()?.string()}")
                    } catch (e: Exception) {
                        android.util.Log.e("HomeActivity", "Could not read error body: ${e.message}")
                    }
                }
            }
            
            override fun onFailure(call: Call<HomeResponse>, t: Throwable) {
                android.util.Log.e("HomeActivity", "Network error: ${t.message}")
                android.util.Log.e("HomeActivity", "Network error stack trace: ", t)
            }
        })
    }
    
    private fun updateUI(homeResponse: HomeResponse) {
        homeResponse.data?.let { data ->
            android.util.Log.d("HomeActivity", "Updating UI with data: $data")
            
            // Update user name from stored user data
            val userEmail = sharedPreferences.getString("user_email", "")
            val userName = if (userEmail?.isNotEmpty() == true) {
                userEmail.split("@")[0].replaceFirstChar { it.uppercase() }
            } else {
                "User"
            }
            
            try {
                // Try to find the TextView by ID directly
                val userNameTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvUserName)
                if (userNameTextView != null) {
                    userNameTextView.text = userName
                    android.util.Log.d("HomeActivity", "Updated user name to: $userName")
                } else {
                    android.util.Log.w("HomeActivity", "tvUserName not found in layout")
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeActivity", "Error updating user name: ${e.message}")
            }
            
            // Update stats if available
            data.stats?.let { stats ->
                android.util.Log.d("HomeActivity", "Total upcoming events: ${stats.totalUpcomingEvents}")
                android.util.Log.d("HomeActivity", "My registrations: ${stats.myRegistrations}")
            }
            
            // Update RecyclerView with events
            if (data.upcomingEvents.isNotEmpty()) {
                android.util.Log.d("HomeActivity", "Updating RecyclerView with ${data.upcomingEvents.size} events")
                eventAdapter.updateEvents(data.upcomingEvents)
            } else {
                android.util.Log.d("HomeActivity", "No upcoming events found")
            }
        }
    }
    
    private fun setupClickListeners() {
        // Top bar actions
        try {
            binding.ivSettings?.setOnClickListener {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // Settings button might not exist in this layout
        }
        
        // Banner action
        try {
            binding.tvViewAll?.setOnClickListener {
                val intent = Intent(this, DiscoverActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // View all button might not exist
        }
        
        // Main action cards
        try {
            binding.cvFindEvents?.setOnClickListener {
                val intent = Intent(this, DiscoverActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // Find events card might not exist
        }
        
        try {
            binding.cvMyEvents?.setOnClickListener {
                val intent = Intent(this, MyEventsActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // My events card might not exist
        }

        // Bottom Navigation
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        BottomNavigationHelper.setupBottomNavigation(
            activity = this,
            navHome = binding.navHome,
            navDiscover = binding.navDiscover,
            navMyEvents = binding.navMyEvents,
            navNetwork = binding.navNetwork,
            navProfile = binding.navProfile,
            currentActivity = "home"
        )
    }
}