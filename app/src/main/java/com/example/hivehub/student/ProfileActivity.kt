package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.databinding.ActivityProfileBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.ProfileResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        fetchProfileData()
    }

    private fun fetchProfileData() {
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("AUTH_TOKEN", null)

        if (token == null) {
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Add a simple loading state? (There is no ProgressBar in layout yet, let's just use toast)
        // Actually I should add a ProgressBar to activity_profile.xml too.
        
        RetrofitClient.instance.getProfile("Bearer $token").enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    val profile = response.body()?.data
                    if (profile != null) {
                        updateUI(profile)
                    }
                } else {
                    Toast.makeText(this@ProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(profile: com.example.hivehub.models.ProfileData) {
        binding.tvProfileName.text = profile.name
        binding.tvProfileEmail.text = profile.email
        binding.tvProfileCollege.text = profile.college ?: "Not provided"
        binding.tvProfileMajor.text = profile.department ?: "Not provided"
        binding.tvProfilePhone.text = profile.phone ?: "Not provided"
        
        val description = "${profile.department ?: ""} Student | ${profile.college ?: ""}"
        binding.tvProfileDescription.text = description
        
        binding.tvEventsAttendedCount.text = profile.totalEventsRegistered.toString()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Settings button
        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
        
        // Edit Profile button
        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(this, "Edit Profile clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Privacy Settings
        binding.llAccountDiscoverable.setOnClickListener {
            Toast.makeText(this, "Account Discoverable settings", Toast.LENGTH_SHORT).show()
        }
        
        binding.llShowActivityStatus.setOnClickListener {
            Toast.makeText(this, "Activity Status settings", Toast.LENGTH_SHORT).show()
        }
        
        // Security Settings
        binding.llChangePassword.setOnClickListener {
            Toast.makeText(this, "Change Password", Toast.LENGTH_SHORT).show()
        }
        
        binding.llTwoFactor.setOnClickListener {
            Toast.makeText(this, "Two-Factor Authentication", Toast.LENGTH_SHORT).show()
        }
        
        // Account Actions
        binding.llFeedbackSupport.setOnClickListener {
            Toast.makeText(this, "Feedback & Support", Toast.LENGTH_SHORT).show()
        }
        
        binding.llLogout.setOnClickListener {
            showLogoutDialog()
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
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navProfile.setOnClickListener {
            // Already on Profile page
            Toast.makeText(this, "Already on Profile", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showLogoutDialog() {
        // In a real app, you would show a confirmation dialog
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        
        // Navigate back to login
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}