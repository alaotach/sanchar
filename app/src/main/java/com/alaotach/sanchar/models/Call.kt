package com.alaotach.sanchar.models

data class Call(
    val id: String,
    val contactId: String,
    val contactName: String,
    val profileImageUrl: String? = null,
    val timestamp: Long,
    val type: CallType,
    val status: CallStatus,
    val duration: String? = null
)

enum class CallType {
    VOICE,
    VIDEO
}

enum class CallStatus {
    INCOMING,
    OUTGOING,
    MISSED
}
