package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.OrderAdapter
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ActivityOrderHistoryBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var adapter: OrderAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference
    private val orderList = ArrayList<OrderModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = OrderAdapter(orderList, false)

        binding.orderView.layoutManager = LinearLayoutManager(this)
        binding.orderView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        loadMyOrders()
    }

    private fun loadMyOrders() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        database.child("Orders")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    orderList.clear()

                    for (child in snapshot.children) {
                        val order = buildOrderFromSnapshot(child)

                        if (order.UserId == uid) {
                            orderList.add(order)
                        }
                    }

                    orderList.sortByDescending {
                        if (it.CreatedAt > 0L) it.CreatedAt else it.UpdatedAt
                    }

                    binding.orderCountTxt.text =
                        "${orderList.size} đơn hàng của bạn"

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@OrderHistoryActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun buildOrderFromSnapshot(child: DataSnapshot): OrderModel {
        val item = child.getValue(OrderModel::class.java) ?: OrderModel()

        val orderId = getStringValue(child, "OrderId", "orderId")
            .ifEmpty { child.key ?: "" }

        val userId = getStringValue(child, "UserId", "userId")
        val customerName = getStringValue(child, "CustomerName", "customerName")
        val phone = getStringValue(child, "Phone", "phone")
        val address = getStringValue(child, "Address", "address")
        val paymentMethod = getStringValue(child, "PaymentMethod", "paymentMethod")
        val status = getStringValue(child, "Status", "status").ifEmpty { "Chờ duyệt" }

        val total = getDoubleValue(child, "Total", "total")

        val createdAt = getLongValue(child, "CreatedAt", "createdAt")
        val updatedAt = getLongValue(child, "UpdatedAt", "updatedAt")
        val confirmedAt = getLongValue(child, "ConfirmedAt", "confirmedAt")
        val shippingAt = getLongValue(child, "ShippingAt", "shippingAt")
        val completedAt = getLongValue(child, "CompletedAt", "completedAt")
        val cancelledAt = getLongValue(child, "CancelledAt", "cancelledAt")

        item.OrderId = orderId
        item.UserId = userId
        item.CustomerName = customerName
        item.Phone = phone
        item.Address = address
        item.PaymentMethod = paymentMethod
        item.Total = total
        item.Status = status
        item.CreatedAt = createdAt
        item.UpdatedAt = updatedAt
        item.ConfirmedAt = confirmedAt
        item.ShippingAt = shippingAt
        item.CompletedAt = completedAt
        item.CancelledAt = cancelledAt

        return item
    }

    private fun getStringValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): String {
        for (key in keys) {
            val value = snapshot.child(key).value?.toString()
            if (!value.isNullOrEmpty()) {
                return value
            }
        }

        return ""
    }

    private fun getLongValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): Long {
        for (key in keys) {
            val value = snapshot.child(key).value
            val longValue = value?.toString()?.toLongOrNull()

            if (longValue != null) {
                return longValue
            }
        }

        return 0L
    }

    private fun getDoubleValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): Double {
        for (key in keys) {
            val value = snapshot.child(key).value
            val doubleValue = value?.toString()?.toDoubleOrNull()

            if (doubleValue != null) {
                return doubleValue
            }
        }

        return 0.0
    }
}