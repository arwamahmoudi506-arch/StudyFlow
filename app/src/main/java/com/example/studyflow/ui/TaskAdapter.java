package com.example.studyflow.ui;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.Util;
import com.example.studyflow.data.Subject;
import com.example.studyflow.data.Task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    public interface Listener {
        void onToggle(Task t, boolean done);
        void onLongClick(Task t);
    }

    private final Listener listener;
    private List<Task> tasks = new ArrayList<>();
    private final Map<Integer, Subject> subjects = new HashMap<>();

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Task> t, List<Subject> subs) {
        tasks = t == null ? new ArrayList<>() : t;
        subjects.clear();
        if (subs != null) for (Subject s : subs) subjects.put(s.id, s);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Task t = tasks.get(position);
        Subject s = subjects.get(t.subjectId);
        String[] prio = {"Low", "Medium", "High"};

        h.title.setText(t.title);
        int flags = h.title.getPaintFlags();
        h.title.setPaintFlags(t.done ? (flags | Paint.STRIKE_THRU_TEXT_FLAG)
                : (flags & ~Paint.STRIKE_THRU_TEXT_FLAG));

        String sub = (s == null ? "General" : s.name) + " • " + Util.format(t.deadline)
                + " • " + prio[Math.max(0, Math.min(2, t.priority - 1))];
        if (!t.done && t.deadline < Util.dayStart(System.currentTimeMillis())) sub += " • OVERDUE";
        h.sub.setText(sub);

        h.bar.setBackgroundColor(s == null ? Color.GRAY : s.color);

        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(t.done);
        h.check.setOnCheckedChangeListener((b, checked) -> listener.onToggle(t, checked));
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, sub;
        final CheckBox check;
        final View bar;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.title);
            sub = v.findViewById(R.id.sub);
            check = v.findViewById(R.id.check);
            bar = v.findViewById(R.id.bar);
        }
    }
}
