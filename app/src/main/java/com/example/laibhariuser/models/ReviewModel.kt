package com.example.laibhariuser

data class ReviewModel(
    val reviewId: String? = null,
    val userName: String? = null,
    val reviewText: String? = null,
    val rating: Float = 0f,
    val imageBase64: String? = null
)
