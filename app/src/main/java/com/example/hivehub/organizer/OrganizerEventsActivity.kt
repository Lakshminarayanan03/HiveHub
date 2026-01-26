package com.example.hivehub.organizer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityOrganizerEventsBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity

class OrganizerEventsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOrganizerEventsBinding
    private var currentTab = "All Events"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizerEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Add Event button
        binding.btnAddEvent.setOnClickListener {
            Toast.makeText(this, "Add New Event", Toast.LENGTH_SHORT).show()
        }
        
        // Tab switcher
        binding.tabAll.setOnClickListener {
            selectTab("All Events")
        }
        
        binding.tabUpcoming.setOnClickListener {
            selectTab("Upcoming")
        }
        
        binding.tabActive.setOnClickListener {
            selectTab("Active")
        }
        
        binding.tabPast.setOnClickListener {
            selectTab("Past")
        }
        
        binding.tabDrafts.setOnClickListener {
            selectTab("Drafts")
        }
        
        // Event 1 Actions
        binding.btnViewDetails1.setOnClickListener {
            Toast.makeText(this, "Viewing details for Annual Tech Conference 2024", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnEdit1.setOnClickListener {
            Toast.makeText(this, "Editing Annual Tech Conference 2024", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnRegistrations1.setOnClickListener {
            Toast.makeText(this, "245 registrations for Annual Tech Conference 2024", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnAnalytics1.setOnClickListener {
            Toast.makeText(this, "Analytics for Annual Tech Conference 2024", Toast.LENGTH_SHORT).show()
        }
        
        // Event 2 Actions
        binding.btnViewDetails2.setOnClickListener {
            Toast.makeText(this, "Viewing details for Spring Art Exhibition", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnEdit2.setOnClickListener {
            Toast.makeText(this, "Editing Spring Art Exhibition", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnRegistrations2.setOnClickListener {
            Toast.makeText(this, "89 registrations for Spring Art Exhibition", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnAnalytics2.setOnClickListener {
            Toast.makeText(this, "Analytics for Spring Art Exhibition", Toast.LENGTH_SHORT).show()
        }
        
        // Event 3 Actions
        binding.btnViewDetails3.setOnClickListener {
            Toast.makeText(this, "Viewing details for Campus Hackathon Challenge", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnEdit3.setOnClickListener {
            Toast.makeText(this, "Editing Campus Hackathon Challenge", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnRegistrations3.setOnClickListener {
            Toast.makeText(this, "32 registrations for Campus Hackathon Challenge", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnAnalytics3.setOnClickListener {
            Toast.makeText(this, "Analytics for Campus Hackathon Challenge", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            val intent = Intent(this, OrganizerHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navEvents.setOnClickListener {
            Toast.makeText(this, "Already on Events", Toast.LENGTH_SHORT).show()
        }
        
        binding.navAnalytics.setOnClickListener {
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navMessages.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun selectTab(tabName: String) {
        // Reset all tabs
        binding.tabAll.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabAll.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabUpcoming.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabUpcoming.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabActive.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabActive.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabPast.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabPast.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabDrafts.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabDrafts.setTextColor(getColor(R.color.medium_gray))
        
        // Highlight selected tab
        when (tabName) {
            "All Events" -> {
                binding.tabAll.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabAll.setTextColor(getColor(R.color.white))
            }
            "Upcoming" -> {
                binding.tabUpcoming.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabUpcoming.setTextColor(getColor(R.color.white))
            }
            "Active" -> {
                binding.tabActive.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabActive.setTextColor(getColor(R.color.white))
            }
            "Past" -> {
                binding.tabPast.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabPast.setTextColor(getColor(R.color.white))
            }
            "Drafts" -> {
                binding.tabDrafts.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabDrafts.setTextColor(getColor(R.color.white))
            }
        }
        
        currentTab = tabName
        Toast.makeText(this, "$tabName selected", Toast.LENGTH_SHORT).show()
    }
}