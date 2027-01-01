package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

/** تخزين محلي لجدول الحصص ومواعيدها — المرحلة الجاية هتملاه من السيرفر */
public class ScheduleStore {
    public static final String PREF = "mr_native_schedule";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static boolean saveJson(Context c, String json) {
        try {
            JSONObject o = new JSONObject(json);
            JSONObject t = o.optJSONObject("times");
            JSONObject l = o.optJSONObject("lessons");
            String nBell = o.optString("bell", "0");
            String nTimes = t != null ? t.toString() : "{}";
            String nLessons = l != null ? l.toString() : "{}";
            if (nBell.equals(p(c).getString("bell", "0"))
                    && nTimes.equals(p(c).getString("times", "{}"))
                    && nLessons.equals(p(c).getString("lessons", "{}"))) return false;
            p(c).edit()
                    .putString("bell", nBell)
                    .putString("times", nTimes)
                    .putString("lessons", nLessons)
                    .putLong("synced_at", System.currentTimeMillis())
                    .apply();
            return true;
        } catch (Exception ex) { }
        return false;
    }

    public static boolean bellOn(Context c) {
        return "1".equals(p(c).getString("bell", "0"));
    }

    public static String timeFor(Context c, int period) {
        try {
            JSONObject t = new JSONObject(p(c).getString("times", "{}"));
            JSONObject x = t.optJSONObject(String.valueOf(period));
            if (x == null) return null;
            String f = x.optString("f", "");
            return f.length() >= 4 ? f : null;
        } catch (Exception e) { return null; }
    }

    /** {subject, class} أو null */
    public static String[] lesson(Context c, int dow, int period) {
        try {
            JSONObject L = new JSONObject(p(c).getString("lessons", "{}"));
            JSONObject x = L.optJSONObject(dow + "|" + period);
            if (x == null) return null;
            String s = x.optString("s", "");
            if (s.length() == 0) return null;
            return new String[]{ s, x.optString("c", "") };
        } catch (Exception e) { return null; }
    }

    public static long syncedAt(Context c) {
        return p(c).getLong("synced_at", 0L);
    }
}
