package com.alaotach.sanchar.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.R
import com.alaotach.sanchar.models.Message
import com.alaotach.sanchar.models.MessageStatus
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessagesAdapter(
    private val messages: List<Message>,
    private val currentUserId: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    inner class SentMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val messageCard: MaterialCardView = view.findViewById(R.id.cardMessageBubble)
        val messageText: TextView = view.findViewById(R.id.textViewMessage)
        val timeText: TextView = view.findViewById(R.id.textViewTime)
        val statusIcon: ImageView = view.findViewById(R.id.imageViewStatus)

        fun bind(message: Message) {
            messageText.text = message.content
            timeText.text = formatTime(message.timestamp)

            // Set status icon
            when (message.status) {
                MessageStatus.SENDING -> {
                    statusIcon.setImageResource(R.drawable.ic_time)
                    statusIcon.setColorFilter(
                        itemView.context.getColor(R.color.text_tertiary)
                    )
                }
                MessageStatus.SENT -> {
                    statusIcon.setImageResource(R.drawable.ic_check)
                    statusIcon.setColorFilter(
                        itemView.context.getColor(R.color.text_tertiary)
                    )
                }
                MessageStatus.DELIVERED -> {
                    statusIcon.setImageResource(R.drawable.ic_double_check)
                    statusIcon.setColorFilter(
                        itemView.context.getColor(R.color.text_tertiary)
                    )
                }
                MessageStatus.READ -> {
                    statusIcon.setImageResource(R.drawable.ic_double_check)
                    statusIcon.setColorFilter(
                        itemView.context.getColor(R.color.whatsapp_accent)
                    )
                }
                MessageStatus.FAILED -> {
                    statusIcon.setImageResource(R.drawable.ic_info)
                    statusIcon.setColorFilter(
                        itemView.context.getColor(android.R.color.holo_red_dark)
                    )
                }
            }

            // TODO: Handle long press for message options
            itemView.setOnLongClickListener {
                // Show message options (copy, forward, delete, etc.)
                true
            }
        }
    }

    inner class ReceivedMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val messageCard: MaterialCardView = view.findViewById(R.id.cardMessageBubble)
        val messageText: TextView = view.findViewById(R.id.textViewMessage)
        val timeText: TextView = view.findViewById(R.id.textViewTime)
        val senderName: TextView = view.findViewById(R.id.textViewSenderName)

        fun bind(message: Message) {
            messageText.text = message.content
            timeText.text = formatTime(message.timestamp)

            // Show sender name for group chats
            // senderName.visibility = View.VISIBLE // if group chat
            // senderName.text = message.senderName

            // TODO: Handle long press for message options
            itemView.setOnLongClickListener {
                // Show message options (copy, forward, delete, etc.)
                true
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SENT) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_sent, parent, false)
            SentMessageViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_received, parent, false)
            ReceivedMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SentMessageViewHolder) {
            holder.bind(messages[position])
        } else if (holder is ReceivedMessageViewHolder) {
            holder.bind(messages[position])
        }
    }

    override fun getItemCount() = messages.size

    private fun formatTime(timestamp: Long): String {
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        return timeFormat.format(Date(timestamp))
    }
}
