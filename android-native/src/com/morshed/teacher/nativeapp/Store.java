package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.util.Base64;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;

/** بيانات المعلم المحلية اللي بتتزامن — كلها من الإعدادات المحلية */
public class Store {

    /** كل بيانات المعلم في JSON واحد */
    public static JSONObject snapshot(Context c) {
        JSONObject o = new JSONObject();
        try {
            o.put("name", Prefs.name(c));
            o.put("stage", Prefs.stage(c));
            o.put("subject", Prefs.subject(c));
            o.put("grade", Prefs.grade(c));
            o.put("term", Prefs.term(c));
            o.put("classes", Prefs.classesRaw(c));
            o.put("schedule", Prefs.p(c).getString("schedule", ""));
            o.put("sounds", Prefs.soundsMuted(c));
            o.put("ringtone", Prefs.p(c).getString(Prefs.KEY_RINGTONE, ""));
            o.put("font", Prefs.fontStep(c));
            o.put("photo", photoBase64(c));
            o.put("updated", System.currentTimeMillis());
        } catch (Exception e) { }
        return o;
    }

    /** يطبّق بيانات جاية من السيرفر على المحلي (لو أحدث) */
    public static boolean apply(Context c, JSONObject o) {
        try {
            long remote = o.optLong("updated", 0);
            long local = Prefs.p(c).getLong("synced_at", 0);
            if (remote <= local) return false;
            if (o.has("name")) Prefs.setName(c, o.optString("name", ""));
            if (o.has("stage")) Prefs.setStage(c, o.optInt("stage", 1));
            if (o.has("subject")) Prefs.setSubject(c, o.optInt("subject", 0));
            if (o.has("grade")) Prefs.setGrade(c, o.optInt("grade", 4));
            if (o.has("term")) Prefs.setTerm(c, o.optInt("term", 1));
            if (o.has("classes")) Prefs.p(c).edit().putString(Prefs.KEY_CLASSES, o.optString("classes", "")).apply();
            if (o.has("schedule")) Prefs.p(c).edit().putString("schedule", o.optString("schedule", "")).apply();
            if (o.has("ringtone")) Prefs.p(c).edit().putString(Prefs.KEY_RINGTONE, o.optString("ringtone", "")).apply();
            if (o.has("font")) Prefs.setFontStep(c, o.optInt("font", 10));
            if (o.has("sounds")) Prefs.setSoundsMuted(c, o.optBoolean("sounds", false));
            String ph = o.optString("photo", "");
            if (ph.length() > 0) writePhoto(c, ph);
            Prefs.p(c).edit().putLong("synced_at", remote).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String photoBase64(Context c) {
        try {
            File f = Photo.file(c);
            if (!f.exists() || f.length() == 0) return "";
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            in.close();
            return Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private static void writePhoto(Context c, String b64) {
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            java.io.FileOutputStream out = new java.io.FileOutputStream(Photo.file(c));
            out.write(bytes);
            out.close();
        } catch (Exception e) { }
    }
}
