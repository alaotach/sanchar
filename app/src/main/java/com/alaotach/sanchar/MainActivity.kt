package com.alaotach.sanchar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.alaotach.sanchar.adapters.ViewPagerAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var fab: FloatingActionButton
    private lateinit var buttonCamera: ImageButton
    private lateinit var buttonSearch: ImageButton
    private lateinit var buttonMenu: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        viewPager = findViewById(R.id.viewPager)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        fab = findViewById(R.id.fab)
        buttonCamera = findViewById(R.id.buttonCamera)
        buttonSearch = findViewById(R.id.buttonSearch)
        buttonMenu = findViewById(R.id.buttonMenu)

        // Setup ViewPager with adapter (4 tabs now: Chats, Updates, Communities, Calls)
        val adapter = ViewPagerAdapter(this)
        viewPager.adapter = adapter
        viewPager.isUserInputEnabled = true // Allow swipe

        // Connect BottomNavigationView with ViewPager2
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_chats -> viewPager.currentItem = 0
                R.id.nav_updates -> viewPager.currentItem = 1
                R.id.nav_communities -> viewPager.currentItem = 2
                R.id.nav_calls -> viewPager.currentItem = 3
            }
            true
        }

        // Sync ViewPager with BottomNavigation
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                bottomNavigation.menu.getItem(position).isChecked = true
                updateFabVisibilityAndIcon(position)
            }
        })

        // Button click listeners
        buttonCamera.setOnClickListener {
            openCamera()
        }

        buttonSearch.setOnClickListener {
            openSearch()
        }

        buttonMenu.setOnClickListener {
            openMenu()
        }

        // FAB click listener
        fab.setOnClickListener {
            when (viewPager.currentItem) {
                0 -> openNewChat()
                1 -> openAddStatus()
                2 -> openNewCommunity()
                3 -> openNewCall()
            }
        }

        // Set initial state
        updateFabVisibilityAndIcon(0)
    }

    private fun updateFabVisibilityAndIcon(position: Int) {
        when (position) {
            0 -> { // Chats
                fab.visibility = View.VISIBLE
                fab.setImageResource(R.drawable.ic_message)
            }
            1 -> { // Updates (Status)
                fab.visibility = View.VISIBLE
                fab.setImageResource(R.drawable.ic_camera)
            }
            2 -> { // Communities
                fab.visibility = View.GONE
            }
            3 -> { // Calls
                fab.visibility = View.VISIBLE
                fab.setImageResource(R.drawable.ic_call)
            }
        }
    }

    private fun openCamera() {
        Toast.makeText(this, "Opening Camera", Toast.LENGTH_SHORT).show()
        // TODO: Open camera for instant capture
    }

    private fun openSearch() {
        Toast.makeText(this, "Opening Search", Toast.LENGTH_SHORT).show()
        // TODO: Open search activity/fragment
    }

    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }

    private fun openMenu() {
        // Create popup menu with options
        val popupMenu = android.widget.PopupMenu(this, buttonMenu)
        popupMenu.menuInflater.inflate(R.menu.menu_main, popupMenu.menu)
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_new_group -> {
                    Toast.makeText(this, "New Group", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_new_broadcast -> {
                    Toast.makeText(this, "New Broadcast", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_linked_devices -> {
                    Toast.makeText(this, "Linked Devices", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_starred_messages -> {
                    Toast.makeText(this, "Starred Messages", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_settings -> {
                    openSettings()
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }

    private fun openNewChat() {
        Toast.makeText(this, "New Chat", Toast.LENGTH_SHORT).show()
        // TODO: Open contact picker to start new chat
    }

    private fun openAddStatus() {
        Toast.makeText(this, "Add Status", Toast.LENGTH_SHORT).show()
        // TODO: Open camera for status/story
    }

    private fun openNewCommunity() {
        Toast.makeText(this, "New Community", Toast.LENGTH_SHORT).show()
        // TODO: Open create community flow
    }

    private fun openNewCall() {
        Toast.makeText(this, "New Call", Toast.LENGTH_SHORT).show()
        // TODO: Open contact picker to start new call
    }
}
