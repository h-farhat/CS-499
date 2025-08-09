package com.example.cs360project_haddyfarhat;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegistrationActivity extends AppCompatActivity {
    private UserDatabase userDatabase;
    private EditText usernameText, passwordText, confirmText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.register_screen);

        userDatabase = new UserDatabase(this);

        usernameText = findViewById(R.id.usernameText);
        passwordText = findViewById(R.id.passwordText);
        confirmText = findViewById(R.id.confirmText);

        TextView typeToggle = findViewById(R.id.typeToggle);
        Button registerButton = findViewById(R.id.registerButton);

        typeToggle.setOnClickListener(v -> {
            goToLogin();
        });

        registerButton.setOnClickListener(v -> {
            attemptRegister();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void attemptRegister() {
        String username = usernameText.getText().toString();
        String password = passwordText.getText().toString();
        String confirm = confirmText.getText().toString();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userDatabase.createUser(username, password)) {
            Toast.makeText(this, "Account registered successfully", Toast.LENGTH_SHORT).show();
            goToLogin();
        }
    }

    public void goToLogin() {
        Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}