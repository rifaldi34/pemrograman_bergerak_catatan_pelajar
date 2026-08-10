package com.rifaldi.PelajarTaskManager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class AdminPanelFragment extends Fragment {
    private static final String ARG_STATUS = "STATUS";
    private static final String PREFS_NAME = "notes_pref";
    private static final String KEY_NOTES = "notes_list";

    public static AdminPanelFragment newInstance(String status) {
        AdminPanelFragment fragment = new AdminPanelFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_panel, container, false);

        LinearLayout layoutAdmin = view.findViewById(R.id.layout_admin_content);
        LinearLayout layoutRestricted = view.findViewById(R.id.layout_restricted_content);
        Button btnClearDatabase = view.findViewById(R.id.btn_clear_database);

        String status = "";
        if (getArguments() != null) {
            status = getArguments().getString(ARG_STATUS, "");
        }

        if ("Admin".equalsIgnoreCase(status)) {
            layoutAdmin.setVisibility(View.VISIBLE);
            layoutRestricted.setVisibility(View.GONE);

            // Set up DB cleaning logic
            btnClearDatabase.setOnClickListener(v -> {
                if (getContext() == null) return;
                new AlertDialog.Builder(getContext())
                        .setTitle("Hapus Semua Catatan")
                        .setMessage("Apakah Anda yakin ingin menghapus semua catatan yang tersimpan di database?")
                        .setPositiveButton("Ya, Hapus", (dialog, which) -> {
                            java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                                com.rifaldi.PelajarTaskManager.data.AppDatabase.getInstance(getContext()).taskDao().deleteAll();
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        SharedPreferences sharedPreferences = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                                        sharedPreferences.edit().remove(KEY_NOTES).apply();
                                        Toast.makeText(getContext(), "Seluruh database aktivitas berhasil dikosongkan!", Toast.LENGTH_LONG).show();
                                    });
                                }
                            });
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            });
        } else {
            layoutAdmin.setVisibility(View.GONE);
            layoutRestricted.setVisibility(View.VISIBLE);
        }

        return view;
    }
}
