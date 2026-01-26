package com.example.hivehub.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminUserManagementBinding

class AdminUserManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminUserManagementBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivBack.setOnClickListener {
            Toast.makeText(this, "Back button clicked", Toast.LENGTH_SHORT).show()
            finish()
        }
        
        binding.ivSearch.setOnClickListener {
            Toast.makeText(this, "Search button clicked", Toast.LENGTH_SHORT).show()
            binding.etSearchUsers.requestFocus()
        }
        
        // Search functionality
        binding.etSearchUsers.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                Toast.makeText(this, "Search users...", Toast.LENGTH_SHORT).show()
            }
        }
        
        // User Actions - Added debug toasts
        binding.btnBlock1.setOnClickListener {
            Toast.makeText(this, "Block button 1 clicked", Toast.LENGTH_SHORT).show()
            showBlockDialog("Alice Johnson")
        }
        
        binding.btnBlock2.setOnClickListener {
            Toast.makeText(this, "Block button 2 clicked", Toast.LENGTH_SHORT).show()
            showBlockDialog("Bob Williams")
        }
        
        binding.btnApprove3.setOnClickListener {
            Toast.makeText(this, "Approve button 3 clicked", Toast.LENGTH_SHORT).show()
            showApproveDialog("Charlie Brown")
        }
        
        binding.btnBlock4.setOnClickListener {
            Toast.makeText(this, "Block button 4 clicked", Toast.LENGTH_SHORT).show()
            showBlockDialog("Diana Prince")
        }
        
        binding.btnBlock5.setOnClickListener {
            Toast.makeText(this, "Block button 5 clicked", Toast.LENGTH_SHORT).show()
            showBlockDialog("Eve Adams")
        }
        
        binding.btnApprove6.setOnClickListener {
            Toast.makeText(this, "Approve button 6 clicked", Toast.LENGTH_SHORT).show()
            showApproveDialog("Frank Miller")
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            Toast.makeText(this, "Navigating to Dashboard", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navColleges.setOnClickListener {
            Toast.makeText(this, "Navigating to Colleges", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navUsers.setOnClickListener {
            Toast.makeText(this, "Already on Users", Toast.LENGTH_SHORT).show()
        }
        
        binding.navEvents.setOnClickListener {
            Toast.makeText(this, "Navigating to Events", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        binding.navReports.setOnClickListener {
            Toast.makeText(this, "Navigating to Reports", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showBlockDialog(userName: String) {
        AlertDialog.Builder(this)
            .setTitle("Block User")
            .setMessage("Are you sure you want to block $userName? This will prevent them from accessing the platform.")
            .setPositiveButton("Block") { _, _ ->
                Toast.makeText(this, "$userName has been blocked", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showApproveDialog(userName: String) {
        AlertDialog.Builder(this)
            .setTitle("Approve User")
            .setMessage("Approve $userName's account? This will grant them full access to the platform.")
            .setPositiveButton("Approve") { _, _ ->
                Toast.makeText(this, "$userName has been approved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}