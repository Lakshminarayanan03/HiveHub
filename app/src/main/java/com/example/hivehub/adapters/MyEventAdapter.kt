package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.MyEvent

class MyEventAdapter(
    private var events: List<MyEvent>,
    private val onEventClick: (MyEvent) -> Unit,
    private val onCancelClick: (MyEvent) -> Unit
) : RecyclerView.Adapter<MyEventAdapter.MyEventViewHolder>() {

    class MyEventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvEventTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvEventDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvEventVenue: TextView = itemView.findViewById(R.id.tvVenue)
        val btnCancel: TextView = itemView.findViewById(R.id.btnCancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyEventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_event_card, parent, false)
        return MyEventViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyEventViewHolder, position: Int) {
        val event = events[position]
        
        holder.tvEventTitle.text = event.title
        holder.tvEventDate.text = "📅 ${formatDate(event.eventDate)}"
        holder.tvEventVenue.text = "📍 ${event.venue}"
        
        // Set click listeners
        holder.itemView.setOnClickListener {
            onEventClick(event)
        }
        
        holder.btnCancel.setOnClickListener {
            onCancelClick(event)
        }
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<MyEvent>) {
        events = newEvents
        notifyDataSetChanged()
    }
    
    private fun formatDate(dateString: String): String {
        return try {
            // Format: "2024-11-15T18:00:00" -> "Nov 15, 2024 at 06:00 PM"
            val parts = dateString.split("T")
            if (parts.size == 2) {
                val datePart = parts[0] // "2024-11-15"
                val timePart = parts[1].substring(0, 5) // "18:00"
                "$datePart at $timePart"
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }
}
