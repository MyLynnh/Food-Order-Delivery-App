package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val emailEdt = findViewById<EditText>(R.id.emailEdt)
        val passEdt = findViewById<EditText>(R.id.passEdt)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val txtForgot = findViewById<TextView>(R.id.txtForgotPassword)

        loginBtn.setOnClickListener {
            val email = emailEdt.text.toString().trim()
            val password = passEdt.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ email và mật khẩu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Loading state (tùy chọn)
            loginBtn.isEnabled = false
            loginBtn.text = "Đang đăng nhập..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    loginBtn.isEnabled = true
                    loginBtn.text = "Đăng nhập"
                    Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()

                    // TODO: Chuyển sang màn hình chính
                    // startActivity(Intent(this, MainActivity::class.java))
                    // finish()
                }
                .addOnFailureListener { exception ->
                    loginBtn.isEnabled = true
                    loginBtn.text = "Đăng nhập"
                    Toast.makeText(this, "Đăng nhập thất bại: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }

        txtForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}