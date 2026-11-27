package com.example.studyflow;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Apply the theme the user chose last time (default: follow the phone)
        SharedPreferences p = getSharedPreferences("settings", MODE_PRIVATE);
        int mode = p.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
