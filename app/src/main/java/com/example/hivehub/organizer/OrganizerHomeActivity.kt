package com.example.hivehub.organizer

import android.content.Intent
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
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }

        binding.cvViewPayments.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }

        binding.cvSendAnnouncement.setOnClickListener {
            Toast.makeText(this, "Send Announcement - Coming soon", Toast.LENGTH_SHORT).show()
        }

        // See All Events
        binding.tvSeeAll.setOnClickListener {
            val intent = Intent(this, OrganizerEventsActivity::class.java)
            startActivity(intent)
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
            val intent = Intent(this, OrganizerEventsActivity::class.java)
            startActivity(intent)
        }

        binding.navUsers.setOnClickListener {
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }

        binding.navPayments.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }

        binding.navSettings.setOnClickListener {
            Toast.makeText(this, "Settings - Coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}