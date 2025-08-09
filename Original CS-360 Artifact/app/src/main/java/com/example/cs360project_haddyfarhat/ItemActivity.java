package com.example.cs360project_haddyfarhat;

import android.Manifest;
import android.telephony.SmsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ItemActivity extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "Preferences";
    private static final String STOCK_KEY = "minimum_stock";
    private static final String SMS_KEY = "sms_enabled";

    private static final String TITLE_FIELD = "TITLE";
    private static final String QUANTITY_FIELD = "QUANTITY";
    private static final String VALUE_FIELD = "VALUE";

    private InventoryDatabase inventoryDatabase;
    EditText itemName, itemQuantity, itemValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.item_management_screen);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        inventoryDatabase = new InventoryDatabase(this);

        boolean isNewItem = getIntent().getBooleanExtra("NEW", false);
        String username = getIntent().getStringExtra("USERNAME");
        int itemId = getIntent().getIntExtra("ID", -1);

        itemName = findViewById(R.id.itemName);
        itemQuantity = findViewById(R.id.itemQuantity);
        itemValue = findViewById(R.id.itemValue);

        ImageButton deleteButton = findViewById(R.id.deleteButton);
        Button submitButton = findViewById(R.id.submit_button);

        deleteButton.setVisibility(isNewItem? View.GONE: View.VISIBLE);

        if (!isNewItem) {
            Cursor cursor = inventoryDatabase.getItemById(username, itemId);

            if (cursor != null) {
                cursor.moveToFirst();

                String title = cursor.getString(cursor.getColumnIndex(TITLE_FIELD));
                int quantity = cursor.getInt(cursor.getColumnIndex(QUANTITY_FIELD));
                float value = cursor.getFloat(cursor.getColumnIndex(VALUE_FIELD));

                itemName.setText(title);
                itemQuantity.setText(String.valueOf(quantity));
                itemValue.setText(String.valueOf(value));
            }
        }

        deleteButton.setOnClickListener(v -> {
            if (itemId != -1) {
                if (inventoryDatabase.deleteItem(username, itemId)) {
                    Toast.makeText(this, "Item deleted successfully", Toast.LENGTH_SHORT).show();
                    goBackToInventory(username);
                }
            }
        });

        submitButton.setOnClickListener(v -> {
            if (isNewItem) {
                createNewItem(username);
            } else {
                if (itemId != -1) {
                    updateExistingItem(username, itemId);
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void updateExistingItem(String username, int id) {
        String name = itemName.getText().toString();
        String quantity = itemQuantity.getText().toString();
        String value = itemValue.getText().toString();

        if (name.isEmpty() || quantity.isEmpty() || value.isEmpty()) {
            return;
        }

        SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        boolean smsEnabled = preferences.getBoolean(SMS_KEY, false);
        int minimumStock = preferences.getInt(STOCK_KEY, 0);

        int newQuantity = Integer.parseInt(quantity);
        float newValue = Float.parseFloat(value);

        if (inventoryDatabase.updateItem(username, id, name, newQuantity, newValue)) {
            Toast.makeText(this, "Item updated successfully", Toast.LENGTH_SHORT).show();

            if (smsEnabled && newQuantity <= minimumStock) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    String phoneNumber = "15551234567";
                    String message = "Your stock of " + name + " is running low! (" + newQuantity + " remain)";

                    sendSMS(phoneNumber, message);
                }
            }

            goBackToInventory(username);
        }
    }

    public void createNewItem(String username) {
        String name = itemName.getText().toString();
        String quantity = itemQuantity.getText().toString();
        String value = itemValue.getText().toString();

        if (name.isEmpty() || quantity.isEmpty() || value.isEmpty()) {
            return;
        }

        if (inventoryDatabase.insertItem(username, name, Integer.parseInt(quantity), Float.parseFloat(value))) {
            Toast.makeText(this, "Item created successfully", Toast.LENGTH_SHORT).show();
            goBackToInventory(username);
        }
    }

    public void goBackToInventory(String username) {
        Intent intent = new Intent(ItemActivity.this, InventoryActivity.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        finish();
    }

    public void sendSMS(String phoneNumber, String message) {
        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(phoneNumber, null, message, null, null);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
