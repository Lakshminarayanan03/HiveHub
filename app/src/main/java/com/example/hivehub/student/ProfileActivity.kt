package com.example.hivehub.student

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityProfileBinding
import com.example.hivehub.R
import com.example.hivehub.SettingsActivity
import com.example.hivehub.auth.LoginActivity
import com.example.hivehub.utils.BottomNavigationHelper
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.ProfileResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    private lateinit var sharedPreferences: SharedPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupClickListeners()
        loadProfileData()
    }
    
    private fun loadProfileData() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) {
            android.util.Log.e("ProfileActivity", "No auth token found")
            return
        }
        
        android.util.Log.d("ProfileActivity", "Making API call to profile with token: $token")
        
        RetrofitClient.instance.getProfile("Bearer $token").enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                android.util.Log.d("ProfileActivity", "API Response received: ${response.code()}")
                if (response.isSuccessful) {
                    val profileResponse = response.body()
                    android.util.Log.d("ProfileActivity", "Response body: $profileResponse")
                    if (profileResponse?.success == true) {
                        updateProfileUI(profileResponse)
                    } else {
                        android.util.Log.e("ProfileActivity", "API returned success=false: ${profileResponse?.message}")
                    }
                } else {
                    android.util.Log.e("ProfileActivity", "API Error: ${response.code()} - ${response.message()}")
                }
            }
            
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                android.util.Log.e("ProfileActivity", "Network error: ${t.message}")
            }
        })
    }
    
    private fun updateProfileUI(profileResponse: ProfileResponse) {
        profileResponse.data?.let { profile ->
            android.util.Log.d("ProfileActivity", "Updating UI with profile data: $profile")
            
            try {
                // Update profile name
                val profileNameTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvProfileName)
                profileNameTextView?.text = profile.name
                
                // Update profile description with college and department
                val description = if (profile.department != null && profile.college != null) {
                    "${profile.department} Student | ${profile.college}"
                } else if (profile.college != null) {
                    "Student at ${profile.college}"
                } else {
                    "Student"
                }
                val profileDescTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvProfileDescription)
                profileDescTextView?.text = description
                
                // Update events count
                val eventsCountTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvEventsCount)
                eventsCountTextView?.text = profile.totalEventsRegistered.toString()
                
                // Update college
                val collegeTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvProfileCollege)
                collegeTextView?.text = profile.college ?: "Not specified"
                
                // Update major/department
                val majorTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvProfileMajor)
                majorTextView?.text = profile.department ?: "Not specified"
                
                // Update email
                val emailTextView = findViewById<android.widget.TextView>(com.example.hivehub.R.id.tvProfileEmail)
                emailTextView?.text = profile.email

                
            } catch (e: Exception) {
                android.util.Log.e("ProfileActivity", "Error updating UI: ${e.message}")
            }
            
            // Log the profile data for debugging
            android.util.Log.d("ProfileActivity", "Name: ${profile.name}")
            android.util.Log.d("ProfileActivity", "Email: ${profile.email}")
            android.util.Log.d("ProfileActivity", "College: ${profile.college}")
            android.util.Log.d("ProfileActivity", "Department: ${profile.department}")
            android.util.Log.d("ProfileActivity", "Phone: ${profile.phone}")
            android.util.Log.d("ProfileActivity", "Year of Study: ${profile.yearOfStudy}")
            android.util.Log.d("ProfileActivity", "Total Events: ${profile.totalEventsRegistered}")
        }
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
                android.util.Log.e("ProfileActivity", "Error opening settings: ${e.message}")
            }
        }
        
        // Edit Profile
        binding.btnEditProfile.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Edit Profile clicked")
        }
        
        // Privacy Settings
        binding.llAccountDiscoverable.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Account Discoverable clicked")
        }
        
        binding.llShowActivityStatus.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Activity Status clicked")
        }
        
        // Security
        binding.llChangePassword.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Change Password clicked")
        }
        
        binding.llTwoFactor.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Two-Factor clicked")
        }
        
        // Account Actions
        binding.llFeedbackSupport.setOnClickListener {
            android.util.Log.d("ProfileActivity", "Feedback & Support clicked")
        }
        
        binding.llLogout.setOnClickListener {
            performLogout()
        }
        
        // Bottom navigation
        BottomNavigationHelper.setupBottomNavigation(
            activity = this,
            navHome = binding.navHome,
            navDiscover = binding.navDiscover,
            navMyEvents = binding.navMyEvents,
            navNetwork = binding.navNetwork,
            navProfile = binding.navProfile,
            currentActivity = "profile"
        )
    }
    
    private fun performLogout() {
        android.util.Log.d("ProfileActivity", "Logging out")
        com.example.hivehub.utils.SecurityUtils.clearToken(this)
        sharedPreferences.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}