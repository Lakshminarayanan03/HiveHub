package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityEventDetailsBinding
import com.example.hivehub.SettingsActivity

class EventDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEventDetailsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get event ID from intent
        val eventId = intent.getIntExtra("event_id", -1)
        if (eventId == -1) {
            Toast.makeText(this, "Invalid event ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupClickListeners(eventId)
        loadEventDetails(eventId)
    }

    private fun loadEventDetails(eventId: Int) {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return

        com.example.hivehub.api.RetrofitClient.instance.getEventDetails("Bearer $token", eventId)
            .enqueue(object : retrofit2.Callback<com.example.hivehub.models.EventDetailsResponse> {
                override fun onResponse(
                    call: retrofit2.Call<com.example.hivehub.models.EventDetailsResponse>,
                    response: retrofit2.Response<com.example.hivehub.models.EventDetailsResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        response.body()?.data?.let { data ->
                            updateUI(data)
                        }
                    } else {
                        Toast.makeText(this@EventDetailsActivity, "Failed to load details", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.example.hivehub.models.EventDetailsResponse>, t: Throwable) {
                    Toast.makeText(this@EventDetailsActivity, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateUI(data: com.example.hivehub.models.EventDetailsData) {
        binding.tvEventTitle.text = data.title
        binding.tvEventDate.text = data.eventDate
        binding.tvEventTime.text = data.eventTime
        binding.tvEventLocation.text = data.venue
        binding.tvEventDescription.text = data.fullDescription
        binding.tvOrganizerName.text = data.organizerName
        binding.tvAttendees.text = "Free Entry" // Placeholder or use fee
        
        if (data.fee > 0) {
            binding.tvAttendees.text = "Fee: $${data.fee}"
        }
    }
    
    private fun setupClickListeners(eventId: Int) {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Settings button
        findViewById<TextView>(R.id.btnSettings).setOnClickListener {
            try {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                android.util.Log.e("EventDetailsActivity", "Error opening settings: ${e.message}")
            }
        }
        
        // Register button
        binding.btnRegister.setOnClickListener {
            registerForEvent(eventId)
        }
        
        // Share button
        binding.btnShare.setOnClickListener {
            android.util.Log.d("EventDetailsActivity", "Share event clicked")
        }
        
        // Bookmark button
        binding.btnBookmark.setOnClickListener {
            android.util.Log.d("EventDetailsActivity", "Added to bookmarks")
        }
    }

    private fun registerForEvent(eventId: Int) {
        android.util.Log.d("EventDetails", "registerForEvent clicked for ID: $eventId")
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        
        if (token == null) {
            android.util.Log.e("EventDetails", "No auth token found, cannot register")
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show()
            return
        }

        android.util.Log.d("EventDetails", "Token retrieved successfully, starting API call")
        val prefs = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val userEmail = prefs.getString("user_email", "User")
        val userName = userEmail?.split("@")?.get(0)?.replaceFirstChar { it.uppercase() } ?: "Student"

        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Registering..."

        val request = com.example.hivehub.models.RegisterEventRequest(eventId)
        com.example.hivehub.api.RetrofitClient.instance.registerEvent("Bearer $token", request)
            .enqueue(object : retrofit2.Callback<com.example.hivehub.models.RegisterEventResponse> {
                override fun onResponse(
                    call: retrofit2.Call<com.example.hivehub.models.RegisterEventResponse>,
                    response: retrofit2.Response<com.example.hivehub.models.RegisterEventResponse>
                ) {
                    android.util.Log.d("EventDetails", "API Response received: ${response.code()}")
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Register"

                    if (response.isSuccessful && response.body()?.success == true) {
                        android.util.Log.d("EventDetails", "Registration successful, navigating to confirmation")
                        val intent = Intent(this@EventDetailsActivity, RegistrationConfirmedActivity::class.java).apply {
                            putExtra("EVENT_TITLE", binding.tvEventTitle.text.toString())
                            putExtra("EVENT_DATE", binding.tvEventDate.text.toString())
                            putExtra("EVENT_TIME", binding.tvEventTime.text.toString())
                            putExtra("EVENT_LOCATION", binding.tvEventLocation.text.toString())
                            putExtra("USER_NAME", userName)
                        }
                        startActivity(intent)
                        finish()
                    } else if (response.code() == 409) {
                        android.util.Log.w("EventDetails", "Already registered (409)")
                        Toast.makeText(this@EventDetailsActivity, "You are already registered!", Toast.LENGTH_SHORT).show()
                    } else {
                        val errorMsg = response.body()?.message ?: "Registration failed"
                        android.util.Log.e("EventDetails", "Registration failed: $errorMsg")
                        Toast.makeText(this@EventDetailsActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.example.hivehub.models.RegisterEventResponse>, t: Throwable) {
                    android.util.Log.e("EventDetails", "Network error during registration: ${t.message}")
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Register"
                    Toast.makeText(this@EventDetailsActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}