package com.example.ceynest

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SignInActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        val btnSignIn = findViewById<Button>(R.id.btnSignIn)
        val tvCreate = findViewById<TextView>(R.id.tvCreateAccount)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        // 🔙 Back button → Go to Create Account
        btnBack.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
            finish()
        }

        // Sign In with Firebase Authentication
        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            FirebaseAuthHelper.signInUser(
                context = this,
                email = email,
                password = password,
                onSuccess = { user ->
                    // Navigate to Home on successful login
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                },
                onError = { error ->
                    // Error is already shown via Toast in FirebaseAuthHelper
                }
            )
        }

        // Go to Create Account
        tvCreate.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
            finish()
        }
    }
}
