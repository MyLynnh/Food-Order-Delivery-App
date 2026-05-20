package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.OrderDetailFoodAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityOrderDetailBinding
import java.text.NumberFormat
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private val foods = ArrayList<FoodModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra("orderId") ?: ""
        val customerName = intent.getStringExtra("customerName") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""
        val address = intent.getStringExtra("address") ?: ""
        val paymentMethod = intent.getStringExtra("paymentMethod") ?: ""
        val status = intent.getStringExtra("status") ?: "Chờ duyệt"
        val total = intent.getDoubleExtra("total", 0.0)

        @Suppress("UNCHECKED_CAST")
        val list = intent.getSerializableExtra("items") as? ArrayList<FoodModel>

        if (list != null) {
            foods.addAll(list)
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.orderIdTxt.text = "Mã đơn: #${orderId.takeLast(6)}"
        binding.customerTxt.text = "Khách hàng: $customerName"
        binding.phoneTxt.text = "SĐT: $phone"
        binding.addressTxt.text = "Địa chỉ: $address"
        binding.paymentTxt.text = "Thanh toán: $paymentMethod"
        binding.statusTxt.text = "Trạng thái: $status"
        binding.totalTxt.text = formatVND(total)

        binding.foodView.layoutManager = LinearLayoutManager(this)
        binding.foodView.adapter = OrderDetailFoodAdapter(foods)

        binding.feedbackBtn.visibility =
            if (status == "Hoàn thành" || status == "Đã nhận") {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.feedbackBtn.setOnClickListener {
            val intent = Intent(this, FeedbackActivity::class.java)
            intent.putExtra("orderId", orderId)
            intent.putExtra("items", foods)
            startActivity(intent)
        }
    }

    private fun formatVND(price: Double): String {
        return NumberFormat
            .getNumberInstance(Locale("vi", "VN"))
            .format(price) + "đ"
    }
}