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
    private static final String TAG_SCALED = "mr_fs";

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

    /** يمرّ على كل النصوص في الشاشة: خط التطبيق + حجم الخط المختار من الإعدادات */
    public static void fonts(View v, Context c) {
        float scale = Prefs.fontScale(c);
        apply(v, c, scale);
    }

    private static void apply(View v, Context c, float scale) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            Typeface tf = t.getTypeface();
            boolean b = tf != null && tf.isBold();
            t.setTypeface(typeface(c, b));
            if (scale != 1f && !TAG_SCALED.equals(t.getTag())) {
                t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, t.getTextSize() * scale);
                t.setTag(TAG_SCALED);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) apply(g.getChildAt(i), c, scale);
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

    public static String pct(float scale) {
        return ar(String.valueOf(Math.round(scale * 100))) + "٪";
    }

    public static String greeting(Context c) {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= 0 && h < 12 ? c.getString(R.string.greeting_morning) : c.getString(R.string.greeting_evening);
    }

    /** الجمعة ١ يناير ٢٠٢٧ */
    public static String todayDate(Context c) {
        Calendar cal = Calendar.getInstance();
        String[] days = { "الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت" };
        String[] months = { "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر" };
        int dow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (dow < 0 || dow > 6) dow = 0;
        int m = cal.get(Calendar.MONTH);
        if (m < 0 || m > 11) m = 0;
        return days[dow] + " " + ar("" + cal.get(Calendar.DAY_OF_MONTH)) + " "
                + months[m] + " " + ar("" + cal.get(Calendar.YEAR));
    }

    /** اللغة العربية · الصف الرابع الابتدائي · الترم الأول */
    public static final String[] SUBJECTS = {
            "اللغة العربية", "اللغة الإنجليزية", "الرياضيات", "الدراسات الاجتماعية", "العلوم",
            "التربية الدينية الإسلامية", "التربية الفنية", "تكنولوجيا الاتصال والمعلومات", "مجالات",
            "التربية الموسيقية", "التربية البدنية والصحية", "أنشطة التوكاتسو"};
    private static final String[] GRADES = {"", "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};
    private static final String[] ARNUM = {"", "١", "٢", "٣", "٤", "٥", "٦"};

    public static String subjectName(Context c) {
        int s = Prefs.subject(c);
        return s >= 0 && s < SUBJECTS.length ? SUBJECTS[s] : SUBJECTS[0];
    }

    public static String stageName(Context c) {
        return Prefs.stage(c) == 2 ? "الإعدادية" : "الابتدائية";
    }

    public static String gradeName(Context c) {
        int g = Prefs.grade(c);
        return g >= 1 && g <= 6 ? GRADES[g] : GRADES[4];
    }

    public static String gradeNameFor(int g) {
        return g >= 1 && g <= 6 ? GRADES[g] : GRADES[4];
    }

    public static String gradeNum(Context c) {
        int g = Prefs.grade(c);
        return g >= 1 && g <= 6 ? ARNUM[g] : ARNUM[4];
    }

    public static String termName(Context c) {
        return Prefs.term(c) == 2 ? "الثاني" : "الأول";
    }

    /** «اللغة العربية · الصف الرابع الابتدائي · الترم الأول» */
    public static String subLine(Context c) {
        return subjectName(c) + " · الصف " + gradeName(c) + " " + stageName(c) + " · الترم " + termName(c);
    }

    public static void toast(Context c, String s) {
        try { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); } catch (Exception e) { }
    }
}
