package com.alaotach.sanchar.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.R
import com.alaotach.sanchar.models.Status
import com.google.android.material.imageview.ShapeableImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatusAdapter(
    private val statusList: List<Status>,
    private val onStatusClick: (Status) -> Unit
) : RecyclerView.Adapter<StatusAdapter.StatusViewHolder>() {

    inner class StatusViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: ShapeableImageView = view.findViewById(R.id.imageViewProfile)
        val name: TextView = view.findViewById(R.id.textViewName)
        val time: TextView = view.findViewById(R.id.textViewTime)

        fun bind(status: Status) {
            name.text = status.userName
            time.text = formatTime(status.timestamp)

            // TODO: Add status ring indicator
            // TODO: Load actual profile image using Glide

            itemView.setOnClickListener {
                onStatusClick(status)
            }
        }

        private fun formatTime(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 3600000 -> "Just now" // Less than 1 hour
                diff < 86400000 -> {
                    val hours = diff / 3600000
                    "$hours hour${if (hours > 1) "s" else ""} ago"
                }
                diff < 172800000 -> "Yesterday" // Less than 2 days
                else -> {
                    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    dateFormat.format(Date(timestamp))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatusViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_status, parent, false)
        return StatusViewHolder(view)
    }

    override fun onBindViewHolder(holder: StatusViewHolder, position: Int) {
        holder.bind(statusList[position])
    }

    override fun getItemCount() = statusList.size
}
