package com.shaalevikas.app

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView      : RecyclerView
    private lateinit var adapter           : NeedAdapter
    private lateinit var loadingSpinner    : ProgressBar
    private lateinit var tvEmpty: View
    private lateinit var tvOverallStatus   : TextView
    private lateinit var overallProgressBar: ProgressBar
    private lateinit var fab               : FloatingActionButton

    private val needList = mutableListOf<NeedItem>()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        recyclerView       = findViewById(R.id.recyclerView)
        loadingSpinner     = findViewById(R.id.loadingSpinner)
        tvEmpty            = findViewById(R.id.tvEmpty)
        tvOverallStatus    = findViewById(R.id.tvOverallStatus)
        overallProgressBar = findViewById(R.id.overallProgressBar)
        fab                = findViewById(R.id.fab)

        adapter = NeedAdapter(needList) { item ->
            val dialog = PledgeDialog(this, item) { }
            dialog.window?.setLayout(
                (resources.displayMetrics.widthPixels * 0.9).toInt(),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.show()
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fab.setOnClickListener {
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            builder.setTitle("Admin Access")
            builder.setMessage("Enter admin password:")

            val input = android.widget.EditText(this)
            input.inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            input.hint = "Password"
            builder.setView(input)

            builder.setPositiveButton("Login") { _, _ ->
                if (input.text.toString() == "admin123") {
                    startActivity(Intent(this, AdminActivity::class.java))
                } else {
                    android.widget.Toast.makeText(
                        this, "Wrong password!", android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
            builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            builder.show()
        }

        findViewById<android.widget.Button>(R.id.btnHallOfFame).setOnClickListener {
            startActivity(Intent(this, HallOfFameActivity::class.java))
        }
        loadNeeds()
    }

    private fun loadNeeds() {
        loadingSpinner.visibility = View.VISIBLE

        database.child("needs").addValueEventListener(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    loadingSpinner.visibility = View.GONE
                    needList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(NeedItem::class.java)
                        if (item != null) needList.add(item)
                    }

                    needList.sortByDescending { it.createdAt }
                    adapter.updateList(needList)

                    if (needList.isEmpty()) {
                        tvEmpty.visibility      = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvEmpty.visibility      = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }

                    updateOverallProgress()
                }

                override fun onCancelled(error: DatabaseError) {
                    loadingSpinner.visibility = View.GONE
                }
            }
        )
    }

    private fun updateOverallProgress() {
        val total  = needList.size
        val funded = needList.count { it.isCompleted }
        val pct    = if (total > 0) (funded * 100) / total else 0

        overallProgressBar.progress = pct
        tvOverallStatus.text = when {
            total == 0 -> "No needs listed yet"
            pct == 100 -> "All $total needs funded!"
            else       -> "$funded of $total needs funded - Keep going!"
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_hall_of_fame -> {
                startActivity(Intent(this, HallOfFameActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}