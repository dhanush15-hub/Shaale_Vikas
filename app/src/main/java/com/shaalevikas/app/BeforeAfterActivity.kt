package com.shaalevikas.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage

class BeforeAfterActivity : AppCompatActivity() {

    private lateinit var imgBefore     : ImageView
    private lateinit var imgAfter      : ImageView
    private lateinit var btnUploadAfter: Button
    private lateinit var tvStatus      : TextView
    private lateinit var tvNeedTitle   : TextView

    private var needId       = ""
    private var needTitle    = ""
    private var beforeUrl    = ""
    private var afterUrl     = ""
    private var selectedUri  : Uri? = null

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedUri = it
            imgAfter.setImageURI(it)
            btnUploadAfter.text = "Upload Selected Photo"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_before_after)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Admin Panel"

        imgBefore      = findViewById(R.id.imgBefore)
        imgAfter       = findViewById(R.id.imgAfter)
        btnUploadAfter = findViewById(R.id.btnUploadAfter)
        tvStatus       = findViewById(R.id.tvUploadStatus)
        tvNeedTitle    = findViewById(R.id.tvBeforeAfterTitle)

        // Get data passed from previous screen
        needId     = intent.getStringExtra("needId") ?: ""
        needTitle  = intent.getStringExtra("needTitle") ?: ""
        beforeUrl  = intent.getStringExtra("beforeUrl") ?: ""
        afterUrl   = intent.getStringExtra("afterUrl") ?: ""

        tvNeedTitle.text = needTitle

        // Load before image
        if (beforeUrl.isNotEmpty()) {
            try {
                if (beforeUrl.startsWith("http")) {
                    com.bumptech.glide.Glide.with(this).load(beforeUrl).into(imgBefore)
                } else {
                    val bytes  = android.util.Base64.decode(beforeUrl, android.util.Base64.DEFAULT)
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    imgBefore.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                imgBefore.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        // Load after image if already uploaded
        // Load after image if already uploaded
        if (afterUrl.isNotEmpty()) {
            try {
                val bytes  = android.util.Base64.decode(afterUrl, android.util.Base64.DEFAULT)
                val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                imgAfter.setImageBitmap(bitmap)
            } catch (e: Exception) {
                // fallback for URL type
                com.bumptech.glide.Glide.with(this).load(afterUrl).into(imgAfter)
            }
            btnUploadAfter.text = "Replace After Photo"
        }

        // Pick photo button
        findViewById<Button>(R.id.btnPickAfter).setOnClickListener {
            pickImage.launch("image/*")
        }

        // Upload button
        btnUploadAfter.setOnClickListener {
            val uri = selectedUri
            if (uri == null) {
                Toast.makeText(this, "Please pick a photo first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            uploadAfterPhoto(uri)
        }
    }

    private fun uploadAfterPhoto(uri: Uri) {
        tvStatus.text       = "Saving..."
        tvStatus.visibility = View.VISIBLE
        btnUploadAfter.isEnabled = false

        // Convert to Base64 instead of Firebase Storage
        try {
            val stream     = contentResolver.openInputStream(uri)
            val bitmap     = android.graphics.BitmapFactory.decodeStream(stream)
            val outStream  = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 40, outStream)
            val base64 = android.util.Base64.encodeToString(
                outStream.toByteArray(), android.util.Base64.DEFAULT
            )

            // Save to Firebase Realtime Database
            com.google.firebase.database.FirebaseDatabase.getInstance().reference
                .child("needs").child(needId)
                .child("afterImageUrl").setValue(base64)
                .addOnSuccessListener {
                    tvStatus.text = "✅ After photo saved!"
                    btnUploadAfter.isEnabled = true
                    // Show the image
                    imgAfter.setImageBitmap(bitmap)
                    android.widget.Toast.makeText(
                        this, "Impact photo saved!", android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    tvStatus.text = "❌ Failed. Try again."
                    btnUploadAfter.isEnabled = true
                }
        } catch (e: Exception) {
            tvStatus.text = "❌ Error: ${e.message}"
            btnUploadAfter.isEnabled = true
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}