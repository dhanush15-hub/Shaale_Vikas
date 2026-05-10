package com.shaalevikas.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DonorAdapter(
    private var donorList: List<DonorItem>
) : RecyclerView.Adapter<DonorAdapter.DonorViewHolder>() {

    inner class DonorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRank      : TextView = itemView.findViewById(R.id.tvRank)
        val tvName      : TextView = itemView.findViewById(R.id.tvDonorName)
        val tvAmount    : TextView = itemView.findViewById(R.id.tvDonorAmount)
        val tvNeedTitle : TextView = itemView.findViewById(R.id.tvDonorNeedTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donor, parent, false)
        return DonorViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        val donor = donorList[position]
        val rank  = position + 1

        // Medal for top 3
        holder.tvRank.text = when (rank) {
            1 -> "🥇"
            2 -> "🥈"
            3 -> "🥉"
            else -> "#$rank"
        }

        holder.tvName.text      = donor.name
        holder.tvAmount.text    = "₹${donor.amount.toInt()}"
        holder.tvNeedTitle.text = "For: ${donor.needTitle}"
    }

    override fun getItemCount() = donorList.size

    fun updateList(newList: List<DonorItem>) {
        donorList = newList
        notifyDataSetChanged()
    }
}