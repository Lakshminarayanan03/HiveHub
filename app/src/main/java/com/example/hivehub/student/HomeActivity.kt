package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityHomeBinding

import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.models.DashboardEvent
import com.example.hivehub.models.HomeResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        fetchDashboardData()
    }

    private fun fetchDashboardData() {
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("AUTH_TOKEN", null)

        if (token == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        RetrofitClient.instance.getDashboard("Bearer $token").enqueue(object : Callback<HomeResponse> {
            override fun onResponse(call: Call<HomeResponse>, response: Response<HomeResponse>) {
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    if (data != null) {
                        updateUI(data)
                    }
                } else {
                    Toast.makeText(this@HomeActivity, "Failed to load dashboard", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<HomeResponse>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: com.example.hivehub.models.HomeData) {
        // Update stats
        binding.tvMyEventsCount.text = data.stats.myRegistrations.toString()
        
        // Update upcoming events
        binding.llUpcomingEventsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        
        for (event in data.upcomingEvents) {
            val eventView = inflater.inflate(R.layout.item_event_card, binding.llUpcomingEventsContainer, false)
            
            eventView.findViewById<TextView>(R.id.tvTitle).text = event.title
            eventView.findViewById<TextView>(R.id.tvDate).text = "📅 ${event.formattedDate}"
            eventView.findViewById<TextView>(R.id.tvVenue).text = "📍 ${event.venue}"
            eventView.findViewById<TextView>(R.id.tvCategory).text = event.category
            
            eventView.setOnClickListener {
                val intent = Intent(this, EventDetailsActivity::class.java)
                intent.putExtra("EVENT_ID", event.eventId)
                startActivity(intent)
            }
            
            binding.llUpcomingEventsContainer.addView(eventView)
        }
    }
    
    private fun setupClickListeners() {
        // Top bar actions
        binding.ivSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
        
        binding.ivNotifications.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Banner action
        binding.tvBannerViewAll.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        // Main action cards
        binding.cvFindEvents.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvMyEvents.setOnClickListener {
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvConnect.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        // Explore more sections
        binding.llNetworking.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        binding.llLostFound.setOnClickListener {
            Toast.makeText(this, "Lost & Found clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llCampusExplorer.setOnClickListener {
            Toast.makeText(this, "Campus Explorer clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            // Already on Home
        }
        
        binding.navDiscover.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navMyEvents.setOnClickListener {
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navNetwork.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}