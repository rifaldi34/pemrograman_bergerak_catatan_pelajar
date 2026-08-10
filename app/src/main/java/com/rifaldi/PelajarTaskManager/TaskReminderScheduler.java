package com.rifaldi.PelajarTaskManager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.rifaldi.PelajarTaskManager.data.TaskEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskReminderScheduler {
    private static final String TAG = "TaskReminderScheduler";

    public static void scheduleTaskReminder(Context context, TaskEntity task) {
        if (task == null || task.getDate() == null || task.getDate().trim().isEmpty()) {
            return;
        }

        long triggerAtMillis = parseDateToMillis(task.getDate().trim());
        if (triggerAtMillis <= System.currentTimeMillis()) {
            Log.d(TAG, "Reminder date is in the past, skipping alarm for task ID: " + task.getId());
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, TaskReminderReceiver.class);
        intent.putExtra(TaskReminderReceiver.EXTRA_TASK_ID, task.getId());
        intent.putExtra(TaskReminderReceiver.EXTRA_TASK_TITLE, task.getTitle());
        intent.putExtra(TaskReminderReceiver.EXTRA_TASK_DESC, task.getDescription());

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, task.getId(), intent, flags);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
            Log.d(TAG, "Successfully scheduled alarm for task ID: " + task.getId() + " at millis: " + triggerAtMillis);
        } catch (SecurityException e) {
            Log.w(TAG, "Exact alarm permission missing, falling back to setAndAllowWhileIdle", e);
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public static void cancelTaskReminder(Context context, int taskId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, TaskReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, taskId, intent, flags);
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
        Log.d(TAG, "Cancelled alarm for task ID: " + taskId);
    }

    private static long parseDateToMillis(String dateStr) {
        SimpleDateFormat formatWithTime = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        try {
            Date date = formatWithTime.parse(dateStr);
            if (date != null) return date.getTime();
        } catch (Exception ignored) {
        }

        SimpleDateFormat formatJustDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date date = formatJustDate.parse(dateStr);
            if (date != null) return date.getTime();
        } catch (Exception ignored) {
        }

        return -1;
    }
}
