package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityDiscoverBinding

import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.models.DiscoverEvent
import com.example.hivehub.models.DiscoverResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DiscoverActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDiscoverBinding
    private var currentCategory: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiscoverBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        fetchEvents()
    }

    private fun fetchEvents(category: String? = null) {
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("AUTH_TOKEN", null)

        if (token == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        RetrofitClient.instance.getEvents("Bearer $token", category).enqueue(object : Callback<DiscoverResponse> {
            override fun onResponse(call: Call<DiscoverResponse>, response: Response<DiscoverResponse>) {
                if (response.isSuccessful) {
                    val events = response.body()?.data?.events ?: emptyList()
                    updateUI(events)
                } else {
                    Toast.makeText(this@DiscoverActivity, "Failed to load events", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DiscoverResponse>, t: Throwable) {
                Toast.makeText(this@DiscoverActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(events: List<DiscoverEvent>) {
        binding.llEventsGridContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        
        // Create rows of 2 cards each
        var currentRow: LinearLayout? = null
        
        for ((index, event) in events.withIndex()) {
            if (index % 2 == 0) {
                // Start a new row
                currentRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 16) // Bottom margin for the row
                    layoutParams = params
                }
                binding.llEventsGridContainer.addView(currentRow)
            }
            
            val eventView = inflater.inflate(R.layout.item_event_card_small, currentRow, false)
            
            // Adjust margins for left/right cards
            val params = eventView.layoutParams as LinearLayout.LayoutParams
            if (index % 2 == 0) {
                params.setMargins(0, 0, 8, 0)
            } else {
                params.setMargins(8, 0, 0, 0)
            }
            eventView.layoutParams = params
            
            eventView.findViewById<TextView>(R.id.tvTitle).text = event.title
            eventView.findViewById<TextView>(R.id.tvDate).text = "📅 ${event.eventDate}" // Format date if needed
            eventView.findViewById<TextView>(R.id.tvVenue).text = "📍 ${event.venue}"
            
            eventView.findViewById<TextView>(R.id.btnViewDetails).setOnClickListener {
                val intent = Intent(this, EventDetailsActivity::class.java)
                intent.putExtra("EVENT_ID", event.eventId)
                startActivity(intent)
            }
            
            currentRow?.addView(eventView)
        }
        
        // Add a dummy card if odd number of events to maintain alignment (optional)
        if (events.size % 2 != 0 && currentRow != null) {
            val dummyView = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, 1).apply { weight = 1f }
            }
            currentRow.addView(dummyView)
        }
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Categories
        binding.tabCultural.setOnClickListener { selectTab("Cultural") }
        binding.tabTechnical.setOnClickListener { selectTab("Technical") }
        binding.tabSports.setOnClickListener { selectTab("Sports") }
        binding.tabAcademics.setOnClickListener { selectTab("Academics") }
        
        // Bottom Navigation
        binding.navHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.navMyEvents.setOnClickListener {
            startActivity(Intent(this, MyEventsActivity::class.java))
            finish()
        }
        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
    
    private fun selectTab(tabName: String) {
        // Simple visual feedback and refresh data
        currentCategory = tabName.lowercase()
        fetchEvents(currentCategory)
        
        // Reset and highlight labels (simplified version of your original)
        val tabs = listOf(binding.tabCultural, binding.tabTechnical, binding.tabSports, binding.tabAcademics)
        for (tab in tabs) {
            tab.setBackgroundColor(getColor(R.color.light_gray))
            tab.setTextColor(getColor(R.color.black))
        }
        
        val selected = when(tabName) {
            "Cultural" -> binding.tabCultural
            "Technical" -> binding.tabTechnical
            "Sports" -> binding.tabSports
            else -> binding.tabAcademics
        }
        selected.setBackgroundColor(getColor(R.color.primary_blue))
        selected.setTextColor(getColor(R.color.white))
    }
}