package com.example.hivehub.organizer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityOrganizerHomeBinding

class OrganizerHomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOrganizerHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizerHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivNotifications.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Quick Actions
        binding.cvCreateEvent.setOnClickListener {
            Toast.makeText(this, "Create Event - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvManageUsers.setOnClickListener {
            Toast.makeText(this, "Manage Users - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvViewPayments.setOnClickListener {
            Toast.makeText(this, "View Payments - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvSendAnnouncement.setOnClickListener {
            Toast.makeText(this, "Send Announcement - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // See All Events
        binding.tvSeeAll.setOnClickListener {
            Toast.makeText(this, "See All Events - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // Event Cards
        binding.cvEvent1.setOnClickListener {
            Toast.makeText(this, "Annual Tech Summit details", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvEvent2.setOnClickListener {
            Toast.makeText(this, "Digital Marketing Workshop details", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvEvent3.setOnClickListener {
            Toast.makeText(this, "Sustainability Conference details", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            Toast.makeText(this, "Already on Dashboard", Toast.LENGTH_SHORT).show()
        }
        
        binding.navEvents.setOnClickListener {
            Toast.makeText(this, "Events - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.navUsers.setOnClickListener {
            Toast.makeText(this, "Users - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.navPayments.setOnClickListener {
            Toast.makeText(this, "Payments - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.navSettings.setOnClickListener {
            Toast.makeText(this, "Settings - Coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
