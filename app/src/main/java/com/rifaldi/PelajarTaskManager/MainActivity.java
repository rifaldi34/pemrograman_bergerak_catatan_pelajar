package com.rifaldi.PelajarTaskManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "notes_pref";
    private static final String KEY_NOTES = "notes_list";

    private final List<Note> noteList = new ArrayList<>();
    private NoteAdapter adapter;
    private RecyclerView rvNotes;
    private LinearLayout layoutEmpty;
    private int selectedNotePosition = -1;

    private final ActivityResultLauncher<Intent> addEditNoteLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Note note = (Note) result.getData().getSerializableExtra(AddEditNoteActivity.EXTRA_NOTE);
                    if (note != null) {
                        handleNoteSaveResult(note);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate: MainActivity initialized");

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

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rvNotes = findViewById(R.id.rv_notes);
        layoutEmpty = findViewById(R.id.layout_empty);
        FloatingActionButton fabAddNote = findViewById(R.id.fab_add_note);

        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter();
        rvNotes.setAdapter(adapter);

        loadNotesFromPreferences();

        fabAddNote.setOnClickListener(v -> {
            Log.d(TAG, "FAB clicked: launching AddEditNoteActivity");
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            addEditNoteLauncher.launch(intent);
        });

        registerForContextMenu(rvNotes);
    }

    private void handleNoteSaveResult(Note savedNote) {
        int existingIndex = -1;
        for (int i = 0; i < noteList.size(); i++) {
            if (noteList.get(i).getId().equals(savedNote.getId())) {
                existingIndex = i;
                break;
            }
        }

        if (existingIndex >= 0) {
            noteList.set(existingIndex, savedNote);
            Toast.makeText(this, "Catatan berhasil diperbarui", Toast.LENGTH_SHORT).show();
        } else {
            noteList.add(savedNote);
            Toast.makeText(this, "Catatan berhasil disimpan", Toast.LENGTH_SHORT).show();
        }

        saveNotesToPreferences();
        updateUIState();
    }

    private void updateUIState() {
        if (noteList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvNotes.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvNotes.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    private void saveNotesToPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        JSONArray jsonArray = new JSONArray();
        for (Note note : noteList) {
            jsonArray.put(note.toJson());
        }
        editor.putString(KEY_NOTES, jsonArray.toString());
        editor.apply();
        Log.d(TAG, "Saved " + noteList.size() + " notes to SharedPreferences");
    }

    private void loadNotesFromPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String notesJson = sharedPreferences.getString(KEY_NOTES, null);
        noteList.clear();
        if (notesJson != null) {
            try {
                JSONArray jsonArray = new JSONArray(notesJson);
                for (int i = 0; i < jsonArray.length(); i++) {
                    Note note = Note.fromJson(jsonArray.getString(i));
                    if (note != null) {
                        noteList.add(note);
                    }
                }
                Log.d(TAG, "Loaded " + noteList.size() + " notes from SharedPreferences");
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing saved notes JSON", e);
            }
        }
        updateUIState();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, 1, Menu.NONE, R.string.menu_logout);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) {
            Log.i(TAG, "Keluar dari aplikasi");
            Intent logoutIntent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(logoutIntent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Pilih Aksi");
        menu.add(Menu.NONE, 11, Menu.NONE, R.string.menu_share);
        menu.add(Menu.NONE, 12, Menu.NONE, R.string.menu_delete);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedNotePosition < 0 || selectedNotePosition >= noteList.size()) {
            return super.onContextItemSelected(item);
        }

        Note note = noteList.get(selectedNotePosition);

        if (item.getItemId() == 11) {
            Log.i(TAG, "Membagikan catatan: " + note.getId());
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, note.getTitle());
            shareIntent.putExtra(Intent.EXTRA_TEXT, note.getTitle() + "\n\n" + note.getContent() +
                    (note.getReminder().isEmpty() ? "" : "\n\nPengingat: " + note.getReminder()));
            startActivity(Intent.createChooser(shareIntent, getString(R.string.menu_share)));
            return true;
        } else if (item.getItemId() == 12) {
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Catatan")
                    .setMessage(R.string.confirm_delete_msg)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        Log.i(TAG, "Menghapus catatan: " + note.getId());
                        noteList.remove(selectedNotePosition);
                        saveNotesToPreferences();
                        updateUIState();
                        Toast.makeText(MainActivity.this, "Catatan dihapus", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

        @NonNull
        @Override
        public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
            return new NoteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
            Note note = noteList.get(position);
            holder.tvTitle.setText(note.getTitle());
            holder.tvContentPreview.setText(note.getContent());

            holder.ivStar.setVisibility(note.isStarred() ? View.VISIBLE : View.GONE);

            holder.tvPriorityBadge.setText(note.getPriority() + " Prioritas");
            if ("High".equals(note.getPriority())) {
                holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_high);
            } else {
                holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low);
            }

            if (note.getReminder() != null && !note.getReminder().isEmpty()) {
                holder.tvReminderTime.setText("Pengingat: " + note.getReminder());
                holder.tvReminderTime.setVisibility(View.VISIBLE);
            } else {
                holder.tvReminderTime.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Log.d(TAG, "Membuka editor catatan: " + note.getId());
                Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
                intent.putExtra(AddEditNoteActivity.EXTRA_NOTE, note);
                addEditNoteLauncher.launch(intent);
            });

            holder.itemView.setOnLongClickListener(v -> {
                selectedNotePosition = holder.getAdapterPosition();
                Log.d(TAG, "Catatan di-tekan lama pada posisi: " + selectedNotePosition);
                return false;
            });
        }

        @Override
        public int getItemCount() {
            return noteList.size();
        }

        class NoteViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle;
            TextView tvContentPreview;
            ImageView ivStar;
            TextView tvPriorityBadge;
            TextView tvReminderTime;

            public NoteViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_title);
                tvContentPreview = itemView.findViewById(R.id.tv_content_preview);
                ivStar = itemView.findViewById(R.id.iv_star);
                tvPriorityBadge = itemView.findViewById(R.id.tv_priority_badge);
                tvReminderTime = itemView.findViewById(R.id.tv_reminder_time);
            }
        }
    }
}