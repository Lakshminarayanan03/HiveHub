package com.example.hivehub.utils

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.Toast
import com.example.hivehub.student.HomeActivity
import com.example.hivehub.student.DiscoverActivity
import com.example.hivehub.student.MyEventsActivity
import com.example.hivehub.student.NetworkActivity
import com.example.hivehub.student.ProfileActivity

object BottomNavigationHelper {
    
    fun setupBottomNavigation(
        activity: Activity,
        navHome: View?,
        navDiscover: View?,
        navMyEvents: View?,
        navNetwork: View?,
        navProfile: View?,
        currentActivity: String
    ) {
        try {
            navHome?.setOnClickListener {
                if (currentActivity != "home") {
                    val intent = Intent(activity, HomeActivity::class.java)
                    activity.startActivity(intent)
                    activity.finish()
                } else {
                    Toast.makeText(activity, "Already on Home", Toast.LENGTH_SHORT).show()
                }
            }
            
            navDiscover?.setOnClickListener {
                if (currentActivity != "discover") {
                    val intent = Intent(activity, DiscoverActivity::class.java)
                    activity.startActivity(intent)
                    activity.finish()
                } else {
                    Toast.makeText(activity, "Already on Discover", Toast.LENGTH_SHORT).show()
                }
            }
            
            navMyEvents?.setOnClickListener {
                if (currentActivity != "myevents") {
                    val intent = Intent(activity, MyEventsActivity::class.java)
                    activity.startActivity(intent)
                    activity.finish()
                } else {
                    Toast.makeText(activity, "Already on My Events", Toast.LENGTH_SHORT).show()
                }
            }
            
            navNetwork?.setOnClickListener {
                if (currentActivity != "network") {
                    val intent = Intent(activity, NetworkActivity::class.java)
                    activity.startActivity(intent)
                } else {
                    Toast.makeText(activity, "Already on Network", Toast.LENGTH_SHORT).show()
                }
            }
            
            navProfile?.setOnClickListener {
                if (currentActivity != "profile") {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    activity.startActivity(intent)
                } else {
                    Toast.makeText(activity, "Already on Profile", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("BottomNavHelper", "Error setting up bottom navigation: ${e.message}")
        }
    }
}