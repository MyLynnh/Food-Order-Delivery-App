package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.OrderAdapter
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ActivityOrderHistoryBinding
import com.google.firebase.database.*

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var adapter: OrderAdapter

    private val orderList = ArrayList<OrderModel>()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = OrderAdapter(orderList)

        binding.orderView.layoutManager = LinearLayoutManager(this)
        binding.orderView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        loadOrders()
    }

    private fun loadOrders() {
        database.child("Orders")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    orderList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(OrderModel::class.java)
                        if (item != null) {
                            orderList.add(item)
                        }
                    }

                    orderList.reverse()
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