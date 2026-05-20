package com.example.app_food.Model

import java.io.Serializable

data class CategoryModel(
    var keyId: String = "",
    var Id: Int = 0,
    var ImagePath: String = "",
    var Name: String = ""
) : Serializable