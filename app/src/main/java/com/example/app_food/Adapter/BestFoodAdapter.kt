package com.example.app_food.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ViewholderBestDealBinding

class BestFoodAdapter(
    private val context: Context,
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<BestFoodAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderBestDealBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderBestDealBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.textView2.text = item.Title
        holder.binding.startTxt.text = item.Star.toString()
        holder.binding.timeTxt.text = "${item.TimeValue} min"
        holder.binding.textView14.text = "$${item.Price}"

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
    }
}