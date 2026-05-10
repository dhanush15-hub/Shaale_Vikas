package com.shaalevikas.app

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class AdminActivity : AppCompatActivity() {

    private lateinit var etTitle      : EditText
    private lateinit var etDescription: EditText
    private lateinit var etCost       : EditText
    private lateinit var btnSave      : Button
    private lateinit var tvStatus     : TextView
    private lateinit var imgPreview   : ImageView

    private var selectedImageUri: Uri? = null
    private val database = FirebaseDatabase.getInstance().reference

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            imgPreview.setImageURI(it)
            imgPreview.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Admin Panel"

        etTitle       = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etCost        = findViewById(R.id.etCost)
        btnSave       = findViewById(R.id.btnSave)
        tvStatus      = findViewById(R.id.tvStatus)
        imgPreview    = findViewById(R.id.imgPreview)

        findViewById<Button>(R.id.btnPickPhoto).setOnClickListener {
            pickImage.launch("image/*")
        }

        btnSave.setOnClickListener {
            saveNeed()
        }
    }

    private fun saveNeed() {
        val title = etTitle.text.toString().trim()
        val desc  = etDescription.text.toString().trim()
        val cost  = etCost.text.toString().trim()

        if (title.isEmpty()) { etTitle.error = "Enter title"; return }
        if (desc.isEmpty())  { etDescription.error = "Enter description"; return }
        if (cost.isEmpty())  { etCost.error = "Enter cost"; return }

        btnSave.isEnabled   = false
        tvStatus.text       = "Saving..."
        tvStatus.visibility = View.VISIBLE

        // Convert image to Base64 if selected
        val base64Image = if (selectedImageUri != null) {
            try {
                val stream  = contentResolver.openInputStream(selectedImageUri!!)
                val bitmap  = android.graphics.BitmapFactory.decodeStream(stream)
                val outStream = java.io.ByteArrayOutputStream()
                bitmap.compress(
                    android.graphics.Bitmap.CompressFormat.JPEG, 40, outStream
                )
                android.util.Base64.encodeToString(
                    outStream.toByteArray(), android.util.Base64.DEFAULT
                )
            } catch (e: Exception) { "" }
        } else ""

        val id   = database.child("needs").push().key ?: return
        val need = NeedItem(
            id             = id,
            title          = title,
            description    = desc,
            costEstimate   = cost.toDouble(),
            fundsCollected = 0.0,
            imageUrl       = base64Image,
            afterImageUrl  = "",
            isCompleted    = false,
            createdAt      = System.currentTimeMillis()
        )

        database.child("needs").child(id).setValue(need)
            .addOnSuccessListener {
                tvStatus.text         = "✅ Need saved!"
                etTitle.text.clear()
                etDescription.text.clear()
                etCost.text.clear()
                selectedImageUri      = null
                imgPreview.visibility = View.GONE
                btnSave.isEnabled     = true
                Toast.makeText(this, "Need added!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                tvStatus.text     = "❌ Failed. Try again."
                btnSave.isEnabled = true
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}