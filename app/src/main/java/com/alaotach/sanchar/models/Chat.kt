package com.alaotach.sanchar.models

data class Chat(
    val id: String,
    val name: String,
    val lastMessage: String,
    val timestamp: String,
    val profileImageUrl: String? = null,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isGroup: Boolean = false,
    val isArchived: Boolean = false,
    val isBusiness: Boolean = false,
    val isLocked: Boolean = false
)
