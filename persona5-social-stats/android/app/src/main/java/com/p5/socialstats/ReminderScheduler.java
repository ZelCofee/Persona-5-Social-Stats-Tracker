package com.p5.socialstats;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Agenda os lembretes recebidos do JavaScript (AndroidBridge.scheduleReminders).
 * Formato: [{"id":123,"ts":1790000000000,"title":"...","body":"..."}, ...]
 * Cada chamada SUBSTITUI tudo o que estava agendado antes.
 */
public class ReminderScheduler {
    private static final String PREFS = "p5_reminders";
    private static final String KEY = "list";

    public static void schedule(Context ctx, String json) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        cancelAll(ctx, sp.getString(KEY, "[]"));
        sp.edit().putString(KEY, json).apply();
        scheduleFromJson(ctx, json);
    }

    /** Chamado após reiniciar o aparelho ou atualizar o app. */
    public static void reschedule(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        scheduleFromJson(ctx, sp.getString(KEY, "[]"));
    }

    private static PendingIntent pi(Context ctx, int id, String title, String body) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra("id", id);
        i.putExtra("title", title);
        i.putExtra("body", body);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(ctx, id, i, flags);
    }

    private static void cancelAll(Context ctx, String oldJson) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        try {
            JSONArray a = new JSONArray(oldJson);
            for (int k = 0; k < a.length(); k++) {
                am.cancel(pi(ctx, a.getJSONObject(k).getInt("id"), "", ""));
            }
        } catch (Exception ignored) { }
    }

    private static void scheduleFromJson(Context ctx, String json) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        try {
            JSONArray a = new JSONArray(json);
            for (int k = 0; k < a.length(); k++) {
                JSONObject o = a.getJSONObject(k);
                long ts = o.getLong("ts");
                if (ts <= now) continue;
                PendingIntent p = pi(ctx, o.getInt("id"), o.optString("title"), o.optString("body"));
                setAlarm(am, ts, p);
            }
        } catch (Exception ignored) { }
    }

    private static void setAlarm(AlarmManager am, long ts, PendingIntent p) {
        try {
            boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ts, p);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ts, p); // pode atrasar alguns minutos
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ts, p);
        }
    }
}
