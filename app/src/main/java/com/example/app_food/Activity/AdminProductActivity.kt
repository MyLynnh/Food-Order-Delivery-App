package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminFoodAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAdminProductBinding
import com.google.firebase.database.*

class AdminProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminProductBinding
    private lateinit var adapter: AdminFoodAdapter

    private val productList = ArrayList<FoodModel>()
    private val fullList = ArrayList<FoodModel>()

    private val database =
        FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityAdminProductBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupRecycler()

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.addProductBtn.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    AddFoodActivity::class.java
                )
            )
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
                    filterProduct(s.toString())
                }

                override fun afterTextChanged(s: Editable?) {
                }
            }
        )

        loadProducts()
    }

    private fun setupRecycler() {

        adapter =
            AdminFoodAdapter(this, productList)

        binding.productView.layoutManager =
            LinearLayoutManager(this)

        binding.productView.adapter = adapter
    }

    private fun loadProducts() {

        database.child("Foods")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    productList.clear()
                    fullList.clear()

                    for (child in snapshot.children) {

                        val item =
                            child.getValue(FoodModel::class.java)

                        if (item != null) {

                            item.keyId =
                                child.key ?: ""

                            fullList.add(item)
                        }
                    }

                    fullList.reverse()

                    productList.addAll(fullList)

                    binding.totalProductTxt.text =
                        "${productList.size} sản phẩm"

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    private fun filterProduct(keyword: String) {

        productList.clear()

        if (keyword.isEmpty()) {

            productList.addAll(fullList)

        } else {

            for (item in fullList) {

                if (
                    item.Title.lowercase()
                        .contains(
                            keyword.lowercase()
                        )
                ) {

                    productList.add(item)
                }
            }
        }

        binding.totalProductTxt.text =
            "${productList.size} sản phẩm"

        adapter.notifyDataSetChanged()
    }
}