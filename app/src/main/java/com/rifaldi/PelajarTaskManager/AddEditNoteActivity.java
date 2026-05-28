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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class AddEditNoteActivity extends AppCompatActivity {
    private static final String TAG = "AddEditNoteActivity";
    public static final String EXTRA_NOTE = "com.rifaldi.PelajarTaskManager.EXTRA_NOTE";

    private TextInputEditText etTitle;
    private TextInputEditText etContent;
    private RadioButton rbLow, rbHigh;
    private CheckBox cbStarred;
    private SwitchMaterial swReminder;
    private LinearLayout layoutPickers;
    private TextView tvReminderDisplay;

    private Note existingNote;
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

        // Check if editing an existing note
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_NOTE)) {
            existingNote = (Note) intent.getSerializableExtra(EXTRA_NOTE);
            if (existingNote != null) {
                isEditMode = true;
                tvFormTitle.setText(R.string.title_edit_note);
                populateForm(existingNote);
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
        btnSave.setOnClickListener(v -> saveNote());

        // Cancel Button Action
        btnCancel.setOnClickListener(v -> handleCancel());

        // Register the modern back gesture callback
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Put your custom back logic here
                handleCancel();
            }
        });
    }

    private void populateForm(Note note) {
        etTitle.setText(note.getTitle());
        etContent.setText(note.getContent());
        cbStarred.setChecked(note.isStarred());
        
        if ("High".equals(note.getPriority())) {
            rbHigh.setChecked(true);
        } else {
            rbLow.setChecked(true);
        }

        if (note.getReminder() != null && !note.getReminder().isEmpty()) {
            swReminder.setChecked(true);
            layoutPickers.setVisibility(View.VISIBLE);
            tvReminderDisplay.setText(note.getReminder());
            
            // Attempt to split date and time for pickers
            String[] parts = note.getReminder().split(" ");
            if (parts.length == 2) {
                selectedDate = parts[0];
                selectedTime = parts[1];
            }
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

    private void saveNote() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String content = etContent.getText() != null ? etContent.getText().toString().trim() : "";
        boolean isStarred = cbStarred.isChecked();
        String priority = rbHigh.isChecked() ? "High" : "Low";
        
        String reminder = "";
        if (swReminder.isChecked()) {
            reminder = tvReminderDisplay.getText().toString();
            if (reminder.isEmpty()) {
                Toast.makeText(this, "Please pick both Date and Time for reminder", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = isEditMode ? existingNote.getId() : UUID.randomUUID().toString();
        Note note = new Note(id, title, content, priority, isStarred, reminder);
        
        Log.i(TAG, "Saving note ID: " + id);
        
        Intent data = new Intent();
        data.putExtra(EXTRA_NOTE, note);
        setResult(RESULT_OK, data);
        finish();
    }

    private void handleCancel() {
        if (hasDataChanged()) {
            new AlertDialog.Builder(this)
                    .setTitle("Discard Changes")
                    .setMessage(R.string.confirm_discard_msg)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        Log.d(TAG, "Discard changes confirmed by user");
                        finish();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
        } else {
            finish();
        }
    }

    private boolean hasDataChanged() {
        String title = etTitle.getText() != null ? etTitle.getText().toString() : "";
        String content = etContent.getText() != null ? etContent.getText().toString() : "";

        if (!isEditMode) {
            // In creation mode, any text entry counts as a change
            return !title.isEmpty() || !content.isEmpty();
        }

        // In edit mode, check if current values differ from the original note
        boolean basicInfoChanged = !title.equals(existingNote.getTitle())
                || !content.equals(existingNote.getContent())
                || cbStarred.isChecked() != existingNote.isStarred();

        boolean priorityChanged = (rbHigh.isChecked() && !"High".equals(existingNote.getPriority()))
                || (rbLow.isChecked() && !"Low".equals(existingNote.getPriority()));

        boolean reminderStatus = existingNote.getReminder() != null && !existingNote.getReminder().isEmpty();
        boolean reminderChanged = swReminder.isChecked() != reminderStatus;

        return basicInfoChanged || priorityChanged || reminderChanged;
    }


    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Activity starting");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity resuming");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity pausing");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Activity stopping");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity destroying");
    }
}
