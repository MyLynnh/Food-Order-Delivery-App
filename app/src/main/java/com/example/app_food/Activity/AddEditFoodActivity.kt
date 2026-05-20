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
            binding.foodTimeValueEdt.setText(it.TimeValue.toString())
            binding.foodImageEdt.setText(it.ImagePath)

            binding.foodCategoryEdt.setText(it.CategoryId.toString())
            binding.foodLocationEdt.setText(it.LocationId.toString())
            binding.foodPriceIdEdt.setText(it.PriceId.toString())
            binding.foodTimeIdEdt.setText(it.TimeId.toString())

            binding.foodStarEdt.setText(it.Star.toString())
            binding.bestFoodSwitch.isChecked = it.BestFood
            binding.foodDescEdt.setText(it.Description)
        }
    }

    private fun processSaveProduct() {
        val title = binding.foodNameEdt.text.toString().trim()
        val priceStr = binding.foodPriceEdt.text.toString().trim()
        val timeValueStr = binding.foodTimeValueEdt.text.toString().trim()
        val imagePath = binding.foodImageEdt.text.toString().trim()

        val categoryIdStr = binding.foodCategoryEdt.text.toString().trim()
        val locationIdStr = binding.foodLocationEdt.text.toString().trim()
        val priceIdStr = binding.foodPriceIdEdt.text.toString().trim()
        val timeIdStr = binding.foodTimeIdEdt.text.toString().trim()

        val starStr = binding.foodStarEdt.text.toString().trim()
        val description = binding.foodDescEdt.text.toString().trim()
        val isBestFood = binding.bestFoodSwitch.isChecked

        // Kiểm tra các trường bắt buộc
        if (title.isEmpty() || priceStr.isEmpty() || timeValueStr.isEmpty() ||
            imagePath.isEmpty() || categoryIdStr.isEmpty() || locationIdStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ các trường bắt buộc (*)", Toast.LENGTH_SHORT).show()
            return
        }

        // Ép kiểu dữ liệu an toàn
        val price = priceStr.toDoubleOrNull() ?: 0.0
        val timeValue = timeValueStr.toIntOrNull() ?: 15
        val categoryId = categoryIdStr.toIntOrNull() ?: 0
        val locationId = locationIdStr.toIntOrNull() ?: 0
        val priceId = priceIdStr.toIntOrNull() ?: 0
        val timeId = timeIdStr.toIntOrNull() ?: 0
        val star = starStr.toDoubleOrNull() ?: 5.0

        if (isEditMode && currentFood != null) {
            val key = if (!currentFood!!.keyId.isNullOrEmpty()) currentFood!!.keyId else currentFood!!.Id.toString()

            val updatedFood = FoodModel(
                keyId = key,
                Id = currentFood!!.Id,
                Title = title,
                Price = price,
                TimeValue = timeValue,
                ImagePath = imagePath,
                CategoryId = categoryId,
                LocationId = locationId,
                PriceId = priceId,
                TimeId = timeId,
                Star = star,
                Description = description,
                BestFood = isBestFood
            )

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
            val newId = (System.currentTimeMillis().toInt()) and 0xffff

            val newFood = FoodModel(
                keyId = generatedKey,
                Id = newId,
                Title = title,
                Price = price,
                TimeValue = timeValue,
                ImagePath = imagePath,
                CategoryId = categoryId,
                LocationId = locationId,
                PriceId = priceId,
                TimeId = timeId,
                Star = star,
                Description = description,
                BestFood = isBestFood
            )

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