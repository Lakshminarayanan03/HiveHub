package com.example.hivehub.student

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hivehub.databinding.ActivityMyEventsBinding
import com.example.hivehub.R
import com.example.hivehub.utils.BottomNavigationHelper
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.models.MyEventsResponse
import com.example.hivehub.models.MyEvent
import com.example.hivehub.adapters.MyEventAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyEventsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyEventsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var upcomingAdapter: MyEventAdapter
    private lateinit var pastAdapter: MyEventAdapter
    private var isShowingUpcoming = true
    private var upcomingEvents: List<MyEvent> = emptyList()
    private var pastEvents: List<MyEvent> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)
        
        setupRecyclerView()
        setupClickListeners()
        loadMyEvents()
    }
    
    private fun setupRecyclerView() {
        // Initialize adapters
        upcomingAdapter = MyEventAdapter(emptyList(), 
            onEventClick = { event ->
                val intent = Intent(this, EventDetailsActivity::class.java)
                intent.putExtra("event_id", event.eventId)
                startActivity(intent)
            },
            onCancelClick = { event ->
                // Handle cancel registration
                android.util.Log.d("MyEventsActivity", "Cancel clicked for: ${event.title}")
            }
        )
        
        pastAdapter = MyEventAdapter(emptyList(),
            onEventClick = { event ->
                val intent = Intent(this, EventDetailsActivity::class.java)
                intent.putExtra("event_id", event.eventId)
                startActivity(intent)
            },
            onCancelClick = { event ->
                // Past events can't be cancelled
                android.util.Log.d("MyEventsActivity", "Past event: ${event.title}")
            }
        )
        
        // Setup RecyclerView
        binding.rvMyEvents.apply {
            layoutManager = LinearLayoutManager(this@MyEventsActivity)
            adapter = upcomingAdapter
        }
    }
    
    private fun loadMyEvents() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        
        if (token == null) {
            android.util.Log.e("MyEventsActivity", "No auth token found")
            return
        }
        
        RetrofitClient.instance.getMyEvents("Bearer $token").enqueue(object : Callback<MyEventsResponse> {
            override fun onResponse(call: Call<MyEventsResponse>, response: Response<MyEventsResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let { data ->
                        upcomingEvents = data.upcomingEvents
                        pastEvents = data.pastEvents
                        
                        // Update adapters
                        upcomingAdapter.updateEvents(upcomingEvents)
                        pastAdapter.updateEvents(pastEvents)
                        
                        android.util.Log.d("MyEventsActivity", "Loaded ${upcomingEvents.size} upcoming, ${pastEvents.size} past events")
                    }
                } else {
                    android.util.Log.e("MyEventsActivity", "API Error: ${response.code()}")
                }
            }
            
            override fun onFailure(call: Call<MyEventsResponse>, t: Throwable) {
                android.util.Log.e("MyEventsActivity", "Network error: ${t.message}")
            }
        })
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack?.setOnClickListener {
            finish()
        }

        // Tab switcher
        binding.tabUpcoming?.setOnClickListener {
            selectUpcomingTab()
        }

        binding.tabPast?.setOnClickListener {
            selectPastTab()
        }

        // Bottom navigation
        BottomNavigationHelper.setupBottomNavigation(
            activity = this,
            navHome = binding.navHome,
            navDiscover = binding.navDiscover,
            navMyEvents = binding.navMyEvents,
            navNetwork = binding.navNetwork,
            navProfile = binding.navProfile,
            currentActivity = "myevents"
        )
    }
    
    private fun selectUpcomingTab() {
        // Highlight Upcoming tab
        binding.tabUpcoming?.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabUpcoming?.setTextColor(getColor(R.color.white))

        // Reset Past tab
        binding.tabPast?.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabPast?.setTextColor(getColor(R.color.medium_gray))

        isShowingUpcoming = true
        binding.rvMyEvents.adapter = upcomingAdapter
    }

    private fun selectPastTab() {
        // Highlight Past tab
        binding.tabPast?.setBackgroundColor(getColor(R.color.primary_blue))
        binding.tabPast?.setTextColor(getColor(R.color.white))

        // Reset Upcoming tab
        binding.tabUpcoming?.setBackgroundColor(getColor(R.color.light_gray))
        binding.tabUpcoming?.setTextColor(getColor(R.color.medium_gray))

        isShowingUpcoming = false
        binding.rvMyEvents.adapter = pastAdapter
    }
}