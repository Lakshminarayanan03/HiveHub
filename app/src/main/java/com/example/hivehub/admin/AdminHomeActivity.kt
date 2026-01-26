package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityAdminHomeBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.AdminDashboardResponse
import com.example.hivehub.adapters.RecentActivityAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminHomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminHomeBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var activityAdapter: RecentActivityAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadDashboard()
    }
    
    private fun setupRecyclerView() {
        activityAdapter = RecentActivityAdapter(emptyList())
        
        binding.rvRecentActivities.apply {
            layoutManager = LinearLayoutManager(this@AdminHomeActivity)
            adapter = activityAdapter
        }
    }
    
    private fun loadDashboard() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        
        if (token == null) {
            android.util.Log.e("AdminHome", "No auth token found")
            return
        }
        
        android.util.Log.d("AdminHome", "Loading admin dashboard...")
        
        RetrofitClient.instance.getAdminDashboard("Bearer $token").enqueue(object : Callback<AdminDashboardResponse> {
            override fun onResponse(call: Call<AdminDashboardResponse>, response: Response<AdminDashboardResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        updateDashboardUI(data)
                    }
                } else {
                    android.util.Log.e("AdminHome", "API Error: ${response.code()}")
                }
            }
            
            override fun onFailure(call: Call<AdminDashboardResponse>, t: Throwable) {
                android.util.Log.e("AdminHome", "Network error: ${t.message}")
            }
        })
    }
    
    private fun updateDashboardUI(data: com.example.hivehub.models.AdminDashboardData) {
        android.util.Log.d("AdminHome", "Updating admin dashboard UI")
        android.util.Log.d("AdminHome", "Total users: ${data.systemStatistics.totalUsers}")
        android.util.Log.d("AdminHome", "Active events: ${data.systemStatistics.activeEvents}")
        android.util.Log.d("AdminHome", "Total revenue: $${data.systemStatistics.totalRevenue}")
        android.util.Log.d("AdminHome", "Affiliated colleges: ${data.systemStatistics.affiliatedColleges}")
        android.util.Log.d("AdminHome", "Pending approvals: ${data.summary.pendingApprovals}")
        
        // Update statistics in UI
        android.util.Log.d("AdminHome", "Setting TV Total Users: ${data.systemStatistics.totalUsers}")
        binding.tvTotalUsers.visibility = android.view.View.VISIBLE
        binding.tvTotalUsers.text = data.systemStatistics.totalUsers.toString()
        binding.tvActiveEvents.text = data.systemStatistics.activeEvents.toString()
        binding.tvTotalRevenue.text = "$${data.systemStatistics.totalRevenue}"
        binding.tvTotalColleges.text = data.systemStatistics.affiliatedColleges.toString()
        
        // Update recent activities
        if (data.recentActivities.isNotEmpty()) {
            android.util.Log.d("AdminHome", "Loaded ${data.recentActivities.size} recent activities")
            activityAdapter.updateActivities(data.recentActivities)
        }
    }
    
    private fun setupClickListeners() {
        // Top bar
        binding.ivNotifications.setOnClickListener {
            android.util.Log.d("AdminHome", "Notifications clicked")
        }
        
        binding.ivSettings.setOnClickListener {
            android.util.Log.d("AdminHome", "Settings clicked")
            val intent = Intent(this, AdminSettingsActivity::class.java)
            startActivity(intent)
        }

        binding.ivLogout.setOnClickListener {
            showLogoutDialog()
        }
        
        // Quick Actions
        binding.cvManageColleges.setOnClickListener {
            android.util.Log.d("AdminHome", "Manage Colleges clicked")
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvSystemReports.setOnClickListener {
            android.util.Log.d("AdminHome", "System Reports clicked")
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvUserManagement.setOnClickListener {
            android.util.Log.d("AdminHome", "User Management clicked")
            val intent = Intent(this, AdminUserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.cvEventOversight.setOnClickListener {
            android.util.Log.d("AdminHome", "Event Oversight clicked")
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            android.util.Log.d("AdminHome", "Already on Dashboard")
        }
        
        binding.navColleges.setOnClickListener {
            android.util.Log.d("AdminHome", "Colleges clicked")
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navUsers.setOnClickListener {
            android.util.Log.d("AdminHome", "Users clicked")
            val intent = Intent(this, AdminUserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navEvents.setOnClickListener {
            android.util.Log.d("AdminHome", "Events clicked")
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
        }
        
        binding.navReports.setOnClickListener {
            android.util.Log.d("AdminHome", "Reports clicked")
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        com.example.hivehub.utils.SecurityUtils.clearToken(this)
        sharedPreferences.edit().clear().apply()
        
        val intent = Intent(this, com.example.hivehub.auth.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}