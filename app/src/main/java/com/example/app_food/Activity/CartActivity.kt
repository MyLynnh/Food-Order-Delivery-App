package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.CartAdapter
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.databinding.ActivityCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter

    private val delivery = 15000.0
    private var tax = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initCart()
        calculateCart()

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.button2.setOnClickListener {
            Toast.makeText(this, "Đã áp dụng mã giảm giá", Toast.LENGTH_SHORT).show()
        }

        binding.button3.setOnClickListener {
            if (ManagmentCart.getListCart().isEmpty()) {
                Toast.makeText(this, "Giỏ hàng đang trống", Toast.LENGTH_SHORT).show()
            } else {
                ManagmentCart.clearCart()
                adapter.notifyDataSetChanged()
                calculateCart()

                Toast.makeText(this, "Đặt hàng thành công", Toast.LENGTH_LONG).show()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }

    private fun initCart() {
        adapter = CartAdapter(
            this,
            ManagmentCart.getListCart()
        ) {
            calculateCart()
        }

        binding.cardView.layoutManager = LinearLayoutManager(this)
        binding.cardView.adapter = adapter
    }

    private fun calculateCart() {
        val subtotal = ManagmentCart.getTotalFee()
        tax = subtotal * 0.02
        val total = if (subtotal > 0) subtotal + tax + delivery else 0.0

        binding.textView11.text = formatVND(subtotal)
        binding.textView12.text = if (subtotal > 0) formatVND(delivery) else formatVND(0.0)
        binding.textView13.text = formatVND(tax)
        binding.textView15.text = formatVND(total)
    }
}