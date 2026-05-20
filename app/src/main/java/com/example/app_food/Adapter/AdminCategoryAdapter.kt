package com.example.app_food.Adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.AddEditCategoryActivity
import com.example.app_food.Model.CategoryModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemAdminCategoryBinding
import com.google.firebase.database.FirebaseDatabase

class AdminCategoryAdapter(
    private val context: Context,
    private val items: ArrayList<CategoryModel>
) : RecyclerView.Adapter<AdminCategoryAdapter.ViewHolder>() {

    private val database = FirebaseDatabase.getInstance().reference
    private val categoryNode = "Category"

    class ViewHolder(val binding: ItemAdminCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemAdminCategoryBinding.inflate(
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

        holder.binding.nameTxt.text = item.Name
        holder.binding.idTxt.text = "Mã danh mục: ${item.Id}"
        holder.binding.imagePathTxt.text = "Ảnh: ${item.ImagePath}"

        val imageName = cleanDrawableName(item.ImagePath)

        val imageId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )

        if (imageId != 0) {
            holder.binding.categoryImg.setImageResource(imageId)
        } else {
            holder.binding.categoryImg.setImageResource(R.drawable.logo)
        }

        holder.binding.editBtn.setOnClickListener {
            val intent = Intent(context, AddEditCategoryActivity::class.java)
            intent.putExtra("category", item)
            context.startActivity(intent)
        }

        holder.binding.deleteBtn.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Xóa danh mục")
                .setMessage("Bạn có chắc muốn xóa '${item.Name}' không?")
                .setPositiveButton("Xóa") { _, _ ->
                    deleteCategory(item)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun deleteCategory(category: CategoryModel) {
        val key = if (category.keyId.isNotEmpty()) {
            category.keyId
        } else {
            category.Id.toString()
        }

        database.child(categoryNode)
            .child(key)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Đã xóa danh mục", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Xóa danh mục thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cleanDrawableName(imagePath: String): String {
        return imagePath
            .trim()
            .removePrefix("@drawable/")
            .substringBeforeLast(".")
    }
}