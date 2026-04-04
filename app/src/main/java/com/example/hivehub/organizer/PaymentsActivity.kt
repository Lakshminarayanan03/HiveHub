package com.example.hivehub.organizer

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityPaymentsBinding
import com.example.hivehub.SettingsActivity
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.PaymentSummaryResponse
import com.example.hivehub.adapters.TransactionAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityPaymentsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var transactionAdapter: TransactionAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadPaymentSummary()
    }
    
    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(emptyList())
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@PaymentsActivity)
            adapter = transactionAdapter
        }
    }
    
    private fun loadPaymentSummary() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        if (token == null) return
        
        android.util.Log.d("Payments", "Loading payment summary...")
        
        RetrofitClient.instance.getPaymentSummary("Bearer $token").enqueue(object : Callback<PaymentSummaryResponse> {
            override fun onResponse(call: Call<PaymentSummaryResponse>, response: Response<PaymentSummaryResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        binding.tvTotalRevenue.text = "$${String.format("%.2f", data.totalRevenue)}"
                        
                        data.recentTransactions?.let { transactions ->
                            transactionAdapter.updateTransactions(transactions)
                        } ?: transactionAdapter.updateTransactions(emptyList())
                    }
                }
            }
            
            override fun onFailure(call: Call<PaymentSummaryResponse>, t: Throwable) {
                android.util.Log.e("Payments", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.cvProcessRefunds.setOnClickListener {
            showProcessRefundsDialog()
        }
        
        binding.cvExportReports.setOnClickListener {
            showExportReportsDialog()
        }
        
        binding.navDashboard.setOnClickListener {
            try {
                val intent = Intent(this, OrganizerHomeActivity::class.java)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                android.util.Log.e("Payments", "Failed to start Home: ${e.message}")
            }
        }
        
        binding.navEvents.setOnClickListener {
            try {
                val intent = Intent(this, OrganizerEventsActivity::class.java)
                startActivity(intent)
                finish() // PaymentsActivity often finishes to clear path
            } catch (e: Exception) {
                android.util.Log.e("Payments", "Failed to start Events: ${e.message}")
            }
        }
        
        binding.navUsers.setOnClickListener {
            try {
                val intent = Intent(this, UserManagementActivity::class.java)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                android.util.Log.e("Payments", "Failed to start Users: ${e.message}")
            }
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showProcessRefundsDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Process Refunds")
        builder.setMessage("Are you sure you want to process all pending refunds?")
        builder.setPositiveButton("Process") { dialog, _ ->
            Toast.makeText(this, "Processing refunds...", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
    
    private fun showExportReportsDialog() {
        val reportTypes = arrayOf("Monthly Revenue", "Transaction History", "Event Earnings")
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Export Reports")
        builder.setItems(reportTypes) { dialog, which ->
            Toast.makeText(this, "Exporting ${reportTypes[which]}...", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        builder.show()
    }
}