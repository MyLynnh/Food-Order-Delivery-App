package com.example.app_food.Model

import java.io.Serializable

data class FoodModel(
    var Id: Int = 0,
    var Title: String = "",
    var Description: String = "",
    var Price: Double = 0.0,
    var ImagePath: String = "",
    var Star: Double = 0.0,
    var TimeValue: Int = 0,
    var CategoryId: Int = 0,
    var LocationId: Int = 0,
    var PriceId: Int = 0,
    var TimeId: Int = 0,
    var BestFood: Boolean = false,
    var numberInCart: Int = 0
) : Serializable