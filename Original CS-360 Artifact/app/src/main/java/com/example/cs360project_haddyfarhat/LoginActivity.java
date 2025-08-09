package com.example.cs360project_haddyfarhat;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "Preferences";
    private static final String PROCESSED_KEY = "welcome_settings_processed";

    private UserDatabase userDatabase;
    private EditText usernameText, passwordText;
    private Toast toastMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.login_screen);

        userDatabase = new UserDatabase(this);

        usernameText = findViewById(R.id.usernameText);
        passwordText = findViewById(R.id.passwordText);

        TextView typeToggle = findViewById(R.id.typeToggle);
        Button loginButton = findViewById(R.id.loginButton);

        typeToggle.setOnClickListener(v -> {
            goToRegistration();
        });

        loginButton.setOnClickListener(v -> {
            attemptLogin();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void attemptLogin() {
        String username = usernameText.getText().toString();
        String password = passwordText.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            return;
        }

        boolean doesUserExist = userDatabase.validateUser(username, password);

        if (doesUserExist) {
            SharedPreferences preferences = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
            boolean settingsProcessed = preferences.getBoolean(PROCESSED_KEY, false);
            Class<?> nextActivity;

            if (settingsProcessed) {
                nextActivity = InventoryActivity.class;
            } else {
                nextActivity = WelcomeActivity.class;
            }

            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, nextActivity);
            intent.putExtra("USERNAME", username);

            startActivity(intent);
            finish();
        } else {
            if (toastMessage == null) {
                toastMessage = Toast.makeText(this, "Invalid login", Toast.LENGTH_SHORT);
            }

            toastMessage.show();
        }
    }
    
    public void goToRegistration() {
        Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
        startActivity(intent);
    }
}