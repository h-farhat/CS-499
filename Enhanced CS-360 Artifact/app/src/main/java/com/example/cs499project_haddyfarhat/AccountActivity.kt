package com.example.cs499project_haddyfarhat

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.AccountScreenBinding

class AccountActivity : AppCompatActivity() {
    private lateinit var binding: AccountScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize account view binding
        binding = AccountScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize top bar menu
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Get saved preferences
        val smsEnabled = getPreference(this, SMS_KEY, false)
        val minimumStock = getPreference(this, STOCK_KEY, 0)

        // Update the toggle based on the saved setting
        binding.smsSwitchAccount.isChecked = smsEnabled

        // Update the stock based on the saved setting
        if (minimumStock > 0) {
            binding.minimumStockEditAccount.setText(minimumStock.toString())
        }

        binding.smsSwitchAccount.setOnCheckedChangeListener { _, isChecked ->
            setPreference(this, SMS_KEY, isChecked)

            if (isChecked) {
                requestSMSPermission(this)
            }
        }

        // Listen for logout request
        binding.logoutButton.setOnClickListener {
            UserManager().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Listen for inset changes to ensure we account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Handle SMS request results and update the toggle state
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == SMS_REQUEST_CODE) {
            binding.smsSwitchAccount.isChecked =
                grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        }
    }

    // Top bar back button was pressed, finish the activity and save preferences
    override fun onSupportNavigateUp(): Boolean {
        val stockValue = binding.minimumStockEditAccount.text.toString().toIntOrNull() ?: 0
        setPreference(this, STOCK_KEY, stockValue)
        finish()
        return true
    }
}
