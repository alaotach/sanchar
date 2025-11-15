package com.alaotach.sanchar

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView

class SettingsActivity : AppCompatActivity() {

    private lateinit var imageViewProfile: ShapeableImageView
    private lateinit var textViewName: TextView
    private lateinit var textViewStatus: TextView
    private lateinit var layoutProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Initialize views
        imageViewProfile = findViewById(R.id.imageViewProfile)
        textViewName = findViewById(R.id.textViewName)
        textViewStatus = findViewById(R.id.textViewStatus)
        layoutProfile = findViewById(R.id.layoutProfile)

        // Load profile
        loadProfile()

        // Setup settings items
        setupSettingsItems()
    }

    private fun loadProfile() {
        // Mock profile data
        textViewName.text = "Your Name"
        textViewStatus.text = "Hey there! I am using WhatsApp."
        
        // Load mock profile image
        Glide.with(this)
            .load("https://i.pravatar.cc/150?img=68")
            .circleCrop()
            .placeholder(R.drawable.circle_gray)
            .into(imageViewProfile)

        layoutProfile.setOnClickListener {
            Toast.makeText(this, "Edit Profile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSettingsItems() {
        // Account
        setupSettingItem(
            R.id.settingsAccount,
            R.drawable.ic_info,
            getString(R.string.settings_account),
            "Security notifications, change number"
        )

        // Privacy
        setupSettingItem(
            R.id.settingsPrivacy,
            R.drawable.ic_info,
            getString(R.string.settings_privacy),
            "Block contacts, disappearing messages"
        )

        // Chats
        setupSettingItem(
            R.id.settingsChats,
            R.drawable.ic_message,
            getString(R.string.settings_chats),
            "Theme, wallpapers, chat history"
        )

        // Notifications
        setupSettingItem(
            R.id.settingsNotifications,
            R.drawable.ic_info,
            getString(R.string.settings_notifications),
            "Message, group & call tones"
        )

        // Storage
        setupSettingItem(
            R.id.settingsStorage,
            R.drawable.ic_info,
            getString(R.string.settings_storage),
            "Network usage, auto-download"
        )

        // Help
        setupSettingItem(
            R.id.settingsHelp,
            R.drawable.ic_info,
            getString(R.string.settings_help),
            "Help center, contact us, privacy policy"
        )

        // Invite
        setupSettingItem(
            R.id.settingsInvite,
            R.drawable.ic_group,
            getString(R.string.settings_invite_friend),
            null
        )

        // Language
        setupSettingItem(
            R.id.settingsLanguage,
            R.drawable.ic_info,
            getString(R.string.settings_app_language),
            "English (device's language)"
        )
    }

    private fun setupSettingItem(
        layoutId: Int,
        iconRes: Int,
        title: String,
        subtitle: String?
    ) {
        val layout = findViewById<View>(layoutId)
        val icon = layout.findViewById<ImageView>(R.id.iconSettings)
        val titleView = layout.findViewById<TextView>(R.id.titleSettings)
        val subtitleView = layout.findViewById<TextView>(R.id.subtitleSettings)

        icon.setImageResource(iconRes)
        titleView.text = title
        
        if (subtitle != null) {
            subtitleView.text = subtitle
            subtitleView.visibility = View.VISIBLE
        } else {
            subtitleView.visibility = View.GONE
        }

        layout.setOnClickListener {
            Toast.makeText(this, "Opening $title", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
