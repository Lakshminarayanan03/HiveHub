package com.example.hivehub.organizer

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityOrganizerHomeBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.OrganizerDashboardResponse
import com.example.hivehub.adapters.OrganizerEventAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrganizerHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrganizerHomeBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var eventAdapter: OrganizerEventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizerHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        setupQuickActions()
        loadDashboard()
    }
    
    private fun setupRecyclerView() {
        eventAdapter = OrganizerEventAdapter(emptyList()) { event ->
            android.util.Log.d("OrganizerHome", "Event clicked: ${event.title}")
            // Navigate to event details
        }
        
        binding.rvUpcomingEvents.apply {
            layoutManager = LinearLayoutManager(this@OrganizerHomeActivity)
            adapter = eventAdapter
        }
    }
    
    private fun loadDashboard() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        
        if (token == null) {
            android.util.Log.e("OrganizerHome", "No auth token found")
            return
        }
        
        android.util.Log.d("OrganizerHome", "Loading organizer dashboard...")
        
        RetrofitClient.instance.getOrganizerDashboard("Bearer $token").enqueue(object : Callback<OrganizerDashboardResponse> {
            override fun onResponse(call: Call<OrganizerDashboardResponse>, response: Response<OrganizerDashboardResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        updateDashboardUI(data)
                    }
                } else {
                    android.util.Log.e("OrganizerHome", "API Error: ${response.code()}")
                }
            }
            
            override fun onFailure(call: Call<OrganizerDashboardResponse>, t: Throwable) {
                android.util.Log.e("OrganizerHome", "Network error: ${t.message}")
            }
        })
    }
    
    private fun updateDashboardUI(data: com.example.hivehub.models.OrganizerDashboardData) {
        android.util.Log.d("OrganizerHome", "Updating dashboard UI")
        android.util.Log.d("OrganizerHome", "Total events: ${data.statistics.totalEvents}")
        android.util.Log.d("OrganizerHome", "Total registrations: ${data.statistics.totalRegistrations}")
        android.util.Log.d("OrganizerHome", "Total revenue: $${data.statistics.totalRevenue}")
        
        // Update statistics in UI
        binding.tvTotalEvents.text = data.statistics.totalEvents.toString()
        binding.tvTotalRegistrations.text = data.statistics.totalRegistrations.toString()
        binding.tvTotalRevenue.text = "$${data.statistics.totalRevenue}"
        binding.tvTotalAnnouncements.text = data.statistics.totalAnnouncements.toString()
        
        // Update upcoming events
        if (data.upcomingEvents.isNotEmpty()) {
            android.util.Log.d("OrganizerHome", "Loaded ${data.upcomingEvents.size} upcoming events")
            eventAdapter.updateEvents(data.upcomingEvents)
        }
    }

    private fun setupClickListeners() {
        // Top bar
        binding.ivNotifications.setOnClickListener {
            android.util.Log.d("OrganizerHome", "Notifications clicked")
        }

        binding.tvLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        com.example.hivehub.utils.SecurityUtils.clearToken(this)
        sharedPreferences.edit().clear().apply()
        
        val intent = Intent(this, com.example.hivehub.auth.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupQuickActions() {
        // Quick Actions
        binding.cvCreateEvent.setOnClickListener {
            android.util.Log.d("OrganizerHome", "cvCreateEvent clicked - navigating to CreateEventActivity")
            try {
                val intent = Intent(this, CreateEventActivity::class.java)
                startActivity(intent)
                android.util.Log.d("OrganizerHome", "startActivity(CreateEventActivity) called successfully")
            } catch (e: Exception) {
                android.util.Log.e("OrganizerHome", "Failed to start CreateEventActivity: ${e.message}")
                e.printStackTrace()
            }
        }

        binding.cvManageUsers.setOnClickListener {
            android.util.Log.d("OrganizerHome", "cvManageUsers clicked")
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }

        binding.cvViewPayments.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }

        binding.cvSendAnnouncement.setOnClickListener {
            android.util.Log.d("OrganizerHome", "Send Announcement clicked")
        }

        // See All Events
        binding.tvSeeAll.setOnClickListener {
            val intent = Intent(this, OrganizerEventsActivity::class.java)
            startActivity(intent)
        }

        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            android.util.Log.d("OrganizerHome", "Already on Dashboard")
        }

        binding.navEvents.setOnClickListener {
            android.util.Log.d("OrganizerHome", "Navigating to Events...")
            try {
                val intent = Intent(this, OrganizerEventsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                android.util.Log.e("OrganizerHome", "Failed to start OrganizerEventsActivity: ${e.message}")
                android.widget.Toast.makeText(this, "Could not open Events", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        binding.navUsers.setOnClickListener {
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }

        binding.navPayments.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }

        binding.navSettings.setOnClickListener {
            android.util.Log.d("OrganizerHome", "Settings clicked")
        }
    }
}