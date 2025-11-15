package com.alaotach.sanchar.data

import com.alaotach.sanchar.models.Chat

object ChatRepository {
    private val chats = mutableListOf<Chat>()

    fun setChats(list: List<Chat>) {
        chats.clear()
        chats.addAll(list)
    }

    fun getAll(): List<Chat> = chats
    fun getLocked(): List<Chat> = chats.filter { it.isLocked }
    fun getArchived(): List<Chat> = chats.filter { it.isArchived }
}
