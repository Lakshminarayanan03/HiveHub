package com.example.hivehub.auth

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityRegistrationConfirmedBinding

class RegistrationConfirmedActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegistrationConfirmedBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationConfirmedBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get event data from intent
        val eventTitle = intent.getStringExtra("EVENT_TITLE") ?: "Event"
        val eventDate = intent.getStringExtra("EVENT_DATE") ?: "Date"
        val eventTime = intent.getStringExtra("EVENT_TIME") ?: "Time"
        val eventLocation = intent.getStringExtra("EVENT_LOCATION") ?: "Location"
        val userName = intent.getStringExtra("USER_NAME") ?: "User"
        
        // Set dynamic content
        binding.tvConfirmationMessage.text = "Hi $userName, your registration for $eventTitle is confirmed!"
        binding.tvEventDateTime.text = "$eventDate at ${eventTime.split(" - ")[0]}"
        binding.tvEventLocationConfirm.text = eventLocation
        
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
        
        // Add to Calendar button
        binding.btnAddToCalendar.setOnClickListener {
            Toast.makeText(this, "Event added to calendar!", Toast.LENGTH_SHORT).show()
        }
    }
}