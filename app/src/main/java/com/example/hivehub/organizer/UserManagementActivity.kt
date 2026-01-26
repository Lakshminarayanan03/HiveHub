package com.example.hivehub.organizer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityUserManagementBinding
import com.example.hivehub.SettingsActivity

class UserManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserManagementBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Search button
        binding.btnSearch.setOnClickListener {
            Toast.makeText(this, "Search users", Toast.LENGTH_SHORT).show()
        }
        
        // Search bar
        binding.etSearchUsers.setOnClickListener {
            Toast.makeText(this, "Search functionality", Toast.LENGTH_SHORT).show()
        }
        
        // Role dropdowns
        binding.roleAlice.setOnClickListener {
            showRoleOptions("Alice Johnson", "Speaker")
        }
        
        binding.roleBob.setOnClickListener {
            showRoleOptions("Bob Williams", "Volunteer")
        }
        
        binding.roleCharlie.setOnClickListener {
            showRoleOptions("Charlie Brown", "Attendee")
        }
        
        binding.roleDiana.setOnClickListener {
            showRoleOptions("Diana Miller", "Attendee")
        }
        
        binding.roleEve.setOnClickListener {
            showRoleOptions("Eve Davis", "Organizer")
        }
        
        // Bottom navigation
        binding.navDashboard.setOnClickListener {
            val intent = Intent(this, OrganizerHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navEvents.setOnClickListener {
            val intent = Intent(this, OrganizerEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navUsers.setOnClickListener {
            Toast.makeText(this, "Already on Users", Toast.LENGTH_SHORT).show()
        }
        
        binding.navPayments.setOnClickListener {
            val intent = Intent(this, PaymentsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showRoleOptions(userName: String, currentRole: String) {
        val roles = arrayOf("Attendee", "Speaker", "Volunteer", "Organizer", "Admin")
        
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Change role for $userName")
        builder.setItems(roles) { dialog, which ->
            val selectedRole = roles[which]
            Toast.makeText(this, "$userName role changed to $selectedRole", Toast.LENGTH_SHORT).show()
            
            // Update the UI based on selection
            when (userName) {
                "Alice Johnson" -> binding.roleAlice.text = "$selectedRole ▼"
                "Bob Williams" -> binding.roleBob.text = "$selectedRole ▼"
                "Charlie Brown" -> binding.roleCharlie.text = "$selectedRole ▼"
                "Diana Miller" -> binding.roleDiana.text = "$selectedRole ▼"
                "Eve Davis" -> binding.roleEve.text = "$selectedRole ▼"
            }
            
            dialog.dismiss()
        }
        builder.show()
    }
}