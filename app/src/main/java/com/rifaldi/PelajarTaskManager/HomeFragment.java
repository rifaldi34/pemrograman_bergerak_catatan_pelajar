package com.rifaldi.PelajarTaskManager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.rifaldi.PelajarTaskManager.data.AppDatabase;
import com.rifaldi.PelajarTaskManager.data.TaskEntity;

import java.util.List;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private static final String PREFS_NAME = "settings_pref";

    private TextView tvWelcome;
    private TextView tvStatTotal;
    private TextView tvStatStarred;
    private TextView tvStatHigh;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvWelcome = view.findViewById(R.id.tv_home_welcome);
        tvStatTotal = view.findViewById(R.id.tv_stat_total);
        tvStatStarred = view.findViewById(R.id.tv_stat_starred);
        tvStatHigh = view.findViewById(R.id.tv_stat_high);

        updateDashboardStats();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboardStats();
    }

    private void updateDashboardStats() {
        if (getActivity() == null || getContext() == null) return;

        SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String username = prefs.getString("nama_pengguna", null);
        if (username == null || username.isEmpty()) {
            if (getActivity().getIntent() != null) {
                username = getActivity().getIntent().getStringExtra("USERNAME");
            }
        }
        if (username == null || username.isEmpty()) {
            username = "Pelajar";
        }
        tvWelcome.setText("Selamat Datang, " + username + "!");

        Executors.newSingleThreadExecutor().execute(() -> {
            List<TaskEntity> tasks = AppDatabase.getInstance(requireContext()).taskDao().getAllTasks();
            int totalTasks = tasks.size();
            int starredTasks = 0;
            int highPriorityTasks = 0;

            for (TaskEntity task : tasks) {
                if (task.isStarred()) starredTasks++;
                if ("High".equalsIgnoreCase(task.getPriority())) highPriorityTasks++;
            }

            final int finalTotal = totalTasks;
            final int finalStarred = starredTasks;
            final int finalHigh = highPriorityTasks;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvStatTotal.setText(String.valueOf(finalTotal));
                    tvStatStarred.setText(String.valueOf(finalStarred));
                    tvStatHigh.setText(String.valueOf(finalHigh));
                });
            }
        });
    }
}
