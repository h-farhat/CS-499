package com.example.cs499project_haddyfarhat

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cs499project_haddyfarhat.databinding.InventoryScreenBinding

class InventoryActivity : AppCompatActivity() {
    private lateinit var binding: InventoryScreenBinding
    private var inventoryManager = InventoryManager()

    private var selectedSortField = "Date Added"
    private var isSortAscending = true
    private var userItemList: List<InventoryItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize inventory view binding
        binding = InventoryScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize top bar menu
        setSupportActionBar(binding.toolbar)

        // Load in users sort preferences
        selectedSortField = getPreference(this, KEY_SORT_FIELD, "Date Added")
        isSortAscending = getPreference(this, KEY_SORT_DIRECTION, true)

        // Populate the itemList with the user's items and create item views
        inventoryManager.getInventory { inventory ->
            userItemList = inventory
            displayInventory(userItemList)
        }

        // Listen for create item request
        binding.fab.setOnClickListener {
            val intent = Intent(this, ItemActivity::class.java).apply {
                putExtra("NEW", true)
            }
            startActivity(intent)
        }

        // Listen for inset changes to ensure we account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Create item views based on the users inventory and sort them by the selected sort type
    private fun displayInventory(itemList: List<InventoryItem>) {
        // Sort items based on the preset sort data
        val sortedItems = when (selectedSortField) {
            "Name" -> itemList.sortedWith(compareBy { it.title.lowercase() })
            "Quantity" -> itemList.sortedBy { it.quantity }
            "Value" -> itemList.sortedBy { it.value }
            "Date Added" -> itemList.sortedBy { it.timestamp }
            else -> itemList
        }.let { if (isSortAscending) it else it.reversed() }

        // Clear current item views
        binding.inventoryList.removeAllViews()

        // Create item views for the sorted items
        sortedItems.forEach {
            createItemView(it)
        }
    }

    // Updates all item view visibility based on the given query
    private fun filterVisibleItems(query: String) {
        val itemCount = binding.inventoryList.childCount

        for (i in 0 until itemCount) {
            val itemView = binding.inventoryList.getChildAt(i)
            val titleView = itemView.findViewById<TextView>(R.id.titleView)
            val itemTitle = titleView.text.toString()

            itemView.visibility = if (itemTitle.contains(query, ignoreCase = true)) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    // Handle inventory item display requests, create a new item view based on provided data
    private fun createItemView(item: InventoryItem) {
        val itemView = layoutInflater.inflate(R.layout.single_item, binding.inventoryList, false)
        val titleView = itemView.findViewById<TextView>(R.id.titleView)
        val descriptionView = itemView.findViewById<TextView>(R.id.descriptionView)
        val optionsButton = itemView.findViewById<View>(R.id.optionsButton)

        titleView.text = item.title
        descriptionView.text = getString(R.string.item_description, item.quantity, item.value)

        // Listen for item options request
        optionsButton.setOnClickListener {
            val intent = Intent(this, ItemActivity::class.java).apply {
                putExtra("ID", item.id)
            }
            startActivity(intent)
        }

        // Add item to display list
        binding.inventoryList.addView(itemView)
    }

    // Opens the alert dialog that allows users to sort their items
    private fun showSortDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_options, binding.root, false)
        val fieldGroup = dialogView.findViewById<RadioGroup>(R.id.sortFieldGroup)
        val orderGroup = dialogView.findViewById<RadioGroup>(R.id.sortOrderGroup)

        // Update selected sort option based on the current selection
        when (selectedSortField) {
            "Date Added" -> fieldGroup.check(R.id.sortDate)
            "Name" -> fieldGroup.check(R.id.sortName)
            "Quantity" -> fieldGroup.check(R.id.sortQuantity)
            "Value" -> fieldGroup.check(R.id.sortValue)
        }

        // Update selected sort direction based on the current selection
        if (isSortAscending) {
            orderGroup.check(R.id.orderAscending)
        } else {
            orderGroup.check(R.id.orderDescending)
        }

        // Build alert dialog and handle selections
        AlertDialog.Builder(this)
            .setTitle("Sort Inventory")
            .setView(dialogView)
            .setPositiveButton("Apply") { _, _ ->
                val fieldId = fieldGroup.checkedRadioButtonId
                val orderId = orderGroup.checkedRadioButtonId

                selectedSortField = when (fieldId) {
                    R.id.sortDate -> "Date Added"
                    R.id.sortName -> "Name"
                    R.id.sortQuantity -> "Quantity"
                    R.id.sortValue -> "Value"
                    else -> "Date Added"
                }

                isSortAscending = orderId == R.id.orderAscending

                setPreference(this, KEY_SORT_FIELD, selectedSortField)
                setPreference(this, KEY_SORT_DIRECTION, isSortAscending)

                displayInventory(userItemList)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Inflate top bar menu
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.topbar_menu, menu)

        val accountButton = menu.findItem(R.id.action_account)
        val searchButton = menu.findItem(R.id.action_search)
        val sortButton = menu.findItem(R.id.action_sort)

        val searchView = searchButton.actionView as? SearchView

        // Setup listeners to filter the inventory when the text is changed
        searchView?.queryHint = "Search"
        searchView?.setOnQueryTextListener(object: SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterVisibleItems(newText.orEmpty())
                return true
            }
        })

        // Update top bar button visibility when search view is toggled
        searchButton.setOnActionExpandListener(object: MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                accountButton.isVisible = false
                sortButton.isVisible = false
                return true
            }

            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                accountButton.isVisible = true
                sortButton.isVisible = true
                filterVisibleItems("")
                invalidateOptionsMenu()
                return true
            }
        })

        return true
    }

    // Handle top bar button clicks
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_account -> {
                startActivity(Intent(this, AccountActivity::class.java))
                true
            }
            R.id.action_sort -> {
                showSortDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        private const val KEY_SORT_DIRECTION = "sort_direction"
        private const val KEY_SORT_FIELD = "sort_field"
    }
}