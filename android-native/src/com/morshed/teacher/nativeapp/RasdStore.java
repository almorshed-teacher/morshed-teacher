package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * تخزين «رصد الدرجات» — نفس مفاتيح ١٢٩٩ بالحرف:
 *   rasd_v1   : {v, classes:[{id,name,students:[]}], cur, marks:{}, exams:{}, dates:{}, att:{}, ui:{}}
 *   rasd_ndays: '5' | '6'   ·  rasd_live: '4'  ·  rasd_lock: '8'  ·  mr_cls: [{s,g,c}]
 */
public class RasdStore {
    public static final String PREF = "rasd_prefs";
    public static final String KEY = "rasd_v1";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static JSONObject blank() {
        try {
            JSONObject o = new JSONObject();
            o.put("v", 1);
            JSONArray cl = new JSONArray();
            JSONObject c1 = new JSONObject();
            c1.put("id", "c1");
            c1.put("name", "");
            c1.put("students", new JSONArray());
            cl.put(c1);
            o.put("classes", cl);
            o.put("cur", "c1");
            o.put("marks", new JSONObject());
            o.put("exams", new JSONObject());
            o.put("dates", new JSONObject());
            o.put("att", new JSONObject());
            JSONObject ui = new JSONObject();
            ui.put("tab", "att");
            ui.put("week", 0);
            ui.put("month", 0);
            o.put("ui", ui);
            return o;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static JSONObject load(Context c) {
        String raw = p(c).getString(KEY, "");
        if (raw != null && raw.length() > 2) {
            try {
                JSONObject o = new JSONObject(raw);
                if (o.optJSONArray("classes") != null) return o;
            } catch (Exception e) { }
        }
        JSONObject o = blank();
        // migration: فصولنا المحفوظة (mr_cls) تتحول لفصول الرصد
        try {
            JSONArray mine = Prefs.classItems(c);
            if (mine != null && mine.length() > 0) {
                JSONArray cl = new JSONArray();
                for (int i = 0; i < mine.length(); i++) {
                    JSONObject it = mine.optJSONObject(i);
                    if (it == null) continue;
                    JSONObject nc = new JSONObject();
                    nc.put("id", "c" + (i + 1));
                    nc.put("name", Ui.SUBJECTS[Math.max(0, Math.min(Ui.SUBJECTS.length - 1, it.optInt("s", 0)))]
                            + " · " + Ui.ar(String.valueOf(it.optInt("g", 4))) + "/" + Ui.ar(String.valueOf(it.optInt("c", 1))));
                    nc.put("students", new JSONArray());
                    nc.put("s", it.optInt("s", 0));
                    nc.put("g", it.optInt("g", 4));
                    nc.put("c", it.optInt("c", 1));
                    cl.put(nc);
                }
                if (cl.length() > 0) {
                    o.put("classes", cl);
                    o.put("cur", cl.getJSONObject(0).optString("id", "c1"));
                }
            }
        } catch (Exception e) { }
        return o;
    }

    public static void save(Context c, JSONObject o) {
        p(c).edit().putString(KEY, o.toString()).apply();
    }

    public static JSONObject curClass(JSONObject o) {
        try {
            JSONArray cl = o.optJSONArray("classes");
            if (cl == null || cl.length() == 0) return null;
            String cur = o.optString("cur", "");
            for (int i = 0; i < cl.length(); i++) {
                JSONObject c = cl.optJSONObject(i);
                if (c != null && cur.equals(c.optString("id"))) return c;
            }
            return cl.optJSONObject(0);
        } catch (Exception e) { return null; }
    }

    public static int ndays(Context c) {
        return "6".equals(p(c).getString("rasd_ndays", "5")) ? 6 : 5;
    }

    public static void setNdays(Context c, int n) {
        p(c).edit().putString("rasd_ndays", n == 6 ? "6" : "5").apply();
    }
}
