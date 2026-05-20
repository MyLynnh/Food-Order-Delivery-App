package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.FeedbackAdapter
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityFeedbackBinding

class FeedbackActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFeedbackBinding
    private lateinit var adapter: FeedbackAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFeedbackBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra("orderId") ?: ""

        val items =
            intent.getSerializableExtra("items") as? ArrayList<FoodModel>
                ?: arrayListOf()

        binding.backBtn.setOnClickListener {
            finish()
        }

        adapter = FeedbackAdapter(this, orderId, items)

        binding.feedbackView.layoutManager = LinearLayoutManager(this)
        binding.feedbackView.adapter = adapter

        if (items.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm để đánh giá", Toast.LENGTH_SHORT).show()
        }
    }
}