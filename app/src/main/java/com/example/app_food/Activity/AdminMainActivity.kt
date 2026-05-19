package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.databinding.ActivityAdminMainBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding

    private val database by lazy {
        FirebaseDatabase.getInstance().reference
    }

    private var revenue = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomMenu()
        loadStatistics()
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun setupBottomMenu() {

        binding.navAdminHome.setOnClickListener {
            loadStatistics()
        }

        binding.navAdminCategory.setOnClickListener {
            openPage(AdminCategoryActivity::class.java)
        }

        binding.navAdminProduct.setOnClickListener {
            openPage(AdminProductActivity::class.java)
        }

        binding.navAdminOrder.setOnClickListener {
            openPage(AdminOrderActivity::class.java)
        }

        binding.navAdminAccount.setOnClickListener {
            openPage(AdminAccountActivity::class.java)
        }
    }

    private fun openPage(target: Class<*>) {
        startActivity(Intent(this, target))
        overridePendingTransition(0, 0)
    }

    private fun loadStatistics() {

        database.child("Foods")
            .get()
            .addOnSuccessListener { snapshot ->
                binding.productCountTxt.text =
                    snapshot.childrenCount.toString()
            }

        database.child("Category")
            .get()
            .addOnSuccessListener { snapshot ->
                binding.categoryCountTxt.text =
                    snapshot.childrenCount.toString()
            }

        database.child("Orders")
            .get()
            .addOnSuccessListener { snapshot ->

                revenue = 0.0

                binding.orderCountTxt.text =
                    snapshot.childrenCount.toString()

                for (order in snapshot.children) {

                    val total =
                        order.child("Total")
                            .value
                            ?.toString()
                            ?.toDoubleOrNull()

                            ?:

                            order.child("total")
                                .value
                                ?.toString()
                                ?.toDoubleOrNull()

                            ?: 0.0

                    revenue += total
                }

                binding.revenueTxt.text =
                    formatMoney(revenue)
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Không tải được dữ liệu",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun formatMoney(value: Double): String {

        val formatter =
            NumberFormat.getNumberInstance(
                Locale("vi", "VN")
            )

        return formatter.format(value) + "đ"
    }
}