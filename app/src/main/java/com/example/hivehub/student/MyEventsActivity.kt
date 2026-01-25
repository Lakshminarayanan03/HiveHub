package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityMyEventsBinding

class MyEventsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMyEventsBinding
    private var isShowingUpcoming = true
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        showUpcomingEvents() // Default to upcoming events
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
        
        // Tab switcher
        binding.tabUpcoming.setOnClickListener {
            selectUpcomingTab()
        }
        
        binding.tabPast.setOnClickListener {
            selectPastTab()
        }
        
        // Cancel registration buttons
        binding.btnCancel1.setOnClickListener {
            showCancelDialog("Annual Tech Innovation Festival")
        }
        
        binding.btnCancel2.setOnClickListener {
            showCancelDialog("Student Art Exhibition: \"Future Visions\"")
        }
        
        binding.btnCancel3.setOnClickListener {
            showCancelDialog("Annual Charity Fun Run")
        }
        
        // Bottom navigation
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
        
        binding.navNetwork.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun selectUpcomingTab() {
        // Highlight Upcoming tab
        binding.tabUpcoming.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabUpcoming.setTextColor(getColor(R.color.white))
        
        // Reset Past tab
        binding.tabPast.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabPast.setTextColor(getColor(R.color.medium_gray))
        
        isShowingUpcoming = true
        showUpcomingEvents()
    }
    
    private fun selectPastTab() {
        // Highlight Past tab
        binding.tabPast.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabPast.setTextColor(getColor(R.color.white))
        
        // Reset Upcoming tab
        binding.tabUpcoming.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabUpcoming.setTextColor(getColor(R.color.medium_gray))
        
        isShowingUpcoming = false
        showPastEvents()
    }
    
    private fun showUpcomingEvents() {
        // Current events are already in the layout
        // In a real app, you would populate this dynamically
        Toast.makeText(this, "Showing upcoming events", Toast.LENGTH_SHORT).show()
    }
    
    private fun showPastEvents() {
        // In a real app, you would replace the event list with past events
        // For now, we'll show a message indicating the feature
        Toast.makeText(this, "Past events: Summer Music Festival (Attended), Spring Career Fair (Attended), Coding Bootcamp (Completed)", Toast.LENGTH_LONG).show()
    }
    
    private fun showCancelDialog(eventName: String) {
        // In a real app, you would show a confirmation dialog
        Toast.makeText(this, "Registration cancelled for $eventName", Toast.LENGTH_LONG).show()
    }
}