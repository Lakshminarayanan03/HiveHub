package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.AdminUser

class AdminUserAdapter(
    private var users: List<AdminUser>,
    private val onBlockClick: (AdminUser) -> Unit,
    private val onApproveClick: (AdminUser) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProfile: ImageView = view.findViewById(R.id.ivProfile)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvEmail: TextView = view.findViewById(R.id.tvEmail)
        val tvRole: TextView = view.findViewById(R.id.tvRole)
        val btnBlock: ImageView = view.findViewById(R.id.btnBlock)
        val btnApprove: ImageView = view.findViewById(R.id.btnApprove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = "${user.firstName} ${user.lastName}"
        holder.tvEmail.text = user.email
        holder.tvRole.text = user.role.capitalize()
        
        // Profile icon based on gender/role (simplified)
        holder.ivProfile.setImageResource(if (position % 2 == 0) R.drawable.ic_user_female else R.drawable.ic_user_male)
        
        // Show/Hide buttons based on status
        if (user.status == "pending") {
            holder.btnApprove.visibility = View.VISIBLE
            holder.btnBlock.visibility = View.GONE
        } else {
            holder.btnApprove.visibility = View.GONE
            holder.btnBlock.visibility = View.VISIBLE
        }
        
        holder.btnBlock.setOnClickListener { onBlockClick(user) }
        holder.btnApprove.setOnClickListener { onApproveClick(user) }
    }

    override fun getItemCount() = users.size

    fun updateUsers(newUsers: List<AdminUser>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
