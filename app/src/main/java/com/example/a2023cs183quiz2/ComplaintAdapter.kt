package com.example.a2023cs183quiz2

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.a2023cs183quiz2.databinding.ItemComplaintBinding

class ComplaintAdapter(
    private var complaints: List<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    inner class ComplaintViewHolder(val binding: ItemComplaintBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ComplaintViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        val complaint = complaints[position]
        holder.binding.apply {
            tvTitle.text = complaint.title
            tvStudentName.text = complaint.studentName
            tvRollNumber.text = complaint.rollNumber
            tvCategory.text = "Category: ${complaint.category}"
            tvPriority.text = complaint.priority?.uppercase()

            val context = root.context
            val priorityColor = when (complaint.priority?.lowercase()) {
                "low" -> ContextCompat.getColor(context, R.color.priority_low)
                "medium" -> ContextCompat.getColor(context, R.color.priority_medium)
                "high" -> ContextCompat.getColor(context, R.color.priority_high)
                "urgent" -> ContextCompat.getColor(context, R.color.priority_urgent)
                else -> ContextCompat.getColor(context, R.color.primary)
            }

            val drawable = tvPriority.background as GradientDrawable
            drawable.setColor(priorityColor)
            
            root.setOnClickListener { onItemClick(complaint) }
        }
    }

    override fun getItemCount(): Int = complaints.size

    fun updateList(newList: List<Complaint>) {
        complaints = newList
        notifyDataSetChanged()
    }
}