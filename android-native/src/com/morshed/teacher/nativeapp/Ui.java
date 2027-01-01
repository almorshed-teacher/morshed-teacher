package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

/** خط التطبيق، الأرقام العربية، التاريخ والتحية */
public class Ui {
    private static Typeface reg;
    private static Typeface bold;

    public static Typeface typeface(Context c, boolean b) {
        try {
            if (b) {
                if (bold == null) bold = Typeface.createFromAsset(c.getAssets(), "fonts/tajawal_700.ttf");
                return bold;
            }
            if (reg == null) reg = Typeface.createFromAsset(c.getAssets(), "fonts/tajawal_500.ttf");
            return reg;
        } catch (Exception e) {
            return b ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        }
    }

    /** يمرّ على كل النصوص في الشاشة ويحوّلها لخط التطبيق */
    public static void fonts(View v, Context c) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            Typeface tf = t.getTypeface();
            boolean b = tf != null && tf.isBold();
            t.setTypeface(typeface(c, b));
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) fonts(g.getChildAt(i), c);
        }
    }

    public static String ar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') sb.append("٠١٢٣٤٥٦٧٨٩".charAt(ch - '0'));
            else sb.append(ch);
        }
        return sb.toString();
    }

    public static String greeting(Context c) {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= 0 && h < 12 ? c.getString(R.string.greeting_morning) : c.getString(R.string.greeting_evening);
    }

    public static String timeText() {
        Calendar c = Calendar.getInstance();
        int hh = c.get(Calendar.HOUR_OF_DAY);
        int mm = c.get(Calendar.MINUTE);
        int h12 = hh % 12;
        if (h12 == 0) h12 = 12;
        String ap = hh < 12 ? "ص" : "م";
        return ar("" + h12) + ":" + ar(mm < 10 ? "0" + mm : "" + mm) + " " + ap;
    }

    /** الجمعة ١ يناير ٢٠٢٧ · ٩:٤٤ م */
    public static String todayLine() {
        Calendar c = Calendar.getInstance();
        String[] days = { "الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت" };
        String[] months = { "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر" };
        int dow = c.get(Calendar.DAY_OF_WEEK) - 1;
        if (dow < 0 || dow > 6) dow = 0;
        int m = c.get(Calendar.MONTH);
        if (m < 0 || m > 11) m = 0;
        String line = days[dow] + " " + ar("" + c.get(Calendar.DAY_OF_MONTH)) + " "
                + months[m] + " " + ar("" + c.get(Calendar.YEAR));
        return line + " · " + timeText();
    }

    public static void toast(Context c, String s) {
        try { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); } catch (Exception e) { }
    }
}
