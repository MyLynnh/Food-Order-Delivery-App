package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.FavoriteAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityFavoriteBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class FavoriteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoriteBinding
    private lateinit var adapter: FavoriteAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference
    private val favoriteList = ArrayList<FoodModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = FavoriteAdapter(this, favoriteList)

        binding.favoriteView.layoutManager = LinearLayoutManager(this)
        binding.favoriteView.adapter = adapter

        binding.backBtn.setOnClickListener {
            finish()
        }

        loadFavorites()
    }

    private fun loadFavorites() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        database.child("Favorites")
            .child(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    favoriteList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(FoodModel::class.java)

                        if (item != null) {
                            favoriteList.add(item)
                        }
                    }

                    binding.countTxt.text =
                        "${favoriteList.size} sản phẩm yêu thích"

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@FavoriteActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}