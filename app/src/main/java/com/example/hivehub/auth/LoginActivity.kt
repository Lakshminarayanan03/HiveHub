package com.example.hivehub.auth

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.databinding.ActivityLoginBinding
import com.example.hivehub.models.LoginRequest
import com.example.hivehub.models.LoginResponse
import com.example.hivehub.student.HomeActivity
import com.example.hivehub.organizer.OrganizerHomeActivity
import com.example.hivehub.admin.AdminHomeActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var selectedRole: String = ""
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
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
            performLogin()
        }

        // Forgot password link
        binding.tvForgotPassword?.setOnClickListener {
            Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show()
        }

        // Create account link
        binding.tvCreateAccount?.setOnClickListener {
            Toast.makeText(this, "Account creation feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performLogin() {
        val email = binding.etEmailUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedRole.isEmpty()) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show()
            return
        }

        // Show loading
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Logging in..."

        // Create login request
        val loginRequest = LoginRequest(email, password)

        // Make API call
        RetrofitClient.instance.login(loginRequest).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login"

                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse?.success == true) {
                        val backendRole = loginResponse.data?.user?.role?.lowercase() ?: ""
                        val selectedRoleLower = when (selectedRole) {
                            getString(R.string.role_student) -> "student"
                            getString(R.string.role_organizer) -> "organizer"
                            getString(R.string.role_administrator) -> "admin"
                            else -> ""
                        }

                        // Debug logging
                        android.util.Log.d("LoginActivity", "Backend role: $backendRole")
                        android.util.Log.d("LoginActivity", "Selected role: $selectedRoleLower")

                        // Validate role match
                        if (backendRole != selectedRoleLower) {
                            Toast.makeText(this@LoginActivity, 
                                "Role mismatch: You are registered as ${backendRole.capitalize()}, but selected ${selectedRoleLower.capitalize()}", 
                                Toast.LENGTH_LONG).show()
                            return
                        }

                        // Save user data securely
                        com.example.hivehub.utils.SecurityUtils.saveToken(this@LoginActivity, loginResponse.data?.token ?: "")
                        
                        val editor = sharedPreferences.edit()
                        editor.putString("user_role", loginResponse.data?.user?.role)
                        editor.putString("user_email", loginResponse.data?.user?.email)
                        editor.putInt("user_id", loginResponse.data?.user?.id ?: 0)
                        editor.apply()

                        // Debug logging
                        android.util.Log.d("LoginActivity", "About to navigate to: $backendRole")

                        // Navigate based on validated role
                        navigateToHome(backendRole)
                    } else {
                        Toast.makeText(this@LoginActivity, loginResponse?.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Log the error response body for debugging
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("LoginActivity", "Login failed - Code: ${response.code()}")
                    android.util.Log.e("LoginActivity", "Error body: $errorBody")
                    
                    // Try to parse error message from response
                    val errorMessage = try {
                        val gson = com.google.gson.Gson()
                        val errorResponse = gson.fromJson(errorBody, LoginResponse::class.java)
                        errorResponse.message
                    } catch (e: Exception) {
                        errorBody ?: response.message()
                    }
                    
                    Toast.makeText(this@LoginActivity, "Login failed: $errorMessage", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login"
                Toast.makeText(this@LoginActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun navigateToHome(userRole: String) {
        android.util.Log.d("LoginActivity", "navigateToHome called with role: $userRole")
        
        val intent = when (userRole.lowercase()) {
            "student" -> {
                android.util.Log.d("LoginActivity", "Creating intent for HomeActivity")
                Intent(this, HomeActivity::class.java)
            }
            "organizer" -> {
                android.util.Log.d("LoginActivity", "Creating intent for OrganizerHomeActivity")
                Intent(this, OrganizerHomeActivity::class.java)
            }
            "admin" -> {
                android.util.Log.d("LoginActivity", "Creating intent for AdminHomeActivity")
                Intent(this, AdminHomeActivity::class.java)
            }
            else -> {
                android.util.Log.d("LoginActivity", "Default: Creating intent for HomeActivity")
                Intent(this, HomeActivity::class.java)
            }
        }
        
        android.util.Log.d("LoginActivity", "Starting activity: ${intent.component?.className}")
        startActivity(intent)
        finish()
    }

    private fun String.capitalize(): String {
        return if (this.isNotEmpty()) {
            this.first().uppercaseChar() + this.substring(1)
        } else {
            this
        }
    }
}