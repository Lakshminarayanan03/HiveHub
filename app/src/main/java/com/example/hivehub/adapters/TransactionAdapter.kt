package com.example.hivehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hivehub.R
import com.example.hivehub.models.PaymentDetail

class TransactionAdapter(
    private var transactions: List<PaymentDetail>
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEventTitle: TextView = view.findViewById(R.id.tvEventTitle)
        val tvEventDate: TextView = view.findViewById(R.id.tvEventDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvIcon: TextView = view.findViewById(R.id.tvIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.tvEventTitle.text = transaction.eventTitle ?: "Unknown Event"
        holder.tvEventDate.text = transaction.transactionDate?.take(10) ?: "TBD"
        holder.tvAmount.text = "$${String.format("%.2f", transaction.amount)}"
        holder.tvStatus.text = transaction.studentName ?: "Unknown Student"
        holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
        
        // Set icon based on event type or just default
        holder.tvIcon.text = "💰"
    }

    override fun getItemCount() = transactions.size

    fun updateTransactions(newTransactions: List<PaymentDetail>?) {
        transactions = newTransactions ?: emptyList()
        notifyDataSetChanged()
    }
}
