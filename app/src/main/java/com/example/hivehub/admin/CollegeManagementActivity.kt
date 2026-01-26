package com.example.hivehub.admin

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityCollegeManagementBinding
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.CollegesResponse
import com.example.hivehub.adapters.CollegeAdapter
import com.example.hivehub.SettingsActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CollegeManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCollegeManagementBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var collegeAdapter: CollegeAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollegeManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadColleges()
    }
    
    private fun setupRecyclerView() {
        collegeAdapter = CollegeAdapter(emptyList(), { college ->
            showEditDialog(college.name)
        }, { college ->
            showBlockDialog(college.name)
        }, { college ->
            showActivateDialog(college.name)
        })
        
        binding.rvColleges.apply {
            layoutManager = LinearLayoutManager(this@CollegeManagementActivity)
            adapter = collegeAdapter
        }
    }
    
    private fun loadColleges() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("CollegeMgmt", "Loading colleges...")
        
        RetrofitClient.instance.getColleges("Bearer $token").enqueue(object : Callback<CollegesResponse> {
            override fun onResponse(call: Call<CollegesResponse>, response: Response<CollegesResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        collegeAdapter.updateColleges(data.colleges)
                    }
                }
            }
            
            override fun onFailure(call: Call<CollegesResponse>, t: Throwable) {
                android.util.Log.e("CollegeMgmt", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        
        binding.ivSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
        
        // Bottom Navigation
        binding.navDashboard.setOnClickListener {
            val intent = Intent(this, AdminHomeActivity::class.java)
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
        
        binding.navReports.setOnClickListener {
            val intent = Intent(this, AdminReportsActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun showEditDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Edit College")
            .setMessage("Edit details for $collegeName?")
            .setPositiveButton("Edit") { _, _ ->
                Toast.makeText(this, "Editing $collegeName", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showBlockDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Block College")
            .setMessage("Are you sure you want to block $collegeName?")
            .setPositiveButton("Block") { _, _ ->
                Toast.makeText(this, "$collegeName has been blocked", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showActivateDialog(collegeName: String) {
        AlertDialog.Builder(this)
            .setTitle("Activate College")
            .setMessage("Activate $collegeName?")
            .setPositiveButton("Activate") { _, _ ->
                Toast.makeText(this, "$collegeName has been activated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}