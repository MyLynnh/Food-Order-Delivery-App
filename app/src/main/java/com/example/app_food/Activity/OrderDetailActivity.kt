package com.example.app_food.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.OrderDetailFoodAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ActivityOrderDetailBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var adapter: OrderDetailFoodAdapter

    private val database = FirebaseDatabase.getInstance().reference
    private val orderItems = ArrayList<FoodModel>()

    private var orderId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getStringExtra("orderId") ?: ""

        setupRecyclerView()
        setupClick()
        loadOrderDetail()
    }

    private fun setupRecyclerView() {
        adapter = OrderDetailFoodAdapter(orderItems)

        binding.foodView.layoutManager = LinearLayoutManager(this)
        binding.foodView.adapter = adapter
    }

    private fun setupClick() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.feedbackBtn.setOnClickListener {
            Toast.makeText(
                this,
                "Chức năng đánh giá sản phẩm",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadOrderDetail() {
        if (orderId.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy mã đơn hàng", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        database.child("Orders")
            .child(orderId)
            .get()
            .addOnSuccessListener { snapshot ->

                val order = snapshot.getValue(OrderModel::class.java)

                if (order == null) {
                    Toast.makeText(
                        this,
                        "Không tìm thấy đơn hàng",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@addOnSuccessListener
                }

                showOrder(order)
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Không tải được chi tiết đơn hàng",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showOrder(order: OrderModel) {
        binding.orderIdTxt.text =
            if (order.OrderId.isNotEmpty()) {
                "Mã đơn: #${order.OrderId.takeLast(6).uppercase()}"
            } else {
                "Mã đơn: Chưa có"
            }

        binding.orderDateTxt.text = formatOrderDate(order.CreatedAt)

        binding.customerTxt.text =
            "Khách hàng: ${order.CustomerName.ifEmpty { "Chưa có tên" }}"

        binding.phoneTxt.text =
            "SĐT: ${order.Phone.ifEmpty { "Chưa cập nhật" }}"

        binding.addressTxt.text =
            "Địa chỉ: ${order.Address.ifEmpty { "Chưa cập nhật" }}"

        binding.paymentTxt.text =
            "Thanh toán: ${order.PaymentMethod.ifEmpty { "Chưa chọn" }}"

        binding.statusTxt.text =
            "Trạng thái: ${order.Status.ifEmpty { "Chờ duyệt" }}"

        binding.totalTxt.text =
            formatVND(order.Total)

        binding.feedbackBtn.visibility =
            if (order.Status == "Hoàn thành" || order.Status == "Đã nhận") {
                View.VISIBLE
            } else {
                View.GONE
            }

        orderItems.clear()
        orderItems.addAll(order.Items)
        adapter.notifyDataSetChanged()
    }

    private fun formatVND(price: Double): String {
        return NumberFormat.getNumberInstance(Locale("vi", "VN")).format(price) + "đ"
    }

    private fun formatOrderDate(time: Long): String {
        if (time <= 0L) {
            return "Đặt lúc: Chưa có thời gian"
        }

        val formatter = SimpleDateFormat(
            "HH:mm - dd/MM/yyyy",
            Locale("vi", "VN")
        )

        return "Đặt lúc: ${formatter.format(Date(time))}"
    }
}