package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val emailEdt = findViewById<EditText>(R.id.edtEmail)
        val passEdt = findViewById<EditText>(R.id.edtPassword)
        val confirmEdt = findViewById<EditText>(R.id.edtConfirmPassword)
        val signupBtn = findViewById<AppCompatButton>(R.id.btnSignup)
        val txtLogin = findViewById<TextView>(R.id.txtLogin)

        signupBtn.setOnClickListener {
            val email = emailEdt.text.toString().trim()
            val password = passEdt.text.toString().trim()
            val confirm = confirmEdt.text.toString().trim()

            // Kiểm tra input
            if (email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Disable button khi đang xử lý
            signupBtn.isEnabled = false
            signupBtn.text = "Đang đăng ký..."

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    signupBtn.isEnabled = true
                    signupBtn.text = "Đăng ký"

                    if (task.isSuccessful) {
                        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "Đăng ký thất bại: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        txtLogin.setOnClickListener {
            finish()
        }
    }
}