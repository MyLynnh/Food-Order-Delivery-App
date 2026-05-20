package com.example.app_food.Activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private var uid = ""
    private var isEditVisible = false
    private var avatarUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                avatarUri = uri
                binding.avatarImg.setImageURI(uri)

                Toast.makeText(
                    this,
                    "Đã chọn ảnh đại diện",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = auth.currentUser

        if (user == null) {
            goToLogin()
            return
        }

        uid = user.uid
        binding.emailTxt.text = user.email ?: "Chưa có email"

        loadUserInfo()
        setListeners()
    }

    private fun setListeners() {
        binding.avatarImg.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.changeAvatarTxt.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.editProfileBtn.setOnClickListener {
            isEditVisible = !isEditVisible
            binding.editBox.visibility =
                if (isEditVisible) View.VISIBLE else View.GONE
        }

        binding.saveBtn.setOnClickListener {
            saveUserInfo()
        }

        binding.orderHistoryBtn.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.favoriteBtn.setOnClickListener {
            startActivity(Intent(this, FavoriteActivity::class.java))
        }

        binding.changePasswordBtn.setOnClickListener {
            sendResetPassword()
        }

        binding.logoutBtn.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    private fun loadUserInfo() {
        database.child("Users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val username =
                    snapshot.child("username").value?.toString()
                        ?: auth.currentUser?.email
                        ?: "Người dùng"

                val email =
                    snapshot.child("email").value?.toString()
                        ?: auth.currentUser?.email
                        ?: "Chưa có email"

                val phone =
                    snapshot.child("phone").value?.toString() ?: ""

                val address =
                    snapshot.child("address").value?.toString() ?: ""

                binding.nameTxt.text = username
                binding.emailTxt.text = email
                binding.usernameEdt.setText(username)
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
        val username = binding.usernameEdt.text.toString().trim()
        val phone = binding.phoneEdt.text.toString().trim()
        val address = binding.addressEdt.text.toString().trim()
        val email = auth.currentUser?.email ?: ""

        if (username.isEmpty()) {
            binding.usernameEdt.error = "Nhập tên người dùng"
            return
        }

        if (phone.isEmpty()) {
            binding.phoneEdt.error = "Nhập số điện thoại"
            return
        }

        if (phone.length < 9 || phone.length > 11) {
            binding.phoneEdt.error = "Số điện thoại không hợp lệ"
            return
        }

        val userMap = hashMapOf<String, Any>(
            "uid" to uid,
            "username" to username,
            "email" to email,
            "phone" to phone,
            "address" to address
        )

        database.child("Users")
            .child(uid)
            .updateChildren(userMap)
            .addOnSuccessListener {
                binding.nameTxt.text = username
                binding.editBox.visibility = View.GONE
                isEditVisible = false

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

    private fun sendResetPassword() {
        val email = auth.currentUser?.email

        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "Không tìm thấy email", Toast.LENGTH_SHORT).show()
            return
        }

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

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}