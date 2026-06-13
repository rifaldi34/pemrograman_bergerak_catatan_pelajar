package com.rifaldi.PelajarTaskManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        TextInputEditText etUsername = findViewById(R.id.et_reg_username);
        TextInputEditText etPassword = findViewById(R.id.et_reg_password);
        Spinner spStatus = findViewById(R.id.sp_reg_status);
        Button btnRegister = findViewById(R.id.btn_register);
        TextView tvBackToLogin = findViewById(R.id.tv_back_to_login);

        // Populate Spinner with "Admin" and "User"
        String[] statusItems = new String[]{"Admin", "User"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        // Register button action
        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            String status = spStatus.getSelectedItem().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Username dan Sandi tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save user credentials
            SharedPreferences prefs = getSharedPreferences("registered_users", MODE_PRIVATE);
            prefs.edit()
                    .putString("pass_" + username, password)
                    .putString("status_" + username, status)
                    .apply();

            Toast.makeText(RegisterActivity.this, "Registrasi berhasil sebagai " + status + "!", Toast.LENGTH_SHORT).show();

            // Return to Login screen
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Navigate back to Login screen
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
