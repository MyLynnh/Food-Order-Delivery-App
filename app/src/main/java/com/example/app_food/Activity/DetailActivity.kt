package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ActivityDetailBinding
import java.text.NumberFormat
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var food: FoodModel? = null
    private var quantity = 1
    private var totalPrice = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        food = intent.getSerializableExtra("food") as? FoodModel

        showFoodDetail()
        setButtons()
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }

    private fun showFoodDetail() {
        food?.let { item ->
            binding.titleTxt.text = item.Title
            binding.priceTxt.text = formatVND(item.Price)
            binding.descriptionTxt.text = item.Description
            binding.timeTxt.text = "${item.TimeValue} phút"
            binding.rateTxt.text = "${item.Star} đánh giá"
            binding.ratingBar.rating = item.Star.toFloat()

            quantity = 1
            binding.numTxt.text = quantity.toString()

            totalPrice = item.Price * quantity
            binding.totalTxt.text = formatVND(totalPrice)

            val imageId = resources.getIdentifier(item.ImagePath, "drawable", packageName)
            if (imageId != 0) {
                binding.imageView.setImageResource(imageId)
            } else {
                binding.imageView.setImageResource(R.drawable.logo)
            }
        }
    }

    private fun setButtons() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.plusBtn.setOnClickListener {
            quantity++
            updateTotal()
        }

        binding.minusBtn.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateTotal()
            }
        }

        binding.addBtn.setOnClickListener {
            food?.let { item ->
                item.numberInCart = quantity
                ManagmentCart.insertFood(item)

                Toast.makeText(
                    this,
                    "Đã thêm $quantity món vào giỏ hàng",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this, CartActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun updateTotal() {
        food?.let { item ->
            binding.numTxt.text = quantity.toString()
            totalPrice = item.Price * quantity
            binding.totalTxt.text = formatVND(totalPrice)
        }
    }
}