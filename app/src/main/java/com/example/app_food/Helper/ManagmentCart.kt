package com.example.app_food.Helper

import com.example.app_food.Model.FoodModel

object ManagmentCart {

    // DANH SÁCH GIỎ HÀNG
    private val cartList = ArrayList<FoodModel>()

    // THÊM MÓN VÀO GIỎ
    fun insertFood(item: FoodModel) {

        val existing =
            cartList.find { it.Id == item.Id }

        if (existing != null) {

            existing.numberInCart +=
                item.numberInCart

        } else {

            cartList.add(item.copy())
        }
    }

    // LẤY DANH SÁCH GIỎ HÀNG
    fun getListCart(): ArrayList<FoodModel> {

        return cartList
    }

    // TĂNG SỐ LƯỢNG
    fun plusItem(position: Int) {

        cartList[position].numberInCart++
    }

    // GIẢM SỐ LƯỢNG
    fun minusItem(position: Int) {

        if (cartList[position].numberInCart > 1) {

            cartList[position].numberInCart--

        } else {

            cartList.removeAt(position)
        }
    }

    // TÍNH TỔNG TIỀN
    fun getTotalFee(): Double {

        var total = 0.0

        for (item in cartList) {

            total +=
                item.Price * item.numberInCart
        }

        return total
    }

    // TỔNG SỐ LƯỢNG MÓN
    fun getTotalQuantity(): Int {

        var total = 0

        for (item in cartList) {

            total += item.numberInCart
        }

        return total
    }

    // XÓA TOÀN BỘ GIỎ HÀNG
    fun clearCart() {

        cartList.clear()
    }
}