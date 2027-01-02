package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

/** خط التطبيق، الأرقام العربية، التاريخ والتحية، وأسماء المواد والصفوف حسب اللغة */
public class Ui {
    private static Typeface light, reg, bold;
    private static final String TAG_SCALED = "mr_fs";

    /** أوزان ١٢٩٩ الحقيقية: ٣٠٠ (Light) · ٥٠٠ (Medium) · ٧٠٠ (Bold) */
    public static final int W_LIGHT = 300;
    public static final int W_MED = 500;
    public static final int W_BOLD = 700;

    public static Typeface typeface(Context c, int weight) {
        try {
            if (weight >= 600) {
                if (bold == null) bold = load(c, "fonts/tajawal_700.ttf");
                return bold;
            }
            if (weight <= 400) {
                if (light == null) light = load(c, "fonts/tajawal_300.ttf");
                return light;
            }
            if (reg == null) reg = load(c, "fonts/tajawal_500.ttf");
            return reg;
        } catch (Exception e) {
            return weight >= 600 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        }
    }

    /**
     * خط ١٢٩٩ (Tajawal) مع خط النظام كاحتياطي — ملفات ١٢٩٩ فيها الحروف العربية بس،
     * فأي حرف لاتيني أو رقم إنجليزي لازم يتاخد من خط النظام زي ما المتصفح بيعمل بالظبط.
     */
    private static Typeface load(Context c, String path) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.graphics.fonts.Font f =
                        new android.graphics.fonts.Font.Builder(c.getAssets(), path).build();
                android.graphics.fonts.FontFamily fam =
                        new android.graphics.fonts.FontFamily.Builder(f).build();
                return new Typeface.CustomFallbackBuilder(fam)
                        .setSystemFallback("sans-serif").build();
            }
        } catch (Throwable ignored) { }
        return Typeface.createFromAsset(c.getAssets(), path);
    }

    /** رقم نسخة التطبيق (versionCode) — بيظهر في الرئيسية وفي شيت المزيد */
    public static int versionCode(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionCode;
        } catch (Exception e) { return 0; }
    }

    /** فوتر «مرشد المعلم» اللي تحت كل شاشة في ١٢٩٩ */
    public static void foot(Activity a, LinearLayout box) {
        float d = a.getResources().getDisplayMetrics().density;
        TextView t = new TextView(a);
        t.setText("مرشد المعلم");
        t.setTextSize(11);
        t.setTypeface(typeface(a, W_BOLD));
        t.setTextColor(0xFF9AB6B3);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, (int) (24 * d), 0, (int) (10 * d));
        box.addView(t);
    }

    /** فوتر «مرشد المعلم» في آخر أول ScrollView في الشاشة */
    public static void footAtEnd(Activity a) {
        try {
            View root = a.findViewById(android.R.id.content);
            android.widget.ScrollView sc = findScroll(root);
            if (sc == null || sc.getChildCount() == 0) return;
            View child = sc.getChildAt(0);
            if (child instanceof LinearLayout) foot(a, (LinearLayout) child);
        } catch (Exception e) { }
    }

    private static android.widget.ScrollView findScroll(View v) {
        if (v instanceof android.widget.ScrollView) return (android.widget.ScrollView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.ScrollView s = findScroll(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    public static Typeface typeface(Context c, boolean b) {
        return typeface(c, b ? W_BOLD : W_MED);
    }

    /** وزن خط لعنصر معيّن (٦٠٠ و٨٠٠ بيرجعوا ٧٠٠ زي ١٢٩٩ بالظبط) */
    public static void weight(TextView t, int w) {
        if (t == null) return;
        t.setTag(R.id.mr_weight, Integer.valueOf(w));
        t.setTypeface(typeface(t.getContext(), w));
    }

    /** يمرّ على كل النصوص في الشاشة: خط التطبيق + وزنه + حجم الخط المختار */
    public static void fonts(View v, Context c) {
        float scale = Prefs.fontScale(c);
        apply(v, c, scale);
    }

    private static void apply(View v, Context c, float scale) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            Object w = t.getTag(R.id.mr_weight);
            int weight;
            if (w instanceof Integer) weight = ((Integer) w).intValue();
            else {
                Typeface tf = t.getTypeface();
                weight = (tf != null && tf.isBold()) ? W_BOLD : W_MED;
            }
            t.setTypeface(typeface(c, weight));
            // بنحفظ المقاس الأصلي مرة واحدة، وبعدها بنعيد الحساب كل مرة — عشان شريط الخط يشتغل فورًا
            Object baseTag = t.getTag(R.id.mr_base);
            float base;
            if (baseTag instanceof Float) base = ((Float) baseTag).floatValue();
            else {
                base = t.getTextSize();
                t.setTag(R.id.mr_base, Float.valueOf(base));
            }
            t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, base * scale);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) apply(g.getChildAt(i), c, scale);
        }
    }

    /** أرقام عربية-هندية في العربي، وأرقام إنجليزية في الإنجليزي */
    public static String num(Context c, String s) {
        if (Lang.on(c)) return s;
        return ar(s);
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

    public static String pct(Context c, float scale) {
        return num(c, String.valueOf(Math.round(scale * 100))) + "٪";
    }

    public static String greeting(Context c) {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= 0 && h < 12 ? c.getString(R.string.greeting_morning) : c.getString(R.string.greeting_evening);
    }

    /** الجمعة ١ يناير ٢٠٢٧ — Friday 1 January 2027 */
    public static String todayDate(Context c) {
        Calendar cal = Calendar.getInstance();
        String[] days = { "الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت" };
        String[] months = { "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر" };
        int dow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (dow < 0 || dow > 6) dow = 0;
        int m = cal.get(Calendar.MONTH);
        if (m < 0 || m > 11) m = 0;
        String d = String.valueOf(cal.get(Calendar.DAY_OF_MONTH));
        String y = String.valueOf(cal.get(Calendar.YEAR));
        if (Lang.on(c)) {
            return Lang.tr(days[dow]) + " " + d + " " + Lang.tr(months[m]) + " " + y;
        }
        return days[dow] + " " + ar(d) + " " + months[m] + " " + ar(y);
    }

    /** يوم الأسبوع لوحده — «الجمعة» */
    public static String todayWeek(Context c) {
        Calendar cal = Calendar.getInstance();
        String[] days = { "الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت" };
        int dow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (dow < 0 || dow > 6) dow = 0;
        return Lang.t(c, days[dow]);
    }

    /** التاريخ لوحده — «١ يناير ٢٠٢٧» */
    public static String todayDateOnly(Context c) {
        Calendar cal = Calendar.getInstance();
        String[] months = { "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر" };
        int m = cal.get(Calendar.MONTH);
        if (m < 0 || m > 11) m = 0;
        String d = String.valueOf(cal.get(Calendar.DAY_OF_MONTH));
        String y = String.valueOf(cal.get(Calendar.YEAR));
        if (Lang.on(c)) return d + " " + Lang.tr(months[m]) + " " + y;
        return ar(d) + " " + months[m] + " " + ar(y);
    }

    public static final String[] SUBJECTS = {
            "اللغة العربية", "اللغة الإنجليزية", "الرياضيات", "الدراسات الاجتماعية", "العلوم",
            "التربية الدينية الإسلامية", "التربية الفنية", "تكنولوجيا الاتصال والمعلومات", "مجالات",
            "التربية الموسيقية", "التربية البدنية والصحية", "أنشطة التوكاتسو"};
    private static final String[] GRADES = {"", "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};
    private static final String[] ARNUM = {"", "١", "٢", "٣", "٤", "٥", "٦"};

    public static String subjectName(Context c) {
        int s = Prefs.subject(c);
        return Lang.t(c, s >= 0 && s < SUBJECTS.length ? SUBJECTS[s] : SUBJECTS[0]);
    }

    public static String stageName(Context c) {
        return Lang.t(c, Prefs.stage(c) == 2 ? "الإعدادية" : "الابتدائية");
    }

    public static String gradeName(Context c) {
        return gradeNameFor(c, Prefs.grade(c));
    }

    public static String gradeNameFor(Context c, int g) {
        return Lang.t(c, g >= 1 && g <= 6 ? GRADES[g] : GRADES[4]);
    }

    public static String gradeNum(Context c) {
        int g = Prefs.grade(c);
        return num(c, g >= 1 && g <= 6 ? ARNUM[g] : ARNUM[4]);
    }

    public static String termName(Context c) {
        return Lang.t(c, Prefs.term(c) == 2 ? "الثاني" : "الأول");
    }

    /** «اللغة العربية · الصف الرابع الابتدائي · الترم الأول» */
    public static String subLine(Context c) {
        if (Lang.on(c)) {
            return subjectName(c) + " · Grade " + gradeName(c) + " " + stageName(c) + " · Term " + termName(c);
        }
        return subjectName(c) + " · الصف " + gradeName(c) + " " + stageName(c) + " · الترم " + termName(c);
    }

    public static void toast(Context c, String s) {
        try { Toast.makeText(c, Lang.on(c) ? Lang.digits(Lang.tr(s)) : s, Toast.LENGTH_SHORT).show(); }
        catch (Exception e) { }
    }
}
