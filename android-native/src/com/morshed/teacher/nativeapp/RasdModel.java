package com.morshed.teacher.nativeapp;

import org.json.JSONObject;

/**
 * نموذج بيانات سجل الرصد — نفس مفاتيح ١٢٩٩ بالحرف (rasd_v1):
 *   marks[class][week][student][hw|nb|ev|cd]  ·  'A' = غياب
 *   att[class][week] = {d:[6], g:{}, open:-1, h:{}}
 *   exams[class][student] = {e1, e2} (كل واحد من ١٥)
 *   dates[week] = 'YYYY-MM-DD'
 * الأعمدة: واجب منزلي ٥ · كراسة الحصة ٥ · تقييم أسبوعي ١٠ · مواظبة ٥ = ٢٥ أسبوعيًا.
 * «المواظبة» مش مكتوبة — بتتحسب من سجل الغياب زي ١٢٩٩.
 */
public class RasdModel {
    public static final String ABS = "A";
    public static final String[] COL_KEY = { "hw", "nb", "ev", "cd" };
    public static final String[] COL_NAME = { "واجب منزلي", "كراسة الحصة", "تقييم أسبوعي", "مواظبة وسلوك" };
    public static final String[] COL_SHORT = { "منزلي", "صفي", "تقييم أسبوعي", "مواظبة" };
    public static final int[] COL_MAX = { 5, 5, 10, 5 };
    public static final int WEEK_MAX = 25;

    public static final int NMONTH = 3, WPM = 5, NW = NMONTH * WPM;

    public static int monthFrom(int mi) { return mi * WPM; }
    public static int monthTo(int mi) { return mi * WPM + WPM - 1; }

    // ===== marks =====
    static JSONObject bucket(JSONObject root, String key, String cls) {
        try {
            JSONObject all = root.optJSONObject(key);
            if (all == null) { all = new JSONObject(); root.put(key, all); }
            JSONObject c = all.optJSONObject(cls);
            if (c == null) { c = new JSONObject(); all.put(cls, c); }
            return c;
        } catch (Exception e) { return new JSONObject(); }
    }

    /** القيمة الخام أو null */
    public static String raw(JSONObject S, String cls, int week, String sid, String col) {
        try {
            JSONObject byClass = S.optJSONObject("marks");
            if (byClass == null) return null;
            JSONObject c = byClass.optJSONObject(cls);
            if (c == null) return null;
            JSONObject w = c.optJSONObject(String.valueOf(week));
            if (w == null) return null;
            JSONObject st = w.optJSONObject(sid);
            if (st == null) return null;
            String v = st.optString(col, "");
            return v.length() == 0 ? null : v;
        } catch (Exception e) { return null; }
    }

    public static boolean isAbs(JSONObject S, String cls, int week, String sid, String col) {
        return ABS.equals(raw(S, cls, week, sid, col));
    }

    /** القيمة الرقمية، أو -1 لو فاضية/غياب (الفاضي مش صفر) */
    public static double peek(JSONObject S, String cls, int week, String sid, String col) {
        if ("cd".equals(col)) return cdOf(S, cls, week, sid);
        String v = raw(S, cls, week, sid, col);
        if (v == null || ABS.equals(v)) return -1;
        try { return Double.parseDouble(v); } catch (Exception e) { return -1; }
    }

    public static void set(JSONObject S, String cls, int week, String sid, String col, String val) {
        try {
            JSONObject c = bucket(S, "marks", cls);
            JSONObject w = c.optJSONObject(String.valueOf(week));
            if (w == null) { w = new JSONObject(); c.put(String.valueOf(week), w); }
            JSONObject st = w.optJSONObject(sid);
            if (st == null) { st = new JSONObject(); w.put(sid, st); }
            if (val == null || val.length() == 0) st.remove(col);
            else st.put(col, val);
        } catch (Exception e) { }
    }

    // ===== المواظبة من سجل الغياب =====
    /** نسبة الحضور في الأسبوع (٠..١) أو -1 لو مفيش تسجيل */
    public static double attRatio(JSONObject S, String cls, int week, String sid) {
        try {
            JSONObject att = S.optJSONObject("att");
            if (att == null) return -1;
            JSONObject c = att.optJSONObject(cls);
            if (c == null) return -1;
            JSONObject w = c.optJSONObject(String.valueOf(week));
            if (w == null) return -1;
            int marked = 0;
            double sum = 0;
            java.util.Iterator<String> it = w.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (!k.startsWith(sid + "|")) continue;
                String v = w.optString(k, "");
                if (v.length() == 0) continue;
                marked++;
                if ("p".equals(v)) sum += 1;
                else if ("l".equals(v)) sum += 0.5;
            }
            if (marked == 0) return -1;
            return sum / marked;
        } catch (Exception e) { return -1; }
    }

    /** درجة المواظبة من ٥ (زي cdOf في ١٢٩٩) أو -1 */
    public static double cdOf(JSONObject S, String cls, int week, String sid) {
        double r = attRatio(S, cls, week, sid);
        return r < 0 ? -1 : r * 5.0;
    }

    // ===== الامتحانات =====
    public static String examRaw(JSONObject S, String cls, String sid, String key) {
        try {
            JSONObject ex = S.optJSONObject("exams");
            if (ex == null) return "";
            JSONObject c = ex.optJSONObject(cls);
            if (c == null) return "";
            JSONObject st = c.optJSONObject(sid);
            if (st == null) return "";
            return st.optString(key, "");
        } catch (Exception e) { return ""; }
    }

    public static void setExam(JSONObject S, String cls, String sid, String key, String val) {
        try {
            JSONObject c = bucket(S, "exams", cls);
            JSONObject st = c.optJSONObject(sid);
            if (st == null) { st = new JSONObject(); c.put(sid, st); }
            if (val == null || val.length() == 0) st.remove(key);
            else st.put(key, val);
        } catch (Exception e) { }
    }

    public static double examVal(JSONObject S, String cls, String sid, String key) {
        String v = examRaw(S, cls, sid, key);
        if (v.length() == 0) return -1;
        try { return Double.parseDouble(v); } catch (Exception e) { return -1; }
    }

    // ===== الحسابات =====
    public static double monthColAvg(JSONObject S, String cls, int mi, String sid, String col) {
        double sum = 0;
        int n = 0;
        for (int w = monthFrom(mi); w <= monthTo(mi); w++) {
            double v = peek(S, cls, w, sid, col);
            if (v >= 0) { sum += v; n++; }
        }
        return n == 0 ? -1 : sum / n;
    }

    /** مجموع متوسطات الأعمدة الأربعة (من ٢٥) */
    public static double monthTotal(JSONObject S, String cls, int mi, String sid) {
        double t = -1;
        for (String col : COL_KEY) {
            double a = monthColAvg(S, cls, mi, sid, col);
            if (a >= 0) t = (t < 0 ? 0 : t) + a;
        }
        return t;
    }

    public static double termAvg(JSONObject S, String cls, String sid) {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < NMONTH; i++) {
            double t = monthTotal(S, cls, i, sid);
            if (t >= 0) { sum += t; n++; }
        }
        return n == 0 ? -1 : sum / n;
    }

    public static double examAvg(JSONObject S, String cls, String sid) {
        double sum = 0;
        int n = 0;
        double a = examVal(S, cls, sid, "e1");
        double b = examVal(S, cls, sid, "e2");
        if (a >= 0) { sum += a; n++; }
        if (b >= 0) { sum += b; n++; }
        return n == 0 ? -1 : sum / n;
    }

    /** أعمال السنة من ٤٠ — بيتوقف لو أي امتحان ناقص (زي ١٢٩٩) */
    public static double workTotal(JSONObject S, String cls, String sid) {
        double t = termAvg(S, cls, sid);
        if (t < 0) return -1;
        if (examVal(S, cls, sid, "e1") < 0 || examVal(S, cls, sid, "e2") < 0) return -1;
        return t + examAvg(S, cls, sid);
    }

    /** عدد الخانات غير المرصودة في شهر (بدون عمود المواظبة) */
    public static int gapCountMonth(JSONObject S, String cls, int mi, org.json.JSONArray students) {
        int g = 0;
        for (int i = 0; i < students.length(); i++) {
            String sid = students.optString(i, "");
            for (int w = monthFrom(mi); w <= monthTo(mi); w++) {
                for (String col : COL_KEY) {
                    if ("cd".equals(col)) continue;
                    if (raw(S, cls, w, sid, col) == null) g++;
                }
            }
        }
        return g;
    }

    // ===== تواريخ الأسابيع =====
    public static String weekDate(JSONObject S, int w) {
        try {
            JSONObject d = S.optJSONObject("dates");
            return d == null ? "" : d.optString(String.valueOf(w), "");
        } catch (Exception e) { return ""; }
    }

    public static void setWeekDate(JSONObject S, int w, String iso) {
        try {
            JSONObject d = S.optJSONObject("dates");
            if (d == null) { d = new JSONObject(); S.put("dates", d); }
            if (iso == null || iso.length() == 0) d.remove(String.valueOf(w));
            else d.put(String.valueOf(w), iso);
        } catch (Exception e) { }
    }

    /** «١٢ مايو» أو '' */
    public static String dateLabel(String iso) {
        if (iso == null || iso.length() < 10) return "";
        String[] MON = { "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر" };
        try {
            int m = Integer.parseInt(iso.substring(5, 7));
            int d = Integer.parseInt(iso.substring(8, 10));
            if (m < 1 || m > 12) return "";
            return Ui.ar(String.valueOf(d)) + " " + MON[m - 1];
        } catch (Exception e) { return ""; }
    }
}
