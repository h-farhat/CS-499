package com.example.cs499project_haddyfarhat

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.LoginScreenBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: LoginScreenBinding
    private var userManager = UserManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize login view binding
        binding = LoginScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Listen for register/login toggles
        binding.typeToggle.setOnClickListener {
            goToRegistration()
        }

        // Listen for login attempts
        binding.loginButton.setOnClickListener {
            attemptLogin()
        }

        // Listen for inset changes to ensure we account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Attempts to login, ensures credentials are valid and validates the user
    private fun attemptLogin() {
        val username = binding.usernameText.text?.toString()?.trim()
        val password = binding.passwordText.text?.toString()?.trim()

        // Ensure inputs are not null or empty
        if (username.isNullOrEmpty() || password.isNullOrEmpty()) {
            showToast(this, "Username and password must not be empty")
            return
        }

        // Make an attempt to sign in through the user manager
        userManager.validateUser(username, password) {success, _, error ->
            if (success) {
                val processed = getPreference(this, PROCESSED_KEY, false)
                val destination = if (processed) InventoryActivity::class.java else WelcomeActivity::class.java

                showToast(this, "Login successful")

                val intent = Intent(this, destination)
                startActivity(intent)
                finish()
            } else {
                showToast(this, error ?: "Invalid login")
            }
        }
    }

    // Moves user from the login screen to the registration screen
    private fun goToRegistration() {
        startActivity(Intent(this, RegistrationActivity::class.java))
    }
}