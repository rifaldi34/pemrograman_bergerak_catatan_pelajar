package com.rifaldi.PelajarTaskManager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class TaskReminderReceiver extends BroadcastReceiver {
    private static final String TAG = "TaskReminderReceiver";
    public static final String EXTRA_TASK_ID = "EXTRA_TASK_ID";
    public static final String EXTRA_TASK_TITLE = "EXTRA_TASK_TITLE";
    public static final String EXTRA_TASK_DESC = "EXTRA_TASK_DESC";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        int taskId = intent.getIntExtra(EXTRA_TASK_ID, -1);
        String title = intent.getStringExtra(EXTRA_TASK_TITLE);
        String desc = intent.getStringExtra(EXTRA_TASK_DESC);

        Log.d(TAG, "Scheduled reminder alarm triggered for task ID: " + taskId + ", title: " + title);

        if (title == null || title.isEmpty()) {
            title = "Pengingat Aktivitas";
        }
        if (desc == null || desc.isEmpty()) {
            desc = "Waktu aktivitas Anda telah tiba!";
        }

        NotificationHelper.showNotification(
                context,
                "Pengingat: " + title,
                desc
        );
    }
}
