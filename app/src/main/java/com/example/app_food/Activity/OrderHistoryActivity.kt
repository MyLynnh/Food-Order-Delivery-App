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
                        val item = child.getValue(OrderModel::class.java)

                        if (item != null) {
                            item.OrderId = child.key ?: item.OrderId

                            val orderUserId =
                                child.child("userId").value?.toString()
                                    ?: child.child("UserId").value?.toString()
                                    ?: ""

                            val status =
                                child.child("Status").value?.toString()
                                    ?: child.child("status").value?.toString()
                                    ?: "Chờ duyệt"

                            item.UserId = orderUserId
                            item.Status = status

                            if (orderUserId == uid) {
                                orderList.add(item)
                            }
                        }
                    }

                    orderList.sortByDescending { it.CreatedAt }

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
}