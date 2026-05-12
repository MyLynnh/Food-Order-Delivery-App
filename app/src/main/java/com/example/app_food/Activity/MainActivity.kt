package com.example.app_food.Activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.BestFoodAdapter
import com.example.app_food.Adapter.CategoryAdapter
import com.example.app_food.Model.CategoryModel
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseReference

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var bestFoodAdapter: BestFoodAdapter

    private val categoryList = ArrayList<CategoryModel>()
    private val bestFoodList = ArrayList<FoodModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        setupRecyclerView()
        loadCategoryFromFirebase()
        loadBestFoodFromFirebase()
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryAdapter(this, categoryList)
        bestFoodAdapter = BestFoodAdapter(this, bestFoodList)

        binding.categoryView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.categoryView.setHasFixedSize(true)
        binding.categoryView.itemAnimator = null
        binding.BestFoodView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.categoryView.setHasFixedSize(true)
        binding.categoryView.itemAnimator = null
        binding.categoryView.adapter = categoryAdapter
        binding.BestFoodView.adapter = bestFoodAdapter
    }

    private fun loadCategoryFromFirebase() {
        database.child("Category")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    categoryList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(CategoryModel::class.java)
                        if (item != null) {
                            categoryList.add(item)
                        }
                    }

                    categoryAdapter.notifyDataSetChanged()

                    Log.d("FIREBASE_CATEGORY", "Tải được: ${categoryList.size}")

                    if (categoryList.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity,
                            "Firebase chưa có dữ liệu Category",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FIREBASE_CATEGORY", error.message)
                    Toast.makeText(
                        this@MainActivity,
                        "Lỗi tải Category: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun loadBestFoodFromFirebase() {
        database.child("Foods")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    bestFoodList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(FoodModel::class.java)

                        if (item != null && item.BestFood) {
                            bestFoodList.add(item)
                        }
                    }

                    bestFoodAdapter.notifyDataSetChanged()

                    Log.d("FIREBASE_BEST_FOOD", "Tải được: ${bestFoodList.size}")

                    if (bestFoodList.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity,
                            "Firebase chưa có món BestFood = true",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FIREBASE_BEST_FOOD", error.message)
                    Toast.makeText(
                        this@MainActivity,
                        "Lỗi tải Foods: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}