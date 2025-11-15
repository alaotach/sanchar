package com.alaotach.sanchar.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.alaotach.sanchar.fragments.CallsFragment
import com.alaotach.sanchar.fragments.ChatsFragment
import com.alaotach.sanchar.fragments.CommunitiesFragment
import com.alaotach.sanchar.fragments.StatusFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 4 // Now 4 tabs: Chats, Updates, Communities, Calls

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ChatsFragment()
            1 -> StatusFragment() // Updates (renamed from Status)
            2 -> CommunitiesFragment() // New tab
            3 -> CallsFragment()
            else -> ChatsFragment()
        }
    }
}
