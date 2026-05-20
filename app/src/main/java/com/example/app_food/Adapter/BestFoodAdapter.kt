package com.example.app_food.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.DetailActivity
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ViewholderBestDealBinding
import java.text.NumberFormat
import java.util.Locale

class BestFoodAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>,
    private val onCartChanged: () -> Unit
) : RecyclerView.Adapter<BestFoodAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderBestDealBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ViewholderBestDealBinding.inflate(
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

        holder.binding.textView2.text = item.Title
        holder.binding.startTxt.text = item.Star.toString()
        holder.binding.timeTxt.text = "${item.TimeValue} phút"
        holder.binding.textView14.text = formatVND(item.Price)

        val imageId = context.resources.getIdentifier(
            item.ImagePath,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.imageView.setImageResource(imageId)
        } else {
            holder.binding.imageView.setImageResource(R.drawable.logo)
        }

        holder.binding.addCartBtn.setOnClickListener {
            item.numberInCart = 1

            ManagmentCart.insertFood(item)

            onCartChanged()

            Toast.makeText(
                context,
                "Đã thêm vào giỏ hàng",
                Toast.LENGTH_SHORT
            ).show()
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("food", item)
            context.startActivity(intent)
        }
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }
}