package com.example.hivehub.student

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityDiscoverBinding
import com.example.hivehub.SettingsActivity
import com.example.hivehub.R
import com.example.hivehub.utils.BottomNavigationHelper
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.DiscoverResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DiscoverActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDiscoverBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var selectedCategory: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiscoverBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupClickListeners()
        loadEvents()
    }
    
    private fun loadEvents(category: String? = null, search: String? = null) {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) {
            android.util.Log.e("DiscoverActivity", "No auth token found")
            return
        }
        
        android.util.Log.d("DiscoverActivity", "Making API call to discover events with token: $token")
        
        RetrofitClient.instance.getEvents("Bearer $token", category, search).enqueue(object : Callback<DiscoverResponse> {
            override fun onResponse(call: Call<DiscoverResponse>, response: Response<DiscoverResponse>) {
                android.util.Log.d("DiscoverActivity", "API Response received: ${response.code()}")
                if (response.isSuccessful) {
                    val discoverResponse = response.body()
                    android.util.Log.d("DiscoverActivity", "Response body: $discoverResponse")
                    if (discoverResponse?.success == true) {
                        updateEventsUI(discoverResponse)
                    } else {
                        android.util.Log.e("DiscoverActivity", "API returned success=false: ${discoverResponse?.message}")
                    }
                } else {
                    android.util.Log.e("DiscoverActivity", "API Error: ${response.code()} - ${response.message()}")
                }
            }
            
            override fun onFailure(call: Call<DiscoverResponse>, t: Throwable) {
                android.util.Log.e("DiscoverActivity", "Network error: ${t.message}")
            }
        })
    }
    
    private fun updateEventsUI(discoverResponse: DiscoverResponse) {
        discoverResponse.data?.let { data ->
            android.util.Log.d("DiscoverActivity", "Total events found: ${data.totalEvents}")
            android.util.Log.d("DiscoverActivity", "Updating UI with events data")
            
            // Update the first event card with real data if events exist
            if (data.events.isNotEmpty()) {
                val firstEvent = data.events[0]
                try {
                    val eventTitle1 = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvEventTitle1)
                    val eventDate1 = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvEventDate1)
                    val eventVenue1 = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvEventVenue1)
                    val btnViewDetails1 = findViewById<android.widget.TextView>(com.example.hivehub.R.id.btnViewDetails1)
                    
                    eventTitle1?.text = firstEvent.title
                    eventDate1?.text = "📅 ${firstEvent.formattedDate ?: firstEvent.eventDate.substring(0, 10)}"
                    eventVenue1?.text = "📍 ${firstEvent.venue}"
                    
                    // Set click listener for the first event
                    btnViewDetails1?.setOnClickListener {
                        val intent = Intent(this@DiscoverActivity, EventDetailsActivity::class.java)
                        intent.putExtra("event_id", firstEvent.eventId)
                        startActivity(intent)
                    }
                    
                    android.util.Log.d("DiscoverActivity", "Updated first event card with: ${firstEvent.title}")
                } catch (e: Exception) {
                    android.util.Log.e("DiscoverActivity", "Error updating first event card: ${e.message}")
                }
            }
            
            data.events.forEach { event ->
                android.util.Log.d("DiscoverActivity", "Event: ${event.title}")
                android.util.Log.d("DiscoverActivity", "  Date: ${event.eventDate}")
                android.util.Log.d("DiscoverActivity", "  Venue: ${event.venue}")
                android.util.Log.d("DiscoverActivity", "  Fee: $${event.fee}")
                android.util.Log.d("DiscoverActivity", "  Organizer: ${event.organizerName}")
                android.util.Log.d("DiscoverActivity", "  Participants: ${event.currentParticipants}/${event.maxParticipants ?: "unlimited"}")
            }
            android.util.Log.d("DiscoverActivity", "Loaded ${data.totalEvents} events from database")
        }
    }
    
    private fun setupClickListeners() {
        // Back button
        try {
            binding.btnBack?.setOnClickListener {
                finish()
            }
        } catch (e: Exception) {
            // Back button might not exist
        }
        
        // Settings button
        try {
            findViewById<android.widget.TextView>(R.id.btnSettings)?.setOnClickListener {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // Settings button might not exist
        }
        
        // All Filters button
        try {
            binding.btnAllFilters?.setOnClickListener {
                android.util.Log.d("DiscoverActivity", "All Filters clicked")
            }
        } catch (e: Exception) {
            // All filters button might not exist
        }
        
        // Category tabs
        try {
            binding.tabCultural?.setOnClickListener {
                selectTab("cultural")
            }
        } catch (e: Exception) {
            // Cultural tab might not exist
        }
        
        try {
            binding.tabTechnical?.setOnClickListener {
                selectTab("technical")
            }
        } catch (e: Exception) {
            // Technical tab might not exist
        }
        
        try {
            binding.tabSports?.setOnClickListener {
                selectTab("sports")
            }
        } catch (e: Exception) {
            // Sports tab might not exist
        }

        // Bottom Navigation
        setupBottomNavigation()
        
        // Initialization complete
        android.util.Log.d("DiscoverActivity", "Discover Events initialized")
    }

    private fun setupBottomNavigation() {
        BottomNavigationHelper.setupBottomNavigation(
            activity = this,
            navHome = binding.navHome,
            navDiscover = binding.navDiscover,
            navMyEvents = binding.navMyEvents,
            navNetwork = binding.navNetwork,
            navProfile = binding.navProfile,
            currentActivity = "discover"
        )
    }
    
    private fun selectTab(category: String) {
        selectedCategory = category
        android.util.Log.d("DiscoverActivity", "Selected category: $category")
        
        // Reload events with the selected category
        loadEvents(category = category)
    }
}