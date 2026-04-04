package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityAdminReportsBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.AdminDashboardResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminReportsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminReportsBinding
    private lateinit var sharedPreferences: SharedPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupClickListeners()
        loadReportData()
    }
    
    private fun loadReportData() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        // We reuse dashboard data for some basic report numbers if needed
        RetrofitClient.instance.getAdminDashboard("Bearer $token").enqueue(object : Callback<AdminDashboardResponse> {
            override fun onResponse(call: Call<AdminDashboardResponse>, response: Response<AdminDashboardResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    // Update visual elements if we had specific views for them
                }
            }
            
            override fun onFailure(call: Call<AdminDashboardResponse>, t: Throwable) {
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            val intent = Intent(this, AdminHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navColleges.setOnClickListener {
            val intent = Intent(this, CollegeManagementActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navUsers.setOnClickListener {
            val intent = Intent(this, AdminUserManagementActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navEvents.setOnClickListener {
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}