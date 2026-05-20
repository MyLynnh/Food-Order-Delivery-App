package com.example.app_food.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.CategoryModel
import com.example.app_food.R
import com.example.app_food.databinding.ViewholderCategoryBinding

class CategoryAdapter(
    private val context: Context,
    private val items: ArrayList<CategoryModel>,
    private val onItemClick: (CategoryModel) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ViewholderCategoryBinding.inflate(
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

        holder.binding.titleTxt.text = item.Name

        val imageName = cleanDrawableName(item.ImagePath)

        val imageId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.pic.setImageResource(imageId)
        } else {
            holder.binding.pic.setImageResource(R.drawable.logo)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    private fun cleanDrawableName(imagePath: String): String {
        return imagePath
            .trim()
            .removePrefix("@drawable/")
            .substringBeforeLast(".")
    }
}