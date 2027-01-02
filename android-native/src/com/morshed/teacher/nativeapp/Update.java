package com.morshed.teacher.nativeapp;

import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * فحص التحديثات: بيقرا version.json من استضافة التطبيق ويقارن رقم النسخة.
 * لو فيه أحدث بيرجّع لينك الـAPK المباشر.
 */
public class Update {
    public static final String JSON_URL =
            "https://almorshed-teacher.github.io/morshed-teacher/version.json";
    public static final String PAGE_URL =
            "https://almorshed-teacher.github.io/morshed-teacher/";

    public interface Cb {
        void done(int latestCode, String latestName, String apkUrl, String notes, String error);
    }

    public static void check(final Context c, final Cb cb) {
        new Thread(new Runnable() {
            public void run() {
                int code = 0;
                String name = "", apk = "", notes = "", err = null;
                try {
                    HttpURLConnection con = (HttpURLConnection) new URL(JSON_URL).openConnection();
                    con.setConnectTimeout(12000);
                    con.setReadTimeout(15000);
                    con.setRequestProperty("Cache-Control", "no-cache");
                    InputStream is = con.getInputStream();
                    String text = read(is);
                    is.close();
                    JSONObject o = new JSONObject(text);
                    code = o.optInt("versionCode", 0);
                    name = o.optString("versionName", "");
                    apk = o.optString("apk", "");
                    notes = o.optString("notes", "");
                    if (code <= 0) err = "ملف التحديث مش مقروء";
                } catch (Exception e) {
                    err = "مش قادر أوصل لسيرفر التحديثات. اتأكد من النت وجرّب تاني.";
                }
                final int fc = code;
                final String fn = name, fa = apk, fno = notes, fe = err;
                cb.done(fc, fn, fa, fno, fe);
            }
        }).start();
    }

    private static String read(InputStream in) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        return sb.toString();
    }

    public static String ar(Context c, int n) {
        if (Lang.on(c)) return String.valueOf(n);
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : String.valueOf(n).toCharArray()) {
            b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        }
        return b.toString();
    }
}
