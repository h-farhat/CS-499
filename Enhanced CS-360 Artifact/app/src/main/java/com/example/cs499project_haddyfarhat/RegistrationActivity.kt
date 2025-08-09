package com.example.cs499project_haddyfarhat

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.RegisterScreenBinding

class RegistrationActivity : AppCompatActivity() {
    private lateinit var binding: RegisterScreenBinding
    private var userManager = UserManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize register view binding
        binding = RegisterScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Listen for register/login toggles
        binding.typeToggle.setOnClickListener {
            goToLogin()
        }

        // Listen for account registration attempts
        binding.registerButton.setOnClickListener {
            attemptRegister()
        }

        // Listen for inset changes to ensure we account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Attempts to register, ensures credentials are valid and creates the user
    private fun attemptRegister() {
        val username = binding.usernameText.text?.toString()?.trim()
        val password = binding.passwordText.text?.toString()
        val confirm = binding.confirmText.text?.toString()

        // Ensure inputs are not null or empty
        if (username.isNullOrEmpty() || password.isNullOrEmpty() || confirm.isNullOrEmpty()) {
            showToast(this, "Username and password must not be empty")
            return
        }

        // Ensure both passwords provided match
        if (password != confirm) {
            showToast(this, "Passwords do not match")
            return
        }

        // Attempt to create a new user through the user manager
        userManager.createUser(username, password) {success, error ->
            if (success) {
                showToast(this, "Account registered successfully")
                goToLogin()
            } else {
                showToast(this, error ?: "Registration failed")
            }
        }
    }

    // Moves user from the registration screen to the login screen
    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}