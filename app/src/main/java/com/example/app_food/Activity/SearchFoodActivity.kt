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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SearchFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListFoodBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: FoodListAdapter

    private val allFoodList = ArrayList<FoodModel>()
    private val foodList = ArrayList<FoodModel>()

    private var keyword = ""
    private var locationId = 0
    private var priceId = 0
    private var timeId = 0
    private var title = "Kết quả tìm kiếm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        keyword = intent.getStringExtra("keyword") ?: ""
        locationId = intent.getIntExtra("locationId", 0)
        priceId = intent.getIntExtra("priceId", 0)
        timeId = intent.getIntExtra("timeId", 0)
        title = intent.getStringExtra("title") ?: "Kết quả tìm kiếm"

        binding.titleTxt.text = title

        adapter = FoodListAdapter(this, foodList) {
            updateCartCount()
        }

        binding.foodListView.layoutManager = GridLayoutManager(this, 2)
        binding.foodListView.adapter = adapter

        binding.searchEdt.setText(keyword)
        binding.searchEdt.setSelection(keyword.length)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.cartBtn.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.searchBtn.setOnClickListener {
            keyword = binding.searchEdt.text.toString().trim()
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
                    keyword = s.toString().trim()
                    filterFood()
                }

                override fun afterTextChanged(s: Editable?) {
                }
            }
        )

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
                            val item = child.getValue(FoodModel::class.java)

                            if (item != null) {
                                allFoodList.add(item)
                            }
                        }

                        filterFood()
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(
                            this@SearchFoodActivity,
                            error.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
    }

    private fun filterFood() {
        val key = keyword.trim().lowercase()

        foodList.clear()

        for (item in allFoodList) {
            val matchName =
                key.isEmpty() || item.Title.lowercase().contains(key)

            val matchLocation =
                locationId == 0 || item.LocationId == locationId

            val matchPrice =
                priceId == 0 || item.PriceId == priceId

            val matchTime =
                timeId == 0 || item.TimeId == timeId

            if (matchName && matchLocation && matchPrice && matchTime) {
                foodList.add(item)
            }
        }

        adapter.notifyDataSetChanged()

        if (foodList.isEmpty() && allFoodList.isNotEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy món phù hợp",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}