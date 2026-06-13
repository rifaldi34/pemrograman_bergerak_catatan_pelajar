package com.rifaldi.PelajarTaskManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private String username;
    private String status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // Get extras from Intent
        username = getIntent().getStringExtra("USERNAME");
        status = getIntent().getStringExtra("STATUS");

        if (username == null) username = "Guest";
        if (status == null) status = "User";

        TextView tvUsername = findViewById(R.id.tv_username);
        TextView tvStatus = findViewById(R.id.tv_status);
        Button btnLogout = findViewById(R.id.btn_logout);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);

        tvUsername.setText("Pengguna: " + username);
        tvStatus.setText("Status: " + status);

        // Logout action
        btnLogout.setOnClickListener(v -> {
            Log.i(TAG, "User logging out");
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Bottom Navigation listener
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.navigation_tasks) {
                selectedFragment = new TaskFragment();
            } else if (itemId == R.id.navigation_admin) {
                selectedFragment = AdminPanelFragment.newInstance(status);
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Default layout selection (HomeFragment)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }
}