package com.example.studyflow.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.Util;
import com.example.studyflow.data.Exam;
import com.example.studyflow.data.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.VH> {

    public interface Listener {
        void onLongClick(Exam e);
    }

    private final Listener listener;
    private List<Exam> exams = new ArrayList<>();
    private final Map<Integer, Subject> subjects = new HashMap<>();

    public ExamAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Exam> e, List<Subject> subs) {
        exams = e == null ? new ArrayList<>() : e;
        subjects.clear();
        if (subs != null) for (Subject s : subs) subjects.put(s.id, s);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Exam e = exams.get(position);
        Subject s = subjects.get(e.subjectId);
        h.title.setText(e.title);
        h.sub.setText((s == null ? "General" : s.name) + " • " + Util.format(e.date));
        h.bar.setBackgroundColor(s == null ? Color.GRAY : s.color);
        int days = Util.daysBetween(System.currentTimeMillis(), e.date);
        h.days.setText(days > 0 ? days + " d" : (days == 0 ? "TODAY" : "past"));
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(e);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return exams.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, sub, days;
        final View bar;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.title);
            sub = v.findViewById(R.id.sub);
            days = v.findViewById(R.id.days);
            bar = v.findViewById(R.id.bar);
        }
    }
}
