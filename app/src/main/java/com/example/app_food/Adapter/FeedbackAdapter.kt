package com.example.app_food.Adapter

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import android.view.ViewGroup
import com.example.app_food.Model.FoodModel
import com.example.app_food.R
import com.example.app_food.databinding.ItemFeedbackBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale

class FeedbackAdapter(
    private val context: Context,
    private val orderId: String,
    private val items: ArrayList<FoodModel>
) : RecyclerView.Adapter<FeedbackAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFeedbackBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val database = FirebaseDatabase.getInstance().reference
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFeedbackBinding.inflate(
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
        holder.binding.quantityTxt.text = "Số lượng: ${item.numberInCart}"
        holder.binding.priceTxt.text =
            formatVND(item.Price * item.numberInCart)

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

        checkReviewed(holder, item)

        holder.binding.reviewBtn.setOnClickListener {
            showReviewDialog(holder, item)
        }
    }

    private fun showReviewDialog(holder: ViewHolder, item: FoodModel) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_feedback)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val titleTxt = dialog.findViewById<TextView>(R.id.dialogTitleTxt)
        val commentEdt = dialog.findViewById<EditText>(R.id.commentEdt)
        val sendBtn = dialog.findViewById<TextView>(R.id.sendBtn)

        val star1 = dialog.findViewById<ImageView>(R.id.star1)
        val star2 = dialog.findViewById<ImageView>(R.id.star2)
        val star3 = dialog.findViewById<ImageView>(R.id.star3)
        val star4 = dialog.findViewById<ImageView>(R.id.star4)
        val star5 = dialog.findViewById<ImageView>(R.id.star5)

        val stars = listOf(star1, star2, star3, star4, star5)
        var rating = 5

        titleTxt.text = "Đánh Giá\nSản Phẩm"
        titleTxt.setTypeface(null, Typeface.BOLD)

        fun updateStars(value: Int) {
            rating = value
            for (i in stars.indices) {
                if (i < value) {
                    stars[i].setImageResource(R.drawable.star)
                } else {
                    stars[i].setImageResource(R.drawable.star_gray)
                }
            }
        }

        updateStars(5)

        star1.setOnClickListener { updateStars(1) }
        star2.setOnClickListener { updateStars(2) }
        star3.setOnClickListener { updateStars(3) }
        star4.setOnClickListener { updateStars(4) }
        star5.setOnClickListener { updateStars(5) }

        sendBtn.setOnClickListener {
            val comment = commentEdt.text.toString().trim()

            if (comment.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập nội dung đánh giá", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveFeedback(holder, item, rating, comment)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun checkReviewed(holder: ViewHolder, item: FoodModel) {
        val key = "${orderId}_${item.Id}_$userId"

        database.child("Feedbacks")
            .child(key)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    holder.binding.reviewBtn.text = "Đã đánh giá sản phẩm này"
                    holder.binding.reviewBtn.isEnabled = false
                    holder.binding.reviewBtn.setBackgroundColor(Color.parseColor("#BDBDBD"))
                } else {
                    holder.binding.reviewBtn.text = "Đánh giá"
                    holder.binding.reviewBtn.isEnabled = true
                    holder.binding.reviewBtn.setBackgroundColor(Color.parseColor("#FFD600"))
                }
            }
    }

    private fun saveFeedback(
        holder: ViewHolder,
        item: FoodModel,
        rating: Int,
        comment: String
    ) {
        val key = "${orderId}_${item.Id}_$userId"

        val data = hashMapOf<String, Any>(
            "feedbackId" to key,
            "orderId" to orderId,
            "foodId" to item.Id,
            "foodName" to item.Title,
            "imagePath" to item.ImagePath,
            "userId" to userId,
            "rating" to rating,
            "comment" to comment,
            "createdAt" to System.currentTimeMillis()
        )

        database.child("Feedbacks")
            .child(key)
            .setValue(data)
            .addOnSuccessListener {
                holder.binding.reviewBtn.text = "Đã đánh giá sản phẩm này"
                holder.binding.reviewBtn.isEnabled = false
                holder.binding.reviewBtn.setBackgroundColor(Color.parseColor("#BDBDBD"))

                Toast.makeText(context, "Bạn đã đánh giá sản phẩm này", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gửi đánh giá thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatVND(price: Double): String {
        return NumberFormat
            .getNumberInstance(Locale("vi", "VN"))
            .format(price) + "đ"
    }
}