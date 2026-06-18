package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val emailEdt = findViewById<EditText>(R.id.emailEdt)
        val passEdt = findViewById<EditText>(R.id.passEdt)
        val loginBtn = findViewById<AppCompatButton>(R.id.loginBtn)
        val txtForgotPassword = findViewById<TextView>(R.id.txtForgotPassword)
        val txtSignup = findViewById<TextView>(R.id.txtSignup)
        val eyeBtn = findViewById<ImageView>(R.id.eyeBtn)
        val rememberCheck = findViewById<CheckBox>(R.id.rememberCheck)

        val shared = getSharedPreferences("LOGIN_DATA", MODE_PRIVATE)

        emailEdt.setText(shared.getString("email", ""))
        passEdt.setText(shared.getString("password", ""))
        rememberCheck.isChecked = shared.getBoolean("remember", false)

        eyeBtn.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            if (isPasswordVisible) {
                passEdt.inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                passEdt.inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_PASSWORD
            }

            passEdt.setSelection(passEdt.text.length)
        }

        loginBtn.setOnClickListener {
            val email = emailEdt.text.toString().trim()
            val password = passEdt.text.toString().trim()

            if (email.isEmpty()) {
                emailEdt.error = "Vui lòng nhập email"
                emailEdt.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEdt.error = "Email không hợp lệ"
                emailEdt.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                passEdt.error = "Vui lòng nhập mật khẩu"
                passEdt.requestFocus()
                return@setOnClickListener
            }

            loginBtn.isEnabled = false
            loginBtn.text = "Đang đăng nhập..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {
                        if (rememberCheck.isChecked) {
                            shared.edit()
                                .putString("email", email)
                                .putString("password", password)
                                .putBoolean("remember", true)
                                .apply()
                        } else {
                            shared.edit().clear().apply()
                        }

                        checkAdminAndOpenScreen(loginBtn)

                    } else {
                        loginBtn.isEnabled = true
                        loginBtn.text = "ĐĂNG NHẬP"

                        Toast.makeText(
                            this,
                            "Sai email hoặc mật khẩu",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        txtForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        txtSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun checkAdminAndOpenScreen(loginBtn: AppCompatButton) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            loginBtn.isEnabled = true
            loginBtn.text = "ĐĂNG NHẬP"

            Toast.makeText(
                this,
                "Không lấy được tài khoản",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        FirebaseDatabase.getInstance().reference
            .child("Admins")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                loginBtn.isEnabled = true
                loginBtn.text = "ĐĂNG NHẬP"

                Toast.makeText(
                    this,
                    "Đăng nhập thành công",
                    Toast.LENGTH_SHORT
                ).show()

                val intent =
                    if (snapshot.exists() && snapshot.value == true) {
                        Intent(this, AdminMainActivity::class.java)
                    } else {
                        Intent(this, MainActivity::class.java)
                    }

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                loginBtn.isEnabled = true
                loginBtn.text = "ĐĂNG NHẬP"

                Toast.makeText(
                    this,
                    "Không kiểm tra được quyền admin",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
    }
}