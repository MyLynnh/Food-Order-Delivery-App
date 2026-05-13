package com.example.app_food.Helper

import com.example.app_food.Model.FoodModel

object ManagmentCart {

    private val cartList = ArrayList<FoodModel>()

    fun insertFood(item: FoodModel) {
        val existing = cartList.find { it.Id == item.Id }

        if (existing != null) {
            existing.numberInCart += item.numberInCart
        } else {
            cartList.add(item.copy())
        }
    }

    fun getListCart(): ArrayList<FoodModel> = cartList

    fun plusItem(position: Int) {
        cartList[position].numberInCart++
    }

    fun minusItem(position: Int) {
        if (cartList[position].numberInCart > 1) {
            cartList[position].numberInCart--
        } else {
            cartList.removeAt(position)
        }
    }

    fun getTotalFee(): Double {
        var total = 0.0
        for (item in cartList) {
            total += item.Price * item.numberInCart
        }
        return total
    }

    fun getTotalQuantity(): Int {
        var total = 0
        for (item in cartList) {
            total += item.numberInCart
        }
        return total
    }

    fun clearCart() {
        cartList.clear()
    }
}