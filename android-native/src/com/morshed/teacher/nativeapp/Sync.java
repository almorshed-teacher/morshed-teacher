package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * المزامنة مع Supabase — أوفلاين أول: كل حاجة بتتحفظ محلي،
 * والمزامنة بتحصل في الخلفية لما يبقى فيه نت وحساب. أي فشل بيتم بصمت.
 */
public class Sync {
    private static final String P_ACCESS = "sb_access";
    private static final String P_REFRESH = "sb_refresh";
    private static final String P_EMAIL = "sb_email";
    private static final String P_UID = "sb_uid";

    public static String url(Context c) { return c.getString(R.string.sb_url).trim(); }

    public static String anon(Context c) { return c.getString(R.string.sb_anon).trim(); }

    public static boolean configured(Context c) {
        return url(c).length() > 8 && anon(c).length() > 20;
    }

    public static boolean signedIn(Context c) {
        String t = Prefs.p(c).getString(P_ACCESS, "");
        String e = Prefs.p(c).getString(P_EMAIL, "");
        return t != null && t.length() > 10 && e != null && e.length() > 3;
    }

    /** يتأكد إن الجلسة المحفوظة لسه شغالة على السيرفر (401 يعني خلصت) */
    public static boolean sessionValid(Context c) {
        if (!signedIn(c)) return false;
        try {
            URL u = new URL(url(c) + "/auth/v1/user");
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(12000);
            con.setReadTimeout(15000);
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + token(c));
            int code = con.getResponseCode();
            try { InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream(); read(is); } catch (Exception e) { }
            if (code == 401 || code == 403) return false;
            return code < 400 || code >= 500;
        } catch (Exception e) {
            return true; // مشكلة نت مش جلسة بايظة
        }
    }

    public static String email(Context c) { return Prefs.p(c).getString(P_EMAIL, ""); }

    /** نفس طريقة الموقع: رقم الموبايل → <20xxxxxxxxx>@teachers.morshed.app */
    public static String emailFor(String phone) {
        String d = normNum(phone);
        // 0020xxxxxxxxx أو 020xxxxxxxxx → نشيل الأصفار الزيادة
        while (d.startsWith("00")) d = d.substring(2);
        if (d.startsWith("0")) d = "20" + d.substring(1);
        return d + "@teachers.morshed.app";
    }

    /** الدخول بيقبل رقم موبايل أو إيميل كامل (لو الحساب متسجل بإيميل حقيقي) */
    public static String identifier(String v) {
        if (v != null && v.indexOf('@') > 0) return v.trim();
        return emailFor(v);
    }

    public static boolean looksLikeEmail(String v) {
        return v != null && v.indexOf('@') > 0 && v.indexOf('.') > 0;
    }

    public static String normNum(String v) {
        if (v == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char ch : v.toCharArray()) {
            if (ch >= '\u0660' && ch <= '\u0669') sb.append((char) ('0' + (ch - '\u0660')));
            else if (ch >= '\u06F0' && ch <= '\u06F9') sb.append((char) ('0' + (ch - '\u06F0')));
            else if (ch >= '0' && ch <= '9') sb.append(ch);
        }
        return sb.toString();
    }

    private static SharedPreferences p(Context c) { return Prefs.p(c); }

    // ---------- الحساب ----------

    public static String signUp(Context c, String phone, String name, String password) {
        try {
            JSONObject body = new JSONObject();
            body.put("email", emailFor(phone));
            body.put("password", password);
            JSONObject meta = new JSONObject();
            meta.put("phone", normNum(phone));
            meta.put("full_name", name);
            body.put("data", meta);
            JSONObject r = post(c, "/auth/v1/signup", body, null, false);
            if (r == null) return "مش قادر أوصل للسيرفر. جرّب لما النت يرجع.";
            if (r.has("error") || r.has("msg")) return arabicError(r.optString("msg", r.optString("error_description", "مش قادر أعمل الحساب")));
            storeSession(c, r);
            return null;
        } catch (Exception e) {
            return "حصلت مشكلة في إنشاء الحساب";
        }
    }

    public static String signIn(Context c, String id, String password) {
        try {
            JSONObject body = new JSONObject();
            body.put("email", identifier(id));
            body.put("password", password);
            JSONObject r = post(c, "/auth/v1/token?grant_type=password", body, null, false);
            if (r == null) return "مش قادر أوصل للسيرفر. جرّب لما النت يرجع.";
            if (r.has("error") || r.optString("error_description", "").length() > 0) {
                String raw = r.optString("error_description", r.optString("msg",
                        r.optString("message", "بيانات الدخول غلط")));
                return arabicError(raw) + detail(r, raw);
            }
            if (!r.has("access_token")) {
                String raw = r.optString("msg", r.optString("message", "بيانات الدخول غلط"));
                return arabicError(raw) + detail(r, raw);
            }
            storeSession(c, r);
            p(c).edit().putString(P_EMAIL, identifier(id)).apply();
            return null;
        } catch (Exception e) {
            return "حصلت مشكلة في الدخول";
        }
    }

    /** تغيير باسورد الحساب (بيأثر على الموقع والتطبيق) */
    public static String changePassword(Context c, String newPass) {
        if (!signedIn(c)) return "مفيش حساب";
        try {
            JSONObject body = new JSONObject();
            body.put("password", newPass);
            JSONObject r = put(c, "/auth/v1/user", body, token(c));
            if (r == null) return "مش قادر أوصل للسيرفر";
            if (r.has("error") || r.optString("error_description", "").length() > 0)
                return arabicError(r.optString("error_description", r.optString("msg", "مش قادر أغير الباسورد")));
            return null;
        } catch (Exception e) {
            return "مش قادر أغير الباسورد";
        }
    }

    public static void signOut(Context c) {
        p(c).edit().remove(P_ACCESS).remove(P_REFRESH).remove(P_UID).apply();
    }


    /** وقت انتهاء التوكن (مللي ثانية) من الـJWT نفسه — 0 لو مش معروف */
    public static long tokenExpMs(Context c) {
        try {
            String t = token(c);
            int i = t.indexOf('.');
            if (i < 0) return 0;
            int j = t.indexOf('.', i + 1);
            if (j < 0) return 0;
            String payload = t.substring(i + 1, j);
            byte[] raw = android.util.Base64.decode(payload, android.util.Base64.URL_SAFE
                    | android.util.Base64.NO_PADDING | android.util.Base64.NO_WRAP);
            JSONObject o = new JSONObject(new String(raw, "UTF-8"));
            long exp = o.optLong("exp", 0);
            return exp > 0 ? exp * 1000L : 0;
        } catch (Exception e) { return 0; }
    }

    /** حالة الجلسة بكلام مفهوم — بتظهر في سطر التشخيص */
    public static String tokenState(Context c) {
        if (!signedIn(c)) return "مفيش توكن (مش مسجل دخول)";
        long exp = tokenExpMs(c);
        if (exp == 0) return "فيه توكن (مدة غير معروفة)";
        long now = System.currentTimeMillis();
        String at = new java.text.SimpleDateFormat("h:mm a", new java.util.Locale("ar", "EG"))
                .format(new java.util.Date(exp));
        if (exp <= now) return "التوكن منتهي من " + at;
        long mins = (exp - now) / 60000L;
        return "التوكن سليم لحد " + at + " (باقي " + mins + " دقيقة)";
    }

    /** بيتأكد إن التوكن صالح، وبيجدده لو قرب يخلص أو خلص. بيرجع true لو الجلسة شغالة */
    public static boolean ensureSession(Context c) {
        if (!signedIn(c)) return false;
        long exp = tokenExpMs(c);
        long now = System.currentTimeMillis();
        if (exp > 0 && exp - now > 5 * 60 * 1000L) return true;   // باقي أكتر من ٥ دقايق
        return refreshSession(c);
    }

    private static void storeSession(Context c, JSONObject r) {
        try {
            String at = r.optString("access_token", "");
            String rt = r.optString("refresh_token", "");
            JSONObject user = r.optJSONObject("user");
            String uid = user != null ? user.optString("id", "") : "";
            SharedPreferences.Editor e = p(c).edit();
            if (at.length() > 0) e.putString(P_ACCESS, at);
            if (rt.length() > 0) e.putString(P_REFRESH, rt);
            if (uid.length() > 0) e.putString(P_UID, uid);
            e.apply();
        } catch (Exception e) { }
    }

    /** تفاصيل تقنية صغيرة جنب الرسالة — تساعد في التشخيص (كود HTTP + رد السيرفر) */
    private static String detail(JSONObject r, String raw) {
        String code = r.has("error") ? String.valueOf(r.optInt("error", 0)) : "";
        String d = "";
        if (code.length() > 0 && !"0".equals(code)) d += " [" + code + "]";
        if (raw != null && raw.length() > 0 && !d.contains(raw)) d += " " + raw;
        return d;
    }

    private static String arabicError(String s) {
        String x = s == null ? "" : s.toLowerCase();
        if (x.contains("invalid login") || x.contains("invalid_grant")) return "الإيميل أو الباسورد غلط";
        if (x.contains("already registered") || x.contains("already been registered")) return "الإيميل ده متسجل قبل كده — جرّب تدخل";
        if (x.contains("email not confirmed")) return "لازم تأكيد الإيميل الأول";
        if (x.contains("password") && x.contains("6")) return "الباسورد لازم ٦ حروف على الأقل";
        return s == null || s.length() == 0 ? "حصلت مشكلة" : s;
    }

    // ---------- المزامنة ----------

    /** يرفع بيانات المعلم للسيرفر (لو داخل). بيرجع null لو تمام */
    public static String push(Context c) {
        if (!configured(c) || !signedIn(c)) return "مفيش حساب";
        String uid = p(c).getString(P_UID, "");
        if (uid.length() == 0) return "مفيش حساب";
        try {
            JSONObject body = new JSONObject();
            body.put("user_id", uid);
            body.put("payload", Store.snapshot(c));
            String table = c.getString(R.string.sb_table);
            JSONObject r = post(c, "/rest/v1/" + table + "?on_conflict=user_id", body, token(c), true);
            if (r == null && refreshSession(c)) {
                r = post(c, "/rest/v1/" + table + "?on_conflict=user_id", body, token(c), true);
            }
            if (r == null) return "المزامنة ما تمتش";
            p(c).edit().putLong("synced_at", System.currentTimeMillis()).apply();
            return null;
        } catch (Exception e) {
            return "المزامنة ما تمتش";
        }
    }

    /** ينزّل بيانات المعلم من السيرفر ويطبّقها لو أحدث */
    public static String pull(Context c) {
        if (!configured(c) || !signedIn(c)) return "مفيش حساب";
        String uid = p(c).getString(P_UID, "");
        if (uid.length() == 0) return "مفيش حساب";
        try {
            String table = c.getString(R.string.sb_table);
            JSONObject r = get(c, "/rest/v1/" + table + "?user_id=eq." + uid + "&select=payload", token(c));
            if (r == null && refreshSession(c)) {
                r = get(c, "/rest/v1/" + table + "?user_id=eq." + uid + "&select=payload", token(c));
            }
            if (r == null) return "المزامنة ما تمتش";
            org.json.JSONArray arr = r.optJSONArray("_array");
            if (arr == null || arr.length() == 0) return null;
            JSONObject row = arr.optJSONObject(0);
            JSONObject payload = row == null ? null : row.optJSONObject("payload");
            if (payload != null) Store.apply(c, payload);
            return null;
        } catch (Exception e) {
            return "المزامنة ما تمتش";
        }
    }

    /** مزامنة كاملة في الخلفية — بتتم بصمت */
    public static void background(final Context c) {
        if (!configured(c) || !signedIn(c)) return;
        new Thread(new Runnable() {
            public void run() {
                try {
                    pull(c);
                    push(c);
                } catch (Exception e) { }
            }
        }).start();
    }

    /** نداء دالة (RPC) على Supabase — بيرجع JSONObject أو JSONArray أو null */

    /** بيجدد الـaccess token بالـrefresh token (التوكن بيعيش ساعة) */
    public static boolean refreshSession(Context c) {
        try {
            String rt = p(c).getString(P_REFRESH, "");
            if (rt == null || rt.length() < 10) return false;
            JSONObject body = new JSONObject();
            body.put("refresh_token", rt);
            JSONObject r = post(c, "/auth/v1/token?grant_type=refresh_token", body, null, false);
            if (r != null && r.has("access_token")) {
                storeSession(c, r);
                return true;
            }
        } catch (Exception e) { }
        return false;
    }

    public static Object rpc(Context c, String fn, JSONObject body) {
        Object r = rpcOnce(c, fn, body);
        if (r == null && signedIn(c) && refreshSession(c)) {
            r = rpcOnce(c, fn, body);
        }
        return r;
    }

    private static Object rpcOnce(Context c, String fn, JSONObject body) {
        if (!configured(c) || !signedIn(c)) return null;
        try {
            URL u = new URL(url(c) + "/rest/v1/rpc/" + fn);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(15000);
            con.setReadTimeout(25000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + token(c));
            OutputStream os = con.getOutputStream();
            os.write((body == null ? new JSONObject() : body).toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = con.getResponseCode();
            InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            String text = read(is);
            if (code >= 400) return null;
            text = text == null ? "" : text.trim();
            if (text.length() == 0) return new JSONObject();
            if (text.startsWith("[")) return new org.json.JSONArray(text);
            if (text.startsWith("{")) return new JSONObject(text);
            // بعض الدوال بترجع قيمة مفردة (true/false/رقم) زي am_i_admin
            JSONObject wrap = new JSONObject();
            if ("true".equals(text)) wrap.put("value", true);
            else if ("false".equals(text)) wrap.put("value", false);
            else if (!"null".equals(text)) {
                try { wrap.put("value", new org.json.JSONTokener(text).nextValue()); }
                catch (Exception e) { wrap.put("value", text); }
            }
            return wrap;
        } catch (Exception e) {
            return null;
        }
    }


    /** نفس rpc لكن بيشتغل من غير تسجيل دخول (زي phone_registered) */
    public static Object rpcPublic(Context c, String fn, JSONObject body) {
        if (!configured(c)) return null;
        try {
            URL u = new URL(url(c) + "/rest/v1/rpc/" + fn);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + anon(c));
            OutputStream os = con.getOutputStream();
            os.write((body == null ? new JSONObject() : body).toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = con.getResponseCode();
            if (code >= 400) return null;
            String text = read(con.getInputStream());
            text = text == null ? "" : text.trim();
            if (text.startsWith("[")) return new org.json.JSONArray(text);
            if (text.startsWith("{")) return new JSONObject(text);
            JSONObject wrap = new JSONObject();
            if ("true".equals(text)) wrap.put("value", true);
            else if ("false".equals(text)) wrap.put("value", false);
            return wrap;
        } catch (Exception e) {
            return null;
        }
    }


    /** بينزّل بيانات المعلم من الحساب (الاسم/التخصص/النوع/نظام العمل) لو مش موجودة محليًا */
    public static void fetchProfile(Context c) {
        if (!signedIn(c)) return;
        try {
            JSONObject r = get(c, "/auth/v1/user", token(c));
            if (r == null) return;
            JSONObject meta = r.optJSONObject("user_metadata");
            if (meta == null) return;
            String full = meta.optString("full_name", "").trim();
            String n2 = meta.optString("name2", "").trim();
            String sp = meta.optString("specialty", "").trim();
            String gd = meta.optString("gender", "").trim();
            int wd = meta.optInt("work_days", 0);
            SharedPreferences.Editor e = p(c).edit();
            if (Prefs.name(c).length() == 0 && full.length() > 0) {
                // لو الاسم الكامل فيه اسمين، نقسمهم
                int sp1 = full.indexOf(' ');
                if (n2.length() == 0 && sp1 > 0) {
                    e.putString("teacher_name", full.substring(0, sp1));
                    e.putString("name2", full.substring(sp1 + 1).trim());
                } else {
                    e.putString("teacher_name", full);
                }
            }
            if (Prefs.name2(c).length() == 0 && n2.length() > 0) e.putString("name2", n2);
            if (Prefs.specialty(c).length() == 0 && sp.length() > 0) e.putString("specialty", sp);
            if (gd.length() > 0 && !gd.equals(Prefs.gender(c))) e.putString("gender", gd);
            if (wd == 5 || wd == 6) e.putInt("work_days", wd);
            e.apply();
        } catch (Exception ex) { }
    }

    private static String token(Context c) {
        String t = p(c).getString(P_ACCESS, "");
        return t == null ? "" : t;
    }

    // ---------- HTTP ----------

    private static JSONObject post(Context c, String path, JSONObject body, String bearer, boolean upsert) {
        try {
            URL u = new URL(url(c) + path);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + (bearer == null || bearer.length() == 0 ? anon(c) : bearer));
            if (upsert) {
                con.setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal");
            }
            OutputStream os = con.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = con.getResponseCode();
            InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            String text = read(is);
            JSONObject out = parseObject(text);
            if (out == null) out = new JSONObject();
            if (code >= 400) out.put("error", code);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject put(Context c, String path, JSONObject body, String bearer) {
        try {
            URL u = new URL(url(c) + path);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("PUT");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + (bearer == null || bearer.length() == 0 ? anon(c) : bearer));
            OutputStream os = con.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = con.getResponseCode();
            InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            String text = read(is);
            JSONObject out = parseObject(text);
            if (out == null) out = new JSONObject();
            if (code >= 400) out.put("error", code);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject patch(Context c, String path, JSONObject body, String bearer) {
        try {
            URL u = new URL(url(c) + path);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("PATCH");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + (bearer == null || bearer.length() == 0 ? anon(c) : bearer));
            OutputStream os = con.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = con.getResponseCode();
            InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            JSONObject out = parseObject(read(is));
            if (out == null) out = new JSONObject();
            if (code >= 400) out.put("error", code);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * بعد شاشة «بيانات المعلم»: بنرفع الاسم للسيرفر (metadata + صف teachers)
     * عشان لوحة التحكم تعرض اسم المعلم مش فاضي.
     */
    public static void pushProfile(Context c) {
        if (!signedIn(c)) return;
        try {
            String full = (Prefs.name(c) + " " + Prefs.name2(c)).trim();
            if (full.length() == 0) return;
            JSONObject data = new JSONObject();
            data.put("full_name", full);
            data.put("name2", Prefs.name2(c));
            data.put("specialty", Prefs.specialty(c));
            data.put("gender", Prefs.gender(c));
            data.put("work_days", Prefs.workDays(c));
            JSONObject body = new JSONObject();
            body.put("data", data);
            put(c, "/auth/v1/user", body, token(c));
            String uid = p(c).getString(P_UID, "");
            if (uid.length() > 0) {
                JSONObject row = new JSONObject();
                row.put("full_name", full);
                patch(c, "/rest/v1/teachers?id=eq." + uid, row, token(c));
            }
        } catch (Exception e) { }
    }

    private static JSONObject get(Context c, String path, String bearer) {
        try {
            URL u = new URL(url(c) + path);
            HttpURLConnection con = (HttpURLConnection) u.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setRequestProperty("apikey", anon(c));
            con.setRequestProperty("Authorization", "Bearer " + (bearer == null || bearer.length() == 0 ? anon(c) : bearer));
            int code = con.getResponseCode();
            InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            String text = read(is);
            JSONObject out = new JSONObject();
            try {
                out.put("_array", new org.json.JSONArray(text));
            } catch (Exception e) {
                JSONObject o = parseObject(text);
                if (o != null) return o;
            }
            if (code >= 400) out.put("error", code);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject parseObject(String text) {
        try {
            if (text == null || text.trim().length() == 0) return new JSONObject();
            return new JSONObject(text);
        } catch (Exception e) {
            return null;
        }
    }

    private static String read(InputStream is) {
        try {
            if (is == null) return "";
            BufferedReader r = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
