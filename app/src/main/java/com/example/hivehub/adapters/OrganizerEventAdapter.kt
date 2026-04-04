package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.OrganizerEvent

class OrganizerEventAdapter(
    private var events: List<OrganizerEvent>,
    private val onEventClick: (OrganizerEvent) -> Unit
) : RecyclerView.Adapter<OrganizerEventAdapter.EventViewHolder>() {

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvVenue: TextView = itemView.findViewById(R.id.tvVenue)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvRegistrations: TextView = itemView.findViewById(R.id.tvRegistrations)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_organizer_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        
        holder.tvTitle.text = event.title ?: "Untitled Event"
        
        // Defensive date handling
        val dateText = when {
            !event.formattedDate.isNullOrEmpty() -> event.formattedDate
            !event.eventDate.isNullOrEmpty() -> {
                if (event.eventDate.length >= 10) event.eventDate.substring(0, 10) else event.eventDate
            }
            else -> "Date TBD"
        }
        holder.tvDate.text = dateText
        
        holder.tvVenue.text = event.venue ?: "Venue TBD"
        holder.tvStatus.text = (event.status ?: "UNKNOWN").uppercase()
        holder.tvRegistrations.text = "${event.currentRegistrations ?: 0} registered"
        
        // Set status color
        val status = event.status?.lowercase() ?: ""
        val statusColor = when (status) {
            "approved" -> android.graphics.Color.parseColor("#4CAF50")
            "pending" -> android.graphics.Color.parseColor("#FF9800")
            "rejected" -> android.graphics.Color.parseColor("#F44336")
            "draft" -> android.graphics.Color.parseColor("#9E9E9E")
            else -> android.graphics.Color.parseColor("#2196F3")
        }
        holder.tvStatus.setTextColor(statusColor)
        
        holder.itemView.setOnClickListener {
            onEventClick(event)
        }
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<OrganizerEvent>) {
        events = newEvents
        notifyDataSetChanged()
    }
}
