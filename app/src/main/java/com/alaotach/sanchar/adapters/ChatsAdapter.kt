package com.alaotach.sanchar.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.R
import com.alaotach.sanchar.models.Chat
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView

class ChatsAdapter(
    private val chats: List<Chat>,
    private val onChatClick: (Chat) -> Unit
) : RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: ShapeableImageView = view.findViewById(R.id.imageViewProfile)
        val onlineIndicator: View = view.findViewById(R.id.viewOnlineIndicator)
        val name: TextView = view.findViewById(R.id.textViewName)
        val lastMessage: TextView = view.findViewById(R.id.textViewLastMessage)
        val typing: TextView = view.findViewById(R.id.textViewTyping)
        val timestamp: TextView = view.findViewById(R.id.textViewTimestamp)
        val unreadCount: TextView = view.findViewById(R.id.textViewUnreadCount)
        val pinnedIcon: ImageView = view.findViewById(R.id.imageViewPinned)
        val mutedIcon: ImageView = view.findViewById(R.id.imageViewMuted)

        fun bind(chat: Chat) {
            name.text = chat.name
            lastMessage.text = chat.lastMessage
            timestamp.text = chat.timestamp

            // Load profile image with Glide
            if (!chat.profileImageUrl.isNullOrEmpty()) {
                Glide.with(profileImage.context)
                    .load(chat.profileImageUrl)
                    .placeholder(R.drawable.circle_gray)
                    .error(R.drawable.circle_gray)
                    .circleCrop()
                    .into(profileImage)
            } else {
                profileImage.setImageResource(R.drawable.circle_gray)
            }

            // Online indicator
            onlineIndicator.visibility = if (chat.isOnline) View.VISIBLE else View.GONE

            // Typing indicator
            if (chat.isTyping) {
                typing.visibility = View.VISIBLE
                lastMessage.visibility = View.GONE
            } else {
                typing.visibility = View.GONE
                lastMessage.visibility = View.VISIBLE
            }

            // Unread count badge
            if (chat.unreadCount > 0) {
                unreadCount.text = chat.unreadCount.toString()
                unreadCount.visibility = View.VISIBLE
            } else {
                unreadCount.visibility = View.GONE
            }

            // Pinned icon
            pinnedIcon.visibility = if (chat.isPinned) View.VISIBLE else View.GONE

            // Muted icon
            mutedIcon.visibility = if (chat.isMuted) View.VISIBLE else View.GONE

            // Group icon could be set on profile image
            // TODO: Load actual profile image using Glide

            itemView.setOnClickListener {
                onChatClick(chat)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
    }

    override fun getItemCount() = chats.size
}
