package com.alaotach.sanchar.models

data class Status(
    val id: String,
    val userId: String,
    val userName: String,
    val profileImageUrl: String? = null,
    val timestamp: Long,
    val statusItems: List<StatusItem> = emptyList(),
    val viewedCount: Int = 0,
    val isMuted: Boolean = false
)

data class StatusItem(
    val id: String,
    val type: StatusType,
    val content: String,
    val backgroundColor: String? = null,
    val timestamp: Long,
    val duration: Long = 5000 // 5 seconds default
)

enum class StatusType {
    TEXT,
    IMAGE,
    VIDEO
}
