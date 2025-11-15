package com.alaotach.sanchar.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alaotach.sanchar.R
import com.alaotach.sanchar.adapters.StatusAdapter
import com.alaotach.sanchar.models.Status
import com.alaotach.sanchar.models.StatusItem
import com.alaotach.sanchar.models.StatusType

class StatusFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var statusAdapter: StatusAdapter
    private val statusList = mutableListOf<Status>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_status, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewStatus)
        emptyView = view.findViewById(R.id.textViewEmptyStatus)

        setupRecyclerView()
        loadStatus()
    }

    private fun setupRecyclerView() {
        statusAdapter = StatusAdapter(statusList) { status ->
            openStatusViewer(status)
        }
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = statusAdapter
        }
    }

    private fun loadStatus() {
        // Sample data - Replace with actual data from database
        statusList.addAll(
            listOf(
                Status(
                    "1", "user_me", "My status", null,
                    System.currentTimeMillis(),
                    listOf()
                ),
                Status(
                    "2", "john_doe", "John Doe", null,
                    System.currentTimeMillis() - 3600000,
                    listOf(
                        StatusItem("1", StatusType.IMAGE, "", null, System.currentTimeMillis())
                    ),
                    viewedCount = 0
                ),
                Status(
                    "3", "jane_smith", "Jane Smith", null,
                    System.currentTimeMillis() - 7200000,
                    listOf(
                        StatusItem("2", StatusType.TEXT, "Having a great day!", "#25D366", System.currentTimeMillis())
                    ),
                    viewedCount = 1
                )
            )
        )
        statusAdapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (statusList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun openStatusViewer(status: Status) {
        // TODO: Open status viewer activity
    }
}
