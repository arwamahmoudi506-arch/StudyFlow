package com.example.studyflow;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.studyflow.ui.HomeFragment;
import com.example.studyflow.ui.PlannerFragment;
import com.example.studyflow.ui.StatsFragment;
import com.example.studyflow.ui.TasksFragment;
import com.example.studyflow.ui.TimerFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final Fragment[] frags = new Fragment[5];

    private final ActivityResultLauncher<String> notifPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Session.isLoggedIn(this)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left, s.top, s.right, s.bottom);
            return insets;
        });

        // Notifications: permission (Android 13+), channel and daily alarms
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        NotificationHelper.createChannel(this);
        NotificationHelper.scheduleDaily(this);

        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            frags[0] = new HomeFragment();
            frags[1] = new TasksFragment();
            frags[2] = new PlannerFragment();
            frags[3] = new TimerFragment();
            frags[4] = new StatsFragment();
            FragmentTransaction t = fm.beginTransaction();
            for (int i = 0; i < frags.length; i++) {
                t.add(R.id.container, frags[i], "f" + i);
                if (i > 0) t.hide(frags[i]);
            }
            t.commit();
        } else {
            for (int i = 0; i < frags.length; i++) frags[i] = fm.findFragmentByTag("f" + i);
        }

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            int idx = 0;
            if (id == R.id.nav_tasks) idx = 1;
            else if (id == R.id.nav_planner) idx = 2;
            else if (id == R.id.nav_timer) idx = 3;
            else if (id == R.id.nav_stats) idx = 4;
            FragmentTransaction t = getSupportFragmentManager().beginTransaction();
            for (int i = 0; i < frags.length; i++) {
                if (i == idx) t.show(frags[i]); else t.hide(frags[i]);
            }
            t.commit();
            return true;
        });
    }
}
