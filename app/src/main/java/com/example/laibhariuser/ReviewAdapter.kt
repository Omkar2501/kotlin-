package com.example.laibhariuser

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReviewAdapter(private val reviews: List<ReviewModel>) :
    RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvReviewText: TextView = itemView.findViewById(R.id.tvReviewText)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBarDisplay)
        val ivReviewImage: ImageView = itemView.findViewById(R.id.ivReviewImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.tvUserName.text = review.userName ?: "Anonymous"
        holder.tvReviewText.text = review.reviewText
        holder.ratingBar.rating = review.rating

        if (!review.imageBase64.isNullOrEmpty()) {
            val imageBytes = Base64.decode(review.imageBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            holder.ivReviewImage.setImageBitmap(bitmap)
        } else {
            // Show placeholder image
            holder.ivReviewImage.setImageResource(R.drawable.placeholder_image)
        }
    }


    override fun getItemCount(): Int = reviews.size
}
