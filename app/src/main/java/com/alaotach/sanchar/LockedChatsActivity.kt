package com.alaotach.sanchar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.adapters.ChatsAdapter
import com.alaotach.sanchar.data.ChatRepository

class LockedChatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_locked_chats)

        val recycler = findViewById<RecyclerView>(R.id.recyclerViewLocked)
        val locked = ChatRepository.getLocked()
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = ChatsAdapter(locked) { chat ->
            // Prevent entering locked chat directly from list
            // This mirrors WhatsApp: unlock takes you into the locked chat list; opening chat still requires being in unlocked context
        }

        // Simple toolbar back behavior handled by system back
    }
}
