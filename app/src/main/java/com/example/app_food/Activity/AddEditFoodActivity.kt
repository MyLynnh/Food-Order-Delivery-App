package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityAddEditFoodBinding
import com.google.firebase.database.FirebaseDatabase

class AddEditFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditFoodBinding
    private var currentFood: FoodModel? = null
    private var isEditMode = false

    private val database = FirebaseDatabase.getInstance().reference
    private val foodNode = "Foods"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("food")) {
            currentFood = intent.getSerializableExtra("food") as? FoodModel
            isEditMode = true
            binding.titleActivityTxt.text = "Cập nhật món ăn"
            fillDataToFields()
        } else {
            isEditMode = false
            binding.titleActivityTxt.text = "Thêm món mới"
        }

        binding.backBtn.setOnClickListener { finish() }
        binding.saveBtn.setOnClickListener { processSaveProduct() }
    }

    private fun fillDataToFields() {
        currentFood?.let {
            binding.foodNameEdt.setText(it.Title)
            binding.foodPriceEdt.setText(it.Price.toString())
            binding.foodTimeEdt.setText(it.TimeId.toString())
            binding.foodImageEdt.setText(it.ImagePath)
            binding.foodCategoryEdt.setText(it.CategoryId.toString())
            binding.foodStarEdt.setText(it.Star.toString())
            binding.foodDescEdt.setText(it.Description)
        }
    }

    private fun processSaveProduct() {
        val title = binding.foodNameEdt.text.toString().trim()
        val priceStr = binding.foodPriceEdt.text.toString().trim()
        val timeStr = binding.foodTimeEdt.text.toString().trim()
        val imagePath = binding.foodImageEdt.text.toString().trim()
        val categoryIdStr = binding.foodCategoryEdt.text.toString().trim()
        val starStr = binding.foodStarEdt.text.toString().trim()
        val description = binding.foodDescEdt.text.toString().trim()

        if (title.isEmpty() || priceStr.isEmpty() || timeStr.isEmpty() || imagePath.isEmpty() || categoryIdStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ các trường có dấu (*)", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val time = timeStr.toIntOrNull() ?: 0
        val categoryId = categoryIdStr.toIntOrNull() ?: 0
        val star = starStr.toDoubleOrNull() ?: 5.0

        if (isEditMode && currentFood != null) {
            val key = if (!currentFood!!.keyId.isNullOrEmpty()) currentFood!!.keyId else currentFood!!.Id.toString()

            val updatedFood = FoodModel().apply {
                this.Id = currentFood!!.Id
                this.keyId = key
                this.Title = title
                this.Price = price
                this.TimeId = time
                this.ImagePath = imagePath
                this.CategoryId = categoryId
                this.Star = star
                this.Description = description
            }

            database.child(foodNode).child(key).setValue(updatedFood)
                .addOnSuccessListener {
                    Toast.makeText(this, "Cập nhật sản phẩm thành công", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi khi cập nhật sản phẩm", Toast.LENGTH_SHORT).show()
                }

        } else {
            val newRef = database.child(foodNode).push()
            val generatedKey = newRef.key ?: ""

            // ĐÃ SỬA: Thay đổi dấu '&' thành hàm 'and' chuẩn cấu trúc Kotlin
            val newId = (System.currentTimeMillis().toInt()) and 0xffff

            val newFood = FoodModel().apply {
                this.Id = newId
                this.keyId = generatedKey
                this.Title = title
                this.Price = price
                this.TimeId = time
                this.ImagePath = imagePath
                this.CategoryId = categoryId
                this.Star = star
                this.Description = description
            }

            newRef.setValue(newFood)
                .addOnSuccessListener {
                    Toast.makeText(this, "Thêm món ăn mới thành công", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi khi thêm món ăn mới", Toast.LENGTH_SHORT).show()
                }
        }
    }
}