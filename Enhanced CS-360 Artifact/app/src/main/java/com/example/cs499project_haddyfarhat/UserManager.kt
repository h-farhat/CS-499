package com.example.cs499project_haddyfarhat

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser

class UserManager(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    private fun formatEmail(username: String): String {
        return "$username@inventorytracker.com"
    }

    // Attempts to create a new user with the given information
    fun createUser(username: String, password: String, callback: (Boolean, String?) -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            callback(false, "Username and password cannot be blank")
            return
        }

        val email = formatEmail(username)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, null)
                } else {
                    val error = when (val exception = task.exception) {
                        is FirebaseAuthUserCollisionException -> "Username already exists"
                        else -> exception?.localizedMessage ?: "Registration failed"
                    }
                    callback(false, error)
                }
            }
    }

    // Determines whether or not an account exists with the provided details
    fun validateUser(username: String, password: String, callback: (Boolean, FirebaseUser?, String?) -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            callback(false, null, "Username and password cannot be blank")
            return
        }

        val email = formatEmail(username)

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, auth.currentUser, null)
                } else {
                    callback(false, null, "Invalid username or password")
                }
            }
    }

    // Gets the current active user after they've signed in
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    // Signs the user out of their account
    fun signOut() {
        auth.signOut()
    }
}