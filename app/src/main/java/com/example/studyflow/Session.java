package com.example.studyflow;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Local account stored on the phone. The password is never saved, only its SHA-256 hash.
public class Session {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("auth", Context.MODE_PRIVATE);
    }

    public static boolean hasAccount(Context c) {
        return prefs(c).contains("hash");
    }

    public static boolean isLoggedIn(Context c) {
        return prefs(c).getBoolean("logged_in", false);
    }

    public static String name(Context c) {
        return prefs(c).getString("name", "");
    }

    public static void register(Context c, String name, String password) {
        prefs(c).edit()
                .putString("name", name)
                .putString("hash", hash(name, password))
                .putBoolean("logged_in", true)
                .apply();
    }

    public static boolean login(Context c, String name, String password) {
        SharedPreferences sp = prefs(c);
        String savedName = sp.getString("name", "");
        String savedHash = sp.getString("hash", "");
        if (savedName.equalsIgnoreCase(name) && hash(savedName, password).equals(savedHash)) {
            sp.edit().putBoolean("logged_in", true).apply();
            return true;
        }
        return false;
    }

    public static void logout(Context c) {
        prefs(c).edit().putBoolean("logged_in", false).apply();
    }

    private static String hash(String name, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest((name.toLowerCase() + ":" + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }
}
