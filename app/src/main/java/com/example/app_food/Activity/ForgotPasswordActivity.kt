package com.example.app_food.Activity

import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        auth = FirebaseAuth.getInstance()

        val emailEdt = findViewById<EditText>(R.id.edtEmailForgot)
        val btnSend = findViewById<AppCompatButton>(R.id.btnSendReset)
        val backLogin = findViewById<TextView>(R.id.txtBackLogin)

        btnSend.setOnClickListener {

            val email = emailEdt.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSend.isEnabled = false
            btnSend.text = "Đang gửi..."

            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {

                    btnSend.isEnabled = true
                    btnSend.text = "Gửi email khôi phục"

                    Toast.makeText(
                        this,
                        "Đã gửi email đặt lại mật khẩu",
                        Toast.LENGTH_LONG
                    ).show()
                }
                .addOnFailureListener { e ->

                    btnSend.isEnabled = true
                    btnSend.text = "Gửi email khôi phục"

                    Toast.makeText(
                        this,
                        "Lỗi: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        backLogin.setOnClickListener {
            finish()
        }
    }
}