package com.example.hivehub

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar actions
        binding.ivSettings.setOnClickListener {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.ivNotifications.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Banner action
        binding.tvViewAll.setOnClickListener {
            Toast.makeText(this, "View All Events", Toast.LENGTH_SHORT).show()
        }
        
        // Main action cards
        binding.cvFindEvents.setOnClickListener {
            Toast.makeText(this, "Find Events clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvMyEvents.setOnClickListener {
            Toast.makeText(this, "My Events clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.cvConnect.setOnClickListener {
            Toast.makeText(this, "Connect clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Explore more sections
        binding.llNetworking.setOnClickListener {
            Toast.makeText(this, "Networking clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llLostFound.setOnClickListener {
            Toast.makeText(this, "Lost & Found clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llCampusExplorer.setOnClickListener {
            Toast.makeText(this, "Campus Explorer clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            Toast.makeText(this, "Home clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.navDiscover.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        binding.navMyEvents.setOnClickListener {
            Toast.makeText(this, "My Events clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.navNetwork.setOnClickListener {
            Toast.makeText(this, "Network clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.navProfile.setOnClickListener {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show()
        }
    }
}