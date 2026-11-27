package com.example.studyflow.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.Util;
import com.example.studyflow.data.AppDatabase;
import com.example.studyflow.data.Subject;
import com.example.studyflow.data.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class TasksFragment extends Fragment {

    private AppDatabase db;
    private TaskAdapter adapter;
    private List<Subject> subjects = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tasks, container, false);
        db = AppDatabase.getInstance(requireContext());

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onToggle(Task t, boolean done) {
                t.done = done;
                AppDatabase.databaseExecutor.execute(() -> db.taskDao().update(t));
            }

            @Override
            public void onLongClick(Task t) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Delete task?")
                        .setMessage(t.title)
                        .setPositiveButton("Delete", (d, w) ->
                                AppDatabase.databaseExecutor.execute(() -> db.taskDao().delete(t)))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);

        db.subjectDao().getAll().observe(getViewLifecycleOwner(), list -> {
            subjects = list;
            adapter.setData(tasks, subjects);
        });
        db.taskDao().getAll().observe(getViewLifecycleOwner(), list -> {
            tasks = list;
            adapter.setData(tasks, subjects);
        });

        v.findViewById(R.id.fab).setOnClickListener(x -> showAddDialog());
        return v;
    }

    private void showAddDialog() {
        Context c = requireContext();
        if (subjects.isEmpty()) {
            Toast.makeText(c, "Add a subject first (Planner tab)", Toast.LENGTH_LONG).show();
            return;
        }
        int p = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(p, p, p, 0);

        EditText title = new EditText(c);
        title.setHint("Task title");
        box.addView(title);

        List<String> names = new ArrayList<>();
        for (Subject s : subjects) names.add(s.name);
        Spinner subj = new Spinner(c);
        subj.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item, names));
        box.addView(subj);

        Spinner prio = new Spinner(c);
        prio.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Low priority", "Medium priority", "High priority"}));
        prio.setSelection(1);
        box.addView(prio);

        long[] date = {Util.addDays(System.currentTimeMillis(), 1)};
        Button dateBtn = new Button(c);
        dateBtn.setText("Deadline: " + Util.format(date[0]));
        dateBtn.setOnClickListener(x -> Util.pickDate(c, date[0], ms -> {
            date[0] = ms;
            dateBtn.setText("Deadline: " + Util.format(ms));
        }));
        box.addView(dateBtn);

        new MaterialAlertDialogBuilder(c)
                .setTitle("New task")
                .setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    String name = title.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(c, "Title is empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Task t = new Task();
                    t.title = name;
                    t.subjectId = subjects.get(subj.getSelectedItemPosition()).id;
                    t.priority = prio.getSelectedItemPosition() + 1;
                    t.deadline = date[0];
                    t.done = false;
                    AppDatabase.databaseExecutor.execute(() -> db.taskDao().insert(t));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
