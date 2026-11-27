package com.example.studyflow.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.studyflow.LoginActivity;
import com.example.studyflow.NotificationHelper;
import com.example.studyflow.R;
import com.example.studyflow.Session;
import com.example.studyflow.Util;
import com.example.studyflow.api.ApiClient;
import com.example.studyflow.api.Quote;
import com.example.studyflow.api.WeatherResponse;
import com.example.studyflow.data.AppDatabase;
import com.example.studyflow.data.Exam;
import com.example.studyflow.data.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);
        Context ctx = requireContext();

        TextView tvGreeting = v.findViewById(R.id.tvGreeting);
        TextView tvDate = v.findViewById(R.id.tvDate);
        TextView tvExam = v.findViewById(R.id.tvNextExam);
        TextView tvDaysBig = v.findViewById(R.id.tvDaysBig);
        TextView tvDaysLabel = v.findViewById(R.id.tvDaysLabel);
        TextView tvTasks = v.findViewById(R.id.tvTasks);
        TextView tvWeather = v.findViewById(R.id.tvWeather);
        TextView tvQuote = v.findViewById(R.id.tvQuote);

        tvGreeting.setText("Hello, " + Session.name(ctx));
        tvDate.setText(new SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(new Date()));

        AppDatabase db = AppDatabase.getInstance(ctx);

        // ---- Dark / light mode toggle
        Button btnTheme = v.findViewById(R.id.btnTheme);
        boolean isDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        btnTheme.setText(isDark ? "Light mode" : "Dark mode");
        btnTheme.setOnClickListener(x -> {
            int newMode = isDark ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
            ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)
                    .edit().putInt("night_mode", newMode).apply();
            AppCompatDelegate.setDefaultNightMode(newMode);
        });

        // ---- Test notification button (handy for the demo)
        v.findViewById(R.id.btnNotify).setOnClickListener(x -> {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(ctx, "Allow notifications for StudyFlow in the phone settings",
                        Toast.LENGTH_LONG).show();
                return;
            }
            Context app = ctx.getApplicationContext();
            AppDatabase.databaseExecutor.execute(() -> NotificationHelper.showReminder(app));
            Toast.makeText(ctx, "Reminder sent: check the notification bar", Toast.LENGTH_SHORT).show();
        });

        // ---- Logout
        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            Session.logout(ctx);
            Intent i = new Intent(ctx, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        // ---- Next exam
        db.examDao().getAll().observe(getViewLifecycleOwner(), exams -> {
            Exam next = null;
            for (Exam e : exams) {
                if (Util.daysBetween(System.currentTimeMillis(), e.date) >= 0) {
                    next = e;
                    break;
                }
            }
            if (next == null) {
                tvExam.setText("No upcoming exam");
                tvDaysBig.setText("-");
                tvDaysLabel.setText("add one in Planner");
            } else {
                int d = Util.daysBetween(System.currentTimeMillis(), next.date);
                tvExam.setText(next.title + "\n" + Util.format(next.date));
                tvDaysBig.setText(d == 0 ? "!" : String.valueOf(d));
                tvDaysLabel.setText(d == 0 ? "TODAY" : (d == 1 ? "day left" : "days left"));
            }
        });

        // ---- Tasks summary
        db.taskDao().getAll().observe(getViewLifecycleOwner(), (List<Task> tasks) -> {
            int pending = 0, overdue = 0;
            long today = Util.dayStart(System.currentTimeMillis());
            for (Task t : tasks) {
                if (!t.done) {
                    pending++;
                    if (t.deadline < today) overdue++;
                }
            }
            tvTasks.setText(pending + " pending, " + overdue + " overdue");
        });

        // ---- Weather API
        ApiClient.get().weather().enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, @NonNull Response<WeatherResponse> r) {
                if (!isAdded() || r.body() == null || r.body().current == null) return;
                double temp = r.body().current.temperature;
                int code = r.body().current.weathercode;
                String advice;
                if ((code >= 51 && code <= 67) || code >= 80) {
                    advice = "Rainy day: perfect for studying at home.";
                } else if (temp > 30) {
                    advice = "Very hot: study in the cool hours and drink water.";
                } else {
                    advice = "Nice weather: take a short walk after your session.";
                }
                tvWeather.setText(Math.round(temp) + "°C in Sidi Bouzid\n" + advice);
            }

            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, @NonNull Throwable t) {
                if (isAdded()) tvWeather.setText("Weather unavailable (offline)");
            }
        });

        // ---- Quote API
        ApiClient.get().randomQuote().enqueue(new Callback<List<Quote>>() {
            @Override
            public void onResponse(@NonNull Call<List<Quote>> call, @NonNull Response<List<Quote>> r) {
                if (!isAdded() || r.body() == null || r.body().isEmpty()) return;
                Quote q = r.body().get(0);
                tvQuote.setText("\"" + q.q + "\"\n- " + q.a);
            }

            @Override
            public void onFailure(@NonNull Call<List<Quote>> call, @NonNull Throwable t) {
                if (isAdded()) tvQuote.setText("Keep going, one session at a time.");
            }
        });
        return v;
    }
}
