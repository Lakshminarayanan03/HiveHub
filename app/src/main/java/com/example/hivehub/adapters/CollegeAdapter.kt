package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.College

class CollegeAdapter(
    private var colleges: List<College>,
    private val onEditClick: (College) -> Unit,
    private val onBlockClick: (College) -> Unit,
    private val onActivateClick: (College) -> Unit
) : RecyclerView.Adapter<CollegeAdapter.CollegeViewHolder>() {

    class CollegeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCollegeName)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvStudents: TextView = view.findViewById(R.id.tvStudentCount)
        val tvEvents: TextView = view.findViewById(R.id.tvEventCount)
        val tvOrganizers: TextView = view.findViewById(R.id.tvOrganizerCount)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val btnBlock: Button = view.findViewById(R.id.btnBlock)
        val btnActivate: Button = view.findViewById(R.id.btnActivate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollegeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_college, parent, false)
        return CollegeViewHolder(view)
    }

    override fun onBindViewHolder(holder: CollegeViewHolder, position: Int) {
        val college = colleges[position]
        holder.tvName.text = college.name
        holder.tvLocation.text = college.location ?: "N/A"
        holder.tvStatus.text = if (college.isActive) "Active" else "Blocked"
        holder.tvStudents.text = college.totalStudents.toString()
        holder.tvEvents.text = college.totalEvents.toString()
        holder.tvOrganizers.text = college.totalOrganizers.toString()
        
        if (college.isActive) {
            holder.tvStatus.setBackgroundResource(R.drawable.status_active_background)
            holder.btnBlock.visibility = View.VISIBLE
            holder.btnActivate.visibility = View.GONE
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.status_blocked_background)
            holder.btnBlock.visibility = View.GONE
            holder.btnActivate.visibility = View.VISIBLE
        }
        
        holder.btnEdit.setOnClickListener { onEditClick(college) }
        holder.btnBlock.setOnClickListener { onBlockClick(college) }
        holder.btnActivate.setOnClickListener { onActivateClick(college) }
    }

    override fun getItemCount() = colleges.size

    fun updateColleges(newColleges: List<College>) {
        colleges = newColleges
        notifyDataSetChanged()
    }
}
