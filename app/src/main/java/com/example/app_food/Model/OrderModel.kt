package com.example.app_food.Model

data class OrderModel(
    var OrderId: String = "",
    var CustomerName: String = "",
    var Phone: String = "",
    var Address: String = "",
    var PaymentMethod: String = "",
    var Total: Double = 0.0,
    var Status: String = "Đã đặt hàng",
    var CreatedAt: Long = 0L,
    var Items: ArrayList<FoodModel> = arrayListOf()
)