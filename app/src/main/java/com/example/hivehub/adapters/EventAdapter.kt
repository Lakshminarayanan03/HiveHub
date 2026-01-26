package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.DashboardEvent

class EventAdapter(
    private var events: List<DashboardEvent>,
    private val onEventClick: (DashboardEvent) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvEventTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvEventDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvEventVenue: TextView = itemView.findViewById(R.id.tvVenue)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event_card, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        
        holder.tvEventTitle.text = event.title
        holder.tvEventDate.text = "📅 ${event.formattedDate}"
        holder.tvEventVenue.text = "📍 ${event.venue}"
        holder.tvCategory.text = event.category
        
        // Set click listener
        holder.itemView.setOnClickListener {
            onEventClick(event)
        }
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<DashboardEvent>) {
        events = newEvents
        notifyDataSetChanged()
    }
}
