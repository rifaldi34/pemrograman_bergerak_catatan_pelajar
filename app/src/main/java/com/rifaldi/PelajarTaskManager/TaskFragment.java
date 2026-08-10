package com.rifaldi.PelajarTaskManager;

import android.app.Activity;
import android.content.Intent;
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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.rifaldi.PelajarTaskManager.data.AppDatabase;
import com.rifaldi.PelajarTaskManager.data.TaskEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class TaskFragment extends Fragment {
    private static final String TAG = "TaskFragment";

    private final List<TaskEntity> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private RecyclerView rvNotes;
    private LinearLayout layoutEmpty;
    private int selectedTaskPosition = -1;

    private final ActivityResultLauncher<Intent> addEditTaskLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadTasksFromDatabase();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_task, container, false);

        rvNotes = view.findViewById(R.id.rv_notes);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        FloatingActionButton fabAddNote = view.findViewById(R.id.fab_add_note);

        rvNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TaskAdapter();
        rvNotes.setAdapter(adapter);

        loadTasksFromDatabase();

        fabAddNote.setOnClickListener(v -> {
            Log.d(TAG, "FAB clicked: launching AddEditNoteActivity");
            Intent intent = new Intent(getActivity(), AddEditNoteActivity.class);
            addEditTaskLauncher.launch(intent);
        });

        registerForContextMenu(rvNotes);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasksFromDatabase();
    }

    private void loadTasksFromDatabase() {
        if (getContext() == null) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            List<TaskEntity> tasks = AppDatabase.getInstance(requireContext()).taskDao().getAllTasks();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    taskList.clear();
                    taskList.addAll(tasks);
                    updateUIState();
                });
            }
        });
    }

    private void updateUIState() {
        if (taskList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvNotes.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvNotes.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Pilih Aksi");
        menu.add(Menu.NONE, 11, Menu.NONE, R.string.menu_share);
        menu.add(Menu.NONE, 12, Menu.NONE, R.string.menu_delete);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedTaskPosition < 0 || selectedTaskPosition >= taskList.size()) {
            return super.onContextItemSelected(item);
        }

        TaskEntity task = taskList.get(selectedTaskPosition);

        if (item.getItemId() == 11) {
            Log.i(TAG, "Membagikan aktivitas: " + task.getId());
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, task.getTitle());
            shareIntent.putExtra(Intent.EXTRA_TEXT, task.getTitle() + "\n\n" + task.getDescription() +
                    (task.getDate() == null || task.getDate().isEmpty() ? "" : "\n\nTanggal: " + task.getDate()));
            startActivity(Intent.createChooser(shareIntent, getString(R.string.menu_share)));
            selectedTaskPosition = -1;
            return true;
        } else if (item.getItemId() == 12) {
            if (getContext() == null) return super.onContextItemSelected(item);
            new AlertDialog.Builder(getContext())
                    .setTitle("Hapus Aktivitas")
                    .setMessage(R.string.confirm_delete_msg)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            TaskReminderScheduler.cancelTaskReminder(requireContext(), task.getId());
                            AppDatabase.getInstance(requireContext()).taskDao().delete(task);
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    Toast.makeText(getContext(), "Aktivitas dihapus", Toast.LENGTH_SHORT).show();
                                    loadTasksFromDatabase();
                                });
                            }
                        });
                        selectedTaskPosition = -1;
                    })
                    .setNegativeButton(R.string.no, (dialog, which) -> selectedTaskPosition = -1)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

        @NonNull
        @Override
        public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
            return new TaskViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
            TaskEntity task = taskList.get(position);
            holder.tvTitle.setText(task.getTitle());
            holder.tvContentPreview.setText(task.getDescription());

            holder.ivStar.setVisibility(task.isStarred() ? View.VISIBLE : View.GONE);

            holder.tvPriorityBadge.setText(task.getPriority() + " Prioritas");
            if ("High".equalsIgnoreCase(task.getPriority())) {
                holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_high);
            } else {
                holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low);
            }

            if (task.getDate() != null && !task.getDate().isEmpty()) {
                holder.tvReminderTime.setText("Tanggal: " + task.getDate());
                holder.tvReminderTime.setVisibility(View.VISIBLE);
            } else {
                holder.tvReminderTime.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Log.d(TAG, "Membuka editor aktivitas: " + task.getId());
                Intent intent = new Intent(getActivity(), AddEditNoteActivity.class);
                intent.putExtra(AddEditNoteActivity.EXTRA_TASK, task);
                addEditTaskLauncher.launch(intent);
            });

            holder.itemView.setOnLongClickListener(v -> {
                selectedTaskPosition = holder.getAdapterPosition();
                Log.d(TAG, "Aktivitas ditekan lama pada posisi: " + selectedTaskPosition);
                return false;
            });
        }

        @Override
        public int getItemCount() {
            return taskList.size();
        }

        class TaskViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle;
            TextView tvContentPreview;
            ImageView ivStar;
            TextView tvPriorityBadge;
            TextView tvReminderTime;

            public TaskViewHolder(@NonNull View itemView) {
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
