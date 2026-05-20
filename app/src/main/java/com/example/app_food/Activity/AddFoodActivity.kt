package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAddFoodBinding
import com.google.firebase.database.FirebaseDatabase

class AddFoodActivity : AppCompatActivity() {

    private lateinit var binding:
            ActivityAddFoodBinding

    private val database =
        FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityAddFoodBinding.inflate(layoutInflater)

        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.saveBtn.setOnClickListener {
            saveFood()
        }
    }

    private fun saveFood() {

        val title =
            binding.titleEdt.text.toString().trim()

        val description =
            binding.descEdt.text.toString().trim()

        val image =
            binding.imageEdt.text.toString().trim()

        val price =
            binding.priceEdt.text.toString()
                .toDoubleOrNull()

        val time =
            binding.timeValueEdt.text.toString()
                .toIntOrNull()

        if (
            title.isEmpty() ||
            description.isEmpty() ||
            image.isEmpty() ||
            price == null ||
            time == null
        ) {

            Toast.makeText(
                this,
                "Nhập đầy đủ thông tin",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val key =
            database.child("Foods").push().key
                ?: return

        val food = FoodModel(
            keyId = key,
            Id = (0..999999).random(),
            Title = title,
            Description = description,
            Price = price,
            ImagePath = image,
            TimeValue = time,
            Star = 5.0,
            CategoryId = 0,
            LocationId = 0,
            PriceId = 0,
            TimeId = 0,
            BestFood = false
        )

        database.child("Foods")
            .child(key)
            .setValue(food)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Đã thêm sản phẩm",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
    }
}