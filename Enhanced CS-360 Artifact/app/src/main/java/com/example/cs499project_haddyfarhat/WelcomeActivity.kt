package com.example.cs499project_haddyfarhat

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.SmsRequestBinding

class WelcomeActivity : AppCompatActivity() {
    private lateinit var binding: SmsRequestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize welcome view binding
        binding = SmsRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize top bar menu
        setSupportActionBar(binding.toolbar)

        val smsEnabled = getPreference(this, SMS_KEY, false)
        val minimumStock = getPreference(this, STOCK_KEY, 0)

        // Update the toggle based on the saved setting
        binding.smsSwitch.isChecked = smsEnabled

        // Update the stock based on the saved setting
        if (minimumStock > 0) {
            binding.minimumStockEdit.setText(minimumStock.toString())
        }

        // Request SMS permissions when the toggle is set to enabled
        binding.smsSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                requestSMSPermission(this)
            }
        }

        // Listen for a continue request
        binding.continueButton.setOnClickListener {
            saveAndContinue()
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
            binding.smsSwitch.isChecked =
                grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        }
    }

    // Save selected preferences and move to the inventory screen
    private fun saveAndContinue() {
        val smsEnabled = binding.smsSwitch.isChecked
        val stockText = binding.minimumStockEdit.text?.toString()
        val minimumStock = stockText?.toIntOrNull() ?: 0

        // Save user's preferences before continuing
        setPreference(this, PROCESSED_KEY, true)
        setPreference(this, SMS_KEY, smsEnabled)
        setPreference(this, STOCK_KEY, minimumStock)

        val intent = Intent(this, InventoryActivity::class.java)
        startActivity(intent)
        finish()
    }
}
