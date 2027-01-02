package com.morshed.teacher.nativeapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AlarmScheduler {
    public static final int BASE_RC = 7100;
    public static final int TEST_RC = 7199;
    public static final int MAINT_RC = 7099;
    public static final int SLOTS = 8;
    public static final String[] PERIODS = { "الأولى", "التانية", "التالتة", "الرابعة", "الخامسة", "السادسة", "السابعة" };

    public static class Occ {
        public long at;
        public int dow;
        public int period;
        public int endPeriod;
        public String subj;
        public String cls;
    }

    public static String periodName(int i) {
        return (i >= 0 && i < PERIODS.length) ? PERIODS[i] : String.valueOf(i + 1);
    }

    static int pflags() {
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        return f;
    }

    public static List<Occ> upcoming(Context c, int max) {
        List<Occ> out = new ArrayList<Occ>();
        try {
            if (!ScheduleStore.bellOn(c)) return out;
            Calendar now = Calendar.getInstance();
            for (int d = 0; d < 12 && out.size() < max; d++) {
                Calendar day = (Calendar) now.clone();
                day.add(Calendar.DAY_OF_YEAR, d);
                int dow = day.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sunday
                if (dow > 4) continue; // Friday / Saturday off (same as the web app)
                for (int p = 0; p < 7 && out.size() < max; p++) {
                    String f = ScheduleStore.timeFor(c, p);
                    if (f == null) continue;
                    String[] l = ScheduleStore.lesson(c, dow, p);
                    if (l == null) continue;
                    if (p > 0) {
                        String[] prev = ScheduleStore.lesson(c, dow, p - 1);
                        if (prev != null && prev[0].equals(l[0]) && prev[1].equals(l[1])) continue;
                    }
                    int e = p;
                    for (int q = p + 1; q < 7; q++) {
                        String[] nx = ScheduleStore.lesson(c, dow, q);
                        if (nx == null || !nx[0].equals(l[0]) || !nx[1].equals(l[1])) break;
                        e = q;
                    }
                    int hh = 0, mm = 0;
                    try {
                        String[] a = f.split(":");
                        hh = Integer.parseInt(a[0].trim());
                        mm = a.length > 1 ? Integer.parseInt(a[1].trim()) : 0;
                    } catch (Exception ex) { continue; }
                    Calendar at = (Calendar) day.clone();
                    at.set(Calendar.HOUR_OF_DAY, hh);
                    at.set(Calendar.MINUTE, mm);
                    at.set(Calendar.SECOND, 0);
                    at.set(Calendar.MILLISECOND, 0);
                    if (at.getTimeInMillis() <= System.currentTimeMillis() + 2000L) continue;
                    Occ o = new Occ();
                    o.at = at.getTimeInMillis();
                    o.dow = dow;
                    o.period = p;
                    o.endPeriod = e;
                    o.subj = l[0];
                    o.cls = l[1];
                    out.add(o);
                }
            }
        } catch (Exception e) { }
        return out;
    }

    public static void cancelAll(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            for (int i = 0; i < SLOTS; i++) {
                PendingIntent pi = PendingIntent.getBroadcast(c, BASE_RC + i, new Intent(c, AlarmReceiver.class), pflags());
                if (pi != null) am.cancel(pi);
            }
        } catch (Exception e) { }
    }

    public static void reschedule(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            cancelAll(c);
            armDaily(c, am);
            // كشف تلقائي: منبه كان مسجّل وفات ميعاده من غير ما يشتغل = النظام منعه
            try {
                long prevExpect = ap(c).getLong("expect", 0L);
                long nowMs = System.currentTimeMillis();
                if (ScheduleStore.bellOn(c) && prevExpect > 0 && nowMs > prevExpect + 120000L
                        && ap(c).getLong("last", 0L) < prevExpect) {
                    ap(c).edit().putLong("missed", prevExpect).apply();
                }
            } catch (Exception e) { }
            List<Occ> list = upcoming(c, SLOTS);
            for (int i = 0; i < list.size(); i++) {
                Occ o = list.get(i);
                Intent it = new Intent(c, AlarmReceiver.class);
                it.putExtra("period", o.period);
                it.putExtra("endPeriod", o.endPeriod);
                it.putExtra("subj", o.subj);
                it.putExtra("cls", o.cls);
                it.putExtra("at", o.at);
                PendingIntent pi = PendingIntent.getBroadcast(c, BASE_RC + i, it, pflags());
                boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
                if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, o.at, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, o.at, pi);
            }
            // نسجّل اللي اتسجل فعلًا عشان شاشة الضبط تعرضه وتكشف لو النظام منعه
            try {
                long nxt = list.isEmpty() ? 0L : list.get(0).at;
                ap(c).edit()
                        .putInt("count", list.size())
                        .putLong("next", nxt)
                        .putLong("expect", nxt)
                        .apply();
            } catch (Exception e) { }
        } catch (Exception e) { }
    }

    static void armDaily(Context c, AlarmManager am) {
        try {
            Intent it = new Intent(c, BootReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(c, MAINT_RC, it, pflags());
            Calendar next = Calendar.getInstance();
            next.set(Calendar.HOUR_OF_DAY, 0);
            next.set(Calendar.MINUTE, 5);
            next.set(Calendar.SECOND, 0);
            next.add(Calendar.DAY_OF_YEAR, 1);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
        } catch (Exception e) { }
    }

    public static void testSoon(Context c, int seconds) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            Intent it = new Intent(c, AlarmReceiver.class);
            it.putExtra("period", 0);
            it.putExtra("endPeriod", 0);
            it.putExtra("subj", "تجربة");
            it.putExtra("cls", "رنة الحصص");
            it.putExtra("at", System.currentTimeMillis() + seconds * 1000L);
            it.putExtra("test", true);
            PendingIntent pi = PendingIntent.getBroadcast(c, TEST_RC, it, pflags());
            long when = System.currentTimeMillis() + seconds * 1000L;
            try { ap(c).edit().putLong("testat", when).apply(); } catch (Exception e) { }
            try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi); }
            catch (Exception e2) { am.set(AlarmManager.RTC_WAKEUP, when, pi); }
        } catch (Exception e) { }
    }

    /** يتأكد إن قناة رنة الحصص موجودة وبأعلى أهمية (بتتنادى من شاشة الأذونات) */
    static void ensureChannel(Context c) {
        try {
            android.app.NotificationManager nm =
                    (android.app.NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            AlarmReceiver.channelFor(c, nm);
        } catch (Exception e) { }
    }

    // ===== تشخيص منبهات الحصص (بيتعرض في شاشة الضبط) =====
    public static final String APREF = "mr_native_alarm";
    public static final int R_OK = 0, R_BELL_OFF = 1, R_NO_TIMES = 2, R_NO_LESSONS = 3;
    private static final String[] DOW = { "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت" };

    public static android.content.SharedPreferences ap(Context c) {
        return c.getSharedPreferences(APREF, Context.MODE_PRIVATE);
    }

    /** ليه مفيش منبهات؟ ٠ = تمام */
    public static int reason(Context c) {
        try {
            if (!ScheduleStore.bellOn(c)) return R_BELL_OFF;
            boolean times = false;
            for (int p = 0; p < 7; p++) {
                if (ScheduleStore.timeFor(c, p) != null) { times = true; break; }
            }
            if (!times) return R_NO_TIMES;
            boolean les = false;
            for (int d = 0; d < 5 && !les; d++) {
                for (int p = 0; p < 7; p++) {
                    if (ScheduleStore.lesson(c, d, p) != null) { les = true; break; }
                }
            }
            if (!les) return R_NO_LESSONS;
        } catch (Exception e) { }
        return R_OK;
    }

    public static String reasonText(Context c) {
        switch (reason(c)) {
            case R_BELL_OFF: return "التذكير مقفول — افتح الجدول ودوس جرس «تنبيه الحصص»";
            case R_NO_TIMES: return "مفيش مواعيد حصص محفوظة — اضبط «توقيت الحصص»";
            case R_NO_LESSONS: return "مفيش حصص في الجدول — املأ جدولك الأول";
            default: return "";
        }
    }

    public static int count(Context c) { try { return ap(c).getInt("count", 0); } catch (Exception e) { return 0; } }
    public static long next(Context c) { try { return ap(c).getLong("next", 0L); } catch (Exception e) { return 0L; } }
    public static long lastFired(Context c) { try { return ap(c).getLong("last", 0L); } catch (Exception e) { return 0L; } }
    public static long missedAt(Context c) { try { return ap(c).getLong("missed", 0L); } catch (Exception e) { return 0L; } }
    public static long testAt(Context c) { try { return ap(c).getLong("testat", 0L); } catch (Exception e) { return 0L; } }
    public static void clearMissed(Context c) {
        try { ap(c).edit().putLong("missed", 0L).putLong("testat", 0L).apply(); } catch (Exception e) { }
    }

    /** ميعاد مقروء: «الأحد ٨:٠٠ ص» */
    public static String when(long ms) {
        if (ms <= 0) return "";
        try {
            Calendar k = Calendar.getInstance();
            k.setTimeInMillis(ms);
            int dw = k.get(Calendar.DAY_OF_WEEK) - 1;
            int h = k.get(Calendar.HOUR_OF_DAY), m = k.get(Calendar.MINUTE);
            String sfx = h < 12 ? "ص" : "م";
            int h12 = h % 12;
            if (h12 == 0) h12 = 12;
            return Ui.ar(DOW[dw] + " " + h12 + ":" + (m < 10 ? "0" + m : String.valueOf(m)) + " " + sfx);
        } catch (Exception e) { return ""; }
    }
}
