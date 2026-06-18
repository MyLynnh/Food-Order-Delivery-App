package com.example.app_food.Model

data class AdminUserModel(
    var keyId: String = "",
    var uid: String = "",
    var username: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var address: String = "",
    var avatarUri: String = "",
    var role: String = "user",
    var id_role: Int = 0,
    var status: String = "active",
    var createdAt: Long = 0L
)