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
}
