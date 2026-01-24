package com.example.hivehub

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmailPhone.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateInput(email, password)) {
                performLogin()
            }
        }
        
        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot Password clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnGoogleLogin.setOnClickListener {
            Toast.makeText(this, "Google Login clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnAppleLogin.setOnClickListener {
            Toast.makeText(this, "Apple Login clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnFacebookLogin.setOnClickListener {
            Toast.makeText(this, "Facebook Login clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.tvLoginTab.setOnClickListener {
            selectLoginTab()
        }
        
        binding.tvSignUpTab.setOnClickListener {
            selectSignUpTab()
        }
    }
    
    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmailPhone.error = "Email is required"
            return false
        }
        
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return false
        }
        
        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            return false
        }
        
        return true
    }
    
    private fun performLogin() {
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
        
        // Navigate to HomeActivity - TEMPORARILY DISABLED
        // val intent = Intent(this, HomeActivity::class.java)
        // startActivity(intent)
        // finish()
    }
    
    private fun selectLoginTab() {
        binding.tvLoginTab.apply {
            setBackgroundResource(R.drawable.selected_tab_background)
            setTextColor(getColor(R.color.black))
        }
        
        binding.tvSignUpTab.apply {
            setBackgroundResource(R.drawable.unselected_tab_background)
            setTextColor(getColor(R.color.medium_gray))
        }
    }
    
    private fun selectSignUpTab() {
        binding.tvSignUpTab.apply {
            setBackgroundResource(R.drawable.selected_tab_background)
            setTextColor(getColor(R.color.black))
        }
        
        binding.tvLoginTab.apply {
            setBackgroundResource(R.drawable.unselected_tab_background)
            setTextColor(getColor(R.color.medium_gray))
        }
        
        Toast.makeText(this, "Sign Up tab selected", Toast.LENGTH_SHORT).show()
    }
}