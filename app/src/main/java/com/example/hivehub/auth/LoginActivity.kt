package com.example.hivehub.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityLoginBinding
import com.example.hivehub.student.HomeActivity
import com.example.hivehub.organizer.OrganizerHomeActivity
import com.example.hivehub.admin.AdminHomeActivity

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private var selectedRole: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRoleSpinner()
        setupClickListeners()
    }
    
    private fun setupRoleSpinner() {
        // Create role options array
        val roles = arrayOf(
            getString(R.string.role_hint),
            getString(R.string.role_student),
            getString(R.string.role_organizer),
            getString(R.string.role_administrator)
        )
        
        // Create adapter for spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRole.adapter = adapter
        
        // Handle role selection
        binding.spinnerRole.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedRole = if (position > 0) roles[position] else ""
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedRole = ""
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmailUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateInput(email, password, selectedRole)) {
                performLogin(email, password, selectedRole)
            }
        }
        
        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot Password clicked", Toast.LENGTH_SHORT).show()
            // TODO: Implement forgot password functionality
        }
        
        binding.tvCreateAccount.setOnClickListener {
            Toast.makeText(this, "Create Account clicked", Toast.LENGTH_SHORT).show()
            // TODO: Navigate to registration screen
        }
    }
    
    private fun validateInput(email: String, password: String, role: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmailUsername.error = getString(R.string.error_email_required)
            return false
        }
        
        if (password.isEmpty()) {
            binding.etPassword.error = getString(R.string.error_password_required)
            return false
        }
        
        if (password.length < 6) {
            binding.etPassword.error = getString(R.string.error_password_length)
            return false
        }
        
        if (role.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_role_required), Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }
    
    private fun performLogin(email: String, password: String, role: String) {
        // TODO: Implement actual authentication with backend
        // For now, just show success message and navigate based on role
        
        Toast.makeText(this, "Login successful as $role!", Toast.LENGTH_SHORT).show()
        
        // Route user based on selected role
        when (role) {
            getString(R.string.role_student) -> {
                // Navigate to Student home screen
                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("USER_ROLE", "STUDENT")
                startActivity(intent)
                finish()
            }
            getString(R.string.role_organizer) -> {
                // Navigate to Organizer dashboard
                val intent = Intent(this, OrganizerHomeActivity::class.java)
                intent.putExtra("USER_ROLE", "ORGANIZER")
                startActivity(intent)
                finish()
            }
            getString(R.string.role_administrator) -> {
                // Navigate to Admin dashboard
                val intent = Intent(this, AdminHomeActivity::class.java)
                intent.putExtra("USER_ROLE", "ADMINISTRATOR")
                startActivity(intent)
                finish()
                Toast.makeText(this, getString(R.string.admin_note), Toast.LENGTH_LONG).show()
            }
        }
    }
}