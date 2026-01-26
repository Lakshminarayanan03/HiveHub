package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityHomeBinding
import com.example.hivehub.SettingsActivity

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
            try {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Banner action
        binding.tvViewAll.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        // Main action cards
        binding.cvFindEvents.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvMyEvents.setOnClickListener {
            try {
                Toast.makeText(this, "Opening My Events...", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MyEventsActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Error opening My Events: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        
        binding.cvConnect.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        // Explore more sections
        binding.llNetworking.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        binding.llLostFound.setOnClickListener {
            Toast.makeText(this, "Lost & Found clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.llCampusExplorer.setOnClickListener {
            Toast.makeText(this, "Campus Explorer clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            Toast.makeText(this, "Already on Home", Toast.LENGTH_SHORT).show()
        }
        
        binding.navDiscover.setOnClickListener {
            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
        }
        
        binding.navMyEvents.setOnClickListener {
            try {
                Toast.makeText(this, "Opening My Events from nav...", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MyEventsActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Error opening My Events: ${e.message}", Toast.LENGTH_LONG).show()
            }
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
}