package com.example.app_food.Model

data class ReviewModel(
    var feedbackId: String = "",
    var orderId: String = "",
    var foodId: Int = 0,
    var foodName: String = "",
    var imagePath: String = "",
    var userId: String = "",
    var userName: String = "",
    var userEmail: String = "",
    var rating: Int = 0,
    var comment: String = "",
    var createdAt: Long = 0L
)