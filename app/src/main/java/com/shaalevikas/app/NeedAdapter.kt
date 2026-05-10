package com.shaalevikas.app

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class NeedAdapter(
    private var needList: MutableList<NeedItem>,
    private val onPledgeClick: (NeedItem) -> Unit
) : RecyclerView.Adapter<NeedAdapter.NeedViewHolder>() {

    inner class NeedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgNeed       : ImageView   = itemView.findViewById(R.id.imgNeed)
        val tvTitle       : TextView    = itemView.findViewById(R.id.tvTitle)
        val tvDescription : TextView    = itemView.findViewById(R.id.tvDescription)
        val tvCost        : TextView    = itemView.findViewById(R.id.tvCost)
        val tvCollected   : TextView    = itemView.findViewById(R.id.tvCollected)
        val progressBar   : ProgressBar = itemView.findViewById(R.id.progressBar)
        val tvPercent     : TextView    = itemView.findViewById(R.id.tvPercent)
        val btnPledge     : Button      = itemView.findViewById(R.id.btnPledge)
        val btnBeforeAfter: Button      = itemView.findViewById(R.id.btnBeforeAfter)
        val btnDelete     : Button      = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_need_card, parent, false)
        return NeedViewHolder(view)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) {
        val item = needList[position]

        holder.tvTitle.text       = item.title
        holder.tvDescription.text = item.description
        holder.tvCost.text        = "Goal: ₹${item.costEstimate.toInt()}"
        holder.tvCollected.text   = "Collected: ₹${item.fundsCollected.toInt()}"

        // Calculate percentage
        val percent = if (item.costEstimate > 0)
            ((item.fundsCollected / item.costEstimate) * 100).toInt()
        else 0

        holder.progressBar.progress = percent
        holder.tvPercent.text = "$percent% funded"

// Show after image on card if available, otherwise before image
        val displayUrl = if (item.afterImageUrl.isNotEmpty()) item.afterImageUrl else item.imageUrl
        if (displayUrl.isNotEmpty()) {
            try {
                if (displayUrl.startsWith("http")) {
                    Glide.with(holder.itemView.context)
                        .load(displayUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(holder.imgNeed)
                } else {
                    val bytes  = android.util.Base64.decode(displayUrl, android.util.Base64.DEFAULT)
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    holder.imgNeed.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                holder.imgNeed.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        // Pledge button
        if (item.isCompleted || percent >= 100) {
            holder.btnPledge.text = "Goal Reached!"
            holder.btnPledge.isEnabled = false
            holder.btnPledge.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2E7D32"))
        } else {
            holder.btnPledge.text = "Pledge Support"
            holder.btnPledge.isEnabled = true
            holder.btnPledge.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#1565C0"))
            holder.btnPledge.setOnClickListener {
                onPledgeClick(item)
            }
            // Status badge
            val tvStatus = holder.itemView.findViewById<TextView>(R.id.tvStatus)
            when {
                item.isCompleted -> {
                    tvStatus.text = "✅ FUNDED"
                    tvStatus.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#2E7D32"))
                }
                percent >= 75 -> {
                    tvStatus.text = "🔥 ALMOST!"
                    tvStatus.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#E65100"))
                }
                else -> {
                    tvStatus.text = "OPEN"
                    tvStatus.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#1565C0"))
                }
            }
        }

        // Before/After button
        if (true) {
            holder.btnBeforeAfter.visibility = View.VISIBLE
            holder.btnBeforeAfter.setOnClickListener {
                val context = holder.itemView.context
                val input = android.widget.EditText(context)
                input.inputType = android.text.InputType.TYPE_CLASS_TEXT or
                        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                input.hint = "Enter admin password"

                androidx.appcompat.app.AlertDialog.Builder(context)
                    .setTitle("Admin Access Required")
                    .setMessage("Only admin can upload after photos")
                    .setView(input)
                    .setPositiveButton("Login") { _, _ ->
                        if (input.text.toString() == "admin123") {
                            val intent = Intent(context, BeforeAfterActivity::class.java)
                            intent.putExtra("needId", item.id)
                            intent.putExtra("needTitle", item.title)
                            intent.putExtra("beforeUrl", item.imageUrl)
                            intent.putExtra("afterUrl", item.afterImageUrl)
                            context.startActivity(intent)
                        } else {
                            android.widget.Toast.makeText(
                                context, "Wrong password!", android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    override fun getItemCount() = needList.size

    fun updateList(newList: MutableList<NeedItem>) {
        needList = newList
        notifyDataSetChanged()
    }
}