package com.example.cs360project_haddyfarhat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class AccountActivity extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "Preferences";
    private static final int SMS_REQUEST_CODE = 1;

    private static final String STOCK_KEY = "minimum_stock";
    private static final String SMS_KEY = "sms_enabled";

    SwitchMaterial smsSwitch;
    EditText stockEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.account_screen);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        boolean smsEnabled = preferences.getBoolean(SMS_KEY, false);
        int minimumStock = preferences.getInt(STOCK_KEY, 0);

        smsSwitch = findViewById(R.id.sms_switch_account);
        stockEdit = findViewById(R.id.minimum_stock_edit_account);

        Button logoutButton = findViewById(R.id.logout_button);

        smsSwitch.setChecked(smsEnabled);

        if (minimumStock > 0) {
            stockEdit.setText(String.valueOf(minimumStock));
        }

        smsSwitch.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(SMS_KEY, isChecked);
            editor.apply();

            if (isChecked && (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS},
                        SMS_REQUEST_CODE);
            }
        });

        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(AccountActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_REQUEST_CODE) {
            smsSwitch.setChecked(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        int minimumStock;

        if (stockEdit.getText().toString().isEmpty()) {
            minimumStock = 0;
        } else {
            minimumStock = Integer.parseInt(stockEdit.getText().toString());
        }

        editor.putInt(STOCK_KEY, minimumStock);
        editor.apply();

        finish();
        return true;
    }
}
