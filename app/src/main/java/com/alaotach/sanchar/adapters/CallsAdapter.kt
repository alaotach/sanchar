package com.alaotach.sanchar.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.R
import com.alaotach.sanchar.models.Call
import com.alaotach.sanchar.models.CallStatus
import com.alaotach.sanchar.models.CallType
import com.google.android.material.imageview.ShapeableImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CallsAdapter(
    private val calls: List<Call>,
    private val onCallClick: (Call) -> Unit
) : RecyclerView.Adapter<CallsAdapter.CallViewHolder>() {

    inner class CallViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: ShapeableImageView = view.findViewById(R.id.imageViewProfile)
        val name: TextView = view.findViewById(R.id.textViewName)
        val callInfo: TextView = view.findViewById(R.id.textViewCallInfo)
        val callTypeIcon: ImageView = view.findViewById(R.id.imageViewCallType)
        val callButton: ImageButton = view.findViewById(R.id.buttonCall)

        fun bind(call: Call) {
            name.text = call.contactName

            // Set call type icon
            when (call.type) {
                CallType.VIDEO -> {
                    callTypeIcon.setImageResource(R.drawable.ic_videocam)
                    callButton.setImageResource(R.drawable.ic_videocam)
                }
                CallType.VOICE -> {
                    callTypeIcon.setImageResource(R.drawable.ic_call)
                    callButton.setImageResource(R.drawable.ic_call)
                }
            }

            // Set call status and info
            val statusText = when (call.status) {
                CallStatus.INCOMING -> "Incoming"
                CallStatus.OUTGOING -> "Outgoing"
                CallStatus.MISSED -> "Missed"
            }

            val timeText = formatTime(call.timestamp)
            val durationText = call.duration?.let { " ($it)" } ?: ""
            callInfo.text = "$statusText, $timeText$durationText"

            // Change color for missed calls
            if (call.status == CallStatus.MISSED) {
                callTypeIcon.setColorFilter(
                    itemView.context.getColor(android.R.color.holo_red_dark)
                )
            }

            // TODO: Load actual profile image using Glide

            callButton.setOnClickListener {
                onCallClick(call)
            }

            itemView.setOnClickListener {
                // TODO: Show call details
            }
        }

        private fun formatTime(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 86400000 -> { // Today
                    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                    "Today ${timeFormat.format(Date(timestamp))}"
                }
                diff < 172800000 -> { // Yesterday
                    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                    "Yesterday ${timeFormat.format(Date(timestamp))}"
                }
                else -> {
                    val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
                    dateFormat.format(Date(timestamp))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CallViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_call, parent, false)
        return CallViewHolder(view)
    }

    override fun onBindViewHolder(holder: CallViewHolder, position: Int) {
        holder.bind(calls[position])
    }

    override fun getItemCount() = calls.size
}
