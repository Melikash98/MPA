package com.melikash98.mpa.Class;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PendingBookingStore {
    private final SharedPreferences prefs;

    public PendingBookingStore(@NonNull Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences("pending_booking", Context.MODE_PRIVATE);
    }

    public void save(String id, String uid, String date, String start, int duration) {
        prefs.edit()
                .putString("id", id)
                .putString("uid", uid)
                .putString("date", date)
                .putString("start", start)
                .putInt("duration", duration)
                .apply();
    }

    @Nullable
    public String getId() {
        return prefs.getString("id", null);
    }

    @Nullable
    public String getUid() {
        return prefs.getString("uid", null);
    }

    @Nullable
    public String getDate() {
        return prefs.getString("date", null);
    }

    @Nullable
    public String getStart() {
        return prefs.getString("start", null);
    }

    public int getDuration() {
        return prefs.getInt("duration", 0);
    }

    public boolean hasData() {
        return getId() != null && getDate() != null && getStart() != null && getDuration() > 0;
    }

    public void clearData() {
        prefs.edit().remove("date").remove("start").remove("duration").apply();
    }

    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
