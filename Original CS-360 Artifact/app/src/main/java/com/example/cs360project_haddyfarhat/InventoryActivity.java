package com.example.cs360project_haddyfarhat;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class InventoryActivity extends AppCompatActivity {
    private InventoryDatabase inventoryDatabase;

    private static final String TITLE_FIELD = "TITLE";
    private static final String QUANTITY_FIELD = "QUANTITY";
    private static final String VALUE_FIELD = "VALUE";
    private static final String ID_FIELD = "ID";

    FloatingActionButton newItem;
    LinearLayout inventoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.inventory_screen);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        inventoryDatabase = new InventoryDatabase(this);
        inventoryList = findViewById(R.id.inventory_list);
        newItem = findViewById(R.id.fab);

        String username = getIntent().getStringExtra("USERNAME");
        Cursor cursor = inventoryDatabase.getInventory(username);

        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndex(ID_FIELD));
                String title = cursor.getString(cursor.getColumnIndex(TITLE_FIELD));
                int quantity = cursor.getInt(cursor.getColumnIndex(QUANTITY_FIELD));
                float value = cursor.getFloat(cursor.getColumnIndex(VALUE_FIELD));

                createItemView(username, id, title, quantity, value);
            }
        }

        newItem.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, ItemActivity.class);
            intent.putExtra("USERNAME", username).putExtra("NEW", true);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void createItemView(String username, int id, String title, int quantity, float value) {
        View itemView = getLayoutInflater().inflate(R.layout.single_item, inventoryList, false);

        TextView titleView = itemView.findViewById(R.id.titleView);
        TextView descriptionView = itemView.findViewById(R.id.descriptionView);
        ImageButton optionsButton = itemView.findViewById(R.id.optionsButton);

        titleView.setText(title);
        descriptionView.setText(quantity + "x / $" + value);

        optionsButton.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, ItemActivity.class);
            intent.putExtra("USERNAME", username).putExtra("ID", id);
            startActivity(intent);
        });

        inventoryList.addView(itemView);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.topbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_account) {
            Intent intent = new Intent(InventoryActivity.this, AccountActivity.class);
            startActivity(intent);
        } else if (id == R.id.action_search) {

        }

        return super.onOptionsItemSelected(item);
    }
}