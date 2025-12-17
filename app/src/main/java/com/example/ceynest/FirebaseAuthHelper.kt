package com.example.ceynest

import android.content.Context
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

object FirebaseAuthHelper {
    private val auth = FirebaseAuth.getInstance()

    /**
     * Sign up a new user with email and password
     */
    fun signUpUser(
        context: Context,
        email: String,
        password: String,
        name: String,
        username: String,
        onSuccess: (FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        if (email.isEmpty() || password.isEmpty()) {
            onError("Email and password cannot be empty")
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // Save user profile to Firestore
                        FirestoreHelper.saveUser(
                            User(
                                id = user.uid,
                                name = name,
                                email = email,
                                username = username
                            ),
                            onSuccess = {
                                Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                                onSuccess(user)
                            },
                            onError = { error ->
                                onError("Account created but failed to save profile: $error")
                            }
                        )
                    }
                } else {
                    val errorMessage = task.exception?.message ?: "Sign up failed"
                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    onError(errorMessage)
                }
            }
    }

    /**
     * Sign in an existing user with email and password
     */
    fun signInUser(
        context: Context,
        email: String,
        password: String,
        onSuccess: (FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        if (email.isEmpty() || password.isEmpty()) {
            onError("Email and password cannot be empty")
            Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        Toast.makeText(context, "Signed in successfully!", Toast.LENGTH_SHORT).show()
                        onSuccess(user)
                    }
                } else {
                    val errorMessage = task.exception?.message ?: "Sign in failed"
                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    onError(errorMessage)
                }
            }
    }

    /**
     * Get current logged in user
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Sign out current user
     */
    fun signOut() {
        auth.signOut()
    }
}

