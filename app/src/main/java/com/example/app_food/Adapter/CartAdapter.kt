package com.example.app_food.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ViewholderCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>,
    private val changeNumberItemsListener: () -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCartBinding.inflate(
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
        holder.binding.feeEachItem.text = formatVND(item.Price)
        holder.binding.numberitemTxt.text = item.numberInCart.toString()
        holder.binding.totalEachItem.text = formatVND(item.Price * item.numberInCart)

        val imageId = context.resources.getIdentifier(
            item.ImagePath,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.pic.setImageResource(imageId)
        } else {
            holder.binding.pic.setImageResource(R.drawable.logo)
        }

        holder.binding.plusCartBtn.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                ManagmentCart.plusItem(currentPosition)
                notifyDataSetChanged()
                changeNumberItemsListener.invoke()
            }
        }

        holder.binding.minusCartBtn.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                ManagmentCart.minusItem(currentPosition)
                notifyDataSetChanged()
                changeNumberItemsListener.invoke()
            }
        }

        holder.binding.deleteCartBtn.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                val removedItem = items[currentPosition]

                items.removeAt(currentPosition)

                notifyItemRemoved(currentPosition)
                notifyItemRangeChanged(currentPosition, items.size)

                changeNumberItemsListener.invoke()

                Toast.makeText(
                    holder.itemView.context,
                    "Đã xóa ${removedItem.Title} khỏi giỏ hàng",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}