package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // Khai báo các view theo ID trong layout hiện tại
        val userNameTxt = findViewById<TextView>(R.id.textView6)     // Tên người dùng
        val logoutBtn = findViewById<ImageView>(R.id.imageView5)    // Nút logout

        val user = auth.currentUser

        if (user != null) {
            userNameTxt.text = user.email ?: "Người dùng"
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Xử lý nút logout
        logoutBtn.setOnClickListener {
            auth.signOut()

            Toast.makeText(this, "Đăng xuất thành công", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}