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
import com.alaotach.sanchar.adapters.CallsAdapter
import com.alaotach.sanchar.models.Call
import com.alaotach.sanchar.models.CallStatus
import com.alaotach.sanchar.models.CallType

class CallsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var callsAdapter: CallsAdapter
    private val callsList = mutableListOf<Call>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calls, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewCalls)
        emptyView = view.findViewById(R.id.textViewEmptyCalls)

        setupRecyclerView()
        loadCalls()
    }

    private fun setupRecyclerView() {
        callsAdapter = CallsAdapter(callsList) { call ->
            makeCall(call)
        }
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = callsAdapter
        }
    }

    private fun loadCalls() {
        // Sample data - Replace with actual data from database
        callsList.addAll(
            listOf(
                Call(
                    "1", "john_doe", "John Doe", null,
                    System.currentTimeMillis() - 3600000,
                    CallType.VIDEO, CallStatus.INCOMING, "12:34"
                ),
                Call(
                    "2", "jane_smith", "Jane Smith", null,
                    System.currentTimeMillis() - 7200000,
                    CallType.VOICE, CallStatus.OUTGOING, "5:23"
                ),
                Call(
                    "3", "mike_johnson", "Mike Johnson", null,
                    System.currentTimeMillis() - 86400000,
                    CallType.VOICE, CallStatus.MISSED, null
                ),
                Call(
                    "4", "sarah_williams", "Sarah Williams", null,
                    System.currentTimeMillis() - 172800000,
                    CallType.VIDEO, CallStatus.OUTGOING, "23:45"
                )
            )
        )
        callsAdapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (callsList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun makeCall(call: Call) {
        // TODO: Initiate call
    }
}
