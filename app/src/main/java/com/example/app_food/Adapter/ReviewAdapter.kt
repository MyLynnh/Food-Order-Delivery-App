package com.example.app_food.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.ReviewModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemReviewBinding

class ReviewAdapter(
    private val items: ArrayList<ReviewModel>
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.userTxt.text = "Khách hàng"
        holder.binding.commentTxt.text = item.comment

        val stars = listOf(
            holder.binding.star1,
            holder.binding.star2,
            holder.binding.star3,
            holder.binding.star4,
            holder.binding.star5
        )

        for (i in stars.indices) {
            if (i < item.rating) {
                stars[i].setImageResource(R.drawable.star)
            } else {
                stars[i].setImageResource(R.drawable.star_gray)
            }
        }
    }
}