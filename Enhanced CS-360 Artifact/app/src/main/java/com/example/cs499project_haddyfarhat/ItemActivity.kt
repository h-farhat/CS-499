package com.example.cs499project_haddyfarhat

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.ItemManagementScreenBinding

class ItemActivity : AppCompatActivity() {
    private lateinit var binding: ItemManagementScreenBinding
    private var inventoryManager = InventoryManager()

    private var isNewItem: Boolean = true
    private var itemId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize item management view binding
        binding = ItemManagementScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize top bar menu
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Update intent extras
        isNewItem = intent.getBooleanExtra("NEW", false)
        itemId = intent.getStringExtra("ID")

        // Update delete button visibility and update text fields if needed
        binding.deleteButton.visibility = if (isNewItem) View.GONE else View.VISIBLE
        if (!isNewItem) loadExistingItem()

        // Listen for submit and fire the respective function
        binding.submitButton.setOnClickListener {
            if (isNewItem) createNewItem() else updateExistingItem()
        }

        // Listen for item deletion
        binding.deleteButton.setOnClickListener {
            itemId?.let {
                inventoryManager.deleteItem(it) { success ->
                    if (success) {
                        showToast(this, "Item deleted successfully")
                        goBackToInventory()
                    } else {
                        showToast(this, "Failed to delete item")
                    }
                }
            }
        }

        // Listen for inset changes to ensure we account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Loads an existing item's data into the text fields, used when a user is updating an item
    private fun loadExistingItem() {
        val id = itemId ?: return

        inventoryManager.getItemById(id) { item ->
            if (item != null) {
                binding.itemName.setText(item.title)
                binding.itemQuantity.setText(item.quantity.toString())
                binding.itemValue.setText(item.value.toString())
            } else {
                showToast(this, "Item not found")
            }
        }
    }

    // Modify an existing item, ensure fields are not empty and modify based on item id
    private fun updateExistingItem() {
        val name = binding.itemName.text.toString()
        val quantityStr = binding.itemQuantity.text.toString()
        val valueStr = binding.itemValue.text.toString()

        if (name.isEmpty() || quantityStr.isEmpty() || quantityStr.isEmpty()) {
            showToast(this, "All fields must be filled out")
            return
        }

        val quantity = quantityStr.toIntOrNull()
        val value = valueStr.toFloatOrNull()

        if (quantity == null || value == null) {
            showToast(this, "Invalid quantity or value")
            return
        }

        val id = itemId ?: return

        inventoryManager.updateItem(id, name, quantity, value) { success ->
            if (success) {
                showToast(this, "Item updated successfully")
                attemptLowStockNotification(name, quantity)
                goBackToInventory()
            } else {
                showToast(this, "Failed to update item")
            }
        }
    }

    // Creates a new item, ensure field are not empty and create a new item with that data
    private fun createNewItem() {
        val name = binding.itemName.text.toString()
        val quantityStr = binding.itemQuantity.text.toString()
        val valueStr = binding.itemValue.text.toString()

        if (name.isBlank() || quantityStr.isBlank() || quantityStr.isBlank()) {
            showToast(this, "All fields must be filled out")
            return
        }

        val quantity = quantityStr.toIntOrNull()
        val value = valueStr.toFloatOrNull()

        if (quantity == null || value == null) {
            showToast(this, "Invalid quantity or value")
            return
        }

        inventoryManager.insertItem(name, quantity, value) { success ->
            if (success) {
                showToast(this, "Item created successfully")
                goBackToInventory()
            } else {
                showToast(this, "Failed to create item")
            }
        }
    }

    // Check if an item requires a notification to be sent out
    private fun attemptLowStockNotification(name: String, quantity: Int) {
        val smsEnabled = getPreference(this, SMS_KEY, false)
        val minimumStock = getPreference(this, STOCK_KEY, 0)

        if (smsEnabled && quantity <= minimumStock &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        ) {
            val message = "Your stock of $name is running low! ($quantity remain)"
            sendSMS("15551234567", message)
        }
    }

    // Return back to the main inventory screen
    private fun goBackToInventory() {
        val intent = Intent(this, InventoryActivity::class.java)
        startActivity(intent)
        finish()
    }

    // Sends out a SMS notification, used when stock gets too low
    private fun sendSMS(phoneNumber: String?, message: String?) {
        SmsManager.getDefault().sendTextMessage(phoneNumber, null, message, null, null)
    }

    // Top bar back button was pressed, finish the activity
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
