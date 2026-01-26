package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityRegistrationConfirmedBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity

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
        
        // Set personalized confirmation message
        binding.tvConfirmationMessage.text = "Great news, $userName! You're all set for $eventTitle"
        
        // Set event details
        binding.tvEventDateTime.text = "$eventDate at $eventTime"
        binding.tvEventLocationConfirm.text = eventLocation
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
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
        
        // Add to Calendar button
        binding.btnAddToCalendar.setOnClickListener {
            Toast.makeText(this, "Event added to calendar", Toast.LENGTH_SHORT).show()
        }
    }
}