package com.example.studyflow.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
import com.example.studyflow.data.Exam;
import com.example.studyflow.data.Subject;
import com.example.studyflow.data.Task;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class PlannerFragment extends Fragment {

    private AppDatabase db;
    private ExamAdapter adapter;
    private ChipGroup chips;
    private List<Subject> subjects = new ArrayList<>();
    private List<Exam> exams = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_planner, container, false);
        db = AppDatabase.getInstance(requireContext());
        chips = v.findViewById(R.id.chips);

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExamAdapter(e -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete exam?")
                .setMessage(e.title + "\n(its generated revision tasks will be removed)")
                .setPositiveButton("Delete", (d, w) -> AppDatabase.databaseExecutor.execute(() -> {
                    db.taskDao().deleteAutoForExam(e.id);
                    db.examDao().delete(e);
                }))
                .setNegativeButton("Cancel", null)
                .show());
        rv.setAdapter(adapter);

        db.subjectDao().getAll().observe(getViewLifecycleOwner(), list -> {
            subjects = list;
            drawChips();
            adapter.setData(exams, subjects);
        });
        db.examDao().getAll().observe(getViewLifecycleOwner(), list -> {
            exams = list;
            adapter.setData(exams, subjects);
        });

        v.findViewById(R.id.btnSubject).setOnClickListener(x -> showSubjectDialog());
        v.findViewById(R.id.btnExam).setOnClickListener(x -> showExamDialog());
        v.findViewById(R.id.btnPlan).setOnClickListener(x -> generatePlan());
        return v;
    }

    private void drawChips() {
        chips.removeAllViews();
        for (Subject s : subjects) {
            Chip chip = new Chip(requireContext());
            String[] lvl = {"easy", "medium", "hard"};
            chip.setText(s.name + " (" + lvl[Math.max(0, Math.min(2, s.difficulty - 1))] + ")");
            chip.setChipBackgroundColor(ColorStateList.valueOf(s.color));
            chip.setTextColor(Color.WHITE);
            chip.setCloseIconTint(ColorStateList.valueOf(Color.WHITE));
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(x -> new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete subject?")
                    .setMessage(s.name)
                    .setPositiveButton("Delete", (d, w) ->
                            AppDatabase.databaseExecutor.execute(() -> db.subjectDao().delete(s)))
                    .setNegativeButton("Cancel", null)
                    .show());
            chips.addView(chip);
        }
    }

    private LinearLayout newBox(Context c) {
        int p = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(p, p, p, 0);
        return box;
    }

    private void showSubjectDialog() {
        Context c = requireContext();
        LinearLayout box = newBox(c);
        EditText name = new EditText(c);
        name.setHint("Subject name (e.g. Math)");
        box.addView(name);
        Spinner diff = new Spinner(c);
        diff.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Easy", "Medium", "Hard"}));
        diff.setSelection(1);
        box.addView(diff);

        new MaterialAlertDialogBuilder(c)
                .setTitle("New subject")
                .setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) {
                        Toast.makeText(c, "Name is empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Subject s = new Subject();
                    s.name = n;
                    s.difficulty = diff.getSelectedItemPosition() + 1;
                    s.color = Util.PALETTE[subjects.size() % Util.PALETTE.length];
                    AppDatabase.databaseExecutor.execute(() -> db.subjectDao().insert(s));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showExamDialog() {
        Context c = requireContext();
        if (subjects.isEmpty()) {
            Toast.makeText(c, "Add a subject first", Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout box = newBox(c);
        EditText title = new EditText(c);
        title.setHint("Exam title (e.g. Midterm)");
        box.addView(title);

        List<String> names = new ArrayList<>();
        for (Subject s : subjects) names.add(s.name);
        Spinner subj = new Spinner(c);
        subj.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item, names));
        box.addView(subj);

        long[] date = {Util.addDays(System.currentTimeMillis(), 14)};
        Button dateBtn = new Button(c);
        dateBtn.setText("Date: " + Util.format(date[0]));
        dateBtn.setOnClickListener(x -> Util.pickDate(c, date[0], ms -> {
            date[0] = ms;
            dateBtn.setText("Date: " + Util.format(ms));
        }));
        box.addView(dateBtn);

        new MaterialAlertDialogBuilder(c)
                .setTitle("New exam")
                .setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    Subject s = subjects.get(subj.getSelectedItemPosition());
                    Exam e = new Exam();
                    String t = title.getText().toString().trim();
                    e.title = t.isEmpty() ? "Exam " + s.name : t;
                    e.subjectId = s.id;
                    e.date = date[0];
                    AppDatabase.databaseExecutor.execute(() -> db.examDao().insert(e));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Smart plan: harder subjects get more revision sessions, spread evenly before the exam
    private void generatePlan() {
        AppDatabase.databaseExecutor.execute(() -> {
            List<Subject> subs = db.subjectDao().getAllNow();
            List<Exam> allExams = db.examDao().getAllNow();
            long now = System.currentTimeMillis();
            int created = 0;

            for (Exam e : allExams) {
                Subject s = null;
                for (Subject x : subs) if (x.id == e.subjectId) s = x;

                int days = Util.daysBetween(now, e.date);
                if (days < 2) continue;

                int difficulty = s == null ? 2 : s.difficulty;
                int sessions = difficulty == 3 ? 5 : (difficulty == 2 ? 3 : 2);
                sessions = Math.min(sessions, days - 1);

                db.taskDao().deleteAutoForExam(e.id);
                for (int i = 0; i < sessions; i++) {
                    int offset = 1 + (i * (days - 1)) / sessions;
                    Task t = new Task();
                    t.title = "Revise " + (s == null ? e.title : s.name) + " (" + (i + 1) + "/" + sessions + ")";
                    t.subjectId = e.subjectId;
                    t.examId = e.id;
                    t.deadline = Util.addDays(now, offset);
                    t.priority = difficulty;
                    t.done = false;
                    db.taskDao().insert(t);
                    created++;
                }
            }

            final int total = created;
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                        total == 0 ? "No exam needs a plan (add an exam at least 2 days away)"
                                : total + " revision sessions added to Tasks",
                        Toast.LENGTH_LONG).show());
            }
        });
    }
}
