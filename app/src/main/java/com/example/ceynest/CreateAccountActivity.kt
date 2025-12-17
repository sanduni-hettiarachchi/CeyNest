package com.example.ceynest

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class CreateAccountActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_account)

        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvAlready = findViewById<TextView>(R.id.tvAlready)
        val checkTerms = findViewById<CheckBox>(R.id.checkTerms)

        // Get input fields
        val layoutFullName = findViewById<TextInputLayout>(R.id.layoutFullName)
        val layoutUsername = findViewById<TextInputLayout>(R.id.layoutUsername)
        val layoutEmail = findViewById<TextInputLayout>(R.id.layoutEmail)
        val layoutPassword = findViewById<TextInputLayout>(R.id.layoutPassword)
        val layoutConfirmPassword = findViewById<TextInputLayout>(R.id.layoutConfirmPassword)

        val etFullName = layoutFullName?.editText as? TextInputEditText
        val etUsername = layoutUsername?.editText as? TextInputEditText
        val etEmail = layoutEmail?.editText as? TextInputEditText
        val etPassword = layoutPassword?.editText as? TextInputEditText
        val etConfirmPassword = layoutConfirmPassword?.editText as? TextInputEditText

        // ✅ Sign up with Firebase Authentication
        btnSignUp.setOnClickListener {
            val name = etFullName?.text?.toString()?.trim() ?: ""
            val username = etUsername?.text?.toString()?.trim() ?: ""
            val email = etEmail?.text?.toString()?.trim() ?: ""
            val password = etPassword?.text?.toString() ?: ""
            val confirmPassword = etConfirmPassword?.text?.toString() ?: ""

            // Validation
            if (name.isEmpty()) {
                layoutFullName?.error = "Full name is required"
                return@setOnClickListener
            } else {
                layoutFullName?.error = null
            }

            if (username.isEmpty()) {
                layoutUsername?.error = "Username is required"
                return@setOnClickListener
            } else {
                layoutUsername?.error = null
            }

            if (email.isEmpty()) {
                layoutEmail?.error = "Email is required"
                return@setOnClickListener
            } else {
                layoutEmail?.error = null
            }

            if (password.isEmpty()) {
                layoutPassword?.error = "Password is required"
                return@setOnClickListener
            } else {
                layoutPassword?.error = null
            }

            if (password != confirmPassword) {
                layoutConfirmPassword?.error = "Passwords do not match"
                return@setOnClickListener
            } else {
                layoutConfirmPassword?.error = null
            }

            if (password.length < 6) {
                layoutPassword?.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            if (!checkTerms.isChecked) {
                android.widget.Toast.makeText(this, "Please accept Terms & Conditions", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Create account with Firebase
            FirebaseAuthHelper.signUpUser(
                context = this,
                email = email,
                password = password,
                name = name,
                username = username,
                onSuccess = { user ->
                    // Navigate to Home on successful signup
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                },
                onError = { error ->
                    // Error is already shown via Toast in FirebaseAuthHelper
                }
            )
        }

        // ✅ If already have account → go to Sign In
        tvAlready.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }
}
