package com.rifaldi.PelajarTaskManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            final int paddingLeft = mainView.getPaddingLeft();
            final int paddingTop = mainView.getPaddingTop();
            final int paddingRight = mainView.getPaddingRight();
            final int paddingBottom = mainView.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        paddingLeft + systemBars.left,
                        paddingTop + systemBars.top,
                        paddingRight + systemBars.right,
                        paddingBottom + systemBars.bottom
                );
                return insets;
            });
        }

        TextInputEditText etPassword = findViewById(R.id.et_password);
        etPassword.setText("abc123");
        Button btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String enteredPassword = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            Log.d(TAG, "Login attempt initiated");

            if ("abc123".equals(enteredPassword)) {
                Log.i(TAG, "Login successful. Launching MainActivity.");
                Toast.makeText(LoginActivity.this, R.string.msg_login_success, Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Log.w(TAG, "Login failed: incorrect password");
                Toast.makeText(LoginActivity.this, R.string.msg_login_failed, Toast.LENGTH_SHORT).show();
                etPassword.setError(getString(R.string.msg_login_failed));
            }
        });
    }
}
