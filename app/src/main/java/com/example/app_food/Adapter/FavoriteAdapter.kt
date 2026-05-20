package com.example.app_food.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.DetailActivity
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemFavoriteFoodBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.Serializable
import java.text.NumberFormat
import java.util.Locale

class FavoriteAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<FavoriteAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFavoriteFoodBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFavoriteFoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.titleTxt.text = item.Title
        holder.binding.priceTxt.text = formatVND(item.Price)
        holder.binding.timeTxt.text = "${item.TimeValue} phút"
        holder.binding.starTxt.text = "${item.Star} ⭐"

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

        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("food", item as Serializable)
            context.startActivity(intent)
        }

        holder.binding.removeBtn.setOnClickListener {
            val uid = auth.currentUser?.uid ?: return@setOnClickListener

            database.child("Favorites")
                .child(uid)
                .child(item.Id.toString())
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(
                        context,
                        "Đã xóa khỏi yêu thích",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun formatVND(price: Double): String {
        return NumberFormat
            .getNumberInstance(Locale("vi", "VN"))
            .format(price) + "đ"
    }
}