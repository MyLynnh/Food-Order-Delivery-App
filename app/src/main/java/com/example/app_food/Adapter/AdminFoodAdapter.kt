package com.example.app_food.Adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.AddEditFoodActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemAdminFoodBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.DecimalFormat

class AdminFoodAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<AdminFoodAdapter.ViewHolder>() {

    private val database = FirebaseDatabase.getInstance().reference
    private val foodNode = "Foods"

    class ViewHolder(val binding: ItemAdminFoodBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminFoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // Định dạng hiển thị tiền tệ
        val formatter = DecimalFormat("#,###")
        val formattedPrice = try {
            "${formatter.format(item.Price)}đ"
        } catch (e: Exception) {
            "${item.Price}đ"
        }

        // Đổ dữ liệu lên giao diện
        holder.binding.foodNameTxt.text = item.Title
        holder.binding.foodDescTxt.text = item.Description
        holder.binding.foodPriceTxt.text = formattedPrice
        holder.binding.foodStarTxt.text = "${item.Star} ⭐"
        holder.binding.foodTimeTxt.text = "${item.TimeId} phút"

        // Xử lý lấy ảnh cục bộ dựa trên chuỗi Drawable Name
        val imageName = cleanDrawableName(item.ImagePath ?: "")
        val imageId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.foodImg.setImageResource(imageId)
        } else {
            holder.binding.foodImg.setImageResource(R.drawable.logo)
        }

        // Sự kiện Sửa món ăn
        holder.binding.editBtn.setOnClickListener {
            val intent = Intent(context, AddEditFoodActivity::class.java)
            intent.putExtra("food", item) // Gửi đối tượng sang màn hình Edit
            context.startActivity(intent)
        }

        // Sự kiện Xóa món ăn
        holder.binding.deleteBtn.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Xóa món ăn")
                .setMessage("Bạn có chắc chắn muốn xóa món '${item.Title}' không?")
                .setPositiveButton("Xóa") { _, _ ->
                    deleteFood(item)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun deleteFood(food: FoodModel) {
        // Tìm khóa của node dựa trên keyId hoặc Id tự tăng
        val key = if (!food.keyId.isNullOrEmpty()) {
            food.keyId
        } else {
            food.Id.toString()
        }

        database.child(foodNode)
            .child(key)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Đã xóa món ăn thành công", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Xóa thất bại: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cleanDrawableName(imagePath: String): String {
        return imagePath
            .trim()
            .removePrefix("@drawable/")
            .substringBeforeLast(".")
    }
}