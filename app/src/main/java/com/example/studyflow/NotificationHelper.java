package com.example.studyflow;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.studyflow.data.AppDatabase;
import com.example.studyflow.data.Exam;
import com.example.studyflow.data.Task;

import java.util.Calendar;
import java.util.List;

public class NotificationHelper {

    public static final String CHANNEL_ID = "studyflow_reminders";

    public static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    "Exam and study reminders", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Reminders about upcoming exams and tasks");
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    // Two reminders every day: 8:00 (morning) and 18:00 (evening)
    public static void scheduleDaily(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        int[] hours = {8, 18};
        for (int i = 0; i < hours.length; i++) {
            Intent intent = new Intent(c, ReminderReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(c, 1000 + i, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hours[i]);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY, pi);
        }
    }

    // Must be called on a background thread (it reads the database)
    public static void showReminder(Context c) {
        createChannel(c);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        AppDatabase db = AppDatabase.getInstance(c);
        List<Exam> exams = db.examDao().getAllNow();
        List<Task> tasks = db.taskDao().getAllNow();
        long now = System.currentTimeMillis();
        long today = Util.dayStart(now);

        StringBuilder sb = new StringBuilder();
        int urgentExams = 0;
        for (Exam e : exams) {
            int d = Util.daysBetween(now, e.date);
            if (d >= 0 && d <= 7) {
                sb.append("Exam: ").append(e.title)
                        .append(d == 0 ? " is TODAY" : (d == 1 ? " is tomorrow" : " in " + d + " days"))
                        .append("\n");
                urgentExams++;
            }
        }
        int dueToday = 0, overdue = 0;
        for (Task t : tasks) {
            if (t.done) continue;
            if (t.deadline < today) overdue++;
            else if (t.deadline < today + 86400000L) dueToday++;
        }
        if (dueToday > 0) sb.append(dueToday).append(" task(s) to finish today\n");
        if (overdue > 0) sb.append(overdue).append(" overdue task(s)\n");
        if (sb.length() == 0) sb.append("No exam this week. A 25 min focus session keeps you ahead!");

        String text = sb.toString().trim();
        String firstLine = text.contains("\n") ? text.substring(0, text.indexOf("\n")) : text;
        String title = urgentExams > 0 ? "Exam coming up" : "Study time";

        Intent open = new Intent(c, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(firstLine)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(c).notify(1, b.build());
    }
}
