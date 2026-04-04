package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.AdminEvent

class AdminEventAdapter(
    private var events: List<AdminEvent>,
    private val onApproveClick: (AdminEvent) -> Unit,
    private val onDeclineClick: (AdminEvent) -> Unit,
    private val onViewDetailsClick: (AdminEvent) -> Unit
) : RecyclerView.Adapter<AdminEventAdapter.EventViewHolder>() {

    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvEventTitle)
        val tvDate: TextView = view.findViewById(R.id.tvEventDate)
        val tvVenue: TextView = view.findViewById(R.id.tvVenue)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvOrganizer: TextView = view.findViewById(R.id.tvOrganizer)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnDecline: Button = view.findViewById(R.id.btnDecline)
        val btnViewDetails: Button = view.findViewById(R.id.btnViewDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        holder.tvTitle.text = event.title
        holder.tvDate.text = "📅 ${event.formattedDate ?: event.eventDate}"
        holder.tvVenue.text = "📍 ${event.venue}"
        holder.tvStatus.text = event.status.capitalize()
        holder.tvOrganizer.text = "By: ${event.organizerName}"
        
        // Show/Hide buttons based on status
        if (event.status == "pending") {
            holder.btnApprove.visibility = View.VISIBLE
            holder.btnDecline.visibility = View.VISIBLE
            holder.tvStatus.setBackgroundResource(R.drawable.status_pending_background)
        } else {
            holder.btnApprove.visibility = View.GONE
            holder.btnDecline.visibility = View.GONE
            
            if (event.status == "approved") {
                holder.tvStatus.setBackgroundResource(R.drawable.status_active_background)
            } else if (event.status == "rejected") {
                holder.tvStatus.setBackgroundResource(R.drawable.button_danger)
            } else {
                holder.tvStatus.setBackgroundResource(R.drawable.status_completed_background)
            }
        }
        
        holder.btnApprove.setOnClickListener { onApproveClick(event) }
        holder.btnDecline.setOnClickListener { onDeclineClick(event) }
        holder.btnViewDetails.setOnClickListener { onViewDetailsClick(event) }
    }

    override fun getItemCount() = events.size

    fun updateEvents(newEvents: List<AdminEvent>) {
        events = newEvents
        notifyDataSetChanged()
    }
}
