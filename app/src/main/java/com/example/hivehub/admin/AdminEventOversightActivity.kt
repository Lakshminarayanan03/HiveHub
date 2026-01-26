package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityAdminEventOversightBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.AdminEventsResponse
import com.example.hivehub.adapters.AdminEventAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminEventOversightActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminEventOversightBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var eventAdapter: AdminEventAdapter
    private var currentTab = "All Events"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminEventOversightBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadEvents()
    }
    
    private fun setupRecyclerView() {
        eventAdapter = AdminEventAdapter(emptyList(), { event ->
            showApprovalDialog(event)
        }, { event ->
            showDeclineDialog(event)
        }, { event ->
            Toast.makeText(this, "Viewing details: ${event.title}", Toast.LENGTH_SHORT).show()
        })
        
        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(this@AdminEventOversightActivity)
            adapter = eventAdapter
        }
    }
    
    private fun loadEvents() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("AdminEventOversight", "Loading events...")
        
        RetrofitClient.instance.getAdminEvents("Bearer $token").enqueue(object : Callback<AdminEventsResponse> {
            override fun onResponse(call: Call<AdminEventsResponse>, response: Response<AdminEventsResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        eventAdapter.updateEvents(data.events)
                    }
                }
            }
            
            override fun onFailure(call: Call<AdminEventsResponse>, t: Throwable) {
                android.util.Log.e("AdminEventOversight", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        binding.tabAllEvents.setOnClickListener { selectTab("All Events") }
        binding.tabPendingApproval.setOnClickListener { selectTab("Pending Approval") }
        binding.tabActive.setOnClickListener { selectTab("Active") }
        binding.tabCompleted.setOnClickListener { selectTab("Completed") }
        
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
        
        binding.navReports.setOnClickListener {
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun selectTab(tabName: String) {
        // Reset all tabs
        binding.tabAllEvents.setBackgroundResource(R.drawable.button_outline)
        binding.tabAllEvents.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabPendingApproval.setBackgroundResource(R.drawable.button_outline)
        binding.tabPendingApproval.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabActive.setBackgroundResource(R.drawable.button_outline)
        binding.tabActive.setTextColor(getColor(R.color.medium_gray))
        
        binding.tabCompleted.setBackgroundResource(R.drawable.button_outline)
        binding.tabCompleted.setTextColor(getColor(R.color.medium_gray))
        
        // Highlight selected tab
        when (tabName) {
            "All Events" -> {
                binding.tabAllEvents.setBackgroundResource(R.drawable.button_primary)
                binding.tabAllEvents.setTextColor(getColor(R.color.white))
            }
            "Pending Approval" -> {
                binding.tabPendingApproval.setBackgroundResource(R.drawable.button_primary)
                binding.tabPendingApproval.setTextColor(getColor(R.color.white))
            }
            "Active" -> {
                binding.tabActive.setBackgroundResource(R.drawable.button_primary)
                binding.tabActive.setTextColor(getColor(R.color.white))
            }
            "Completed" -> {
                binding.tabCompleted.setBackgroundResource(R.drawable.button_primary)
                binding.tabCompleted.setTextColor(getColor(R.color.white))
            }
        }
        
        currentTab = tabName
        // Filtering logic could be added here
    }
    
    private fun showApprovalDialog(event: com.example.hivehub.models.AdminEvent) {
        AlertDialog.Builder(this)
            .setTitle("Approve Event")
            .setMessage("Approve '${event.title}'?")
            .setPositiveButton("Approve") { _, _ ->
                processEventAction(event.eventId, "approve")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeclineDialog(event: com.example.hivehub.models.AdminEvent) {
        val input = android.widget.EditText(this)
        input.hint = "Reason for rejection (optional)"
        
        AlertDialog.Builder(this)
            .setTitle("Decline Event")
            .setView(input)
            .setMessage("Decline '${event.title}'?")
            .setPositiveButton("Decline") { _, _ ->
                processEventAction(event.eventId, "decline", input.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun processEventAction(eventId: Int, action: String, notes: String? = null) {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this) ?: return
        val request = com.example.hivehub.models.ApproveEventRequest(eventId, action, notes)
        
        RetrofitClient.instance.approveEvent("Bearer $token", request).enqueue(object : Callback<com.example.hivehub.models.ApproveEventResponse> {
            override fun onResponse(call: Call<com.example.hivehub.models.ApproveEventResponse>, response: Response<com.example.hivehub.models.ApproveEventResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@AdminEventOversightActivity, "Event $action${if(action=="approve")"d" else "d"} successfully", Toast.LENGTH_SHORT).show()
                    loadEvents() // Refresh list
                } else {
                    Toast.makeText(this@AdminEventOversightActivity, "Failed to update event", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<com.example.hivehub.models.ApproveEventResponse>, t: Throwable) {
                Toast.makeText(this@AdminEventOversightActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}