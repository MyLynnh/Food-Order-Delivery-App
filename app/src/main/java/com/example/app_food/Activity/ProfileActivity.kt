package com.example.app_food.Activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.R
import com.example.app_food.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private var uid = ""
    private var isEditVisible = false
    private var avatarUriString = ""

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                saveAvatar(uri)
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

        setupBackButton()
        loadUserInfo()
        setListeners()
    }

    override fun onResume() {
        super.onResume()

        if (uid.isNotEmpty()) {
            loadUserInfo()
        }
    }

    private fun setupBackButton() {
        binding.backBtn.bringToFront()
        binding.backBtn.elevation = 30f

        binding.backBtn.setOnClickListener {
            handleBackAction()
        }
    }

    private fun handleBackAction() {
        if (binding.editBox.visibility == View.VISIBLE) {
            binding.editBox.visibility = View.GONE
            isEditVisible = false
            return
        }

        if (!isTaskRoot) {
            finish()
            return
        }

        openMainActivityOrFinish()
    }

    private fun openMainActivityOrFinish() {
        val possibleActivities = listOf(
            "com.example.app_food.Activity.MainActivity",
            "com.example.app_food.Activity.HomeActivity"
        )

        for (className in possibleActivities) {
            try {
                val clazz = Class.forName(className)
                val intent = Intent(this, clazz)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
                return
            } catch (_: Exception) {
            }
        }

        finish()
    }

    private fun setListeners() {
        binding.avatarImg.setOnClickListener {
            openImagePicker()
        }

        binding.changeAvatarTxt.setOnClickListener {
            openImagePicker()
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
            openActivityIfExists(
                "com.example.app_food.Activity.OrderHistoryActivity",
                "Chưa tìm thấy trang lịch sử đơn hàng"
            )
        }

        binding.favoriteBtn.setOnClickListener {
            openActivityIfExists(
                "com.example.app_food.Activity.FavoriteActivity",
                "Chưa tìm thấy trang sản phẩm yêu thích"
            )
        }

        binding.changePasswordBtn.setOnClickListener {
            showResetPasswordDialog()
        }

        binding.logoutBtn.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun openImagePicker() {
        pickImage.launch(arrayOf("image/*"))
    }

    private fun saveAvatar(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }

        avatarUriString = uri.toString()
        binding.avatarImg.setImageURI(uri)

        database.child("Users")
            .child(uid)
            .child("avatarUri")
            .setValue(avatarUriString)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Đã lưu ảnh đại diện",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Lưu ảnh đại diện thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun loadAvatar(uriString: String) {
        avatarUriString = uriString

        if (uriString.isEmpty()) {
            binding.avatarImg.setImageResource(R.drawable.ic_person)
            return
        }

        try {
            val uri = Uri.parse(uriString)
            binding.avatarImg.setImageURI(uri)
        } catch (_: Exception) {
            binding.avatarImg.setImageResource(R.drawable.ic_person)
        }
    }

    private fun loadUserInfo() {
        database.child("Users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val currentUser = auth.currentUser

                val username =
                    snapshot.child("username").value?.toString()
                        ?: currentUser?.email?.substringBefore("@")
                        ?: "Người dùng"

                val email =
                    snapshot.child("email").value?.toString()
                        ?: currentUser?.email
                        ?: "Chưa có email"

                val phone =
                    snapshot.child("phone").value?.toString() ?: ""

                val address =
                    snapshot.child("address").value?.toString() ?: ""

                val savedAvatarUri =
                    snapshot.child("avatarUri").value?.toString() ?: ""

                binding.nameTxt.text = username
                binding.emailTxt.text = email

                binding.usernameEdt.setText(username)
                binding.phoneEdt.setText(phone)
                binding.addressEdt.setText(address)

                loadAvatar(savedAvatarUri)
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

        if (address.isEmpty()) {
            binding.addressEdt.error = "Nhập địa chỉ giao hàng"
            binding.addressEdt.requestFocus()
            return
        }

        val userMap = hashMapOf<String, Any>(
            "uid" to uid,
            "username" to username,
            "email" to email,
            "phone" to phone,
            "address" to address
        )

        if (avatarUriString.isNotEmpty()) {
            userMap["avatarUri"] = avatarUriString
        }

        database.child("Users")
            .child(uid)
            .updateChildren(userMap)
            .addOnSuccessListener {
                binding.nameTxt.text = username
                binding.emailTxt.text = email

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

    private fun showResetPasswordDialog() {
        val email = auth.currentUser?.email

        if (email.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy email",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Đổi mật khẩu")
            .setMessage("Bạn có muốn gửi email đổi mật khẩu đến:\n$email ?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Gửi") { _, _ ->
                sendResetPassword(email)
            }
            .show()
    }

    private fun sendResetPassword(email: String) {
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

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc muốn đăng xuất tài khoản này không?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Đăng xuất") { _, _ ->
                logout()
            }
            .show()
    }

    private fun logout() {
        auth.signOut()
        goToLogin()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun openActivityIfExists(
        className: String,
        errorMessage: String
    ) {
        try {
            val clazz = Class.forName(className)
            startActivity(Intent(this, clazz))
        } catch (_: Exception) {
            Toast.makeText(
                this,
                errorMessage,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}