package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * رصد الدرجات — أندرويد أصلي بالكامل (بدل rasd.html).
 * نفس مفاتيح ١٢٩٩: rasd_v1 · rasd_ndays · rasd_live · rasd_lock · mr_cls
 */
public class RasdActivity extends BaseActivity {
    private float d;
    private JSONObject S;
    private LinearLayout chips, box;
    private String tab = "att";
    private int week = 0;

    private static final String[] DAYS5 = {"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس"};
    private static final String[] MARKS = {"", "ح", "غ", "ت"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_rasd);
        d = getResources().getDisplayMetrics().density;
        Ui.fonts(findViewById(android.R.id.content), this);

        S = RasdStore.load(this);
        ((TextView) findViewById(R.id.pageTitle)).setText("رصد الدرجات");
        chips = (LinearLayout) findViewById(R.id.chipsRow);
        box = (LinearLayout) findViewById(R.id.rasdBox);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(RasdActivity.this, SettingsActivity.class)); }
        });
        findViewById(R.id.tabAtt).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tab = "att"; build(); }
        });
        findViewById(R.id.tabWeek).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tab = "week"; build(); }
        });
        findViewById(R.id.tabMonth).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tab = "month"; build(); }
        });
        findViewById(R.id.tabSheet).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tab = "sheet"; build(); }
        });
        build();
    }

    private int ndays() { return RasdStore.ndays(this); }

    private String[] days() {
        int n = ndays();
        String[] out = new String[n];
        for (int i = 0; i < n; i++) out[i] = DAYS5[i];
        return out;
    }

    private JSONObject curClass() { return RasdStore.curClass(S); }

    private String curId() {
        JSONObject c = curClass();
        return c == null ? "" : c.optString("id", "");
    }

    private JSONArray students() {
        JSONObject c = curClass();
        JSONArray a = c == null ? null : c.optJSONArray("students");
        return a == null ? new JSONArray() : a;
    }

    // ===== علامة الخانة: att[classId][week][student|day] = p|a|l =====
    private String markOf(String student, String day) {
        try {
            JSONObject att = S.optJSONObject("att");
            if (att == null) return "";
            JSONObject byClass = att.optJSONObject(curId());
            if (byClass == null) return "";
            JSONObject byWeek = byClass.optJSONObject(String.valueOf(week));
            if (byWeek == null) return "";
            String v = byWeek.optString(student + "|" + day, "");
            if ("p".equals(v)) return "ح";
            if ("a".equals(v)) return "غ";
            if ("l".equals(v)) return "ت";
            return "";
        } catch (Exception e) { return ""; }
    }

    private void setMark(String student, String day, String mark) {
        try {
            JSONObject att = S.optJSONObject("att");
            if (att == null) { att = new JSONObject(); S.put("att", att); }
            JSONObject byClass = att.optJSONObject(curId());
            if (byClass == null) { byClass = new JSONObject(); att.put(curId(), byClass); }
            JSONObject byWeek = byClass.optJSONObject(String.valueOf(week));
            if (byWeek == null) { byWeek = new JSONObject(); byClass.put(String.valueOf(week), byWeek); }
            String v = "ح".equals(mark) ? "p" : "غ".equals(mark) ? "a" : "ت".equals(mark) ? "l" : "";
            if (v.length() == 0) byWeek.remove(student + "|" + day);
            else byWeek.put(student + "|" + day, v);
            RasdStore.save(this, S);
        } catch (Exception e) { }
    }

    private void build() {
        buildHeaderSub();
        buildChips();
        buildTabs();
        box.removeAllViews();
        JSONObject c = curClass();
        if (students().length() == 0) {
            box.addView(emptyCard());
        } else if ("att".equals(tab) || "week".equals(tab)) {
            box.addView(weekGrid());
        } else {
            box.addView(soonCard("month".equals(tab) ? "عرض الشهر" : "كشف الفصل"));
        }
    }

    private void buildHeaderSub() {
        TextView sub = (TextView) findViewById(R.id.pageSub);
        sub.setText("سجل الغياب · الأسبوع " + Ui.ar(String.valueOf(week + 1)));
    }

    private void buildTabs() {
        int on = R.drawable.bg_tab_on, off = R.drawable.bg_tab_off;
        int[] ids = {R.id.tabAtt, R.id.tabWeek, R.id.tabMonth, R.id.tabSheet};
        String[] keys = {"att", "week", "month", "sheet"};
        for (int i = 0; i < ids.length; i++) {
            TextView t = (TextView) findViewById(ids[i]);
            boolean active = keys[i].equals(tab);
            t.setBackgroundResource(active ? on : off);
            t.setTextColor(active ? 0xFFFFFFFF : 0xFF54706D);
        }
    }

    private void buildChips() {
        chips.removeAllViews();
        JSONArray cl = S.optJSONArray("classes");
        for (int i = 0; cl != null && i < cl.length(); i++) {
            final JSONObject c = cl.optJSONObject(i);
            if (c == null) continue;
            String id = c.optString("id", "");
            String name = c.optString("name", "");
            if (name.length() == 0) name = "فصل " + Ui.ar(String.valueOf(i + 1));
            TextView chip = new TextView(this);
            chip.setText(name);
            chip.setTextSize(12.5f);
            chip.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            boolean active = id.equals(curId());
            chip.setTextColor(active ? 0xFFFFFFFF : 0xFF0E9E93);
            chip.setBackgroundResource(active ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
            chip.setPadding((int) (12 * d), (int) (9 * d), (int) (12 * d), (int) (9 * d));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd((int) (8 * d));
            chip.setLayoutParams(lp);
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    try { S.put("cur", c.optString("id")); RasdStore.save(RasdActivity.this, S); } catch (Exception e) { }
                    week = 0;
                    build();
                }
            });
            chips.addView(chip);
        }
        TextView add = new TextView(this);
        add.setText("+");
        add.setTextSize(16);
        add.setGravity(Gravity.CENTER);
        add.setTextColor(0xFF0E9E93);
        add.setBackgroundResource(R.drawable.bg_tab_off);
        add.setPadding((int) (14 * d), (int) (6 * d), (int) (14 * d), (int) (6 * d));
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { addClassDialog(); }
        });
        chips.addView(add);
    }

    private View emptyCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card_mint);
        int p = (int) (16 * d);
        card.setPadding(p, p, p, p);

        TextView t = new TextView(this);
        t.setText("أضف فصلك أولاً");
        t.setTextSize(17);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF103330);
        card.addView(t);

        TextView m = new TextView(this);
        m.setText("اكتب أسماء الطلاب، وبتتحفظ على الجهاز وبتتزامن بعدين.");
        m.setTextSize(12);
        m.setGravity(Gravity.CENTER);
        m.setTextColor(0xFF7E9A97);
        m.setPadding(0, (int) (6 * d), 0, (int) (14 * d));
        card.addView(m);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView manual = new TextView(this);
        manual.setText("أسماء يدوي");
        manual.setTextSize(13.5f);
        manual.setGravity(Gravity.CENTER);
        manual.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        manual.setTextColor(0xFF0E9E93);
        manual.setBackgroundResource(R.drawable.bg_tab_off);
        manual.setPadding(0, (int) (14 * d), 0, (int) (14 * d));
        LinearLayout.LayoutParams m1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        m1.setMarginEnd((int) (5 * d));
        manual.setLayoutParams(m1);
        manual.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { namesDialog(); }
        });
        row.addView(manual);

        TextView imp = new TextView(this);
        imp.setText("استيراد كشف");
        imp.setTextSize(13.5f);
        imp.setGravity(Gravity.CENTER);
        imp.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        imp.setTextColor(0xFFFFFFFF);
        imp.setBackgroundResource(R.drawable.bg_tab_on);
        imp.setPadding(0, (int) (14 * d), 0, (int) (14 * d));
        LinearLayout.LayoutParams m2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        m2.setMarginStart((int) (5 * d));
        imp.setLayoutParams(m2);
        imp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(RasdActivity.this, "استيراد الكشوف هييجي في التحديث الجاي — استخدم «أسماء يدوي» دلوقتي"); }
        });
        row.addView(imp);
        card.addView(row);
        return card;
    }

    private void namesDialog() {
        final EditText ed = new EditText(this);
        ed.setHint("اسم في كل سطر");
        ed.setMinLines(6);
        ed.setGravity(Gravity.TOP | Gravity.RIGHT);
        ed.setTextSize(14);
        ed.setTypeface(Ui.typeface(this, Ui.W_MED));
        new android.app.AlertDialog.Builder(this)
                .setTitle("أسماء الطلاب")
                .setView(ed)
                .setPositiveButton("حفظ", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dlg, int w) {
                        try {
                            JSONArray arr = new JSONArray();
                            for (String line : ed.getText().toString().split("\n")) {
                                String nm = line.trim();
                                if (nm.length() > 0) arr.put(nm);
                            }
                            JSONObject c = curClass();
                            if (c != null) c.put("students", arr);
                            RasdStore.save(RasdActivity.this, S);
                            build();
                        } catch (Exception e) { }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void addClassDialog() {
        final EditText ed = new EditText(this);
        ed.setHint("مثال: عربي · ٤/١");
        ed.setTextSize(14);
        new android.app.AlertDialog.Builder(this)
                .setTitle("فصل جديد")
                .setView(ed)
                .setPositiveButton("إضافة", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dlg, int w) {
                        try {
                            String nm = ed.getText().toString().trim();
                            if (nm.length() == 0) return;
                            JSONArray cl = S.optJSONArray("classes");
                            if (cl == null) { cl = new JSONArray(); S.put("classes", cl); }
                            String id = "c" + (cl.length() + 1);
                            JSONObject c = new JSONObject();
                            c.put("id", id);
                            c.put("name", nm);
                            c.put("students", new JSONArray());
                            cl.put(c);
                            S.put("cur", id);
                            RasdStore.save(RasdActivity.this, S);
                            build();
                        } catch (Exception e) { }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    /** شبكة الطلاب × أيام الأسبوع — الضغط على الخانة بيلف بين حاضر/غائب/متأخر */
    private View weekGrid() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        wrap.setBackgroundResource(R.drawable.bg_card_mint);
        int p = (int) (8 * d);
        wrap.setPadding(p, p, p, p);

        String[] ds = days();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView corner = new TextView(this);
        corner.setText("الطالب");
        corner.setTextSize(10);
        corner.setGravity(Gravity.CENTER);
        corner.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        corner.setTextColor(0xFF54706D);
        corner.setLayoutParams(new LinearLayout.LayoutParams((int) (86 * d), (int) (34 * d)));
        head.addView(corner);
        for (String day : ds) {
            TextView h = new TextView(this);
            h.setText(day);
            h.setTextSize(9.5f);
            h.setGravity(Gravity.CENTER);
            h.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            h.setTextColor(0xFF54706D);
            h.setLayoutParams(new LinearLayout.LayoutParams(0, (int) (34 * d), 1f));
            head.addView(h);
        }
        wrap.addView(head);

        JSONArray st = students();
        for (int i = 0; i < st.length(); i++) {
            final String name = st.optString(i, "");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = (int) (3 * d);
            row.setLayoutParams(rlp);

            TextView nm = new TextView(this);
            nm.setText((i + 1) + ". " + name);
            nm.setTextSize(10.5f);
            nm.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
            nm.setTypeface(Ui.typeface(this, Ui.W_MED));
            nm.setTextColor(0xFF103330);
            nm.setPadding((int) (4 * d), 0, (int) (4 * d), 0);
            nm.setLayoutParams(new LinearLayout.LayoutParams((int) (86 * d), (int) (36 * d)));
            row.addView(nm);

            for (final String day : ds) {
                final TextView cell = new TextView(this);
                final String cur = markOf(name, day);
                cell.setText(cur);
                cell.setTextSize(11);
                cell.setGravity(Gravity.CENTER);
                cell.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                cell.setTextColor("غ".equals(cur) ? 0xFFB42318 : "ت".equals(cur) ? 0xFF9A6A2E : 0xFF0E9E93);
                cell.setBackgroundResource(R.drawable.bg_tab_off);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, (int) (36 * d), 1f);
                clp.setMarginStart((int) (3 * d));
                cell.setLayoutParams(clp);
                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        int idx = 0;
                        for (int k = 0; k < MARKS.length; k++) if (MARKS[k].equals(cell.getText().toString())) idx = k;
                        String next = MARKS[(idx + 1) % MARKS.length];
                        setMark(name, day, next);
                        cell.setText(next);
                        cell.setTextColor("غ".equals(next) ? 0xFFB42318
                                : "ت".equals(next) ? 0xFF9A6A2E : 0xFF0E9E93);
                    }
                });
                row.addView(cell);
            }
            wrap.addView(row);
        }

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = (int) (10 * d);
        nav.setLayoutParams(nlp);

        TextView prev = navBtn("الأسبوع السابق", week > 0);
        prev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (week > 0) { week--; build(); } }
        });
        TextView next = navBtn("الأسبوع الجاي", true);
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { week++; build(); }
        });
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        b1.setMarginEnd((int) (4 * d));
        prev.setLayoutParams(b1);
        next.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(prev);
        nav.addView(next);
        wrap.addView(nav);
        return wrap;
    }

    private TextView navBtn(String txt, boolean on) {
        TextView t = new TextView(this);
        t.setText(txt);
        t.setTextSize(12);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(on ? 0xFFFFFFFF : 0xFFB5C9C6);
        t.setBackgroundResource(on ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        t.setPadding(0, (int) (11 * d), 0, (int) (11 * d));
        return t;
    }

    private View soonCard(String title) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card_mint);
        int p = (int) (20 * d);
        card.setPadding(p, p, p, p);
        TextView t = new TextView(this);
        t.setText(title + " — جاي في التحديث الجاي");
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF103330);
        card.addView(t);
        return card;
    }
}
