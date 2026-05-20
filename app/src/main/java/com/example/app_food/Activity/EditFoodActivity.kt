package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAddFoodBinding
import com.google.firebase.database.FirebaseDatabase

class EditFoodActivity : AppCompatActivity() {

    private lateinit var binding:
            ActivityAddFoodBinding

    private val database =
        FirebaseDatabase.getInstance().reference

    private var food: FoodModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityAddFoodBinding.inflate(layoutInflater)

        setContentView(binding.root)

        food =
            intent.getSerializableExtra("food")
                    as? FoodModel

        if (food == null) {

            finish()
            return
        }

        showData()

        binding.saveBtn.text =
            "Cập nhật sản phẩm"

        binding.saveBtn.setOnClickListener {

            updateFood()
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun showData() {

        val item = food ?: return

        binding.titleEdt.setText(item.Title)
        binding.descEdt.setText(item.Description)
        binding.priceEdt.setText(item.Price.toString())
        binding.imageEdt.setText(item.ImagePath)
        binding.timeValueEdt.setText(
            item.TimeValue.toString()
        )
    }

    private fun updateFood() {

        val old = food ?: return

        val newFood = FoodModel(
            keyId = old.keyId,
            Id = old.Id,
            Title = binding.titleEdt.text
                .toString(),

            Description = binding.descEdt.text
                .toString(),

            Price = binding.priceEdt.text
                .toString()
                .toDouble(),

            ImagePath = binding.imageEdt.text
                .toString(),

            TimeValue = binding.timeValueEdt.text
                .toString()
                .toInt(),

            Star = old.Star,
            CategoryId = old.CategoryId,
            LocationId = old.LocationId,
            PriceId = old.PriceId,
            TimeId = old.TimeId,
            BestFood = old.BestFood
        )

        database.child("Foods")
            .child(old.keyId)
            .setValue(newFood)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Đã cập nhật sản phẩm",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
    }
}