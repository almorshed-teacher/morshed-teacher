package com.morshed.teacher.nativeapp;

import android.content.Context;

import java.util.Calendar;

/** أيام العمل — ٥ (الأحد ← الخميس) أو ٦ (السبت ← الخميس) زي ١٢٩٩ */
public class Days {
    private static final String[] FIVE = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس"};
    private static final String[] SIX = {"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس"};

    public static String[] names(Context c) {
        return Prefs.workDays(c) == 6 ? SIX.clone() : FIVE.clone();
    }

    public static int count(Context c) {
        return names(c).length;
    }

    public static String name(Context c, int i) {
        String[] a = names(c);
        if (i < 0 || i >= a.length) return "";
        return Lang.t(c, a[i]);
    }

    /** رقم اليوم في التقويم (Calendar.DAY_OF_WEEK) لأول يوم في الجدول */
    private static int calDow(String ar) {
        if ("السبت".equals(ar)) return Calendar.SATURDAY;
        if ("الأحد".equals(ar)) return Calendar.SUNDAY;
        if ("الاثنين".equals(ar)) return Calendar.MONDAY;
        if ("الثلاثاء".equals(ar)) return Calendar.TUESDAY;
        if ("الأربعاء".equals(ar)) return Calendar.WEDNESDAY;
        if ("الخميس".equals(ar)) return Calendar.THURSDAY;
        return Calendar.FRIDAY;
    }

    /** فهرس النهارده في الجدول، أو -١ لو مفيش دراسة */
    public static int todayIndex(Context c) {
        int dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        String[] a = names(c);
        for (int i = 0; i < a.length; i++) if (calDow(a[i]) == dow) return i;
        return -1;
    }
}
