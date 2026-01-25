package com.example.hivehub

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityEventDetailsBinding

class EventDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEventDetailsBinding
    private var eventTitle: String = ""
    private var eventDate: String = ""
    private var eventTime: String = ""
    private var eventLocation: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get event data from intent
        eventTitle = intent.getStringExtra("EVENT_TITLE") ?: "Event Title"
        eventDate = intent.getStringExtra("EVENT_DATE") ?: "Date"
        eventLocation = intent.getStringExtra("EVENT_LOCATION") ?: "Location"
        val eventDescription = intent.getStringExtra("EVENT_DESCRIPTION") ?: "Event description"
        val organizerName = intent.getStringExtra("ORGANIZER_NAME") ?: "Organizer"
        val attendeesCount = intent.getStringExtra("ATTENDEES_COUNT") ?: "0 people attending"
        eventTime = intent.getStringExtra("EVENT_TIME") ?: "Time"
        
        // Set event data
        binding.tvEventTitle.text = eventTitle
        binding.tvEventDate.text = eventDate
        binding.tvEventLocation.text = eventLocation
        binding.tvEventDescription.text = eventDescription
        binding.tvOrganizerName.text = organizerName
        binding.tvAttendees.text = attendeesCount
        binding.tvEventTime.text = eventTime
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Settings button - Temporarily commented out for build
        // binding.btnSettings.setOnClickListener {
        //     val intent = Intent(this, SettingsActivity::class.java)
        //     startActivity(intent)
        // }
        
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
            val intent = Intent(this, RegistrationConfirmedActivity::class.java).apply {
                putExtra("EVENT_TITLE", eventTitle)
                putExtra("EVENT_DATE", eventDate)
                putExtra("EVENT_TIME", eventTime)
                putExtra("EVENT_LOCATION", eventLocation)
                putExtra("USER_NAME", "Alex Johnson") // This could be dynamic based on logged-in user
            }
            startActivity(intent)
        }
    }
}