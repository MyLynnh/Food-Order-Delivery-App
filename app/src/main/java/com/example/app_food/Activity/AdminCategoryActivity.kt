package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminCategoryAdapter
import com.example.app_food.Model.CategoryModel
import com.example.app_food.databinding.ActivityAdminCategoryBinding
import com.google.firebase.database.*

class AdminCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminCategoryBinding
    private lateinit var adapter: AdminCategoryAdapter

    private val categoryList = ArrayList<CategoryModel>()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = AdminCategoryAdapter(this, categoryList)

        binding.categoryView.layoutManager = LinearLayoutManager(this)
        binding.categoryView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.addCategoryBtn.setOnClickListener {
            Toast.makeText(this, "Chức năng thêm danh mục đang phát triển", Toast.LENGTH_SHORT).show()
        }

        loadCategory()
    }

    private fun loadCategory() {
        database.child("Category")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    categoryList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(CategoryModel::class.java)
                        if (item != null) categoryList.add(item)
                    }

                    binding.categoryCountTxt.text = "${categoryList.size} danh mục"
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@AdminCategoryActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            })
    }
}