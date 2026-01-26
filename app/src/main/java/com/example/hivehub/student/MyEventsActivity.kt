package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityMyEventsBinding

import android.view.LayoutInflater
import android.widget.TextView
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.models.MyEvent
import com.example.hivehub.models.MyEventsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyEventsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMyEventsBinding
    private var isShowingUpcoming = true
    private var upcomingEvents: List<MyEvent> = emptyList()
    private var pastEvents: List<MyEvent> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        fetchMyEvents()
    }

    private fun fetchMyEvents() {
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("AUTH_TOKEN", null)

        if (token == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        RetrofitClient.instance.getMyEvents("Bearer $token").enqueue(object : Callback<MyEventsResponse> {
            override fun onResponse(call: Call<MyEventsResponse>, response: Response<MyEventsResponse>) {
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    if (data != null) {
                        upcomingEvents = data.upcomingEvents
                        pastEvents = data.pastEvents
                        refreshUI()
                    }
                } else {
                    Toast.makeText(this@MyEventsActivity, "Failed to load events", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<MyEventsResponse>, t: Throwable) {
                Toast.makeText(this@MyEventsActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun refreshUI() {
        binding.llMyEventsContainer.removeAllViews()
        val eventsToDisplay = if (isShowingUpcoming) upcomingEvents else pastEvents
        val inflater = LayoutInflater.from(this)
        
        if (eventsToDisplay.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No events found"
                gravity = android.view.Gravity.CENTER
                setPadding(0, 50, 0, 50)
            }
            binding.llMyEventsContainer.addView(emptyView)
            return
        }

        for (event in eventsToDisplay) {
            val eventView = inflater.inflate(R.layout.item_my_event_card, binding.llMyEventsContainer, false)
            
            eventView.findViewById<TextView>(R.id.tvTitle).text = event.title
            eventView.findViewById<TextView>(R.id.tvDate).text = "📅 ${event.eventDate}"
            eventView.findViewById<TextView>(R.id.tvVenue).text = "📍 ${event.venue}"
            
            val btnCancel = eventView.findViewById<TextView>(R.id.btnCancel)
            if (!isShowingUpcoming) {
                btnCancel.visibility = View.GONE
            } else {
                btnCancel.setOnClickListener {
                    showCancelDialog(event.title)
                }
            }
            
            eventView.setOnClickListener {
                val intent = Intent(this, EventDetailsActivity::class.java)
                intent.putExtra("EVENT_ID", event.eventId)
                startActivity(intent)
            }
            
            binding.llMyEventsContainer.addView(eventView)
        }
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Tab switcher
        binding.tabUpcoming.setOnClickListener { selectUpcomingTab() }
        binding.tabPast.setOnClickListener { selectPastTab() }
        
        // Bottom Navigation
        binding.navHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.navDiscover.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navMyEvents.setOnClickListener {
            // Already on My Events page
            Toast.makeText(this, "Already on My Events", Toast.LENGTH_SHORT).show()
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun selectUpcomingTab() {
        binding.tabUpcoming.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabUpcoming.setTextColor(getColor(R.color.white))
        binding.tabPast.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabPast.setTextColor(getColor(R.color.medium_gray))
        isShowingUpcoming = true
        refreshUI()
    }
    
    private fun selectPastTab() {
        binding.tabPast.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabPast.setTextColor(getColor(R.color.white))
        binding.tabUpcoming.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabUpcoming.setTextColor(getColor(R.color.medium_gray))
        isShowingUpcoming = false
        refreshUI()
    }
    
    private fun showCancelDialog(eventName: String) {
        Toast.makeText(this, "Cancellation for $eventName will be available soon!", Toast.LENGTH_LONG).show()
    }
}