package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityNetworkBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity
import com.example.hivehub.utils.BottomNavigationHelper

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
                android.util.Log.e("NetworkActivity", "Error opening settings: ${e.message}")
            }
        }
        
        // Connect buttons for suggested connections
        binding.btnConnect1.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Connection request sent to Sarah Chen")
        }
        
        binding.btnConnect2.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Connection request sent to Alex Rodriguez")
        }
        
        // Message buttons for existing connections
        binding.btnMessage1.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Message sent to Emily Johnson")
        }
        
        binding.btnMessage2.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Message sent to Michael Brown")
        }
        
        binding.btnMessage3.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Message sent to Jessica Davis")
        }
        
        binding.btnMessage4.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Message sent to David Wilson")
        }
        
        binding.btnMessage5.setOnClickListener {
            android.util.Log.d("NetworkActivity", "Message sent to Lisa Anderson")
        }
        
        // Bottom navigation
        BottomNavigationHelper.setupBottomNavigation(
            activity = this,
            navHome = binding.navHome,
            navDiscover = binding.navDiscover,
            navMyEvents = binding.navMyEvents,
            navNetwork = binding.navNetwork,
            navProfile = binding.navProfile,
            currentActivity = "network"
        )
    }
}