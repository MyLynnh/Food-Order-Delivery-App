package com.example.app_food.Activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.app_food.Adapter.FoodListAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAllFoodBinding
import com.google.firebase.database.*

class AllFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAllFoodBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: FoodListAdapter

    private val foodList = ArrayList<FoodModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAllFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        binding.backBtn.setOnClickListener {
            finish()
        }

        adapter = FoodListAdapter(this, foodList) {}

        binding.foodView.layoutManager =
            GridLayoutManager(this, 2)

        binding.foodView.adapter = adapter

        loadFood()
    }

    private fun loadFood() {

        database.child("Foods")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    foodList.clear()

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(FoodModel::class.java)

                        if (item != null) {
                            foodList.add(item)
                        }
                    }

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }
}