package com.rifaldi.PelajarTaskManager;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.rifaldi.PelajarTaskManager.data.AppDatabase;
import com.rifaldi.PelajarTaskManager.data.TaskEntity;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.Executors;

public class AddEditNoteActivity extends AppCompatActivity {
    private static final String TAG = "AddEditNoteActivity";
    public static final String EXTRA_TASK = "com.rifaldi.PelajarTaskManager.EXTRA_TASK";
    public static final String EXTRA_NOTE = EXTRA_TASK;

    private TextInputEditText etTitle;
    private TextInputEditText etContent;
    private RadioButton rbLow, rbHigh;
    private CheckBox cbStarred;
    private SwitchMaterial swReminder;
    private LinearLayout layoutPickers;
    private TextView tvReminderDisplay;

    private TaskEntity existingTask;
    private boolean isEditMode = false;
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);
        Log.d(TAG, "onCreate: Activity started");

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

        // Bind Views
        TextView tvFormTitle = findViewById(R.id.tv_form_title);
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        rbLow = findViewById(R.id.rb_low);
        rbHigh = findViewById(R.id.rb_high);
        cbStarred = findViewById(R.id.cb_starred);
        swReminder = findViewById(R.id.sw_reminder);
        layoutPickers = findViewById(R.id.layout_pickers);
        Button btnDate = findViewById(R.id.btn_date);
        Button btnTime = findViewById(R.id.btn_time);
        tvReminderDisplay = findViewById(R.id.tv_reminder_display);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnCancel = findViewById(R.id.btn_cancel);

        // Check if editing an existing task
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_TASK)) {
            existingTask = (TaskEntity) intent.getSerializableExtra(EXTRA_TASK);
            if (existingTask != null) {
                isEditMode = true;
                tvFormTitle.setText(R.string.title_edit_note);
                populateForm(existingTask);
            }
        }

        // Toggle Pickers visibility based on Switch
        swReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.d(TAG, "Reminder switch checked status: " + isChecked);
            if (isChecked) {
                layoutPickers.setVisibility(View.VISIBLE);
            } else {
                layoutPickers.setVisibility(View.GONE);
                selectedDate = "";
                selectedTime = "";
                tvReminderDisplay.setText("");
            }
        });

        // Setup Date Picker
        btnDate.setOnClickListener(v -> showDatePicker());

        // Setup Time Picker
        btnTime.setOnClickListener(v -> showTimePicker());

        // Save Button Action
        btnSave.setOnClickListener(v -> saveTask());

        // Cancel Button Action
        btnCancel.setOnClickListener(v -> handleCancel());

        // Register back gesture callback
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleCancel();
            }
        });
    }

    private void populateForm(TaskEntity task) {
        etTitle.setText(task.getTitle());
        etContent.setText(task.getDescription());
        cbStarred.setChecked(task.isStarred());

        if ("High".equalsIgnoreCase(task.getPriority())) {
            rbHigh.setChecked(true);
        } else {
            rbLow.setChecked(true);
        }

        if (task.getDate() != null && !task.getDate().isEmpty()) {
            swReminder.setChecked(true);
            layoutPickers.setVisibility(View.VISIBLE);
            tvReminderDisplay.setText(task.getDate());

            String[] parts = task.getDate().split(" ");
            if (parts.length >= 1) selectedDate = parts[0];
            if (parts.length >= 2) selectedTime = parts[1];
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                    updateReminderText();
                }, year, month, day);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute1) -> {
                    selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute1);
                    updateReminderText();
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void updateReminderText() {
        if (!selectedDate.isEmpty() && !selectedTime.isEmpty()) {
            String reminderText = selectedDate + " " + selectedTime;
            tvReminderDisplay.setText(reminderText);
        } else if (!selectedDate.isEmpty()) {
            tvReminderDisplay.setText(selectedDate);
        }
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etContent.getText() != null ? etContent.getText().toString().trim() : "";
        boolean isStarred = cbStarred.isChecked();
        String priority = rbHigh.isChecked() ? "High" : "Low";

        String dateStr = "";
        if (swReminder.isChecked()) {
            dateStr = tvReminderDisplay.getText().toString();
            if (dateStr.isEmpty()) {
                Toast.makeText(this, "Pilih tanggal dan waktu pengingat", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (title.isEmpty()) {
            etTitle.setError("Judul harus diisi");
            Toast.makeText(this, "Judul aktivitas tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        TaskEntity task = isEditMode ? existingTask : new TaskEntity(title, description, dateStr, priority, isStarred);
        task.setTitle(title);
        task.setDescription(description);
        task.setDate(dateStr);
        task.setPriority(priority);
        task.setStarred(isStarred);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (isEditMode) {
                AppDatabase.getInstance(getApplicationContext()).taskDao().update(task);
            } else {
                long insertedId = AppDatabase.getInstance(getApplicationContext()).taskDao().insert(task);
                task.setId((int) insertedId);
            }

            // Schedule real alarm notification for date/time if set
            TaskReminderScheduler.scheduleTaskReminder(getApplicationContext(), task);

            runOnUiThread(() -> {
                Intent data = new Intent();
                data.putExtra(EXTRA_TASK, task);
                setResult(RESULT_OK, data);
                finish();
            });
        });
    }

    private void handleCancel() {
        if (hasDataChanged()) {
            new AlertDialog.Builder(this)
                    .setTitle("Batalkan Perubahan")
                    .setMessage(R.string.confirm_discard_msg)
                    .setPositiveButton(R.string.yes, (dialog, which) -> finish())
                    .setNegativeButton(R.string.no, null)
                    .show();
        } else {
            finish();
        }
    }

    private boolean hasDataChanged() {
        String title = etTitle.getText() != null ? etTitle.getText().toString() : "";
        String description = etContent.getText() != null ? etContent.getText().toString() : "";

        if (!isEditMode) {
            return !title.isEmpty() || !description.isEmpty();
        }

        boolean basicInfoChanged = !title.equals(existingTask.getTitle())
                || !description.equals(existingTask.getDescription())
                || cbStarred.isChecked() != existingTask.isStarred();

        boolean priorityChanged = (rbHigh.isChecked() && !"High".equalsIgnoreCase(existingTask.getPriority()))
                || (rbLow.isChecked() && !"Low".equalsIgnoreCase(existingTask.getPriority()));

        boolean dateStatus = existingTask.getDate() != null && !existingTask.getDate().isEmpty();
        boolean dateChanged = swReminder.isChecked() != dateStatus;

        return basicInfoChanged || priorityChanged || dateChanged;
    }
}
