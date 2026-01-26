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

import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.LoginRequest
import com.example.hivehub.models.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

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
        // Show loading state
        binding.pbLogin.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false
        
        val loginRequest = LoginRequest(email, password)
        
        RetrofitClient.instance.login(loginRequest).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                binding.pbLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null && loginResponse.data != null) {
                        val user = loginResponse.data.user
                        
                        // Check if selected role matches database role
                        // Note: Database uses lowercase 'student', 'organizer', 'admin'
                        val dbRole = user.role.lowercase()
                        val selectedRoleLower = role.lowercase()
                        
                        // Simple check - in production you might want more robust mapping
                        if (dbRole.contains("student") && selectedRoleLower.contains("student") ||
                            dbRole.contains("organizer") && selectedRoleLower.contains("organizer") ||
                            dbRole.contains("admin") && selectedRoleLower.contains("admin")) {
                            
                            handleLoginSuccess(user.role, loginResponse.data.token)
                        } else {
                            Toast.makeText(this@LoginActivity, "Invalid role for this account", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, loginResponse?.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                binding.pbLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                Toast.makeText(this@LoginActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun handleLoginSuccess(dbRole: String, token: String) {
        // Save token for future authenticated requests
        val sharedPref = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("AUTH_TOKEN", token)
            apply()
        }

        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
        
        val intent = when (dbRole.lowercase()) {
            "student" -> Intent(this, HomeActivity::class.java).apply {
                putExtra("USER_ROLE", "STUDENT")
            }
            "organizer" -> Intent(this, OrganizerHomeActivity::class.java).apply {
                putExtra("USER_ROLE", "ORGANIZER")
            }
            "admin" -> Intent(this, AdminHomeActivity::class.java).apply {
                putExtra("USER_ROLE", "ADMINISTRATOR")
            }
            else -> null
        }
        
        intent?.let {
            startActivity(it)
            finish()
        } ?: run {
            Toast.makeText(this, "Unknown role: $dbRole", Toast.LENGTH_SHORT).show()
        }
    }
}
