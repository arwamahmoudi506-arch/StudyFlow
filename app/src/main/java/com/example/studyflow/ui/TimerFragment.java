package com.example.studyflow.ui;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.example.studyflow.Util;
import com.example.studyflow.data.AppDatabase;
import com.example.studyflow.data.StudySession;
import com.example.studyflow.data.Subject;

import java.util.ArrayList;
import java.util.List;

public class TimerFragment extends Fragment {

    private static final int FOCUS_MIN = 25;
    private static final int BREAK_MIN = 5;

    private AppDatabase db;
    private Spinner spinner;
    private TextView tvTime, tvMode;
    private Button btnStart, btnMode;
    private List<Subject> subjects = new ArrayList<>();
    private CountDownTimer timer;
    private boolean running = false;
    private boolean focus = true;
    private long remaining;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_timer, container, false);
        db = AppDatabase.getInstance(requireContext());
        spinner = v.findViewById(R.id.spinnerSubject);
        tvTime = v.findViewById(R.id.tvTime);
        tvMode = v.findViewById(R.id.tvMode);
        btnStart = v.findViewById(R.id.btnStart);
        btnMode = v.findViewById(R.id.btnMode);

        db.subjectDao().getAll().observe(getViewLifecycleOwner(), list -> {
            int sel = spinner.getSelectedItemPosition();
            subjects = list;
            List<String> names = new ArrayList<>();
            for (Subject s : list) names.add(s.name);
            spinner.setAdapter(new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_dropdown_item, names));
            if (sel >= 0 && sel < names.size()) spinner.setSelection(sel);
        });

        btnStart.setOnClickListener(x -> {
            if (running) stopTimer(false); else startTimer();
        });
        btnMode.setOnClickListener(x -> {
            if (running) {
                Toast.makeText(requireContext(), "Stop the timer first", Toast.LENGTH_SHORT).show();
                return;
            }
            focus = !focus;
            resetDisplay();
        });
        resetDisplay();
        return v;
    }

    private void resetDisplay() {
        tvMode.setText(focus ? "FOCUS" : "BREAK");
        tvTime.setText(Util.formatTime((focus ? FOCUS_MIN : BREAK_MIN) * 60000L));
        btnStart.setText("Start");
        btnMode.setText(focus ? "Switch to break (" + BREAK_MIN + " min)"
                : "Switch to focus (" + FOCUS_MIN + " min)");
        tvTime.setKeepScreenOn(false);
    }

    private void startTimer() {
        if (focus && subjects.isEmpty()) {
            Toast.makeText(requireContext(), "Add a subject first (Planner tab)", Toast.LENGTH_LONG).show();
            return;
        }
        running = true;
        btnStart.setText("Stop");
        tvTime.setKeepScreenOn(true);
        final long total = (focus ? FOCUS_MIN : BREAK_MIN) * 60000L;
        remaining = total;
        timer = new CountDownTimer(total, 1000) {
            @Override
            public void onTick(long ms) {
                remaining = ms;
                tvTime.setText(Util.formatTime(ms));
            }

            @Override
            public void onFinish() {
                stopTimer(true);
            }
        }.start();
    }

    private void stopTimer(boolean completed) {
        if (timer != null) timer.cancel();
        running = false;
        if (focus) {
            long doneMs = completed ? FOCUS_MIN * 60000L : FOCUS_MIN * 60000L - remaining;
            int minutes = (int) (doneMs / 60000L);
            if (minutes >= 1) logSession(minutes);
        }
        if (completed) {
            Toast.makeText(requireContext(),
                    focus ? "Focus done! Take a break." : "Break over. Back to work!",
                    Toast.LENGTH_LONG).show();
            focus = !focus;
        }
        resetDisplay();
    }

    private void logSession(int minutes) {
        int pos = spinner.getSelectedItemPosition();
        if (pos < 0 || pos >= subjects.size()) return;
        StudySession s = new StudySession();
        s.subjectId = subjects.get(pos).id;
        s.minutes = minutes;
        s.date = System.currentTimeMillis();
        AppDatabase.databaseExecutor.execute(() -> db.sessionDao().insert(s));
        Toast.makeText(requireContext(), minutes + " min saved", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        running = false;
    }
}
