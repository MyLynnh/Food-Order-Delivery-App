package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.app_food.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val usernameEdt = findViewById<EditText>(R.id.edtUsername)
        val phoneEdt = findViewById<EditText>(R.id.edtPhone)
        val emailEdt = findViewById<EditText>(R.id.edtEmail)
        val passEdt = findViewById<EditText>(R.id.edtPassword)
        val confirmEdt = findViewById<EditText>(R.id.edtConfirmPassword)
        val signupBtn = findViewById<AppCompatButton>(R.id.btnSignup)
        val txtLogin = findViewById<TextView>(R.id.txtLogin)

        signupBtn.setOnClickListener {
            val username = usernameEdt.text.toString().trim()
            val phone = phoneEdt.text.toString().trim()
            val email = emailEdt.text.toString().trim()
            val password = passEdt.text.toString().trim()
            val confirm = confirmEdt.text.toString().trim()

            if (username.isEmpty()) {
                usernameEdt.error = "Vui lòng nhập tên người dùng"
                usernameEdt.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                phoneEdt.error = "Vui lòng nhập số điện thoại"
                phoneEdt.requestFocus()
                return@setOnClickListener
            }

            if (phone.length < 9 || phone.length > 11) {
                phoneEdt.error = "Số điện thoại không hợp lệ"
                phoneEdt.requestFocus()
                return@setOnClickListener
            }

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

            if (password.length < 6) {
                passEdt.error = "Mật khẩu phải có ít nhất 6 ký tự"
                passEdt.requestFocus()
                return@setOnClickListener
            }

            if (password != confirm) {
                confirmEdt.error = "Mật khẩu xác nhận không khớp"
                confirmEdt.requestFocus()
                return@setOnClickListener
            }

            signupBtn.isEnabled = false
            signupBtn.text = "Đang đăng ký..."

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""

                        val userMap = hashMapOf(
                            "uid" to uid,
                            "username" to username,
                            "phone" to phone,
                            "email" to email,
                            "address" to ""
                        )

                        database.child("Users").child(uid)
                            .setValue(userMap)
                            .addOnSuccessListener {
                                signupBtn.isEnabled = true
                                signupBtn.text = "ĐĂNG KÝ"

                                Toast.makeText(
                                    this,
                                    "Đăng ký thành công, vui lòng đăng nhập",
                                    Toast.LENGTH_LONG
                                ).show()

                                auth.signOut()

                                val intent = Intent(this, LoginActivity::class.java)
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener {
                                signupBtn.isEnabled = true
                                signupBtn.text = "ĐĂNG KÝ"

                                Toast.makeText(
                                    this,
                                    "Lỗi lưu thông tin người dùng",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                    } else {
                        signupBtn.isEnabled = true
                        signupBtn.text = "ĐĂNG KÝ"

                        Toast.makeText(
                            this,
                            "Đăng ký thất bại: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        txtLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}