package com.shaalevikas.app

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class HallOfFameActivity : AppCompatActivity() {

    private lateinit var recyclerView   : RecyclerView
    private lateinit var adapter        : DonorAdapter
    private lateinit var loadingSpinner : ProgressBar
    private lateinit var tvEmpty        : TextView
    private lateinit var tvTotal        : TextView

    private val donorList = mutableListOf<DonorItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hall_of_fame)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Admin Panel"

        recyclerView   = findViewById(R.id.donorRecyclerView)
        loadingSpinner = findViewById(R.id.donorLoadingSpinner)
        tvEmpty        = findViewById(R.id.tvDonorEmpty)
        tvTotal        = findViewById(R.id.tvTotalRaised)

        adapter = DonorAdapter(donorList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadDonors()
    }

    private fun loadDonors() {
        loadingSpinner.visibility = View.VISIBLE

        FirebaseDatabase.getInstance().reference
            .child("donors")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    loadingSpinner.visibility = View.GONE
                    donorList.clear()

                    for (child in snapshot.children) {
                        val map = child.value as? Map<*, *> ?: continue
                        val donor = DonorItem(
                            id        = map["id"]?.toString() ?: "",
                            name      = map["name"]?.toString() ?: "",
                            amount    = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                            needId    = map["needId"]?.toString() ?: "",
                            needTitle = map["needTitle"]?.toString() ?: "",
                            pledgedAt = (map["pledgedAt"] as? Number)?.toLong() ?: 0L
                        )
                        donorList.add(donor)
                    }

                    // Sort by amount descending
                    donorList.sortByDescending { it.amount }
                    adapter.updateList(donorList)

                    val total = donorList.sumOf { it.amount }
                    tvTotal.text = "Total Raised: ₹${total.toInt()}"

                    if (donorList.isEmpty()) {
                        tvEmpty.visibility      = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvEmpty.visibility      = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    loadingSpinner.visibility = View.GONE
                }
            })
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}