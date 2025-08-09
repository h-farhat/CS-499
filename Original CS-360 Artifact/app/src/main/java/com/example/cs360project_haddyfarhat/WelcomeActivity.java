package com.example.cs360project_haddyfarhat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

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

public class WelcomeActivity extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "Preferences";
    private static final int SMS_REQUEST_CODE = 1;

    private static final String PROCESSED_KEY = "welcome_settings_processed";
    private static final String STOCK_KEY = "minimum_stock";
    private static final String SMS_KEY = "sms_enabled";

    SwitchMaterial smsSwitch;
    EditText stockEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.sms_request);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        boolean smsEnabled = preferences.getBoolean(SMS_KEY, false);
        int minimumStock = preferences.getInt(STOCK_KEY, 0);

        smsSwitch = findViewById(R.id.sms_switch);
        stockEdit = findViewById(R.id.minimum_stock_edit);

        Button continueButton = findViewById(R.id.continue_button);
        String username = getIntent().getStringExtra("USERNAME");

        smsSwitch.setChecked(smsEnabled);

        if (minimumStock > 0) {
            stockEdit.setText(String.valueOf(minimumStock));
        }

        smsSwitch.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (isChecked) {
                requestSMSPermission();
            }
        });

        continueButton.setOnClickListener(v -> {
            saveAndContinue(username);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void requestSMSPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS,
                            Manifest.permission.SEND_SMS},
                    SMS_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_REQUEST_CODE) {
            smsSwitch.setChecked(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
        }
    }

    public void saveAndContinue(String username) {
        SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        boolean smsEnabled = smsSwitch.isChecked();
        int minimumStock;

        if (stockEdit.getText().toString().isEmpty()) {
            minimumStock = 0;
        } else {
            minimumStock = Integer.parseInt(stockEdit.getText().toString());
        }

        editor.putBoolean(PROCESSED_KEY, true);
        editor.putBoolean(SMS_KEY, smsEnabled);
        editor.putInt(STOCK_KEY, minimumStock);
        editor.apply();

        Intent intent = new Intent(WelcomeActivity.this, InventoryActivity.class);
        intent.putExtra("USERNAME", username);

        startActivity(intent);
        finish();
    }
}
