package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.app_food.Model.FoodModel
import com.example.app_food.databinding.ActivityProductDetailBinding
import com.google.firebase.database.FirebaseDatabase

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Nhận dữ liệu truyền sang từ danh sách thông qua Intent
        val food = intent.getSerializableExtra("PRODUCT_DATA") as? FoodModel

        if (food != null) {
            initProductViews(food)
        } else {
            Toast.makeText(this, "Không có dữ liệu món ăn!", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun initProductViews(food: FoodModel) {
        binding.txtDetailName.text = food.Title
        binding.txtDetailPrice.text = String.format("%,.0fđ", food.Price)
        binding.txtDetailDesc.text = food.Description

        Glide.with(this)
            .load(food.ImagePath)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(binding.imgDetail)

        // Chức năng xóa trực tiếp sản phẩm tại trang xem chi tiết
        binding.btnDeleteProduct.setOnClickListener {
            AlertDialog.Builder(this).apply {
                setTitle("Cảnh báo")
                setMessage("Bạn muốn loại bỏ món ăn này khỏi cửa hàng hoàn toàn?")
                setPositiveButton("Đồng ý xóa") { dialog, _ ->
                    val pathKey = food.keyId.ifEmpty { food.Id.toString() }

                    FirebaseDatabase.getInstance().getReference("Foods").child(pathKey)
                        .removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(this@ProductDetailActivity, "Xóa món ăn thành công!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this@ProductDetailActivity, "Không thể xóa sản phẩm!", Toast.LENGTH_SHORT).show()
                        }
                }
                setNegativeButton("Hủy bỏ") { dialog, _ -> dialog.dismiss() }
                create()
                show()
            }
        }
    }
}