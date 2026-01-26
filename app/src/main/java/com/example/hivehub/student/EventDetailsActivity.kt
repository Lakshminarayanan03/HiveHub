package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.auth.RegistrationConfirmedActivity
import com.example.hivehub.databinding.ActivityEventDetailsBinding

import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.models.EventDetailsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EventDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEventDetailsBinding
    private var eventId: Int = -1
    private var currentEvent: com.example.hivehub.models.EventDetailsData? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        eventId = intent.getIntExtra("EVENT_ID", -1)
        
        if (eventId != -1) {
            fetchEventDetails()
        } else {
            // Fallback for intent-based data (optional legacy support)
            populateFromIntent()
        }
        
        setupClickListeners()
    }

    private fun fetchEventDetails() {
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("AUTH_TOKEN", null)

        if (token == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        RetrofitClient.instance.getEventDetails("Bearer $token", eventId).enqueue(object : Callback<EventDetailsResponse> {
            override fun onResponse(call: Call<EventDetailsResponse>, response: Response<EventDetailsResponse>) {
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    if (data != null) {
                        currentEvent = data
                        updateUI(data)
                    }
                } else {
                    Toast.makeText(this@EventDetailsActivity, "Failed to load event details", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<EventDetailsResponse>, t: Throwable) {
                Toast.makeText(this@EventDetailsActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(event: com.example.hivehub.models.EventDetailsData) {
        binding.tvEventTitle.text = event.title
        binding.tvEventDate.text = event.eventDate
        binding.tvEventTime.text = event.eventTime
        binding.tvEventLocation.text = event.venue
        binding.tvEventDescription.text = event.fullDescription
        binding.tvOrganizerName.text = event.organizerName
        binding.tvAttendees.text = "Loading attendees..." // Dashboard/Discover has this, Details API might need it
    }

    private fun populateFromIntent() {
        binding.tvEventTitle.text = intent.getStringExtra("EVENT_TITLE") ?: "Event Title"
        binding.tvEventDate.text = intent.getStringExtra("EVENT_DATE") ?: "Date"
        binding.tvEventLocation.text = intent.getStringExtra("EVENT_LOCATION") ?: "Location"
        binding.tvEventDescription.text = intent.getStringExtra("EVENT_DESCRIPTION") ?: "Event description"
        binding.tvOrganizerName.text = intent.getStringExtra("ORGANIZER_NAME") ?: "Organizer"
        binding.tvAttendees.text = intent.getStringExtra("ATTENDEES_COUNT") ?: "0 people attending"
        binding.tvEventTime.text = intent.getStringExtra("EVENT_TIME") ?: "Time"
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Bookmark button
        binding.btnBookmark.setOnClickListener {
            Toast.makeText(this, "Event bookmarked", Toast.LENGTH_SHORT).show()
        }
        
        // Share button
        binding.btnShare.setOnClickListener {
            Toast.makeText(this, "Share event", Toast.LENGTH_SHORT).show()
        }
        
        // Register button
        binding.btnRegister.setOnClickListener {
            val event = currentEvent
            val intent = Intent(this, RegistrationConfirmedActivity::class.java).apply {
                if (event != null) {
                    putExtra("EVENT_TITLE", event.title)
                    putExtra("EVENT_DATE", event.eventDate)
                    putExtra("EVENT_TIME", event.eventTime)
                    putExtra("EVENT_LOCATION", event.venue)
                } else {
                    putExtra("EVENT_TITLE", binding.tvEventTitle.text.toString())
                    putExtra("EVENT_DATE", binding.tvEventDate.text.toString())
                    putExtra("EVENT_TIME", binding.tvEventTime.text.toString())
                    putExtra("EVENT_LOCATION", binding.tvEventLocation.text.toString())
                }
                putExtra("USER_NAME", "Student") // In a real app, fetch from sharedPrefs/profile
            }
            startActivity(intent)
        }
    }
}
