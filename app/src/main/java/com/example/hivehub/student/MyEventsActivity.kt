package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityMyEventsBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity

class MyEventsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyEventsBinding
    private var isShowingUpcoming = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMyEventsBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupClickListeners()
            showUpcomingEvents() // Default to upcoming events
        } catch (e: Exception) {
            Toast.makeText(this, "Error loading My Events: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        try {
            // Back button
            binding.btnBack.setOnClickListener {
                finish()
            }

            // Settings button
            findViewById<TextView>(R.id.btnSettings)?.setOnClickListener {
                try {
                    val intent = Intent(this, SettingsActivity::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
                }
            }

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
        } catch (e: Exception) {
            Toast.makeText(this, "Error setting up click listeners: ${e.message}", Toast.LENGTH_LONG).show()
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
        Toast.makeText(this, "Showing upcoming events", Toast.LENGTH_SHORT).show()
    }

    private fun showPastEvents() {
        Toast.makeText(this, "Past events: Summer Music Festival (Attended), Spring Career Fair (Attended), Coding Bootcamp (Completed)", Toast.LENGTH_LONG).show()
    }

    private fun showCancelDialog(eventName: String) {
        Toast.makeText(this, "Registration cancelled for $eventName", Toast.LENGTH_LONG).show()
    }
}