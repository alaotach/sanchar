package com.alaotach.sanchar

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.adapters.MessagesAdapter
import com.alaotach.sanchar.models.Message
import com.alaotach.sanchar.models.MessageStatus
import com.alaotach.sanchar.models.MessageType
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var editTextMessage: EditText
    private lateinit var buttonSend: FloatingActionButton
    private lateinit var buttonEmoji: ImageButton
    private lateinit var buttonAttach: ImageButton
    private lateinit var buttonCamera: ImageButton

    private lateinit var messagesAdapter: MessagesAdapter
    private val messagesList = mutableListOf<Message>()
    
    private var chatId: String = ""
    private var chatName: String = ""
    private val currentUserId = "current_user" // TODO: Get from auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        // Get chat info from intent
        chatId = intent.getStringExtra("CHAT_ID") ?: ""
        chatName = intent.getStringExtra("CHAT_NAME") ?: ""

        // Setup toolbar
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = chatName
        supportActionBar?.subtitle = "online" // TODO: Get actual online status

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewMessages)
        editTextMessage = findViewById(R.id.editTextMessage)
        buttonSend = findViewById(R.id.buttonSend)
        buttonEmoji = findViewById(R.id.buttonEmoji)
        buttonAttach = findViewById(R.id.buttonAttach)
        buttonCamera = findViewById(R.id.buttonCamera)

        setupRecyclerView()
        setupMessageInput()
        loadMessages()
    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter(messagesList, currentUserId)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context).apply {
                stackFromEnd = true
            }
            adapter = messagesAdapter
        }
    }

    private fun setupMessageInput() {
        // Toggle send/mic button based on text
        editTextMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) {
                    buttonSend.setImageResource(R.drawable.ic_mic)
                } else {
                    buttonSend.setImageResource(R.drawable.ic_send)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Send button click
        buttonSend.setOnClickListener {
            val messageText = editTextMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
                editTextMessage.text.clear()
            } else {
                // Record voice message
                startVoiceRecording()
            }
        }

        // Emoji button
        buttonEmoji.setOnClickListener {
            // TODO: Open emoji picker
        }

        // Attach button
        buttonAttach.setOnClickListener {
            showAttachmentOptions()
        }

        // Camera button
        buttonCamera.setOnClickListener {
            openCamera()
        }
    }

    private fun sendMessage(text: String) {
        val message = Message(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = currentUserId,
            content = text,
            timestamp = System.currentTimeMillis(),
            type = MessageType.TEXT,
            status = MessageStatus.SENT
        )
        
        messagesList.add(message)
        messagesAdapter.notifyItemInserted(messagesList.size - 1)
        recyclerView.smoothScrollToPosition(messagesList.size - 1)

        // TODO: Send to server/database
    }

    private fun loadMessages() {
        // Sample messages - Replace with actual data from database
        messagesList.addAll(
            listOf(
                Message(
                    "1", chatId, "other_user", "Hey, how are you?",
                    System.currentTimeMillis() - 3600000, MessageType.TEXT, MessageStatus.READ
                ),
                Message(
                    "2", chatId, currentUserId, "I'm good, thanks! How about you?",
                    System.currentTimeMillis() - 3500000, MessageType.TEXT, MessageStatus.READ
                ),
                Message(
                    "3", chatId, "other_user", "Doing great! Want to meet up later?",
                    System.currentTimeMillis() - 3400000, MessageType.TEXT, MessageStatus.READ
                ),
                Message(
                    "4", chatId, currentUserId, "Sure, what time works for you?",
                    System.currentTimeMillis() - 3300000, MessageType.TEXT, MessageStatus.READ
                ),
                Message(
                    "5", chatId, "other_user", "How about 5 PM at the coffee shop?",
                    System.currentTimeMillis() - 120000, MessageType.TEXT, MessageStatus.DELIVERED
                )
            )
        )
        messagesAdapter.notifyDataSetChanged()
        recyclerView.scrollToPosition(messagesList.size - 1)
    }

    private fun startVoiceRecording() {
        // TODO: Implement voice recording
    }

    private fun showAttachmentOptions() {
        // TODO: Show bottom sheet with attachment options
        // Document, Gallery, Audio, Location, Contact
    }

    private fun openCamera() {
        // TODO: Open camera
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
