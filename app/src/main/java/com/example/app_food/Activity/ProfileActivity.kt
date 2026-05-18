package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth

    private val database = FirebaseDatabase.getInstance().reference
    private var uid = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        uid = user.uid
        binding.emailTxt.text = user.email ?: "Chưa có email"

        loadUserInfo()
        setListeners()
    }

    private fun setListeners() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.homeBtn.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.cartBtn.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.orderHistoryBtn.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.changePasswordBtn.setOnClickListener {
            val email = auth.currentUser?.email

            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "Không tìm thấy email", Toast.LENGTH_SHORT).show()
            } else {
                auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Đã gửi email đổi mật khẩu",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this,
                            "Không gửi được email đổi mật khẩu",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }

        binding.saveBtn.setOnClickListener {
            saveUserInfo()
        }

        binding.logoutBtn.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, IntroActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserInfo() {
        if (uid.isEmpty()) return

        database.child("Users").child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val username =
                    snapshot.child("username").value?.toString()
                        ?: "Người dùng"

                val email =
                    snapshot.child("email").value?.toString()
                        ?: auth.currentUser?.email
                        ?: "Chưa có email"

                val phone =
                    snapshot.child("phone").value?.toString()
                        ?: ""

                val address =
                    snapshot.child("address").value?.toString()
                        ?: ""

                binding.nameTxt.text = username
                binding.usernameEdt.setText(username)
                binding.emailTxt.text = email
                binding.phoneEdt.setText(phone)
                binding.addressEdt.setText(address)
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Không tải được thông tin tài khoản",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun saveUserInfo() {
        if (uid.isEmpty()) return

        val username = binding.usernameEdt.text.toString().trim()
        val phone = binding.phoneEdt.text.toString().trim()
        val address = binding.addressEdt.text.toString().trim()
        val email = auth.currentUser?.email ?: ""

        if (username.isEmpty()) {
            binding.usernameEdt.error = "Nhập tên người dùng"
            binding.usernameEdt.requestFocus()
            return
        }

        if (phone.isEmpty()) {
            binding.phoneEdt.error = "Nhập số điện thoại"
            binding.phoneEdt.requestFocus()
            return
        }

        if (phone.length < 9 || phone.length > 11) {
            binding.phoneEdt.error = "Số điện thoại không hợp lệ"
            binding.phoneEdt.requestFocus()
            return
        }

        val userMap = hashMapOf<String, Any>(
            "uid" to uid,
            "username" to username,
            "email" to email,
            "phone" to phone,
            "address" to address
        )

        database.child("Users").child(uid)
            .setValue(userMap)
            .addOnSuccessListener {
                binding.nameTxt.text = username

                Toast.makeText(
                    this,
                    "Đã lưu thông tin",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Lưu thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}