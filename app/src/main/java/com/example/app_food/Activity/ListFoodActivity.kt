package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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

    private val allFoodList = ArrayList<FoodModel>()
    private val foodList = ArrayList<FoodModel>()

    private var categoryId = 0
    private var categoryName = ""
    private var firstKeyword = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        categoryId = intent.getIntExtra("categoryId", 0)

        categoryName =
            intent.getStringExtra("categoryName")
                ?: "Danh sách món ăn"

        firstKeyword =
            intent.getStringExtra("keyword")
                ?: ""

        binding.titleTxt.text = categoryName

        adapter = FoodListAdapter(
            this,
            foodList
        ) {
            updateCartCount()
        }

        binding.foodListView.layoutManager =
            GridLayoutManager(this, 2)

        binding.foodListView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.cartBtn.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    CartActivity::class.java
                )
            )
        }

        binding.searchBtn.setOnClickListener {
            filterFood()
        }

        binding.searchEdt.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    filterFood()
                }

                override fun afterTextChanged(s: Editable?) {
                }
            }
        )

        if (firstKeyword.isNotEmpty()) {
            binding.searchEdt.setText(firstKeyword)
            binding.searchEdt.setSelection(firstKeyword.length)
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
            .addValueEventListener(
                object : ValueEventListener {

                    override fun onDataChange(snapshot: DataSnapshot) {

                        allFoodList.clear()

                        for (child in snapshot.children) {

                            val item =
                                child.getValue(
                                    FoodModel::class.java
                                )

                            if (item != null) {
                                allFoodList.add(item)
                            }
                        }

                        filterFood()
                    }

                    override fun onCancelled(error: DatabaseError) {

                        Toast.makeText(
                            this@ListFoodActivity,
                            error.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
    }

    private fun filterFood() {

        val keyword =
            binding.searchEdt.text
                .toString()
                .trim()
                .lowercase()

        foodList.clear()

        for (item in allFoodList) {

            val matchCategory =
                categoryId == 0 ||
                        item.CategoryId == categoryId

            val matchSearch =
                keyword.isEmpty() ||
                        item.Title.lowercase()
                            .contains(keyword)

            if (matchCategory && matchSearch) {
                foodList.add(item)
            }
        }

        adapter.notifyDataSetChanged()
    }
}