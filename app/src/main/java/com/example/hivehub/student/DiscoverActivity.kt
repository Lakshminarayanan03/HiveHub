package com.example.hivehub.student

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.databinding.ActivityDiscoverBinding
import com.example.hivehub.SettingsActivity
import com.example.hivehub.R

class DiscoverActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDiscoverBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiscoverBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Settings button
        findViewById<TextView>(R.id.btnSettings).setOnClickListener {
            try {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
            }
        }
        
        // All Filters button
        binding.btnAllFilters.setOnClickListener {
            Toast.makeText(this, "All Filters clicked", Toast.LENGTH_SHORT).show()
        }
        
        // Category tabs
        binding.tabCultural.setOnClickListener {
            selectTab("Cultural")
        }
        
        binding.tabTechnical.setOnClickListener {
            selectTab("Technical")
        }
        
        binding.tabSports.setOnClickListener {
            selectTab("Sports")
        }
        
        binding.tabAcademics.setOnClickListener {
            selectTab("Academics")
        }
        
        // Time filter tabs
        binding.timeToday.setOnClickListener {
            selectTimeFilter("Today")
        }
        
        binding.timeThisWeek.setOnClickListener {
            selectTimeFilter("This Week")
        }
        
        binding.timeFreeEvents.setOnClickListener {
            selectTimeFilter("Free Events")
        }
        
        // Bottom navigation
        binding.navHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        binding.navDiscover.setOnClickListener {
            Toast.makeText(this, "Already on Discover", Toast.LENGTH_SHORT).show()
        }
        
        binding.navMyEvents.setOnClickListener {
            val intent = Intent(this, MyEventsActivity::class.java)
            startActivity(intent)
        }
        
        binding.navNetwork.setOnClickListener {
            val intent = Intent(this, NetworkActivity::class.java)
            startActivity(intent)
        }
        
        binding.navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        
        // Event View Details buttons
        binding.btnViewDetails1.setOnClickListener {
            openEventDetails(
                "Annual Tech Summit 2024",
                "Saturday, April 15, 2024",
                "University Auditorium",
                "Join us for the annual Inter-College Tech Summit, a premier event for students to showcase their coding skills, collaborate on innovative projects, and compete for exciting prizes. This year's theme focuses on 'Sustainable Tech Solutions.' Whether you're a seasoned developer or a beginner, there's a place for you! Highlights include:\n\n• Expert-led workshops on AI, blockchain, and cloud computing\n• Networking opportunities with industry professionals\n• Free meals and snacks throughout the event\n• Final pitch session to a panel of venture capitalists",
                "Dr. Sarah Johnson",
                "200 people attending",
                "9:00 AM - 6:00 PM"
            )
        }
        
        binding.btnViewDetails2.setOnClickListener {
            openEventDetails(
                "Global Cultures Fest: A Tapestry",
                "Tuesday, April 18, 2024",
                "Campus Green",
                "Experience the rich diversity of cultures from around the world at our annual Global Cultures Festival. This vibrant celebration brings together students, faculty, and community members to share traditions, food, music, and art from different countries and regions.\n\n• Traditional performances and music\n• International food stalls\n• Cultural exhibitions and art displays\n• Interactive workshops and activities\n• Traditional costume showcase",
                "International Student Association",
                "500 people attending",
                "11:00 AM - 8:00 PM"
            )
        }
        
        binding.btnViewDetails3.setOnClickListener {
            openEventDetails(
                "Inter-College Sports Day",
                "Sunday, December 1, 2024",
                "Sports Arena",
                "Get ready for an action-packed day of athletic competition and school spirit! Our annual Inter-College Sports Day brings together teams from across the region to compete in various sports and celebrate the power of teamwork and healthy competition.\n\n• Multiple sports competitions\n• Team registration available\n• Spectator seating and refreshments\n• Awards ceremony\n• Live commentary and entertainment",
                "Athletics Department",
                "1000 people attending",
                "8:00 AM - 6:00 PM"
            )
        }
        
        binding.btnViewDetails4.setOnClickListener {
            openEventDetails(
                "Modern Art Showcase",
                "Sunday, December 15, 2024",
                "Fine Arts Building",
                "Discover the creativity and talent of our student artists at the Modern Art Showcase. This exhibition features contemporary works across various mediums, from digital art to traditional paintings, sculptures, and mixed media installations.\n\n• Student artwork exhibitions\n• Artist meet and greet sessions\n• Art workshops and demonstrations\n• Gallery tours with art professors\n• Art sales to support student programs",
                "Fine Arts Department",
                "300 people attending",
                "2:00 PM - 8:00 PM"
            )
        }
        
        binding.btnViewDetails5.setOnClickListener {
            openEventDetails(
                "Winter Music Concert",
                "Friday, December 20, 2024",
                "Amphitheater",
                "End the year on a high note with our spectacular Winter Music Concert! Featuring performances by the university choir, orchestra, jazz ensemble, and special guest artists. This magical evening celebrates the joy of music and the holiday spirit.\n\n• University choir and orchestra performances\n• Jazz ensemble special sets\n• Guest artist performances\n• Holiday music selections\n• Reception with performers after the show",
                "Music Department",
                "800 people attending",
                "7:00 PM - 10:00 PM"
            )
        }
        
        binding.btnViewDetails6.setOnClickListener {
            openEventDetails(
                "Spring Career Fair: Connect",
                "Monday, March 10, 2025",
                "Convention Center",
                "Launch your career at our comprehensive Spring Career Fair! Connect with top employers, explore internship opportunities, and take the next step in your professional journey. This event brings together students and industry leaders for meaningful networking and recruitment.\n\n• 100+ participating companies\n• On-site interviews and networking\n• Resume review sessions\n• Career counseling workshops\n• Industry-specific breakout sessions\n• Professional headshot photography",
                "Career Services Center",
                "2000 people attending",
                "10:00 AM - 4:00 PM"
            )
        }
    }
    
    private fun selectTab(tabName: String) {
        // Reset all tabs
        binding.tabCultural.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabCultural.setTextColor(getColor(R.color.black))
        
        binding.tabTechnical.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabTechnical.setTextColor(getColor(R.color.black))
        
        binding.tabSports.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabSports.setTextColor(getColor(R.color.black))
        
        binding.tabAcademics.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabAcademics.setTextColor(getColor(R.color.black))
        
        // Highlight selected tab
        when (tabName) {
            "Cultural" -> {
                binding.tabCultural.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabCultural.setTextColor(getColor(R.color.white))
            }
            "Technical" -> {
                binding.tabTechnical.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabTechnical.setTextColor(getColor(R.color.white))
            }
            "Sports" -> {
                binding.tabSports.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabSports.setTextColor(getColor(R.color.white))
            }
            "Academics" -> {
                binding.tabAcademics.setBackgroundColor(getColor(R.color.primary_blue))
                binding.tabAcademics.setTextColor(getColor(R.color.white))
            }
        }
        
        Toast.makeText(this, "$tabName selected", Toast.LENGTH_SHORT).show()
    }
    
    private fun selectTimeFilter(filterName: String) {
        // Reset all time filters
        binding.timeToday.setBackgroundColor(getColor(R.color.light_gray))
        binding.timeToday.setTextColor(getColor(R.color.black))
        
        binding.timeThisWeek.setBackgroundColor(getColor(R.color.light_gray))
        binding.timeThisWeek.setTextColor(getColor(R.color.black))
        
        binding.timeFreeEvents.setBackgroundColor(getColor(R.color.light_gray))
        binding.timeFreeEvents.setTextColor(getColor(R.color.black))
        
        // Highlight selected filter
        when (filterName) {
            "Today" -> {
                binding.timeToday.setBackgroundColor(getColor(R.color.primary_blue))
                binding.timeToday.setTextColor(getColor(R.color.white))
            }
            "This Week" -> {
                binding.timeThisWeek.setBackgroundColor(getColor(R.color.primary_blue))
                binding.timeThisWeek.setTextColor(getColor(R.color.white))
            }
            "Free Events" -> {
                binding.timeFreeEvents.setBackgroundColor(getColor(R.color.primary_blue))
                binding.timeFreeEvents.setTextColor(getColor(R.color.white))
            }
        }
        
        Toast.makeText(this, "$filterName filter selected", Toast.LENGTH_SHORT).show()
    }
    
    private fun openEventDetails(
        title: String,
        date: String,
        location: String,
        description: String,
        organizer: String,
        attendees: String,
        time: String
    ) {
        val intent = Intent(this, EventDetailsActivity::class.java).apply {
            putExtra("EVENT_TITLE", title)
            putExtra("EVENT_DATE", date)
            putExtra("EVENT_LOCATION", location)
            putExtra("EVENT_DESCRIPTION", description)
            putExtra("ORGANIZER_NAME", organizer)
            putExtra("ATTENDEES_COUNT", attendees)
            putExtra("EVENT_TIME", time)
        }
        startActivity(intent)
    }
}