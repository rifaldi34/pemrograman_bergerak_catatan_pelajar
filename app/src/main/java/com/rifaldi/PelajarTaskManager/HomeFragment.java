package com.rifaldi.PelajarTaskManager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private static final String PREFS_NAME = "notes_pref";
    private static final String KEY_NOTES = "notes_list";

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
        // Recalculate statistics when returning to Home fragment
        updateDashboardStats();
    }

    private void updateDashboardStats() {
        if (getActivity() == null) return;

        // 1. Greet logged-in user
        String username = "Pelajar";
        if (getActivity().getIntent() != null) {
            String intentUser = getActivity().getIntent().getStringExtra("USERNAME");
            if (intentUser != null && !intentUser.isEmpty()) {
                username = intentUser;
            }
        }
        tvWelcome.setText("Selamat Datang, " + username + "!");

        // 2. Load notes list to calculate statistics
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String notesJson = sharedPreferences.getString(KEY_NOTES, null);

        int totalTasks = 0;
        int starredTasks = 0;
        int highPriorityTasks = 0;

        if (notesJson != null) {
            try {
                JSONArray jsonArray = new JSONArray(notesJson);
                totalTasks = jsonArray.length();
                for (int i = 0; i < jsonArray.length(); i++) {
                    Note note = Note.fromJson(jsonArray.getString(i));
                    if (note != null) {
                        if (note.isStarred()) {
                            starredTasks++;
                        }
                        if ("High".equalsIgnoreCase(note.getPriority())) {
                            highPriorityTasks++;
                        }
                    }
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing saved notes JSON for stats", e);
            }
        }

        // 3. Update text views
        tvStatTotal.setText(String.valueOf(totalTasks));
        tvStatStarred.setText(String.valueOf(starredTasks));
        tvStatHigh.setText(String.valueOf(highPriorityTasks));
    }
}
