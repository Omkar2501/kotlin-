package com.example.laibhariuser

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class ReviewsActivity : AppCompatActivity() {

    private lateinit var etReviewText: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var btnChooseImage: Button
    private lateinit var ivPreview: ImageView
    private lateinit var btnSubmitReview: Button
    private lateinit var recyclerReviews: androidx.recyclerview.widget.RecyclerView

    private var selectedImageBase64: String? = null
    private val database = FirebaseDatabase.getInstance().getReference("reviews")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reviews)

        etReviewText = findViewById(R.id.etReviewText)
        ratingBar = findViewById(R.id.ratingBar)
        btnChooseImage = findViewById(R.id.btnChooseImage)
        ivPreview = findViewById(R.id.ivPreview)
        btnSubmitReview = findViewById(R.id.btnSubmitReview)
        recyclerReviews = findViewById(R.id.recyclerReviews)

        recyclerReviews.layoutManager = LinearLayoutManager(this)

        btnChooseImage.setOnClickListener { imagePicker.launch("image/*") }
        btnSubmitReview.setOnClickListener { saveReview() }

        loadReviews()
    }

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val inputStream = contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                ivPreview.setImageBitmap(bitmap)
                ivPreview.visibility = ImageView.VISIBLE
                selectedImageBase64 = bitmapToBase64(bitmap)
            }
        }

    private fun bitmapToBase64(bitmap: android.graphics.Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 50, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT)
    }

    private fun saveReview() {
        val reviewText = etReviewText.text.toString().trim()
        val rating = ratingBar.rating
        if (reviewText.isEmpty()) { Toast.makeText(this, "Enter review", Toast.LENGTH_SHORT).show(); return }

        val reviewId = database.push().key ?: return
        val review = ReviewModel(reviewId, "Demo User", reviewText, rating, selectedImageBase64)
        database.child(reviewId).setValue(review).addOnSuccessListener {
            Toast.makeText(this, "Review submitted", Toast.LENGTH_SHORT).show()
            etReviewText.text.clear()
            ratingBar.rating = 0f
            ivPreview.setImageBitmap(null)
            ivPreview.visibility = ImageView.GONE
            selectedImageBase64 = null
            loadReviews()
        }.addOnFailureListener { Toast.makeText(this, "Failed to submit", Toast.LENGTH_SHORT).show() }
    }

    private fun loadReviews() {
        database.get().addOnSuccessListener { snapshot ->
            val reviews = mutableListOf<ReviewModel>()
            for (child in snapshot.children) {
                child.getValue(ReviewModel::class.java)?.let { reviews.add(it) }
            }
            recyclerReviews.adapter = ReviewAdapter(reviews.reversed())
        }.addOnFailureListener { Toast.makeText(this, "Failed to load reviews", Toast.LENGTH_SHORT).show() }
    }
}
