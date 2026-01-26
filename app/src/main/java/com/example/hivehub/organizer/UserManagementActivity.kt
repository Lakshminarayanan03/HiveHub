package com.example.hivehub.organizer

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityUserManagementBinding
import com.example.hivehub.SettingsActivity
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.adapters.AdminUserAdapter

class UserManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserManagementBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var userAdapter: AdminUserAdapter 
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadOrganizerUsers()
    }
    
    private fun setupRecyclerView() {
        userAdapter = AdminUserAdapter(emptyList(), { user ->
            Toast.makeText(this, "Messaging ${user.firstName}", Toast.LENGTH_SHORT).show()
        }, { user ->
            Toast.makeText(this, "Profile of ${user.firstName}", Toast.LENGTH_SHORT).show()
        })
        
        binding.rvUsers.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@UserManagementActivity)
            adapter = userAdapter
        }
    }
    
    private fun loadOrganizerUsers() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("UserManagement", "Fetching users for all organizer events...")
        
        RetrofitClient.instance.getOrganizerDashboard("Bearer $token").enqueue(object : retrofit2.Callback<com.example.hivehub.models.OrganizerDashboardResponse> {
            override fun onResponse(call: retrofit2.Call<com.example.hivehub.models.OrganizerDashboardResponse>, response: retrofit2.Response<com.example.hivehub.models.OrganizerDashboardResponse>) {
                if (response.isSuccessful) {
                    val events = response.body()?.data?.upcomingEvents ?: emptyList()
                    val eventsWithRegs = events.filter { (it.currentRegistrations ?: 0) > 0 }
                    
                    if (eventsWithRegs.isEmpty()) {
                        android.util.Log.d("UserManagement", "No events with registrations found.")
                        return
                    }
                    
                    val allUsers = mutableMapOf<Int, com.example.hivehub.models.AdminUser>()
                    var processedCount = 0
                    
                    eventsWithRegs.forEach { event ->
                        fetchRegistrationsForEvent(token, event.eventId) { users ->
                            users.forEach { allUsers[it.userId] = it }
                            processedCount++
                            if (processedCount == eventsWithRegs.size) {
                                userAdapter.updateUsers(allUsers.values.toList())
                            }
                        }
                    }
                }
            }
            override fun onFailure(call: retrofit2.Call<com.example.hivehub.models.OrganizerDashboardResponse>, t: Throwable) {}
        })
    }
    
    private fun fetchRegistrationsForEvent(token: String, eventId: Int, onComplete: (List<com.example.hivehub.models.AdminUser>) -> Unit) {
        RetrofitClient.instance.getEventRegistrations("Bearer $token", eventId).enqueue(object : retrofit2.Callback<com.example.hivehub.models.EventRegistrationsResponse> {
            override fun onResponse(call: retrofit2.Call<com.example.hivehub.models.EventRegistrationsResponse>, response: retrofit2.Response<com.example.hivehub.models.EventRegistrationsResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    val registrations = response.body()?.data?.registrations ?: emptyList()
                    val adminUsers = registrations.map { reg ->
                        val fullName = reg.userName ?: "Unknown Student"
                        com.example.hivehub.models.AdminUser(
                            userId = reg.userId,
                            firstName = fullName.split(" ").firstOrNull() ?: "User",
                            lastName = if (fullName.contains(" ")) fullName.split(" ").lastOrNull() ?: "" else "",
                            email = reg.userEmail ?: "No email",
                            role = "student",
                            status = "active",
                            collegeName = null,
                            createdAt = "",
                            lastLogin = null
                        )
                    }
                    onComplete(adminUsers)
                } else {
                    onComplete(emptyList())
                }
            }
            override fun onFailure(call: retrofit2.Call<com.example.hivehub.models.EventRegistrationsResponse>, t: Throwable) {
                onComplete(emptyList())
            }
        })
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
        

        
        // Bottom navigation
        binding.navDashboard.setOnClickListener {
            try {
                val intent = Intent(this, OrganizerHomeActivity::class.java)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                android.util.Log.e("UserManagement", "Failed to start Home: ${e.message}")
            }
        }
        
        binding.navEvents.setOnClickListener {
            try {
                val intent = Intent(this, OrganizerEventsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                android.util.Log.e("UserManagement", "Failed to start Events: ${e.message}")
            }
        }
        
        binding.navUsers.setOnClickListener {
            Toast.makeText(this, "Already on Users", Toast.LENGTH_SHORT).show()
        }
        
        binding.navPayments.setOnClickListener {
            try {
                val intent = Intent(this, PaymentsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                android.util.Log.e("UserManagement", "Failed to start Payments: ${e.message}")
            }
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    

}