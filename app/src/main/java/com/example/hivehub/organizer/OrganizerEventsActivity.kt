package com.example.hivehub.organizer

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityOrganizerEventsBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.OrganizerEventsResponse
import com.example.hivehub.adapters.OrganizerEventAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrganizerEventsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOrganizerEventsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var eventAdapter: OrganizerEventAdapter
    private var currentTab = "All Events"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizerEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadEvents()
    }
    
    private fun setupRecyclerView() {
        eventAdapter = OrganizerEventAdapter(emptyList()) { event ->
            val intent = Intent(this, com.example.hivehub.student.EventDetailsActivity::class.java).apply {
                putExtra("EVENT_TITLE", event.title)
                putExtra("EVENT_DATE", event.eventDate)
                putExtra("EVENT_LOCATION", event.venue)
                putExtra("EVENT_DESCRIPTION", "Category: ${event.category ?: "N/A"}")
                putExtra("ORGANIZER_NAME", "Organizer")
                putExtra("ATTENDEES_COUNT", "${event.currentRegistrations} people attending")
                putExtra("EVENT_TIME", "09:00 AM")
            }
            startActivity(intent)
        }
        
        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(this@OrganizerEventsActivity)
            adapter = eventAdapter
        }
    }
    
    private fun loadEvents() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("OrganizerEvents", "Loading events from API...")
        
        RetrofitClient.instance.getOrganizerEvents("Bearer $token").enqueue(object : Callback<OrganizerEventsResponse> {
            override fun onResponse(call: Call<OrganizerEventsResponse>, response: Response<OrganizerEventsResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        android.util.Log.d("OrganizerEvents", "Loaded ${data.events.size} events from database")
                        eventAdapter.updateEvents(data.events)
                    }
                }
            }
            
            override fun onFailure(call: Call<OrganizerEventsResponse>, t: Throwable) {
                android.util.Log.e("OrganizerEvents", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnAddEvent.setOnClickListener {
            android.util.Log.d("OrganizerEvents", "Add Event clicked - Navigating to CreateEventActivity")
            val intent = Intent(this, CreateEventActivity::class.java)
            startActivity(intent)
        }
        
        binding.tabAll.setOnClickListener { selectTab("All Events") }
        binding.tabUpcoming.setOnClickListener { selectTab("Upcoming") }
        binding.tabActive.setOnClickListener { selectTab("Active") }
        binding.tabPast.setOnClickListener { selectTab("Past") }
        binding.tabDrafts.setOnClickListener { selectTab("Drafts") }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            val intent = Intent(this, OrganizerHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navEvents.setOnClickListener {
            android.util.Log.d("OrganizerEvents", "Already on Events")
        }
        
        binding.navAnalytics.setOnClickListener {
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navMessages.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun selectTab(tabName: String) {
        android.util.Log.d("OrganizerEvents", "Selecting tab: $tabName")
        try {
            // Reset all tabs
            val lightGray = androidx.core.content.ContextCompat.getColor(this, R.color.light_gray)
            val mediumGray = androidx.core.content.ContextCompat.getColor(this, R.color.medium_gray)
            val primaryBlue = androidx.core.content.ContextCompat.getColor(this, R.color.primary_blue)
            val white = androidx.core.content.ContextCompat.getColor(this, R.color.white)

            binding.tabAll.setBackgroundColor(lightGray)
            binding.tabAll.setTextColor(mediumGray)
            binding.tabUpcoming.setBackgroundColor(lightGray)
            binding.tabUpcoming.setTextColor(mediumGray)
            binding.tabActive.setBackgroundColor(lightGray)
            binding.tabActive.setTextColor(mediumGray)
            binding.tabPast.setBackgroundColor(lightGray)
            binding.tabPast.setTextColor(mediumGray)
            binding.tabDrafts.setBackgroundColor(lightGray)
            binding.tabDrafts.setTextColor(mediumGray)
            
            // Highlight selected tab
            when (tabName) {
                "All Events" -> {
                    binding.tabAll.setBackgroundColor(primaryBlue)
                    binding.tabAll.setTextColor(white)
                }
                "Upcoming" -> {
                    binding.tabUpcoming.setBackgroundColor(primaryBlue)
                    binding.tabUpcoming.setTextColor(white)
                }
                "Active" -> {
                    binding.tabActive.setBackgroundColor(primaryBlue)
                    binding.tabActive.setTextColor(white)
                }
                "Past" -> {
                    binding.tabPast.setBackgroundColor(primaryBlue)
                    binding.tabPast.setTextColor(white)
                }
                "Drafts" -> {
                    binding.tabDrafts.setBackgroundColor(primaryBlue)
                    binding.tabDrafts.setTextColor(white)
                }
            }
            
            currentTab = tabName
        } catch (e: Exception) {
            android.util.Log.e("OrganizerEvents", "Error in selectTab: ${e.message}")
        }
    }
}