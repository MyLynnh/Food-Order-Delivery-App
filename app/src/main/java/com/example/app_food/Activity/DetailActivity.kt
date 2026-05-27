package com.example.app_food.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.ReviewAdapter
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.Model.ReviewModel
import com.example.app_food.R
import com.example.app_food.databinding.ActivityDetailBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.NumberFormat
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private var food: FoodModel? = null
    private var quantity = 1
    private var totalPrice = 0.0
    private var isFavorite = false

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val reviewList = ArrayList<ReviewModel>()
    private lateinit var reviewAdapter: ReviewAdapter

    private var reviewListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        food = intent.getSerializableExtra("food") as? FoodModel

        if (food == null) {
            Toast.makeText(
                this,
                "Không tìm thấy thông tin món ăn",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        setupReviewRecycler()
        showFoodDetail()
        setupButtonClick()
        setupFavorite()

        food?.let { item ->
            loadReviews(item.Id)
        }
    }

    override fun onResume() {
        super.onResume()

        food?.let { item ->
            checkFavorite(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeReviewListener()
    }

    private fun showFoodDetail() {
        val item = food ?: return

        binding.titleTxt.text = item.Title
        binding.priceTxt.text = formatVND(item.Price)
        binding.descriptionTxt.text = item.Description
        binding.timeTxt.text = "${item.TimeValue} phút"

        quantity = 1
        binding.numTxt.text = quantity.toString()

        totalPrice = item.Price * quantity
        binding.totalTxt.text = formatVND(totalPrice)

        binding.ratingBar.rating = item.Star.toFloat()
        binding.rateTxt.text = "Đang tải đánh giá..."

        val imageId = resources.getIdentifier(
            item.ImagePath,
            "drawable",
            packageName
        )

        if (imageId != 0) {
            binding.imageView.setImageResource(imageId)
        } else {
            binding.imageView.setImageResource(R.drawable.logo)
        }
    }

    private fun setupButtonClick() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.plusBtn.setOnClickListener {
            quantity++
            updateTotalPrice()
        }

        binding.minusBtn.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateTotalPrice()
            }
        }

        binding.addBtn.setOnClickListener {
            val item = food ?: return@setOnClickListener

            item.numberInCart = quantity
            ManagmentCart.insertFood(item)

            Toast.makeText(
                this,
                "Đã thêm $quantity món vào giỏ hàng",
                Toast.LENGTH_SHORT
            ).show()

            startActivity(
                Intent(
                    this,
                    CartActivity::class.java
                )
            )
        }
    }

    private fun setupFavorite() {
        val item = food ?: return

        checkFavorite(item)

        binding.favBtn.setOnClickListener {
            val uid = auth.currentUser?.uid

            if (uid.isNullOrEmpty()) {
                Toast.makeText(
                    this,
                    "Bạn cần đăng nhập để dùng yêu thích",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val favRef = database.child("Favorites")
                .child(uid)
                .child(item.Id.toString())

            if (isFavorite) {
                favRef.removeValue()
                    .addOnSuccessListener {
                        isFavorite = false
                        updateFavoriteIcon()

                        Toast.makeText(
                            this,
                            "Đã bỏ khỏi yêu thích",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this,
                            "Xóa yêu thích thất bại",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            } else {
                favRef.setValue(item)
                    .addOnSuccessListener {
                        isFavorite = true
                        updateFavoriteIcon()

                        Toast.makeText(
                            this,
                            "Đã thêm vào yêu thích",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this,
                            "Thêm yêu thích thất bại",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }
    }

    private fun checkFavorite(item: FoodModel) {
        val uid = auth.currentUser?.uid

        if (uid.isNullOrEmpty()) {
            isFavorite = false
            updateFavoriteIcon()
            return
        }

        database.child("Favorites")
            .child(uid)
            .child(item.Id.toString())
            .get()
            .addOnSuccessListener { snapshot ->
                isFavorite = snapshot.exists()
                updateFavoriteIcon()
            }
            .addOnFailureListener {
                isFavorite = false
                updateFavoriteIcon()
            }
    }

    private fun updateFavoriteIcon() {
        binding.favBtn.setImageResource(R.drawable.ic_heart_white)

        if (isFavorite) {
            binding.favBtn.setColorFilter(
                Color.parseColor("#FF4D6D")
            )
        } else {
            binding.favBtn.setColorFilter(
                Color.parseColor("#BBBBBB")
            )
        }
    }

    private fun setupReviewRecycler() {
        reviewAdapter = ReviewAdapter(reviewList)

        binding.reviewView.layoutManager =
            LinearLayoutManager(this)

        binding.reviewView.adapter = reviewAdapter
        binding.reviewView.isNestedScrollingEnabled = false
    }

    private fun loadReviews(foodId: Int) {
        removeReviewListener()

        reviewListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reviewList.clear()

                var totalRating = 0.0

                for (child in snapshot.children) {
                    val review = parseReview(child)

                    if (review.foodId == foodId) {
                        reviewList.add(review)
                        totalRating += review.rating.toDouble()
                    }
                }

                reviewList.sortByDescending {
                    it.createdAt
                }

                reviewAdapter.notifyDataSetChanged()
                updateReviewSummary(totalRating)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@DetailActivity,
                    "Lỗi tải đánh giá: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        database.child("Feedbacks")
            .addValueEventListener(reviewListener as ValueEventListener)
    }

    private fun removeReviewListener() {
        reviewListener?.let { listener ->
            database.child("Feedbacks")
                .removeEventListener(listener)
        }

        reviewListener = null
    }

    private fun parseReview(snapshot: DataSnapshot): ReviewModel {
        return ReviewModel(
            feedbackId = snapshot.child("feedbackId").getString()
                .ifBlank { snapshot.key ?: "" },

            orderId = snapshot.child("orderId").getString(),

            foodId = snapshot.child("foodId").getInt(),

            foodName = snapshot.child("foodName").getString(),

            imagePath = snapshot.child("imagePath").getString(),

            userId = snapshot.child("userId").getString(),

            userName = snapshot.child("userName").getString(),

            userEmail = snapshot.child("userEmail").getString(),

            rating = snapshot.child("rating").getInt(),

            comment = snapshot.child("comment").getString(),

            createdAt = snapshot.child("createdAt").getLong()
        )
    }

    private fun updateReviewSummary(totalRating: Double) {
        if (reviewList.isEmpty()) {
            binding.reviewTitleTxt.text = "Đánh giá sản phẩm"
            binding.rateTxt.text = "Chưa có đánh giá"
            binding.ratingBar.rating = 0f
            return
        }

        val average = totalRating / reviewList.size

        binding.reviewTitleTxt.text =
            "Đánh giá sản phẩm (${reviewList.size})"

        binding.ratingBar.rating = average.toFloat()

        binding.rateTxt.text = String.format(
            Locale("vi", "VN"),
            "%.1f sao • %d đánh giá",
            average,
            reviewList.size
        )
    }

    private fun updateTotalPrice() {
        val item = food ?: return

        binding.numTxt.text = quantity.toString()

        totalPrice = item.Price * quantity
        binding.totalTxt.text = formatVND(totalPrice)
    }

    private fun formatVND(price: Double): String {
        return NumberFormat
            .getNumberInstance(Locale("vi", "VN"))
            .format(price) + "đ"
    }

    private fun DataSnapshot.getString(): String {
        return getValue(String::class.java) ?: ""
    }

    private fun DataSnapshot.getInt(): Int {
        val value = value

        return when (value) {
            is Int -> value
            is Long -> value.toInt()
            is Double -> value.toInt()
            is Float -> value.toInt()
            is String -> value.toIntOrNull() ?: 0
            else -> 0
        }
    }

    private fun DataSnapshot.getLong(): Long {
        val value = value

        return when (value) {
            is Long -> value
            is Int -> value.toLong()
            is Double -> value.toLong()
            is Float -> value.toLong()
            is String -> value.toLongOrNull() ?: 0L
            else -> 0L
        }
    }
}