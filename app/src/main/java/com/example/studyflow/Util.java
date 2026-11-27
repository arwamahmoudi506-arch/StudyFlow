package com.example.studyflow;

import android.app.DatePickerDialog;
import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Util {

    public static final int[] PALETTE = {
            0xFFE53935, 0xFF8E24AA, 0xFF3949AB, 0xFF039BE5,
            0xFF00897B, 0xFF7CB342, 0xFFFB8C00, 0xFF6D4C41
    };

    public interface DateCallback { void onDate(long ms); }

    public static long dayStart(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long addDays(long t, int days) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.add(Calendar.DAY_OF_YEAR, days);
        return dayStart(c.getTimeInMillis());
    }

    public static int daysBetween(long from, long to) {
        return (int) Math.round((dayStart(to) - dayStart(from)) / 86400000.0);
    }

    public static String format(long t) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(t));
    }

    public static String formatTime(long ms) {
        long s = ms / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d", s / 60, s % 60);
    }

    public static void pickDate(Context ctx, long initial, DateCallback cb) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(initial);
        new DatePickerDialog(ctx, (view, y, m, d) -> {
            Calendar r = Calendar.getInstance();
            r.set(y, m, d, 0, 0, 0);
            r.set(Calendar.MILLISECOND, 0);
            cb.onDate(r.getTimeInMillis());
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }
}
