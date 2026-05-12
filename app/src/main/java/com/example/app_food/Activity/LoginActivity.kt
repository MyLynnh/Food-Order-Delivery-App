package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // ĐÚNG ID THEO XML
        val emailEdt = findViewById<EditText>(R.id.emailEdt)
        val passEdt = findViewById<EditText>(R.id.passEdt)
        val loginBtn = findViewById<AppCompatButton>(R.id.loginBtn)
        val txtForgotPassword =
            findViewById<TextView>(R.id.txtForgotPassword)

        loginBtn.setOnClickListener {

            val email = emailEdt.text.toString().trim()
            val password = passEdt.text.toString().trim()

            // Kiểm tra email
            if (email.isEmpty()) {
                emailEdt.error = "Nhập email"
                emailEdt.requestFocus()
                return@setOnClickListener
            }

            // Kiểm tra định dạng email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEdt.error = "Email không hợp lệ"
                emailEdt.requestFocus()
                return@setOnClickListener
            }

            // Kiểm tra password
            if (password.isEmpty()) {
                passEdt.error = "Nhập mật khẩu"
                passEdt.requestFocus()
                return@setOnClickListener
            }

            loginBtn.isEnabled = false
            loginBtn.text = "Đang đăng nhập..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    loginBtn.isEnabled = true
                    loginBtn.text = "Login"

                    if (task.isSuccessful) {

                        Log.d("LOGIN", "Đăng nhập thành công")

                        Toast.makeText(
                            this,
                            "Đăng nhập thành công",
                            Toast.LENGTH_SHORT
                        ).show()

                        // NHẢY SANG MAIN ACTIVITY
                        val intent =
                            Intent(this, MainActivity::class.java)

                        startActivity(intent)

                        finish()

                    } else {

                        Log.e(
                            "LOGIN",
                            "Lỗi: ${task.exception?.message}"
                        )

                        Toast.makeText(
                            this,
                            "Sai email hoặc mật khẩu",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        txtForgotPassword.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ForgotPasswordActivity::class.java
                )
            )
        }
    }
}