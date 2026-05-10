package com.shaalevikas.app

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class PledgeDialog(
    context: Context,
    private val need: NeedItem,
    private val onPledgeSuccess: () -> Unit
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_pledge)

        val tvNeedTitle  = findViewById<TextView>(R.id.tvNeedTitle)
        val tvGoal       = findViewById<TextView>(R.id.tvGoal)
        val etName       = findViewById<EditText>(R.id.etDonorName)
        val etAmount     = findViewById<EditText>(R.id.etPledgeAmount)
        val btnConfirm   = findViewById<Button>(R.id.btnConfirmPledge)
        val btnCancel    = findViewById<Button>(R.id.btnCancel)

        tvNeedTitle.text = need.title
        tvGoal.text      = "Goal: ₹${need.costEstimate.toInt()} | Collected: ₹${need.fundsCollected.toInt()}"

        btnCancel.setOnClickListener { dismiss() }

        btnConfirm.setOnClickListener {
            val name   = etName.text.toString().trim()
            val amount = etAmount.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Enter your name"
                return@setOnClickListener
            }
            if (amount.isEmpty()) {
                etAmount.error = "Enter pledge amount"
                return@setOnClickListener
            }

            val pledgeAmount = amount.toDoubleOrNull()
            if (pledgeAmount == null || pledgeAmount <= 0) {
                etAmount.error = "Enter a valid amount"
                return@setOnClickListener
            }

            btnConfirm.isEnabled = false
            savePledge(name, pledgeAmount)
        }
    }

    private fun savePledge(donorName: String, amount: Double) {
        val db = com.google.firebase.database.FirebaseDatabase.getInstance().reference

        // Save donor record
        val donorId = db.child("donors").push().key ?: return
        val donor = mapOf(
            "id"       to donorId,
            "name"     to donorName,
            "amount"   to amount,
            "needId"   to need.id,
            "needTitle" to need.title,
            "pledgedAt" to System.currentTimeMillis()
        )
        db.child("donors").child(donorId).setValue(donor)

        // Update funds collected on the need
        val newFunds = need.fundsCollected + amount
        val isNowComplete = newFunds >= need.costEstimate

        db.child("needs").child(need.id).child("fundsCollected").setValue(newFunds)
        db.child("needs").child(need.id).child("isCompleted").setValue(isNowComplete)
            .addOnSuccessListener {
                Toast.makeText(context, "Thank you $donorName! Pledge saved!", Toast.LENGTH_LONG).show()
                onPledgeSuccess()
                dismiss()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to save pledge", Toast.LENGTH_SHORT).show()
            }
    }
}