package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminCategoryAdapter
import com.example.app_food.Model.CategoryModel
import com.example.app_food.databinding.ActivityAdminCategoryBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminCategoryBinding
    private lateinit var adapter: AdminCategoryAdapter

    private val categoryList = ArrayList<CategoryModel>()
    private val database = FirebaseDatabase.getInstance().reference

    private val categoryNode = "Category"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        handleEvents()
        loadCategories()
    }

    private fun setupRecyclerView() {
        adapter = AdminCategoryAdapter(this, categoryList)

        binding.categoryView.layoutManager = LinearLayoutManager(this)
        binding.categoryView.adapter = adapter
    }

    private fun handleEvents() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.addCategoryBtn.setOnClickListener {
            startActivity(Intent(this, AddEditCategoryActivity::class.java))
        }
    }

    private fun loadCategories() {
        database.child(categoryNode)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    categoryList.clear()

                    for (child in snapshot.children) {
                        val category = child.getValue(CategoryModel::class.java)

                        if (category != null) {
                            category.keyId = child.key ?: ""
                            categoryList.add(category)
                        }
                    }

                    categoryList.sortBy { it.Id }

                    binding.categoryCountTxt.text = "${categoryList.size} danh mục"
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@AdminCategoryActivity,
                        "Không tải được danh mục",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}