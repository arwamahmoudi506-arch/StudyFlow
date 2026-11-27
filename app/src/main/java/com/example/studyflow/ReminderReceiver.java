package com.example.studyflow;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.studyflow.data.AppDatabase;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final Context app = context.getApplicationContext();
        final PendingResult result = goAsync();
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                if (Session.isLoggedIn(app)) NotificationHelper.showReminder(app);
            } finally {
                result.finish();
            }
        });
    }
}
