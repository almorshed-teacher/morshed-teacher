package com.morshed.teacher;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;

/** إعدادات التطبيق نفسه: شاشة الأذونات الأولى + نغمة الرنة المختارة */
public class Prefs {
    public static final String FILE = "mr_app";
    public static final String KEY_ONBOARDED = "onboarded_v1";
    public static final String KEY_RINGTONE = "ringtone_uri";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean onboarded(Context c) {
        return p(c).getBoolean(KEY_ONBOARDED, false);
    }

    public static void setOnboarded(Context c) {
        p(c).edit().putBoolean(KEY_ONBOARDED, true).apply();
    }

    public static String ringtoneString(Context c) {
        return p(c).getString(KEY_RINGTONE, "");
    }

    public static void setRingtone(Context c, String uri) {
        p(c).edit().putString(KEY_RINGTONE, uri == null ? "" : uri).apply();
    }

    /** الرنة اللي هتشتغل: نغمة الموبايل المختارة، ولو مفيش، الجرس المدمج */
    public static Uri soundUri(Context c) {
        String s = ringtoneString(c);
        if (s != null && s.length() > 0) {
            try { return Uri.parse(s); } catch (Exception e) { }
        }
        return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.bell);
    }

    public static String ringtoneLabel(Context c) {
        String s = ringtoneString(c);
        if (s == null || s.length() == 0) return "الجرس الافتراضي للتطبيق";
        try {
            Ringtone r = RingtoneManager.getRingtone(c, Uri.parse(s));
            String t = r != null ? r.getTitle(c) : null;
            if (t != null && t.length() > 0) return t;
        } catch (Exception e) { }
        return "نغمة من الموبايل";
    }

    /** مفتاح قصير للنغمة، عشان قناة الإشعارات تتغير لما النغمة تتغير */
    public static String ringtoneKey(Context c) {
        String s = ringtoneString(c);
        if (s == null || s.length() == 0) return "default";
        return Integer.toHexString(s.hashCode());
    }
}
