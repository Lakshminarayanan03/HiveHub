package com.example.hivehub.organizer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityPaymentsBinding
import com.example.hivehub.SettingsActivity

class PaymentsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityPaymentsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Quick Actions
        binding.cvProcessRefunds.setOnClickListener {
            showProcessRefundsDialog()
        }
        
        binding.cvExportReports.setOnClickListener {
            showExportReportsDialog()
        }
        
        // Bottom navigation
        binding.navDashboard.setOnClickListener {
            val intent = Intent(this, OrganizerHomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navEvents.setOnClickListener {
            val intent = Intent(this, OrganizerEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navUsers.setOnClickListener {
            val intent = Intent(this, UserManagementActivity::class.java)
            startActivity(intent)
        }
        
        binding.navPayments.setOnClickListener {
            Toast.makeText(this, "Already on Payments", Toast.LENGTH_SHORT).show()
        }
        
        binding.navSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showProcessRefundsDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Process Refunds")
        builder.setMessage("Are you sure you want to process all pending refunds (€250.00)?")
        builder.setPositiveButton("Process") { dialog, _ ->
            Toast.makeText(this, "Processing refunds... This may take a few minutes.", Toast.LENGTH_LONG).show()
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }
    
    private fun showExportReportsDialog() {
        val reportTypes = arrayOf(
            "Monthly Revenue Report",
            "Transaction History",
            "Refund Summary",
            "Event-wise Earnings",
            "Tax Report"
        )
        
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Export Reports")
        builder.setItems(reportTypes) { dialog, which ->
            val selectedReport = reportTypes[which]
            Toast.makeText(this, "Exporting $selectedReport...", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        builder.show()
    }
}