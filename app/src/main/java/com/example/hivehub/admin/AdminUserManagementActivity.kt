package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityAdminUserManagementBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.AdminUsersResponse
import com.example.hivehub.adapters.AdminUserAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminUserManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminUserManagementBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var userAdapter: AdminUserAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadUsers()
    }
    
    private fun setupRecyclerView() {
        userAdapter = AdminUserAdapter(emptyList(), { user ->
            showBlockDialog(user.firstName + " " + user.lastName)
        }, { user ->
            showApproveDialog(user.firstName + " " + user.lastName)
        })
        
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@AdminUserManagementActivity)
            adapter = userAdapter
        }
    }
    
    private fun loadUsers() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("AdminUserMgmt", "Loading users...")
        
        RetrofitClient.instance.getAdminUsers("Bearer $token").enqueue(object : Callback<AdminUsersResponse> {
            override fun onResponse(call: Call<AdminUsersResponse>, response: Response<AdminUsersResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        userAdapter.updateUsers(data.users)
                    }
                }
            }
            
            override fun onFailure(call: Call<AdminUsersResponse>, t: Throwable) {
                android.util.Log.e("AdminUserMgmt", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        binding.ivSearch.setOnClickListener {
            binding.etSearchUsers.requestFocus()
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
        
        binding.navEvents.setOnClickListener {
            val intent = Intent(this, AdminEventOversightActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navReports.setOnClickListener {
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun showBlockDialog(userName: String) {
        AlertDialog.Builder(this)
            .setTitle("Block User")
            .setMessage("Are you sure you want to block $userName?")
            .setPositiveButton("Block") { _, _ ->
                Toast.makeText(this, "$userName has been blocked", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showApproveDialog(userName: String) {
        AlertDialog.Builder(this)
            .setTitle("Approve User")
            .setMessage("Approve $userName's account?")
            .setPositiveButton("Approve") { _, _ ->
                Toast.makeText(this, "$userName has been approved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}