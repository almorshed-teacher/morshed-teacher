package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;

/** إعدادات التطبيق: الاسم + نغمة الرنة */
public class Prefs {
    public static final String FILE = "mr_app_native";
    public static final String KEY_ONBOARDED = "onboarded_v1";
    public static final String KEY_RINGTONE = "ringtone_uri";
    public static final String KEY_NAME = "teacher_name";
    public static final String KEY_FONT = "font_step";
    public static final String KEY_SOUNDS = "sounds_muted";
    public static final String KEY_READ = "read_mode";
    public static final String KEY_LANG = "lang_on";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean onboarded(Context c) {
        return p(c).getBoolean(KEY_ONBOARDED, false);
    }

    public static void setOnboarded(Context c) {
        p(c).edit().putBoolean(KEY_ONBOARDED, true).apply();
    }

    public static String name(Context c) {
        String s = p(c).getString(KEY_NAME, "");
        return s == null ? "" : s.trim();
    }

    public static void setName(Context c, String name) {
        p(c).edit().putString(KEY_NAME, name == null ? "" : name.trim()).apply();
    }

    /** ٠ .. ٥٠ خطوة، الافتراضي ١٠ = ١٠٠٪ */
    public static int fontStep(Context c) {
        return p(c).getInt(KEY_FONT, 10);
    }

    public static void setFontStep(Context c, int step) {
        if (step < 0) step = 0;
        if (step > 50) step = 50;
        p(c).edit().putInt(KEY_FONT, step).apply();
    }

    public static float fontScale(Context c) {
        return 0.9f + fontStep(c) * 0.01f;
    }

    public static boolean soundsMuted(Context c) {
        return p(c).getBoolean(KEY_SOUNDS, false);
    }

    public static void setSoundsMuted(Context c, boolean v) {
        p(c).edit().putBoolean(KEY_SOUNDS, v).apply();
    }

    public static boolean readMode(Context c) {
        return p(c).getBoolean(KEY_READ, false);
    }

    public static void setReadMode(Context c, boolean v) {
        p(c).edit().putBoolean(KEY_READ, v).apply();
    }

    public static boolean langOn(Context c) {
        return p(c).getBoolean(KEY_LANG, false);
    }

    public static void setLangOn(Context c, boolean v) {
        p(c).edit().putBoolean(KEY_LANG, v).apply();
    }

    public static String ringtoneString(Context c) {
        String s = p(c).getString(KEY_RINGTONE, "");
        return s == null ? "" : s;
    }

    public static void setRingtone(Context c, String uri) {
        p(c).edit().putString(KEY_RINGTONE, uri == null ? "" : uri).apply();
    }

    /** الرنة اللي هتشتغل: نغمة الموبايل المختارة، ولو مفيش، الجرس المدمج */
    public static Uri soundUri(Context c) {
        String s = ringtoneString(c);
        if (s.length() > 0) {
            try { return Uri.parse(s); } catch (Exception e) { }
        }
        return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.bell);
    }

    public static String ringtoneLabel(Context c) {
        String s = ringtoneString(c);
        if (s.length() == 0) return "جرس التطبيق";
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
        if (s.length() == 0) return "default";
        return Integer.toHexString(s.hashCode());
    }
}
