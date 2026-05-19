package com.example.app_food.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.CategoryModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemAdminCategoryBinding

class AdminCategoryAdapter(
    private val context: Context,
    private val items: ArrayList<CategoryModel>
) : RecyclerView.Adapter<AdminCategoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAdminCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.nameTxt.text = item.Name
        holder.binding.idTxt.text = "Mã danh mục: ${item.Id}"
        holder.binding.imagePathTxt.text = "Ảnh: ${item.ImagePath}"

        val imageId = context.resources.getIdentifier(
            item.ImagePath,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.categoryImg.setImageResource(imageId)
        } else {
            holder.binding.categoryImg.setImageResource(R.drawable.logo)
        }
    }
}