package com.alaotach.sanchar.fragments

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.alaotach.sanchar.ChatActivity
import com.alaotach.sanchar.LockedChatsActivity
import com.alaotach.sanchar.R
import com.alaotach.sanchar.adapters.ChatsAdapter
import com.alaotach.sanchar.data.ChatRepository
import com.alaotach.sanchar.models.Chat
import com.google.android.material.chip.Chip

class ChatsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatsAdapter: ChatsAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var cardArchivedChats: CardView
    private lateinit var cardLockedChatsReveal: CardView
    private lateinit var textViewArchivedCount: TextView
    private lateinit var textViewLockedCount: TextView
    private lateinit var chipAll: Chip
    private lateinit var chipUnread: Chip
    private lateinit var chipPersonal: Chip
    private lateinit var chipBusiness: Chip

    private val allChats = mutableListOf<Chat>()
    private val filteredChats = mutableListOf<Chat>()
    private var currentFilter = "all"
    private var isLockedChatsRevealed = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerViewChats)
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)
        cardArchivedChats = view.findViewById(R.id.cardArchivedChats)
        cardLockedChatsReveal = view.findViewById(R.id.cardLockedChatsReveal)
        textViewArchivedCount = view.findViewById(R.id.textViewArchivedCount)
        textViewLockedCount = view.findViewById(R.id.textViewLockedCount)
    // buttonUnlockChats removed in compact UI
        chipAll = view.findViewById(R.id.chipAll)
        chipUnread = view.findViewById(R.id.chipUnread)
        chipPersonal = view.findViewById(R.id.chipPersonal)
        chipBusiness = view.findViewById(R.id.chipBusiness)

        setupRecyclerView()
        setupFilters()
        setupPullToReveal()
        loadMockChats()
        updateArchivedSection()
        updateLockedSection()
    }

    private fun setupRecyclerView() {
        chatsAdapter = ChatsAdapter(filteredChats) { chat ->
            openChat(chat)
        }
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = chatsAdapter
        }
    }

    private fun setupFilters() {
        chipAll.setOnClickListener { applyFilter("all") }
        chipUnread.setOnClickListener { applyFilter("unread") }
        chipPersonal.setOnClickListener { applyFilter("personal") }
        chipBusiness.setOnClickListener { applyFilter("business") }

        cardArchivedChats.setOnClickListener {
            Toast.makeText(context, "Opening archived chats...", Toast.LENGTH_SHORT).show()
            // TODO: Open archived chats screen
        }

        // Tap on the compact locked row triggers auth
        cardLockedChatsReveal.setOnClickListener { authenticateAndShowLockedChats() }
    }

    private fun setupPullToReveal() {
        // Disable default refresh indicator
        swipeRefreshLayout.isEnabled = false
        
        // Add custom pull-down logic for locked chats reveal
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                
                val layoutManager = recyclerView.layoutManager as? LinearLayoutManager
                val firstVisiblePosition = layoutManager?.findFirstVisibleItemPosition() ?: 0
                
                // When at top and scrolling up further, show locked chats
                if (firstVisiblePosition == 0 && !recyclerView.canScrollVertically(-1)) {
                    // At the very top
                    if (!isLockedChatsRevealed && hasLockedChats()) {
                        revealLockedChats()
                    }
                    // Archived row should be visible at top if there are archived chats
                    cardArchivedChats.visibility = if (allChats.any { it.isArchived }) View.VISIBLE else View.GONE
                } else {
                    if (isLockedChatsRevealed) {
                        hideLockedChats()
                    }
                    // Hide archived row when scrolled down
                    if (dy > 0) {
                        cardArchivedChats.visibility = View.GONE
                    }
                }
            }
        })

        // Enable pull-down gesture
        swipeRefreshLayout.setOnRefreshListener {
            if (hasLockedChats()) {
                revealLockedChats()
            }
            swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun revealLockedChats() {
        if (isLockedChatsRevealed) return
        
        isLockedChatsRevealed = true
        cardLockedChatsReveal.visibility = View.VISIBLE
        
        // Animate the reveal
        ObjectAnimator.ofFloat(cardLockedChatsReveal, "translationY", -200f, 0f).apply {
            duration = 300
            start()
        }
    }

    private fun hideLockedChats() {
        if (!isLockedChatsRevealed) return
        
        ObjectAnimator.ofFloat(cardLockedChatsReveal, "translationY", 0f, -200f).apply {
            duration = 200
            start()
            withEndAction {
                cardLockedChatsReveal.visibility = View.GONE
                isLockedChatsRevealed = false
            }
        }
    }

    private fun authenticateAndShowLockedChats() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.locked_chats))
            .setSubtitle(getString(R.string.unlock_chats))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                hideLockedChats()
                startActivity(Intent(requireContext(), LockedChatsActivity::class.java))
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(context, errString, Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(context, R.string.auth_failed, Toast.LENGTH_SHORT).show()
            }
        })

        prompt.authenticate(promptInfo)
    }

    private fun hasLockedChats(): Boolean {
        return allChats.any { it.isLocked }
    }

    private fun ObjectAnimator.withEndAction(action: () -> Unit): ObjectAnimator {
        addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                action()
            }
        })
        return this
    }

    private fun applyFilter(filter: String) {
        currentFilter = filter
        filteredChats.clear()

        when (filter) {
            "all" -> filteredChats.addAll(allChats.filter { !it.isArchived && !it.isLocked })
            "unread" -> filteredChats.addAll(allChats.filter { it.unreadCount > 0 && !it.isArchived && !it.isLocked })
            "personal" -> filteredChats.addAll(allChats.filter { !it.isBusiness && !it.isGroup && !it.isArchived && !it.isLocked })
            "business" -> filteredChats.addAll(allChats.filter { it.isBusiness && !it.isArchived && !it.isLocked })
        }

        chatsAdapter.notifyDataSetChanged()
    }

    private fun loadMockChats() {
        // Mock profile images from Pravatar
        val mockImages = listOf(
            "https://i.pravatar.cc/150?img=1",
            "https://i.pravatar.cc/150?img=2",
            "https://i.pravatar.cc/150?img=3",
            "https://i.pravatar.cc/150?img=5",
            "https://i.pravatar.cc/150?img=8",
            "https://i.pravatar.cc/150?img=12",
            "https://i.pravatar.cc/150?img=13",
            "https://i.pravatar.cc/150?img=14",
            "https://i.pravatar.cc/150?img=15",
            "https://i.pravatar.cc/150?img=16"
        )

        allChats.clear()
        allChats.addAll(
            listOf(
                // Pinned chats
                Chat("1", "Mom ❤️", "See you tomorrow!", "9:30 AM", mockImages[0], 
                    unreadCount = 2, isPinned = true, isOnline = true),
                Chat("2", "Work Team", "John: The meeting is at 3 PM", "Yesterday", mockImages[1], 
                    unreadCount = 15, isPinned = true, isGroup = true, isMuted = true),
                
                // Regular chats
                Chat("3", "Rahul", "Thanks for helping out!", "Yesterday", mockImages[2], 
                    isOnline = true),
                Chat("4", "Amazon.in", "Your package will arrive today", "12/10/24", mockImages[3], 
                    unreadCount = 1, isBusiness = true),
                Chat("5", "College Friends", "Priya: 😂😂", "11/10/24", mockImages[4], 
                    isGroup = true),
                Chat("6", "Dad", "Call me when you're free", "10/10/24", mockImages[5]),
                Chat("7", "Swiggy", "Your order is being prepared", "9/10/24", mockImages[6], 
                    isBusiness = true),
                Chat("8", "Sarah", "Happy birthday! 🎉", "8/10/24", mockImages[7], 
                    isTyping = true, isOnline = true),
                Chat("9", "Gym Buddies", "Tomorrow at 6 AM?", "7/10/24", mockImages[8], 
                    isGroup = true, unreadCount = 3),
                Chat("10", "Priya", "How's everything going?", "6/10/24", mockImages[9]),
                
                // Archived chats
                Chat("11", "Old Client", "Thanks for your help", "1/10/24", mockImages[0], 
                    isArchived = true),
                Chat("12", "College Group", "Last message", "15/09/24", mockImages[1], 
                    isArchived = true, isGroup = true),
                Chat("13", "Flipkart", "Your order delivered", "10/09/24", mockImages[2], 
                    isArchived = true, isBusiness = true),
                Chat("14", "Spam", "Win prize now!", "5/09/24", mockImages[3], 
                    isArchived = true),
                Chat("15", "Unknown", "Hello", "1/09/24", mockImages[4], 
                    isArchived = true),
                
                // Locked chats
                Chat("16", "Secret Chat", "🔒 Locked", "Today", mockImages[5], 
                    unreadCount = 1, isLocked = true),
                Chat("17", "Private", "🔒 Locked", "Yesterday", mockImages[6], 
                    isLocked = true)
            )
        )

        // Apply initial filter
        applyFilter("all")

        // Store in repository for cross-screen access
        ChatRepository.setChats(allChats)
    }

    private fun updateArchivedSection() {
        val archivedCount = allChats.count { it.isArchived }
        if (archivedCount > 0) {
            cardArchivedChats.visibility = View.VISIBLE
            textViewArchivedCount.text = "$archivedCount chats"
        } else {
            cardArchivedChats.visibility = View.GONE
        }
    }

    private fun updateLockedSection() {
        val lockedCount = allChats.count { it.isLocked }
        if (lockedCount > 0) {
            // Keep hidden by default; only reveal on pull-down, but update the count text
            if (cardLockedChatsReveal.visibility == View.VISIBLE) {
                // Only visible when revealed via pull-down
            }
            textViewLockedCount.text = "$lockedCount chats"
        } else {
            cardLockedChatsReveal.visibility = View.GONE
        }
    }

    private fun openChat(chat: Chat) {
        if (chat.isLocked) {
            Toast.makeText(context, "This chat is locked. Use fingerprint to unlock.", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(requireContext(), ChatActivity::class.java).apply {
            putExtra("CHAT_ID", chat.id)
            putExtra("CHAT_NAME", chat.name)
        }
        startActivity(intent)
    }
}
