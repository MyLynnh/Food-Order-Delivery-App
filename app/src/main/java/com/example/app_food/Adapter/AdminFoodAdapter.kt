package com.example.app_food.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.EditFoodActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemAdminFoodBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale

class AdminFoodAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<AdminFoodAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAdminFoodBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemAdminFoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.binding.foodNameTxt.text = item.Title
        holder.binding.foodPriceTxt.text = formatVND(item.Price)

        val imageId = context.resources.getIdentifier(
            item.ImagePath,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.foodImg.setImageResource(imageId)
        } else {
            holder.binding.foodImg.setImageResource(R.drawable.logo)
        }

        holder.binding.editBtn.setOnClickListener {
            val intent = Intent(context, EditFoodActivity::class.java)
            intent.putExtra("foodId", item.Id)
            context.startActivity(intent)
        }

        holder.binding.deleteBtn.setOnClickListener {
            if (item.Id == 0) {
                Toast.makeText(
                    context,
                    "Không tìm thấy ID sản phẩm",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            database.child("Foods")
                .child(item.Id.toString())
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(
                        context,
                        "Đã xóa sản phẩm",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        "Xóa thất bại",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }
}