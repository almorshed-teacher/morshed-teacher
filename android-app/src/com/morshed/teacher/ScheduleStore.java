package com.morshed.teacher;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class ScheduleStore {
    public static final String PREF = "mr_native";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static boolean saveJson(Context c, String json) {
        try {
            JSONObject o = new JSONObject(json);
            String oldBell = p(c).getString("bell", "0");
            String oldTimes = p(c).getString("times", "{}");
            String oldLessons = p(c).getString("lessons", "{}");
            JSONObject t0 = o.optJSONObject("times");
            JSONObject l0 = o.optJSONObject("lessons");
            String nBell = o.optString("bell", "0");
            String nTimes = t0 != null ? t0.toString() : "{}";
            String nLessons = l0 != null ? l0.toString() : "{}";
            if (nBell.equals(oldBell) && nTimes.equals(oldTimes) && nLessons.equals(oldLessons)) return false;
            SharedPreferences.Editor e = p(c).edit();
            e.putString("bell", o.optString("bell", "0"));
            JSONObject t = o.optJSONObject("times");
            JSONObject l = o.optJSONObject("lessons");
            e.putString("times", t != null ? t.toString() : "{}");
            e.putString("lessons", l != null ? l.toString() : "{}");
            e.putLong("synced_at", System.currentTimeMillis());
            e.apply();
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

    /** returns {subject, class} or null */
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
