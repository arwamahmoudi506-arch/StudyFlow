package com.example.studyflow.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.example.studyflow.data.AppDatabase;
import com.example.studyflow.data.Subject;
import com.example.studyflow.data.SubjectTotal;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatsFragment extends Fragment {

    private BarChart chart;
    private TextView tvTotal;
    private List<Subject> subjects;
    private List<SubjectTotal> totals;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_stats, container, false);
        chart = v.findViewById(R.id.chart);
        tvTotal = v.findViewById(R.id.tvTotal);
        AppDatabase db = AppDatabase.getInstance(requireContext());

        db.subjectDao().getAll().observe(getViewLifecycleOwner(), list -> {
            subjects = list;
            refresh();
        });
        db.sessionDao().totals().observe(getViewLifecycleOwner(), list -> {
            totals = list;
            refresh();
        });
        return v;
    }

    private void refresh() {
        if (subjects == null || totals == null) return;

        Map<Integer, Integer> map = new HashMap<>();
        for (SubjectTotal t : totals) map.put(t.subjectId, t.total);

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int sum = 0;
        int i = 0;
        for (Subject s : subjects) {
            int minutes = map.containsKey(s.id) ? map.get(s.id) : 0;
            entries.add(new BarEntry(i, minutes / 60f));
            labels.add(s.name);
            colors.add(s.color);
            sum += minutes;
            i++;
        }
        tvTotal.setText(String.format(Locale.getDefault(), "Total: %dh %02dmin", sum / 60, sum % 60));

        if (entries.isEmpty()) {
            chart.clear();
            return;
        }

        int tc = MaterialColors.getColor(chart, com.google.android.material.R.attr.colorOnSurface);
        BarDataSet set = new BarDataSet(entries, "Hours studied");
        set.setColors(colors);
        set.setValueTextColor(tc);
        set.setValueTextSize(12f);
        chart.setData(new BarData(set));

        XAxis x = chart.getXAxis();
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setGranularity(1f);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setTextColor(tc);
        x.setDrawGridLines(false);

        chart.getAxisLeft().setTextColor(tc);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setTextColor(tc);
        chart.getDescription().setEnabled(false);
        chart.animateY(600);
        chart.invalidate();
    }
}
