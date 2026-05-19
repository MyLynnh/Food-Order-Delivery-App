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
                        val item = child.getValue(OrderModel::class.java)

                        if (item != null) {
                            item.OrderId = child.key ?: item.OrderId

                            val firebaseStatus =
                                child.child("Status").value?.toString()
                                    ?: child.child("status").value?.toString()
                                    ?: "Chờ duyệt"

                            item.Status = firebaseStatus

                            allOrders.add(item)
                        }
                    }

                    allOrders.sortByDescending { it.CreatedAt }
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