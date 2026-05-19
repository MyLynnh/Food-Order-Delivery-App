package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.databinding.ActivityAdminAccountBinding
import com.google.firebase.auth.FirebaseAuth

class AdminAccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAccountBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = auth.currentUser
        binding.emailTxt.text = user?.email ?: "Admin"

        binding.backBtn.setOnClickListener { finish() }

        binding.logoutBtn.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}