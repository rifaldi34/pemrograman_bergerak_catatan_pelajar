package com.rifaldi.PelajarTaskManager;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsFragment extends Fragment {
    private static final String PREFS_NAME = "settings_pref";
    private static final String KEY_USERNAME = "nama_pengguna";
    private static final String KEY_NOTIFICATION = "status_notifikasi";

    private TextInputEditText etUsername;
    private SwitchMaterial swNotification;
    private Button btnSaveSettings;
    private Button btnTestNotification;
    private Button btnStartBgTask;
    private Button btnOpenAbout;
    private ProgressBar pbSyncLoading;
    private TextView tvSyncStatus;

    private SharedPreferences sharedPreferences;
    private boolean pendingInstantTest = false;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(getContext(), "Izin notifikasi diberikan!", Toast.LENGTH_SHORT).show();
                    if (pendingInstantTest) {
                        pendingInstantTest = false;
                        sendTestNotification();
                    } else {
                        startBackgroundTask();
                    }
                } else {
                    Toast.makeText(getContext(), "Izin notifikasi ditolak.", Toast.LENGTH_SHORT).show();
                    if (!pendingInstantTest) {
                        startBackgroundTask();
                    }
                    pendingInstantTest = false;
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        etUsername = view.findViewById(R.id.et_settings_username);
        swNotification = view.findViewById(R.id.sw_settings_notification);
        btnSaveSettings = view.findViewById(R.id.btn_save_settings);
        btnTestNotification = view.findViewById(R.id.btn_test_notification);
        btnStartBgTask = view.findViewById(R.id.btn_start_bg_task);
        btnOpenAbout = view.findViewById(R.id.btn_open_about);
        pbSyncLoading = view.findViewById(R.id.pb_sync_loading);
        tvSyncStatus = view.findViewById(R.id.tv_sync_status);

        if (getActivity() != null) {
            sharedPreferences = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            loadSettings();
        }

        btnSaveSettings.setOnClickListener(v -> saveSettings());

        btnTestNotification.setOnClickListener(v -> {
            pendingInstantTest = true;
            checkPermissionAndExecute(this::sendTestNotification);
        });

        btnStartBgTask.setOnClickListener(v -> {
            pendingInstantTest = false;
            checkPermissionAndExecute(this::startBackgroundTask);
        });

        if (btnOpenAbout != null) {
            btnOpenAbout.setOnClickListener(v -> {
                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new AboutFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }

        return view;
    }

    private void checkPermissionAndExecute(Runnable action) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                action.run();
            }
        } else {
            action.run();
        }
    }

    private void loadSettings() {
        String savedUser = sharedPreferences.getString(KEY_USERNAME, "");
        if (savedUser.isEmpty() && getActivity() != null && getActivity().getIntent() != null) {
            savedUser = getActivity().getIntent().getStringExtra("USERNAME");
        }
        if (savedUser == null || savedUser.isEmpty()) {
            savedUser = "Pelajar";
        }
        boolean isNotifEnabled = sharedPreferences.getBoolean(KEY_NOTIFICATION, true);

        etUsername.setText(savedUser);
        swNotification.setChecked(isNotifEnabled);
    }

    private void saveSettings() {
        String newUsername = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        boolean isNotifEnabled = swNotification.isChecked();

        if (newUsername.isEmpty()) {
            Toast.makeText(getContext(), "Nama Pengguna tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USERNAME, newUsername);
        editor.putBoolean(KEY_NOTIFICATION, isNotifEnabled);
        editor.apply();

        Toast.makeText(getContext(), "Pengaturan berhasil disimpan!", Toast.LENGTH_SHORT).show();
    }

    private void sendTestNotification() {
        if (getContext() == null) return;

        boolean isEnabled = sharedPreferences.getBoolean(KEY_NOTIFICATION, true);
        if (!isEnabled) {
            Toast.makeText(getContext(), "Status Notifikasi sedang OFF! Aktifkan terlebih dahulu.", Toast.LENGTH_LONG).show();
            return;
        }

        boolean sent = NotificationHelper.showNotification(
                requireContext(),
                "Sinkronisasi Berhasil",
                "Semua aktivitas berhasil diperbarui."
        );

        if (sent) {
            Toast.makeText(getContext(), "Notifikasi berhasil dikirim!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Gagal mengirim notifikasi. Periksa izin notifikasi perangkat Anda.", Toast.LENGTH_LONG).show();
        }
    }

    private void startBackgroundTask() {
        btnStartBgTask.setEnabled(false);
        pbSyncLoading.setProgress(0);
        pbSyncLoading.setVisibility(View.VISIBLE);
        tvSyncStatus.setText("Sinkronisasi berjalan (0%)...");
        tvSyncStatus.setVisibility(View.VISIBLE);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            for (int i = 1; i <= 10; i++) {
                try {
                    Thread.sleep(500); // 10 steps of 500ms = 5000ms total
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                final int progress = i * 10;
                mainHandler.post(() -> {
                    if (isAdded()) {
                        pbSyncLoading.setProgress(progress);
                        tvSyncStatus.setText("Sinkronisasi berjalan (" + progress + "%)...");
                    }
                });
            }

            mainHandler.post(() -> {
                if (getContext() != null && isAdded()) {
                    pbSyncLoading.setVisibility(View.GONE);
                    tvSyncStatus.setVisibility(View.GONE);
                    btnStartBgTask.setEnabled(true);

                    Toast.makeText(getContext(), "Sinkronisasi Selesai!", Toast.LENGTH_SHORT).show();

                    NotificationHelper.showNotification(
                            requireContext(),
                            "Sinkronisasi Berhasil",
                            "Semua aktivitas berhasil diperbarui."
                    );
                }
            });
        });
    }
}
