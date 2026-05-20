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
import com.google.firebase.database.*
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        food = intent.getSerializableExtra("food") as? FoodModel

        if (food == null) {
            Toast.makeText(this, "Không tìm thấy thông tin món ăn", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupReview()
        showFoodDetail()
        setButtons()
        setupFavorite()

        food?.let {
            loadReviews(it.Id)
        }
    }

    override fun onResume() {
        super.onResume()
        food?.let {
            loadReviews(it.Id)
            checkFavorite(it)
        }
    }

    private fun showFoodDetail() {
        val item = food ?: return

        binding.titleTxt.text = item.Title
        binding.priceTxt.text = formatVND(item.Price)
        binding.descriptionTxt.text = item.Description
        binding.timeTxt.text = "${item.TimeValue} phút"
        binding.rateTxt.text = "${item.Star} đánh giá"
        binding.ratingBar.rating = item.Star.toFloat()

        quantity = 1
        binding.numTxt.text = quantity.toString()

        totalPrice = item.Price * quantity
        binding.totalTxt.text = formatVND(totalPrice)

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

    private fun setButtons() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.plusBtn.setOnClickListener {
            quantity++
            updateTotal()
        }

        binding.minusBtn.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateTotal()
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

            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun setupFavorite() {
        val item = food ?: return
        checkFavorite(item)

        binding.favBtn.setOnClickListener {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                Toast.makeText(this, "Bạn cần đăng nhập để dùng yêu thích", Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(this, "Đã bỏ khỏi yêu thích", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Xóa yêu thích thất bại", Toast.LENGTH_SHORT).show()
                    }
            } else {
                favRef.setValue(item)
                    .addOnSuccessListener {
                        isFavorite = true
                        updateFavoriteIcon()
                        Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Thêm yêu thích thất bại", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    private fun checkFavorite(item: FoodModel) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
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
    }

    private fun updateFavoriteIcon() {
        // Đồng bộ hóa việc dùng chung ảnh ic_heart_white và thay đổi màu tint dựa vào trạng thái
        if (isFavorite) {
            binding.favBtn.setImageResource(R.drawable.ic_heart_white)
            binding.favBtn.setColorFilter(Color.parseColor("#FF4D6D")) // Màu hồng/đỏ khi đã thích
        } else {
            binding.favBtn.setImageResource(R.drawable.ic_heart_white)
            binding.favBtn.setColorFilter(Color.parseColor("#BBBBBB")) // Màu xám khi chưa thích
        }
    }

    private fun setupReview() {
        reviewAdapter = ReviewAdapter(reviewList)

        binding.reviewView.layoutManager = LinearLayoutManager(this)
        binding.reviewView.adapter = reviewAdapter
        binding.reviewView.isNestedScrollingEnabled = false
    }

    private fun loadReviews(foodId: Int) {
        database.child("Feedbacks")
            .orderByChild("foodId")
            .equalTo(foodId.toDouble())
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    reviewList.clear()

                    var totalRating = 0.0

                    for (child in snapshot.children) {
                        val item = child.getValue(ReviewModel::class.java)

                        if (item != null) {
                            reviewList.add(item)
                            totalRating += item.rating
                        }
                    }

                    reviewList.sortByDescending { it.createdAt }
                    reviewAdapter.notifyDataSetChanged()

                    if (reviewList.isEmpty()) {
                        binding.reviewTitleTxt.text = "Chưa có đánh giá sản phẩm"
                    } else {
                        val avg = totalRating / reviewList.size

                        binding.reviewTitleTxt.text =
                            "Đánh giá sản phẩm (${reviewList.size})"

                        binding.ratingBar.rating = avg.toFloat()
                        binding.rateTxt.text =
                            String.format(Locale.US, "%.1f đánh giá", avg)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@DetailActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun updateTotal() {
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
}