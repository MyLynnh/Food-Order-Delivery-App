package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.databinding.ActivityAdminAccountBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AdminAccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAccountBinding

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBackButton()
        loadAdminInfo()
        loadDashboardCount()
        setupClick()
    }

    private fun setupBackButton() {
        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun loadAdminInfo() {
        val user = auth.currentUser

        val email = user?.email ?: "admin@gmail.com"
        val name = getAdminName(email)

        binding.adminNameTxt.text = name
        binding.emailTxt.text = email
        binding.headerEmailTxt.text = email
        binding.accountEmailTxt.text = email

        val firstChar = if (email.isNotEmpty()) {
            email.substring(0, 1).uppercase()
        } else {
            "A"
        }

        binding.avatarTxt.text = firstChar
        binding.statusTxt.text = "Online"
        binding.accountStatusTxt.text = "Đang hoạt động"
        binding.roleTxt.text = "Toàn quyền hệ thống"
    }

    private fun getAdminName(email: String): String {
        return if (email.contains("@")) {
            val namePart = email.substringBefore("@")
            "Admin ${namePart.replaceFirstChar { it.uppercase() }}"
        } else {
            "Admin Food App"
        }
    }

    private fun loadDashboardCount() {
        loadCount("Foods") { count ->
            binding.productCountTxt.text = count.toString()
        }

        loadCount("Orders") { count ->
            binding.orderCountTxt.text = count.toString()
        }

        loadCount("Users") { count ->
            binding.userCountTxt.text = count.toString()
        }
    }

    private fun loadCount(
        path: String,
        onResult: (Int) -> Unit
    ) {
        database.child(path)
            .get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.childrenCount.toInt())
            }
            .addOnFailureListener {
                onResult(0)
            }
    }

    private fun setupClick() {
        binding.manageProductBtn.setOnClickListener {
            openActivityIfExists(
                "com.example.app_food.Activity.AdminProductActivity",
                "Chưa có trang quản lý sản phẩm"
            )
        }

        binding.manageOrderBtn.setOnClickListener {
            openActivityIfExists(
                "com.example.app_food.Activity.AdminOrderActivity",
                "Chưa có trang quản lý đơn hàng"
            )
        }

        binding.manageUserBtn.setOnClickListener {
            openActivityIfExists(
                "com.example.app_food.Activity.AdminUserActivity",
                "Chưa có trang quản lý người dùng"
            )
        }

        binding.changePasswordBtn.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.logoutBtn.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun openActivityIfExists(
        className: String,
        errorMessage: String
    ) {
        try {
            val clazz = Class.forName(className)
            startActivity(Intent(this, clazz))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                errorMessage,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showChangePasswordDialog() {
        val email = auth.currentUser?.email

        if (email.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy email tài khoản",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Đổi mật khẩu")
            .setMessage("Bạn có muốn gửi email đặt lại mật khẩu đến:\n$email ?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Gửi") { _, _ ->
                sendChangePasswordEmail(email)
            }
            .show()
    }

    private fun sendChangePasswordEmail(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Đã gửi email đổi mật khẩu",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Gửi email thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc muốn đăng xuất tài khoản Admin không?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Đăng xuất") { _, _ ->
                logoutAdmin()
            }
            .show()
    }

    private fun logoutAdmin() {
        auth.signOut()

        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}