package com.example.hivehub.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminHomeBinding

class AdminHomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivNotifications.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Activity Stream Items
        binding.activity1.setOnClickListener {
            Toast.makeText(this, "User registration activity details", Toast.LENGTH_SHORT).show()
        }
        
        binding.activity2.setOnClickListener {
            Toast.makeText(this, "Event approval activity details", Toast.LENGTH_SHORT).show()
        }
        
        binding.activity3.setOnClickListener {
            Toast.makeText(this, "New college added activity details", Toast.LENGTH_SHORT).show()
        }
        
        binding.activity4.setOnClickListener {
            Toast.makeText(this, "User permissions update details", Toast.LENGTH_SHORT).show()
        }
        
        binding.activity5.setOnClickListener {
            Toast.makeText(this, "Report generation details", Toast.LENGTH_SHORT).show()
        }
        
        // System Alerts
        binding.alert1.setOnClickListener {
            Toast.makeText(this, "Server health alert - View details", Toast.LENGTH_SHORT).show()
        }
        
        binding.alert2.setOnClickListener {
            Toast.makeText(this, "Maintenance notification details", Toast.LENGTH_SHORT).show()
        }
        
        binding.alert3.setOnClickListener {
            Toast.makeText(this, "Database error details", Toast.LENGTH_SHORT).show()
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
        
        binding.navStats.setOnClickListener {
            Toast.makeText(this, "Stats - Coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.navReports.setOnClickListener {
            Toast.makeText(this, "Reports - Coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
