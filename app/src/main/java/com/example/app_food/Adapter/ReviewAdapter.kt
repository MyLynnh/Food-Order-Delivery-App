package com.example.app_food.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.ReviewModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemReviewBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewAdapter(
    private val items: ArrayList<ReviewModel>
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val database = FirebaseDatabase.getInstance().reference
    private val nameCache = HashMap<String, String>()

    private val dateFormat =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN"))

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = items[position]

        bindUserName(holder, item)
        bindRating(holder, item.rating)

        holder.binding.commentTxt.text =
            item.comment.ifBlank {
                "Người dùng chưa nhập nội dung đánh giá."
            }

        holder.binding.ratingTextTxt.text =
            "${item.rating}/5"

        holder.binding.dateTxt.text =
            if (item.createdAt > 0) {
                dateFormat.format(Date(item.createdAt))
            } else {
                "Vừa xong"
            }
    }

    private fun bindUserName(
        holder: ViewHolder,
        item: ReviewModel
    ) {
        val savedName = item.userName.trim()
        val savedEmail = item.userEmail.trim()

        val displayName = when {
            savedName.isNotEmpty() -> savedName
            savedEmail.isNotEmpty() -> savedEmail.substringBefore("@")
            else -> ""
        }

        if (displayName.isNotEmpty()) {
            setName(holder, displayName)
            return
        }

        if (item.userId.isBlank()) {
            setName(holder, "Khách hàng")
            return
        }

        val cachedName = nameCache[item.userId]

        if (!cachedName.isNullOrBlank()) {
            setName(holder, cachedName)
            return
        }

        setName(holder, "Đang tải tên...")

        database.child("Users")
            .child(item.userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val nameFromDb =
                    getDisplayNameFromUserSnapshot(snapshot)

                nameCache[item.userId] = nameFromDb
                setName(holder, nameFromDb)
            }
            .addOnFailureListener {
                setName(holder, "Khách hàng")
            }
    }

    private fun getDisplayNameFromUserSnapshot(
        snapshot: DataSnapshot
    ): String {
        val username =
            snapshot.child("username")
                .getValue(String::class.java)
                ?.trim()
                .orEmpty()

        val name =
            snapshot.child("name")
                .getValue(String::class.java)
                ?.trim()
                .orEmpty()

        val email =
            snapshot.child("email")
                .getValue(String::class.java)
                ?.trim()
                .orEmpty()

        val phone =
            snapshot.child("phone")
                .getValue(String::class.java)
                ?.trim()
                .orEmpty()

        return when {
            username.isNotEmpty() -> username
            name.isNotEmpty() -> name
            email.isNotEmpty() -> email.substringBefore("@")
            phone.isNotEmpty() -> "Khách hàng $phone"
            else -> "Khách hàng"
        }
    }

    private fun setName(
        holder: ViewHolder,
        name: String
    ) {
        holder.binding.userTxt.text = name

        val firstChar =
            name.trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "U"

        holder.binding.avatarTxt.text = firstChar
    }

    private fun bindRating(
        holder: ViewHolder,
        rating: Int
    ) {
        val realRating = rating.coerceIn(0, 5)

        val stars = listOf(
            holder.binding.star1,
            holder.binding.star2,
            holder.binding.star3,
            holder.binding.star4,
            holder.binding.star5
        )

        for (i in stars.indices) {
            if (i < realRating) {
                stars[i].setImageResource(R.drawable.star)
            } else {
                stars[i].setImageResource(R.drawable.star_gray)
            }
        }
    }
}