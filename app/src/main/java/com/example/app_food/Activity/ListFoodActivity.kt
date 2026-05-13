package com.example.app_food.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.app_food.Adapter.FoodListAdapter
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityListFoodBinding
import com.google.firebase.database.*

class ListFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListFoodBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: FoodListAdapter

    private val foodList = ArrayList<FoodModel>()
    private var categoryId = 0
    private var categoryName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        categoryId = intent.getIntExtra("categoryId", 0)
        categoryName = intent.getStringExtra("categoryName") ?: ""

        binding.titleTxt.text = categoryName

        adapter = FoodListAdapter(this, foodList) {
            updateCartCount()
        }

        binding.foodListView.layoutManager = GridLayoutManager(this, 2)
        binding.foodListView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.cartBtn.setOnClickListener {
            startActivity(android.content.Intent(this, CartActivity::class.java))
        }

        updateCartCount()
        loadFood()
    }

    override fun onResume() {
        super.onResume()
        updateCartCount()
    }

    private fun updateCartCount() {
        val count = ManagmentCart.getTotalQuantity()

        if (count > 0) {
            binding.cartCountTxt.visibility = View.VISIBLE
            binding.cartCountTxt.text = count.toString()
        } else {
            binding.cartCountTxt.visibility = View.GONE
        }
    }

    private fun loadFood() {
        database.child("Foods")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    foodList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(FoodModel::class.java)

                        if (item != null && item.CategoryId == categoryId) {
                            foodList.add(item)
                        }
                    }

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ListFoodActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}