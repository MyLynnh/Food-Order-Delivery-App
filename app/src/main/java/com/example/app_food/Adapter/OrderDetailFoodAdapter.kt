package com.example.app_food.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemOrderDetailFoodBinding
import java.text.NumberFormat
import java.util.Locale

class OrderDetailFoodAdapter(
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<OrderDetailFoodAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemOrderDetailFoodBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemOrderDetailFoodBinding.inflate(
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
        val context = holder.itemView.context

        val quantity =
            if (item.numberInCart <= 0) {
                1
            } else {
                item.numberInCart
            }

        holder.binding.titleTxt.text = item.Title
        holder.binding.quantityTxt.text = "Số lượng: $quantity"
        holder.binding.priceTxt.text = formatVND(item.Price * quantity)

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
    }

    private fun formatVND(price: Double): String {
        return NumberFormat
            .getNumberInstance(Locale("vi", "VN"))
            .format(price) + "đ"
    }
}