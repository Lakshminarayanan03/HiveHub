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
        
        // Get event data from intent
        val eventTitle = intent.getStringExtra("EVENT_TITLE") ?: "Event Title"
        val eventDate = intent.getStringExtra("EVENT_DATE") ?: "Event Date"
        val eventLocation = intent.getStringExtra("EVENT_LOCATION") ?: "Event Location"
        val eventDescription = intent.getStringExtra("EVENT_DESCRIPTION") ?: "Event Description"
        val organizerName = intent.getStringExtra("ORGANIZER_NAME") ?: "Organizer"
        val attendeesCount = intent.getStringExtra("ATTENDEES_COUNT") ?: "0 people attending"
        val eventTime = intent.getStringExtra("EVENT_TIME") ?: "Event Time"
        
        // Set the data to views
        binding.tvEventTitle.text = eventTitle
        binding.tvEventDate.text = eventDate
        binding.tvEventLocation.text = eventLocation
        binding.tvEventDescription.text = eventDescription
        binding.tvOrganizerName.text = organizerName
        binding.tvAttendees.text = attendeesCount
        binding.tvEventTime.text = eventTime
        
        setupClickListeners(eventTitle, eventDate, eventTime, eventLocation)
    }
    
    private fun setupClickListeners(eventTitle: String, eventDate: String, eventTime: String, eventLocation: String) {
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
                Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Register button
        binding.btnRegister.setOnClickListener {
            val intent = Intent(this, RegistrationConfirmedActivity::class.java).apply {
                putExtra("EVENT_TITLE", eventTitle)
                putExtra("EVENT_DATE", eventDate)
                putExtra("EVENT_TIME", eventTime)
                putExtra("EVENT_LOCATION", eventLocation)
                putExtra("USER_NAME", "Alex Johnson") // This could be dynamic based on logged-in user
            }
            startActivity(intent)
        }
        
        // Share button
        binding.btnShare.setOnClickListener {
            Toast.makeText(this, "Share event clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Bookmark button
        binding.btnBookmark.setOnClickListener {
            Toast.makeText(this, "Added to bookmarks", Toast.LENGTH_SHORT).show()
        }
    }
}