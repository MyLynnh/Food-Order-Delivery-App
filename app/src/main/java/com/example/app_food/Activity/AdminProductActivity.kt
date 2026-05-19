package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminFoodAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAdminProductBinding
import com.google.firebase.database.*

class AdminProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminProductBinding
    private lateinit var adapter: AdminFoodAdapter

    private val foodList = ArrayList<FoodModel>()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = AdminFoodAdapter(this, foodList)
        binding.productView.layoutManager = LinearLayoutManager(this)
        binding.productView.adapter = adapter

        binding.backBtn.setOnClickListener { finish() }

        binding.addProductBtn.setOnClickListener {
            startActivity(Intent(this, AddFoodActivity::class.java))
        }

        loadProducts()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {
        database.child("Foods").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                foodList.clear()

                for (child in snapshot.children) {
                    val item = child.getValue(FoodModel::class.java)
                    if (item != null) {
                        foodList.add(item)
                    }
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}