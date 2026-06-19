package com.example.app_food.Activity

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.OrderAdapter
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ActivityAdminOrderBinding
import com.google.firebase.database.*

class AdminOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrderBinding
    private lateinit var adapter: OrderAdapter

    private val allOrders = ArrayList<OrderModel>()
    private val orderList = ArrayList<OrderModel>()
    private val database = FirebaseDatabase.getInstance().reference

    private var currentStatus = "Tất cả"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = OrderAdapter(orderList, true)

        binding.orderView.layoutManager = LinearLayoutManager(this)
        binding.orderView.adapter = adapter

        setupClicks()
        chooseTab("Tất cả", binding.allBtn)
        loadOrders()
    }

    private fun setupClicks() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.allBtn.setOnClickListener {
            chooseTab("Tất cả", binding.allBtn)
        }

        binding.pendingBtn.setOnClickListener {
            chooseTab("Chờ duyệt", binding.pendingBtn)
        }

        binding.confirmBtn.setOnClickListener {
            chooseTab("Đã xác nhận", binding.confirmBtn)
        }

        binding.shippingBtn.setOnClickListener {
            chooseTab("Đang giao", binding.shippingBtn)
        }

        binding.receivedBtn.setOnClickListener {
            chooseTab("Hoàn thành", binding.receivedBtn)
        }

        binding.cancelBtn.setOnClickListener {
            chooseTab("Đã hủy", binding.cancelBtn)
        }
    }

    private fun loadOrders() {
        database.child("Orders")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    allOrders.clear()

                    for (child in snapshot.children) {
                        val order = buildOrderFromSnapshot(child)

                        if (order.OrderId.isNotEmpty()) {
                            allOrders.add(order)
                        }
                    }

                    allOrders.sortByDescending {
                        if (it.CreatedAt > 0L) it.CreatedAt else it.UpdatedAt
                    }

                    filterOrders()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@AdminOrderActivity,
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

    private fun chooseTab(status: String, selectedBtn: TextView) {
        currentStatus = status
        resetTabColor()

        selectedBtn.setBackgroundColor(Color.parseColor("#3F7DFF"))
        selectedBtn.setTextColor(Color.WHITE)

        filterOrders()
    }

    private fun resetTabColor() {
        val tabs = listOf(
            binding.allBtn,
            binding.pendingBtn,
            binding.confirmBtn,
            binding.shippingBtn,
            binding.receivedBtn,
            binding.cancelBtn
        )

        for (tab in tabs) {
            tab.setBackgroundColor(Color.WHITE)
            tab.setTextColor(Color.parseColor("#555555"))
        }
    }

    private fun filterOrders() {
        orderList.clear()

        for (order in allOrders) {
            if (currentStatus == "Tất cả" || order.Status == currentStatus) {
                orderList.add(order)
            }
        }

        binding.orderCountTxt.text = "${orderList.size} đơn hàng"
        adapter.notifyDataSetChanged()
    }
}