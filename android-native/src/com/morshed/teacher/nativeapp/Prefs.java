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

    public static final String KEY_STAGE = "stage";
    public static final String KEY_SUB = "subject";
    public static final String KEY_GRADE = "grade";
    public static final String KEY_TERM = "term";
    public static final String KEY_CLASSES = "classes";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean onboarded(Context c) {
        return p(c).getBoolean(KEY_ONBOARDED, false);
    }

    public static void setOnboarded(Context c) {
        p(c).edit().putBoolean(KEY_ONBOARDED, true).apply();
    }

    public static int stage(Context c) { return p(c).getInt(KEY_STAGE, 1); }

    public static void setStage(Context c, int v) { p(c).edit().putInt(KEY_STAGE, v).apply(); }

    public static int subject(Context c) { return p(c).getInt(KEY_SUB, 0); }

    public static void setSubject(Context c, int v) { p(c).edit().putInt(KEY_SUB, v).apply(); }

    public static int grade(Context c) { return p(c).getInt(KEY_GRADE, 4); }

    public static void setGrade(Context c, int v) { p(c).edit().putInt(KEY_GRADE, v).apply(); }

    public static int term(Context c) { return p(c).getInt(KEY_TERM, 1); }

    public static void setTerm(Context c, int v) { p(c).edit().putInt(KEY_TERM, v).apply(); }

    /** فصول المعلم: كل فصل «مرحلة|مادة|صف» في سطر */
    public static final String KEY_CLASSES_JSON = "mr_cls_json";

    /** فصول المعلم كمصفوفة JSON زي mr_cls في ١٢٩٩: [{s,g,c}] — بترحّل الصيغة القديمة أول مرة */
    public static org.json.JSONArray classItems(Context c) {
        org.json.JSONArray out = new org.json.JSONArray();
        try {
            String raw = p(c).getString(KEY_CLASSES_JSON, "");
            if (raw != null && raw.trim().startsWith("[")) return new org.json.JSONArray(raw);
            // ترحيل من الصيغة القديمة stage|sub|grade|sec
            String old = p(c).getString(KEY_CLASSES, "");
            if (old != null && old.trim().length() > 0) {
                for (String ln : old.split("\n")) {
                    String[] f = ln.split("\\|");
                    if (f.length < 4) continue;
                    try {
                        org.json.JSONObject o = new org.json.JSONObject();
                        o.put("s", Integer.parseInt(f[1].trim()));
                        o.put("g", Integer.parseInt(f[2].trim()));
                        o.put("c", String.valueOf(Integer.parseInt(f[3].trim())));
                        out.put(o);
                    } catch (Exception e) { }
                }
                p(c).edit().putString(KEY_CLASSES_JSON, out.toString()).remove(KEY_CLASSES).apply();
            }
        } catch (Exception e) { }
        return out;
    }

    public static void saveClassItems(Context c, org.json.JSONArray a) {
        p(c).edit().putString(KEY_CLASSES_JSON, a == null ? "[]" : a.toString()).apply();
    }

    public static void addClassItem(Context c, int sub, int grade, String sec) {
        org.json.JSONArray a = classItems(c);
        for (int i = 0; i < a.length(); i++) {
            org.json.JSONObject o = a.optJSONObject(i);
            if (o != null && o.optInt("s", -1) == sub && o.optInt("g", -1) == grade
                    && String.valueOf(o.optString("c", "")).equals(String.valueOf(sec))) return;
        }
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("s", sub);
            o.put("g", grade);
            o.put("c", sec);
            a.put(o);
        } catch (Exception e) { }
        saveClassItems(c, a);
    }

    /** سطور الفصول بالصيغة القديمة (stage|sub|grade|sec) — للتوافق مع ClassSheet */
    public static String classesRaw(Context c) {
        StringBuilder sb = new StringBuilder();
        org.json.JSONArray a = classItems(c);
        for (int i = 0; i < a.length(); i++) {
            org.json.JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            if (sb.length() > 0) sb.append("\n");
            sb.append("0|").append(o.optInt("s", 0)).append('|').append(o.optInt("g", 0))
                    .append('|').append(o.optString("c", "0"));
        }
        return sb.toString();
    }

    public static void addClass(Context c, int stage, int sub, int grade) {
        addClass(c, stage, sub, grade, 0);
    }

    /** إضافة فصل بالمادة والصف والفصل (السكشن) — زي mr_cls في ١٢٩٩ */
    public static void addClass(Context c, int stage, int sub, int grade, int sec) {
        addClassItem(c, sub, grade, String.valueOf(sec));
    }

    /** هل الفصل ده متسجل بالفعل؟ */
    public static boolean hasClass(Context c, int sub, int grade, int sec) {
        for (String x : classLines(c)) {
            String[] f = x.split("\\|");
            if (f.length < 4) continue;
            try {
                if (Integer.parseInt(f[1]) == sub && Integer.parseInt(f[2]) == grade
                        && Integer.parseInt(f[3]) == sec) return true;
            } catch (Exception e) { }
        }
        return false;
    }

    /** عدد أيام العمل: ٥ (الأحد ← الخميس) أو ٦ (السبت ← الخميس) — زي ١٢٩٩ */
    public static final String KEY_WORKDAYS = "work_days";
    public static final String KEY_EDIT_CLASS = "edit_class";

    public static int workDays(Context c) {        return p(c).getInt(KEY_WORKDAYS, 5) == 6 ? 6 : 5;
    }

    public static void setWorkDays(Context c, int n) {
        p(c).edit().putInt(KEY_WORKDAYS, n == 6 ? 6 : 5).apply();
    }

    /** فصول المعلم كسطور مش فاضية */
    public static java.util.List<String> classLines(Context c) {
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        String[] parts = classesRaw(c).split("\n");
        for (String x : parts) if (x != null && x.trim().length() > 0) out.add(x.trim());
        return out;
    }

    public static void saveClasses(Context c, java.util.List<String> list) {
        org.json.JSONArray a = new org.json.JSONArray();
        for (String x : list) {
            if (x == null || x.trim().length() == 0) continue;
            String[] f = x.split("\\|");
            if (f.length < 4) continue;
            try {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("s", Integer.parseInt(f[1].trim()));
                o.put("g", Integer.parseInt(f[2].trim()));
                o.put("c", String.valueOf(Integer.parseInt(f[3].trim())));
                a.put(o);
            } catch (Exception e) { }
        }
        saveClassItems(c, a);
    }

    public static void removeClass(Context c, int index) {
        org.json.JSONArray a = classItems(c);
        if (index < 0 || index >= a.length()) return;
        org.json.JSONArray b = new org.json.JSONArray();
        for (int i = 0; i < a.length(); i++) if (i != index) b.put(a.opt(i));
        saveClassItems(c, b);
    }

    public static void replaceClass(Context c, int index, int stage, int sub, int grade) {
        java.util.List<String> l = classLines(c);
        if (index < 0 || index >= l.size()) { addClass(c, stage, sub, grade); return; }
        l.set(index, stage + "|" + sub + "|" + grade);
        saveClasses(c, l);
    }

    /** هل الحساب أدمن؟ (بيتحدد من السيرفر بـam_i_admin) */
    public static boolean isAdmin(Context c) {
        return p(c).getBoolean("is_admin", false);
    }

    public static void setAdmin(Context c, boolean v) {
        p(c).edit().putBoolean("admin_checked", true).apply();
        p(c).edit().putBoolean("is_admin", v).apply();
    }

    /** شاشة الأذونات بتظهر مرة واحدة أول تشغيل */
    public static boolean permOnboarded(Context c) {
        return p(c).getBoolean("perm_onboarded", false);
    }

    public static void setPermOnboarded(Context c, boolean v) {
        p(c).edit().putBoolean("perm_onboarded", v).apply();
    }

    /** فهرس الفصل اللي بيتعدل دلوقتي، أو -١ */
    public static int editClass(Context c) {
        return p(c).getInt(KEY_EDIT_CLASS, -1);
    }

    public static void setEditClass(Context c, int index) {
        p(c).edit().putInt(KEY_EDIT_CLASS, index).apply();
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
        return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.bell2);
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

    /** بيانات المعلم الأولى (زي شاشة setup في ١٢٩٩) */
    public static String specialty(Context c) { return p(c).getString("specialty", ""); }

    public static void setSpecialty(Context c, String v) { p(c).edit().putString("specialty", v == null ? "" : v).apply(); }

    public static String gender(Context c) { return p(c).getString("gender", "m"); }

    public static void setGender(Context c, String v) { p(c).edit().putString("gender", "f".equals(v) ? "f" : "m").apply(); }

    public static String name2(Context c) { return p(c).getString("name2", ""); }

    public static void setName2(Context c, String v) { p(c).edit().putString("name2", v == null ? "" : v.trim()).apply(); }

    public static boolean setupDone(Context c) { return p(c).getBoolean("setup_done", false); }

    public static void setSetupDone(Context c, boolean v) { p(c).edit().putBoolean("setup_done", v).apply(); }
}
