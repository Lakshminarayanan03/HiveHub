package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityNetworkBinding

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
        
        // Settings button - Temporarily commented out for build
        // binding.btnSettings.setOnClickListener {
        //     val intent = Intent(this, SettingsActivity::class.java)
        //     startActivity(intent)
        // }
        
        // Connect buttons for suggested connections
        binding.btnConnect1.setOnClickListener {
            showConnectDialog("Olivia Wilson")
        }
        
        binding.btnConnect2.setOnClickListener {
            showConnectDialog("Ethan Davies")
        }
        
        // Message buttons for existing connections
        binding.btnMessage1.setOnClickListener {
            showMessageDialog("Sophia Lee")
        }
        
        binding.btnMessage2.setOnClickListener {
            showMessageDialog("Daniel Kim")
        }
        
        binding.btnMessage3.setOnClickListener {
            showMessageDialog("Chloe Park")
        }
        
        binding.btnMessage4.setOnClickListener {
            showMessageDialog("Noah Brown")
        }
        
        binding.btnMessage5.setOnClickListener {
            showMessageDialog("Isabella Garcia")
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
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navNetwork.setOnClickListener {
            // Already on Network page
            Toast.makeText(this, "Already on Network", Toast.LENGTH_SHORT).show()
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showConnectDialog(personName: String) {
        Toast.makeText(this, "Connection request sent to $personName", Toast.LENGTH_LONG).show()
    }
    
    private fun showMessageDialog(personName: String) {
        Toast.makeText(this, "Opening chat with $personName", Toast.LENGTH_SHORT).show()
    }
}