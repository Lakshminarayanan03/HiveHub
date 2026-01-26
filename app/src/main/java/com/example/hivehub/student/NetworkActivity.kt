package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityNetworkBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity

class NetworkActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNetworkBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNetworkBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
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
        
        // Connect buttons for suggested connections
        binding.btnConnect1.setOnClickListener {
            Toast.makeText(this, "Connection request sent to Sarah Chen", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnConnect2.setOnClickListener {
            Toast.makeText(this, "Connection request sent to Alex Rodriguez", Toast.LENGTH_SHORT).show()
        }
        
        // Message buttons for existing connections
        binding.btnMessage1.setOnClickListener {
            Toast.makeText(this, "Message sent to Emily Johnson", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnMessage2.setOnClickListener {
            Toast.makeText(this, "Message sent to Michael Brown", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnMessage3.setOnClickListener {
            Toast.makeText(this, "Message sent to Jessica Davis", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnMessage4.setOnClickListener {
            Toast.makeText(this, "Message sent to David Wilson", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnMessage5.setOnClickListener {
            Toast.makeText(this, "Message sent to Lisa Anderson", Toast.LENGTH_SHORT).show()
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
        }
        
        binding.navMyEvents.setOnClickListener {
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navNetwork.setOnClickListener {
            Toast.makeText(this, "Already on Network", Toast.LENGTH_SHORT).show()
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
}