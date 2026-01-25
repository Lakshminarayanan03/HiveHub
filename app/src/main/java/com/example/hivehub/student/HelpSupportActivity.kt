package com.example.hivehub.student

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.R
import com.example.hivehub.databinding.ActivityHelpSupportBinding

class HelpSupportActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHelpSupportBinding
    private var currentRating = 3 // Default 3 stars
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpSupportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        updateStarRating(currentRating)
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Star rating
        binding.star1.setOnClickListener { updateStarRating(1) }
        binding.star2.setOnClickListener { updateStarRating(2) }
        binding.star3.setOnClickListener { updateStarRating(3) }
        binding.star4.setOnClickListener { updateStarRating(4) }
        binding.star5.setOnClickListener { updateStarRating(5) }
        
        // Submit feedback
        binding.btnSubmitFeedback.setOnClickListener {
            val feedback = binding.etFeedback.text.toString().trim()
            if (feedback.isNotEmpty()) {
                Toast.makeText(this, "Thank you for your feedback! Rating: $currentRating stars", Toast.LENGTH_LONG).show()
                binding.etFeedback.text.clear()
            } else {
                Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Send message
        binding.btnSendMessage.setOnClickListener {
            val subject = binding.etSubject.text.toString().trim()
            val message = binding.etMessage.text.toString().trim()
            
            if (subject.isNotEmpty() && message.isNotEmpty()) {
                Toast.makeText(this, "Support message sent! We'll get back to you soon.", Toast.LENGTH_LONG).show()
                binding.etSubject.text.clear()
                binding.etMessage.text.clear()
            } else {
                Toast.makeText(this, "Please fill in both subject and message", Toast.LENGTH_SHORT).show()
            }
        }
        
        // FAQ items
        binding.faq1.setOnClickListener {
            showFAQAnswer("To register for an event:\n1. Go to Discover Events\n2. Find an event you like\n3. Tap 'View Details'\n4. Click 'Register Now'\n5. Confirm your registration")
        }
        
        binding.faq2.setOnClickListener {
            showFAQAnswer("Yes! Use the Network tab to:\n• View suggested connections\n• Connect with other students\n• Send messages to your connections\n• Build your campus network")
        }
        
        binding.faq3.setOnClickListener {
            showFAQAnswer("If you lose something on campus:\n1. Check the Lost & Found section in the app\n2. Post details about your lost item\n3. Browse found items posted by others\n4. Contact campus security if needed")
        }
        
        binding.faq4.setOnClickListener {
            showFAQAnswer("To update your profile:\n1. Go to Profile tab\n2. Tap 'Edit Profile'\n3. Update your information\n4. Save changes\n\nYou can also access profile settings from the Settings page.")
        }
        
        binding.faq5.setOnClickListener {
            showFAQAnswer("Yes! In Discover Events you can:\n• Use category tabs (Cultural, Technical, Sports, Academics)\n• Apply time filters (Today, This Week, Free Events)\n• Use the search bar to find specific events\n• Use 'All Filters' for advanced filtering")
        }
    }
    
    private fun updateStarRating(rating: Int) {
        currentRating = rating
        
        // Reset all stars
        binding.star1.text = "☆"
        binding.star2.text = "☆"
        binding.star3.text = "☆"
        binding.star4.text = "☆"
        binding.star5.text = "☆"
        
        // Fill stars up to rating
        when (rating) {
            5 -> binding.star5.text = "⭐"
            4 -> binding.star4.text = "⭐"
            3 -> binding.star3.text = "⭐"
            2 -> binding.star2.text = "⭐"
            1 -> binding.star1.text = "⭐"
        }
        
        // Fill all previous stars
        if (rating >= 1) binding.star1.text = "⭐"
        if (rating >= 2) binding.star2.text = "⭐"
        if (rating >= 3) binding.star3.text = "⭐"
        if (rating >= 4) binding.star4.text = "⭐"
        if (rating >= 5) binding.star5.text = "⭐"
        
        Toast.makeText(this, "Rated $rating stars", Toast.LENGTH_SHORT).show()
    }
    
    private fun showFAQAnswer(answer: String) {
        Toast.makeText(this, answer, Toast.LENGTH_LONG).show()
    }
}