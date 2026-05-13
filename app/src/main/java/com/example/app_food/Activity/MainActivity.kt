package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.BestFoodAdapter
import com.example.app_food.Adapter.CategoryAdapter
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.CategoryModel
import com.example.app_food.Model.FoodModel
import com.example.app_food.Model.LocationModel
import com.example.app_food.Model.PriceModel
import com.example.app_food.Model.TimeModel
import com.example.app_food.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseReference

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var bestFoodAdapter: BestFoodAdapter

    private val categoryList = ArrayList<CategoryModel>()
    private val bestFoodList = ArrayList<FoodModel>()
    private val allFoodList = ArrayList<FoodModel>()

    private val locationList = ArrayList<LocationModel>()
    private val priceList = ArrayList<PriceModel>()
    private val timeList = ArrayList<TimeModel>()

    private var selectedLocationId = 0
    private var selectedPriceId = 0
    private var selectedTimeId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().reference

        initRecyclerView()
        setListeners()

        loadCategoryFromFirebase()
        loadBestFoodFromFirebase()
        loadLocationFromFirebase()
        loadPriceFromFirebase()
        loadTimeFromFirebase()

        updateCartCount()
    }

    override fun onResume() {
        super.onResume()
        updateCartCount()
    }

    private fun setListeners() {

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

        binding.viewAllFood.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AllFoodActivity::class.java
                )
            )
        }

        binding.viewAllCategory.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AllFoodActivity::class.java
                )
            )
        }
    }

    private fun updateCartCount() {

        val count =
            ManagmentCart.getTotalQuantity()

        if (count > 0) {

            binding.cartCountTxt.visibility =
                View.VISIBLE

            binding.cartCountTxt.text =
                count.toString()

        } else {

            binding.cartCountTxt.visibility =
                View.GONE
        }
    }

    private fun initRecyclerView() {

        categoryAdapter =
            CategoryAdapter(
                this,
                categoryList
            ) { category ->

                val intent =
                    Intent(
                        this,
                        ListFoodActivity::class.java
                    )

                intent.putExtra(
                    "categoryId",
                    category.Id
                )

                intent.putExtra(
                    "categoryName",
                    category.Name
                )

                startActivity(intent)
            }

        binding.categoryView.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.categoryView.adapter =
            categoryAdapter

        bestFoodAdapter =
            BestFoodAdapter(
                this,
                bestFoodList
            ) {
                updateCartCount()
            }

        binding.BestFoodView.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.BestFoodView.adapter =
            bestFoodAdapter
    }

    private fun loadCategoryFromFirebase() {

        binding.progressBar.visibility =
            View.VISIBLE

        database.child("Category")
            .addValueEventListener(object :
                ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    categoryList.clear()

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(
                                CategoryModel::class.java
                            )

                        if (item != null) {
                            categoryList.add(item)
                        }
                    }

                    categoryAdapter.notifyDataSetChanged()

                    binding.progressBar.visibility =
                        View.GONE
                }

                override fun onCancelled(
                    error: DatabaseError
                ) {

                    binding.progressBar.visibility =
                        View.GONE

                    Toast.makeText(
                        this@MainActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadBestFoodFromFirebase() {

        database.child("Foods")
            .addValueEventListener(object :
                ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    bestFoodList.clear()
                    allFoodList.clear()

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(
                                FoodModel::class.java
                            )

                        if (item != null) {

                            allFoodList.add(item)

                            if (item.BestFood) {
                                bestFoodList.add(item)
                            }
                        }
                    }

                    bestFoodAdapter.notifyDataSetChanged()

                    Log.d(
                        "BESTFOOD",
                        bestFoodList.size.toString()
                    )
                }

                override fun onCancelled(
                    error: DatabaseError
                ) {

                    Toast.makeText(
                        this@MainActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadLocationFromFirebase() {

        database.child("Location")
            .addValueEventListener(object :
                ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    locationList.clear()

                    val spinnerList =
                        ArrayList<String>()

                    spinnerList.add("Tất cả")

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(
                                LocationModel::class.java
                            )

                        if (item != null) {

                            locationList.add(item)

                            spinnerList.add(item.loc)
                        }
                    }

                    val adapter =
                        ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_item,
                            spinnerList
                        )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.locationSp.adapter =
                        adapter

                    binding.locationSp.onItemSelectedListener =
                        object :
                            AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {

                                selectedLocationId =
                                    if (position == 0)
                                        0
                                    else
                                        locationList[position - 1].Id
                            }

                            override fun onNothingSelected(
                                parent: AdapterView<*>?
                            ) {
                            }
                        }
                }

                override fun onCancelled(
                    error: DatabaseError
                ) {
                }
            })
    }

    private fun loadPriceFromFirebase() {

        database.child("Price")
            .addValueEventListener(object :
                ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    priceList.clear()

                    val spinnerList =
                        ArrayList<String>()

                    spinnerList.add("Tất cả")

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(
                                PriceModel::class.java
                            )

                        if (item != null) {

                            priceList.add(item)

                            spinnerList.add(item.Value)
                        }
                    }

                    val adapter =
                        ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_item,
                            spinnerList
                        )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.priceSp.adapter =
                        adapter

                    binding.priceSp.onItemSelectedListener =
                        object :
                            AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {

                                selectedPriceId =
                                    if (position == 0)
                                        0
                                    else
                                        priceList[position - 1].Id
                            }

                            override fun onNothingSelected(
                                parent: AdapterView<*>?
                            ) {
                            }
                        }
                }

                override fun onCancelled(
                    error: DatabaseError
                ) {
                }
            })
    }

    private fun loadTimeFromFirebase() {

        database.child("Time")
            .addValueEventListener(object :
                ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    timeList.clear()

                    val spinnerList =
                        ArrayList<String>()

                    spinnerList.add("Tất cả")

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(
                                TimeModel::class.java
                            )

                        if (item != null) {

                            timeList.add(item)

                            spinnerList.add(item.Value)
                        }
                    }

                    val adapter =
                        ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_item,
                            spinnerList
                        )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.timeSp.adapter =
                        adapter

                    binding.timeSp.onItemSelectedListener =
                        object :
                            AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {

                                selectedTimeId =
                                    if (position == 0)
                                        0
                                    else
                                        timeList[position - 1].Id
                            }

                            override fun onNothingSelected(
                                parent: AdapterView<*>?
                            ) {
                            }
                        }
                }

                override fun onCancelled(
                    error: DatabaseError
                ) {
                }
            })
    }

    private fun filterFood() {

        val filteredList =
            ArrayList<FoodModel>()

        for (food in allFoodList) {

            val matchLocation =
                selectedLocationId == 0 ||
                        food.LocationId == selectedLocationId

            val matchPrice =
                selectedPriceId == 0 ||
                        food.PriceId == selectedPriceId

            val matchTime =
                selectedTimeId == 0 ||
                        food.TimeId == selectedTimeId

            if (
                matchLocation &&
                matchPrice &&
                matchTime
            ) {

                filteredList.add(food)
            }
        }

        bestFoodList.clear()
        bestFoodList.addAll(filteredList)

        bestFoodAdapter.notifyDataSetChanged()

        if (bestFoodList.isEmpty()) {

            Toast.makeText(
                this,
                "Không tìm thấy món phù hợp",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Tìm thấy ${bestFoodList.size} món",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}