package com.example.cs499project_haddyfarhat

import com.google.firebase.Timestamp

data class InventoryItem(
    val id: String,
    val title: String,
    val quantity: Int,
    val value: Float,
    val timestamp: Timestamp
)