package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.RecentActivity

class RecentActivityAdapter(
    private var activities: List<RecentActivity>
) : RecyclerView.Adapter<RecentActivityAdapter.ActivityViewHolder>() {

    class ActivityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvType: TextView = itemView.findViewById(R.id.tvType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_activity, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val activity = activities[position]
        
        holder.tvDescription.text = activity.description
        holder.tvTime.text = activity.formattedTime
        holder.tvType.text = activity.type.uppercase()
        
        // Set type color
        val typeColor = when (activity.type.lowercase()) {
            "registration" -> android.graphics.Color.parseColor("#4CAF50")
            "approval" -> android.graphics.Color.parseColor("#2196F3")
            else -> android.graphics.Color.parseColor("#9E9E9E")
        }
        holder.tvType.setTextColor(typeColor)
    }

    override fun getItemCount(): Int = activities.size

    fun updateActivities(newActivities: List<RecentActivity>) {
        activities = newActivities
        notifyDataSetChanged()
    }
}
