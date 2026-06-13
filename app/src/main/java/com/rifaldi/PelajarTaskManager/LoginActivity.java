package com.rifaldi.PelajarTaskManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Log.d(TAG, "onCreate: LoginActivity started");


        TextInputEditText etUsername = findViewById(R.id.et_username);
        TextInputEditText etPassword = findViewById(R.id.et_password);
        Spinner spStatus = findViewById(R.id.sp_status);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvGoToRegister = findViewById(R.id.tv_go_to_register);

        // Populate Spinner with "Admin" and "User"
        String[] statusItems = new String[]{"Admin", "User"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        // Handle Login action
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            String status = spStatus.getSelectedItem().toString();

            boolean isValid = false;

            if ("Admin".equals(status)) {
                if ("admin".equals(username) && "admin123".equals(password)) {
                    isValid = true;
                }
            } else if ("User".equals(status)) {
                if ("user".equals(username) && "user123".equals(password)) {
                    isValid = true;
                }
            }

            if (!isValid) {
                android.content.SharedPreferences prefs = getSharedPreferences("registered_users", MODE_PRIVATE);
                String savedPassword = prefs.getString("pass_" + username, null);
                String savedStatus = prefs.getString("status_" + username, null);
                if (savedPassword != null && savedPassword.equals(password) && savedStatus != null && savedStatus.equalsIgnoreCase(status)) {
                    isValid = true;
                }
            }

            if (isValid) {
                Toast.makeText(LoginActivity.this, "Login Berhasil sebagai " + status, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("STATUS", status);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Username, Sandi, atau Status salah!", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle navigation to RegisterActivity
        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
