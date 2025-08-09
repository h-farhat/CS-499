package com.example.cs499project_haddyfarhat

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot

class InventoryManager(
    private val database: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Provides the reference for the user's inventory
    private fun userInventoryRef() = database.collection("users")
        .document(auth.currentUser?.uid ?: "")
        .collection("inventory")

    // Gets all items in the users inventory and converts them into an InventoryItem
    fun getInventory(callback: (List<InventoryItem>) -> Unit) {
        userInventoryRef()
            .get()
            .addOnSuccessListener { result ->
                val itemList = result.mapNotNull { doc -> doc.toInventoryItem() }
                callback(itemList)
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }

    // Gets an item from the user's inventory based on the provided id and converts it into an InventoryItem
    fun getItemById(id: String, callback: (InventoryItem?) -> Unit) {
        userInventoryRef()
            .document(id)
            .get()
            .addOnSuccessListener { doc ->
                callback(doc.toInventoryItem())
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    // Adds a new item to the user's inventory
    fun insertItem(title: String, quantity: Int, value: Float, callback: (Boolean) -> Unit) {
        val newItem = mapOf(
            "title" to title,
            "quantity" to quantity,
            "value" to value,
            "timestamp" to Timestamp.now()
        )

        userInventoryRef()
            .add(newItem)
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    // Updates an existing item based on the provided id, replaces only the given item fields
    fun updateItem(id: String, title: String?, quantity: Int?, value: Float?, callback: (Boolean) -> Unit) {
        val updates = mutableMapOf<String, Any>()
        title?.let { updates["title"] = it }
        quantity?.let { updates["quantity"] = it }
        value?.let { updates["value"] = it }

        if (updates.isEmpty()) {
            callback(false)
            return
        }

        userInventoryRef()
            .document(id)
            .update(updates)
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    // Deletes an item from the user's inventory based on the provided id
    fun deleteItem(id: String, callback: (Boolean) -> Unit) {
        userInventoryRef()
            .document(id)
            .delete()
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    // Converts an item retrieved from the database into an InventoryItem
    private fun DocumentSnapshot.toInventoryItem(): InventoryItem? {
        val title = getString("title")
        val quantity = getLong("quantity")?.toInt()
        val value = getDouble("value")?.toFloat()
        val timestamp = getTimestamp("timestamp")

        return if (title != null && quantity != null && value != null && timestamp != null) {
            InventoryItem(
                id = id,
                title = title,
                quantity = quantity,
                value = value,
                timestamp = timestamp
            )
        } else null
    }
}