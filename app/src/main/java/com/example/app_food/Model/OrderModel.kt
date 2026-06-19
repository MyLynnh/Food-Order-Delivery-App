package com.example.app_food.Model

data class OrderModel(
    var OrderId: String = "",
    var UserId: String = "",
    var CustomerName: String = "",
    var Phone: String = "",
    var Address: String = "",
    var PaymentMethod: String = "",
    var Total: Double = 0.0,
    var Status: String = "Chờ duyệt",

    // Thời gian đặt hàng
    var CreatedAt: Long = 0L,

    // Thời gian cập nhật trạng thái gần nhất
    var UpdatedAt: Long = 0L,

    // Thời gian admin xác nhận đơn
    var ConfirmedAt: Long = 0L,

    // Thời gian bắt đầu giao hàng
    var ShippingAt: Long = 0L,

    // Thời gian hoàn thành đơn
    var CompletedAt: Long = 0L,

    // Thời gian hủy đơn
    var CancelledAt: Long = 0L,

    // Danh sách món ăn trong đơn
    var Items: ArrayList<FoodModel> = arrayListOf()
)