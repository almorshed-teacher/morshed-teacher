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
    /** الشهر المعروض في تاب «الشهر» — ٠/١/٢ وكل شهر ٥ أسابيع زي ١٢٩٩ */
    private int month = 0;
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
        } else if ("att".equals(tab)) {
            box.addView(weekGrid());
        } else if ("week".equals(tab)) {
            box.addView(weekMarks());
        } else if ("month".equals(tab)) {
            box.addView(monthView());
        } else if ("sheet".equals(tab)) {
            box.addView(kashfView());
        } else {
            box.addView(soonCard("كشف الفصل"));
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

    // ===== تاب الأسبوع: ٤ أعمدة درجات + المجموع (زي ١٢٩٩) =====
    private View weekMarks() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // شرائح الأسابيع
        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(this);
        hs.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int w = 0; w < RasdModel.NW; w++) {
            final int wi = w;
            TextView c = new TextView(this);
            c.setText(Ui.ar(String.valueOf(w + 1)));
            c.setTextSize(11);
            c.setGravity(Gravity.CENTER);
            c.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            c.setTextColor(w == week ? 0xFFFFFFFF : 0xFF146B62);
            c.setBackgroundResource(w == week ? R.drawable.bg_cap_gold : R.drawable.bg_cap_white);
            c.setPadding((int) (11 * d), (int) (7 * d), (int) (11 * d), (int) (7 * d));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd((int) (5 * d));
            c.setLayoutParams(clp);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { week = wi; build(); }
            });
            chips.addView(c);
        }
        hs.addView(chips);
        wrap.addView(hs);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_month_card);
        int p = (int) (10 * d);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.topMargin = (int) (8 * d);
        card.setLayoutParams(klp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t1 = new TextView(this);
        String dl = RasdModel.dateLabel(RasdModel.weekDate(S, week));
        t1.setText("الأسبوع " + Ui.ar(String.valueOf(week + 1))
                + (dl.length() > 0 ? " · " + dl : "") + " من ٢٥");
        t1.setTextSize(13);
        t1.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t1.setTextColor(0xFF146B62);
        head.addView(t1, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t2 = new TextView(this);
        t2.setText("من ٢٥");
        t2.setTextSize(10.5f);
        t2.setTypeface(Ui.typeface(this, Ui.W_MED));
        t2.setTextColor(0xFF6B8B87);
        head.addView(t2);
        card.addView(head);

        // «تاريخ تنفيذ التقييم الأسبوعي» — يوم / شهر / سنة (زي ١٢٩٩)
        LinearLayout drow = new LinearLayout(this);
        drow.setOrientation(LinearLayout.HORIZONTAL);
        drow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        drow.setGravity(Gravity.CENTER_VERTICAL);
        drow.setPadding(0, (int) (6 * d), 0, (int) (2 * d));
        TextView dlbl = new TextView(this);
        dlbl.setText("تاريخ تنفيذ التقييم الأسبوعي");
        dlbl.setTextSize(10);
        dlbl.setTypeface(Ui.typeface(this, Ui.W_MED));
        dlbl.setTextColor(0xFF6B8B87);
        drow.addView(dlbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        String iso = RasdModel.weekDate(S, week);
        String[] parts = iso.length() >= 10
                ? new String[]{ iso.substring(8, 10), iso.substring(5, 7), iso.substring(0, 4) }
                : new String[]{ "", "", "" };
        String[] hints = { "يوم", "شهر", "سنة" };
        for (int k = 0; k < 3; k++) {
            final int kind = k;
            TextView b = new TextView(this);
            b.setText(parts[k].length() == 0 ? hints[k] : Ui.ar(String.valueOf(Integer.parseInt(parts[k]))));
            b.setTextSize(10.5f);
            b.setGravity(Gravity.CENTER);
            b.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            b.setTextColor(parts[k].length() == 0 ? 0xFF9AB5B1 : 0xFF146B62);
            b.setBackgroundResource(R.drawable.bg_cap_white);
            b.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.setMarginStart((int) (4 * d));
            b.setLayoutParams(blp);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { pickWeekDate(kind); }
            });
            drow.addView(b);
        }
        card.addView(drow);

        // رأس الجدول: م / الاسم / ٤ أعمدة / المجموع
        LinearLayout hrow = new LinearLayout(this);
        hrow.setOrientation(LinearLayout.HORIZONTAL);
        hrow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hrow.setBackgroundColor(0xFFF6FBFA);
        hrow.setPadding(0, (int) (6 * d), 0, (int) (6 * d));
        hrow.addView(cellHead("م", 4, 0xFF6B8B87));
        hrow.addView(cellHead("الاسم", 36, 0xFF6B8B87));
        for (int i = 0; i < RasdModel.COL_KEY.length; i++) {
            hrow.addView(cellHead(RasdModel.COL_SHORT[i], 11.5f, 0xFF6B8B87));
        }
        hrow.addView(cellHead("المجموع", 14, 0xFF6B8B87));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = (int) (8 * d);
        card.addView(hrow, hlp);

        JSONArray st = students();
        for (int i = 0; i < st.length(); i++) {
            final String sid = st.optString(i, "");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (5 * d), 0, (int) (5 * d));

            TextView num = new TextView(this);
            num.setText(Ui.ar(String.valueOf(i + 1)));
            num.setTextSize(9.5f);
            num.setGravity(Gravity.CENTER);
            num.setTextColor(0xFF6B8B87);
            row.addView(num, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 4f));

            TextView nm = new TextView(this);
            nm.setText(sid);
            nm.setTextSize(11.5f);
            nm.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            nm.setTextColor(0xFF146B62);
            nm.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
            nm.setSingleLine(true);
            row.addView(nm, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 36f));

            double sum = 0;
            boolean any = false;
            for (int c = 0; c < RasdModel.COL_KEY.length; c++) {
                final String col = RasdModel.COL_KEY[c];
                double v = RasdModel.peek(S, curId(), week, sid, col);
                boolean abs = RasdModel.isAbs(S, curId(), week, sid, col);
                TextView cell = new TextView(this);
                cell.setText(abs ? "غ" : v < 0 ? "—" : trim(v));
                cell.setTextSize(10.5f);
                cell.setGravity(Gravity.CENTER);
                cell.setTypeface(Ui.typeface(this, Ui.W_MED));
                cell.setTextColor(abs ? 0xFFB4372C : v < 0 ? 0xFF9AB5B1 : 0xFF146B62);
                cell.setBackgroundResource(R.drawable.bg_cap_white);
                cell.setPadding(0, (int) (4 * d), 0, (int) (4 * d));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 11.5f);
                clp.setMarginEnd((int) (3 * d));
                cell.setLayoutParams(clp);
                final String student = sid;
                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) { askMark(student, col); }
                });
                row.addView(cell);
                if (v >= 0) { sum += v; any = true; }
            }

            TextView tot = new TextView(this);
            tot.setText(any ? trim(sum) : "—");
            tot.setTextSize(11);
            tot.setGravity(Gravity.CENTER);
            tot.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            tot.setTextColor(0xFFB4372C);
            row.addView(tot, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 14f));

            card.addView(row);
            View sep = new View(this);
            sep.setBackgroundColor(0xFFF0F7F6);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
            card.addView(sep);
        }

        TextView note = new TextView(this);
        note.setText("دوس على أي خانة تكتب الدرجة أو تسجّل غياب · الخانة الفاضية مش صفر · المواظبة بتتحسب لوحدها من سجل الغياب");
        note.setTextSize(9.5f);
        note.setTypeface(Ui.typeface(this, Ui.W_MED));
        note.setTextColor(0xFF6B8B87);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = (int) (8 * d);
        card.addView(note, nlp);

        wrap.addView(card);
        return wrap;
    }

    /** منتقي يوم/شهر/سنة لتاريخ تنفيذ التقييم الأسبوعي — بيتخزن في dates[week] */
    private void pickWeekDate(final int kind) {
        final String[] labels;
        final String[] values;
        if (kind == 0) {
            labels = new String[31]; values = new String[31];
            for (int i = 1; i <= 31; i++) { labels[i - 1] = Ui.ar(String.valueOf(i)); values[i - 1] = String.valueOf(i); }
        } else if (kind == 1) {
            labels = new String[12]; values = new String[12];
            for (int i = 1; i <= 12; i++) { labels[i - 1] = Ui.ar(String.valueOf(i)); values[i - 1] = String.valueOf(i); }
        } else {
            labels = new String[13]; values = new String[13];
            for (int i = 0; i < 13; i++) { labels[i] = Ui.ar(String.valueOf(2020 + i)); values[i] = String.valueOf(2020 + i); }
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(kind == 0 ? "اختر اليوم" : kind == 1 ? "اختر الشهر" : "اختر السنة")
                .setItems(labels, new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dlg, int which) {
                        String iso = RasdModel.weekDate(S, week);
                        String y = iso.length() >= 10 ? iso.substring(0, 4) : "2026";
                        String m = iso.length() >= 10 ? iso.substring(5, 7) : "01";
                        String d = iso.length() >= 10 ? iso.substring(8, 10) : "01";
                        if (kind == 0) d = values[which];
                        else if (kind == 1) m = values[which];
                        else y = values[which];
                        if (d.length() == 1) d = "0" + d;
                        if (m.length() == 1) m = "0" + m;
                        RasdModel.setWeekDate(S, week, y + "-" + m + "-" + d);
                        RasdStore.save(RasdActivity.this, S);
                        build();
                    }
                })
                .show();
    }

    /** اختيار درجة الخانة: أرقام ٠..الحد + غياب + مسح */
    private void askMark(final String student, final String col) {
        int ci = 0;
        for (int i = 0; i < RasdModel.COL_KEY.length; i++) if (RasdModel.COL_KEY[i].equals(col)) ci = i;
        final int max = RasdModel.COL_MAX[ci];
        final String[] opts = new String[max + 3];
        opts[0] = "غياب";
        opts[1] = "مسح";
        for (int i = 0; i <= max; i++) opts[i + 2] = Ui.ar(String.valueOf(i));
        new android.app.AlertDialog.Builder(this)
                .setTitle(RasdModel.COL_NAME[ci] + " — " + student)
                .setItems(opts, new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dlg, int which) {
                        if (which == 0) RasdModel.set(S, curId(), week, student, col, RasdModel.ABS);
                        else if (which == 1) RasdModel.set(S, curId(), week, student, col, "");
                        else RasdModel.set(S, curId(), week, student, col, String.valueOf(which - 2));
                        RasdStore.save(RasdActivity.this, S);
                        build();
                    }
                })
                .show();
    }

    // ===== تاب الشهر =====
    private static final String[] MONTHS = { "شهر ١", "شهر ٢", "شهر ٣" };

    /** مجموع درجات المواظبة لأسبوع معيّن (من ٥): حاضر=١، متأخر=٠.٥، غائب=٠ */
    private double weekScore(String student, int w) {
        try {
            JSONObject att = S.optJSONObject("att");
            if (att == null) return -1;
            JSONObject byClass = att.optJSONObject(curId());
            if (byClass == null) return -1;
            JSONObject byWeek = byClass.optJSONObject(String.valueOf(w));
            if (byWeek == null) return -1;
            String[] ds = days();
            int marked = 0;
            double sum = 0;
            for (String day : ds) {
                String v = byWeek.optString(student + "|" + day, "");
                if (v.length() == 0) continue;
                marked++;
                if ("p".equals(v)) sum += 1;
                else if ("l".equals(v)) sum += 0.5;
            }
            if (marked == 0) return -1;
            return (sum / marked) * 5.0;
        } catch (Exception e) { return -1; }
    }

    private View monthView() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int p = (int) (10 * d);
        wrap.setPadding(0, p, 0, p);

        // ٣ كبسولات للشهور (زي ١٢٩٩: ذهبي للمختار + التاريخ تحت الاسم)
        LinearLayout caps = new LinearLayout(this);
        caps.setOrientation(LinearLayout.HORIZONTAL);
        caps.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int i = 0; i < RasdModel.NMONTH; i++) {
            final int mi = i;
            LinearLayout cap = new LinearLayout(this);
            cap.setOrientation(LinearLayout.VERTICAL);
            cap.setGravity(Gravity.CENTER);
            cap.setBackgroundResource(mi == month ? R.drawable.bg_cap_gold : R.drawable.bg_cap_white);
            cap.setPadding((int) (6 * d), (int) (6 * d), (int) (6 * d), (int) (6 * d));
            TextView cn = new TextView(this);
            cn.setText("شهر " + Ui.ar(String.valueOf(i + 1)));
            cn.setTextSize(11.5f);
            cn.setGravity(Gravity.CENTER);
            cn.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            cn.setTextColor(mi == month ? 0xFFFFFFFF : 0xFF146B62);
            cap.addView(cn);
            String d1 = RasdModel.dateLabel(RasdModel.weekDate(S, RasdModel.monthFrom(i)));
            String d2 = RasdModel.dateLabel(RasdModel.weekDate(S, RasdModel.monthTo(i)));
            TextView cd = new TextView(this);
            cd.setText(d1.length() == 0 && d2.length() == 0 ? "" : d1 + " — " + d2);
            cd.setTextSize(8.5f);
            cd.setGravity(Gravity.CENTER);
            cd.setTypeface(Ui.typeface(this, Ui.W_MED));
            cd.setTextColor(mi == month ? 0xFFFFF3D0 : 0xFF6B8B87);
            cap.addView(cd);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMarginEnd((int) (6 * d));
            cap.setLayoutParams(clp);
            cap.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { month = mi; build(); }
            });
            caps.addView(cap);
        }
        wrap.addView(caps);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_month_card);
        int cp = (int) (12 * d);
        card.setPadding(cp, cp, cp, cp);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.topMargin = (int) (10 * d);
        card.setLayoutParams(klp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t1 = new TextView(this);
        t1.setText("شهر " + Ui.ar(String.valueOf(month + 1)) + " · متوسط الأسابيع");
        t1.setTextSize(13);
        t1.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t1.setTextColor(0xFF146B62);
        head.addView(t1, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t2 = new TextView(this);
        t2.setText("كل شهر من ٢٥");
        t2.setTextSize(10.5f);
        t2.setTypeface(Ui.typeface(this, Ui.W_MED));
        t2.setTextColor(0xFF6B8B87);
        head.addView(t2);
        card.addView(head);

        // تحذير الخانات غير المرصودة (زي ١٢٩٩)
        JSONArray st = students();
        int gaps = RasdModel.gapCountMonth(S, curId(), month, st);
        if (gaps > 0) {
            TextView warn = new TextView(this);
            warn.setText("فيه " + Ui.ar(String.valueOf(gaps))
                    + " خانة لسه غير مرصودة. الخانة الفاضية مش بتتحسب صفر، فالمتوسطات ناقصة لحد ما تترصد.");
            warn.setTextSize(9.5f);
            warn.setTypeface(Ui.typeface(this, Ui.W_MED));
            warn.setTextColor(0xFF9A6A2E);
            warn.setBackgroundColor(0xFFFDF3E6);
            int wp = (int) (8 * d);
            warn.setPadding(wp, wp, wp, wp);
            warn.setLineSpacing(0, 1.35f);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = (int) (6 * d);
            card.addView(warn, wlp);
        }

        // ===== رأس الجدول: سطرين زي ١٢٩٩ =====
        LinearLayout h1 = new LinearLayout(this);
        h1.setOrientation(LinearLayout.HORIZONTAL);
        h1.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        h1.setBackgroundColor(0xFFF6FBFA);
        h1.addView(cellHead("م", 5, 0xFF6B8B87));
        h1.addView(cellHead("الاسم", 21, 0xFF6B8B87));
        h1.addView(cellHead("الأسابيع", 42, 0xFF6B8B87));
        h1.addView(cellHead("متوسط الأسابيع", 26, 0xFF6B8B87));
        h1.addView(cellHead("المجموع", 10, 0xFF6B8B87));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = (int) (8 * d);
        card.addView(h1, hlp);

        LinearLayout h2 = new LinearLayout(this);
        h2.setOrientation(LinearLayout.HORIZONTAL);
        h2.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        h2.setBackgroundColor(0xFFF6FBFA);
        h2.setPadding(0, (int) (4 * d), 0, (int) (4 * d));
        h2.addView(cellHead("", 5, 0xFF6B8B87));
        h2.addView(cellHead("", 21, 0xFF6B8B87));
        for (int w = 0; w < RasdModel.WPM; w++) {
            String dl = RasdModel.dateLabel(RasdModel.weekDate(S, RasdModel.monthFrom(month) + w));
            h2.addView(cellHead(dl.length() == 0 ? "أ" + Ui.ar(String.valueOf(w + 1)) : dl, 8.4f, 0xFF6B8B87));
        }
        for (int c = 0; c < RasdModel.COL_KEY.length; c++) {
            h2.addView(cellHead(RasdModel.COL_SHORT[c] + " " + Ui.ar(String.valueOf(RasdModel.COL_MAX[c])), 6.5f, 0xFF6B8B87));
        }
        h2.addView(cellHead("", 10, 0xFF6B8B87));
        card.addView(h2);

        for (int i = 0; i < st.length(); i++) {
            final String sid = st.optString(i, "");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (6 * d), 0, (int) (6 * d));

            TextView num = new TextView(this);
            num.setText(Ui.ar(String.valueOf(i + 1)));
            num.setTextSize(9);
            num.setGravity(Gravity.CENTER);
            num.setTextColor(0xFF9AB5B1);
            row.addView(num, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 5f));

            TextView nm = new TextView(this);
            nm.setText(sid);
            nm.setTextSize(11.5f);
            nm.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            nm.setTextColor(0xFF146B62);
            nm.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
            nm.setSingleLine(true);
            row.addView(nm, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 21f));

            // مجموع كل أسبوع (من ٢٥)
            for (int w = 0; w < RasdModel.WPM; w++) {
                int wk = RasdModel.monthFrom(month) + w;
                double sum = 0;
                boolean any = false;
                for (int c = 0; c < RasdModel.COL_KEY.length; c++) {
                    double v = RasdModel.peek(S, curId(), wk, sid, RasdModel.COL_KEY[c]);
                    if (v >= 0) { sum += v; any = true; }
                }
                TextView cw = new TextView(this);
                cw.setText(any ? trim(sum) : "—");
                cw.setTextSize(10);
                cw.setGravity(Gravity.CENTER);
                cw.setTypeface(Ui.typeface(this, Ui.W_MED));
                cw.setTextColor(any ? 0xFF146B62 : 0xFF9AB5B1);
                row.addView(cw, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 8.4f));
            }

            // متوسط الشهر لكل عمود (من حدّه)
            for (int c = 0; c < RasdModel.COL_KEY.length; c++) {
                double av = RasdModel.monthColAvg(S, curId(), month, sid, RasdModel.COL_KEY[c]);
                TextView ca = new TextView(this);
                ca.setText(av < 0 ? "—" : trim(av));
                ca.setTextSize(10);
                ca.setGravity(Gravity.CENTER);
                ca.setTypeface(Ui.typeface(this, Ui.W_MED));
                ca.setTextColor(av < 0 ? 0xFF9AB5B1 : 0xFF127C73);
                row.addView(ca, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 6.5f));
            }

            double tot = RasdModel.monthTotal(S, curId(), month, sid);
            TextView ct = new TextView(this);
            ct.setText(tot < 0 ? "—" : trim(tot));
            ct.setTextSize(10.5f);
            ct.setGravity(Gravity.CENTER);
            ct.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            ct.setTextColor(tot < 0 ? 0xFF9AB5B1 : 0xFFB4372C);
            row.addView(ct, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 10f));

            card.addView(row);
            View sep = new View(this);
            sep.setBackgroundColor(0xFFF0F7F6);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
            card.addView(sep);
        }

        TextView hint = new TextView(this);
        hint.setText("اسحب الجدول لليسار لعرض باقي الأعمدة · متوسط كل عمود = مجموع الأسابيع ÷ عدد الأسابيع المرصودة");
        hint.setTextSize(9.5f);
        hint.setTypeface(Ui.typeface(this, Ui.W_MED));
        hint.setTextColor(0xFF6B8B87);
        hint.setLineSpacing(0, 1.4f);
        LinearLayout.LayoutParams htp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        htp.topMargin = (int) (8 * d);
        card.addView(hint, htp);
        wrap.addView(card);

        // ===== كارت الامتحان الشهري (e1/e2 زي ١٢٩٩، والشهر الثالث مالوش) =====
        final String examKey = month == 0 ? "e1" : month == 1 ? "e2" : null;
        LinearLayout exam = new LinearLayout(this);
        exam.setOrientation(LinearLayout.VERTICAL);
        exam.setBackgroundResource(R.drawable.bg_month_card);
        exam.setPadding(cp, cp, cp, cp);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        elp.topMargin = (int) (10 * d);
        exam.setLayoutParams(elp);
        LinearLayout eh = new LinearLayout(this);
        eh.setOrientation(LinearLayout.HORIZONTAL);
        eh.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView et = new TextView(this);
        et.setText("الامتحان الشهري · شهر " + Ui.ar(String.valueOf(month + 1)));
        et.setTextSize(13);
        et.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        et.setTextColor(0xFF146B62);
        eh.addView(et, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView em = new TextView(this);
        em.setText("من ١٥");
        em.setTextSize(10.5f);
        em.setTypeface(Ui.typeface(this, Ui.W_MED));
        em.setTextColor(0xFF6B8B87);
        eh.addView(em);
        exam.addView(eh);

        if (examKey == null) {
            TextView en = new TextView(this);
            en.setText("الشهر الثالث مالوش امتحان شهري — أعمال السنة = متوسط الشهور من ٢٥ + متوسط الامتحانين من ١٥");
            en.setTextSize(9.5f);
            en.setTypeface(Ui.typeface(this, Ui.W_MED));
            en.setTextColor(0xFF6B8B87);
            en.setPadding(0, (int) (6 * d), 0, 0);
            en.setLineSpacing(0, 1.35f);
            exam.addView(en);
        } else {
            for (int i = 0; i < st.length(); i++) {
                final String sid = st.optString(i, "");
                LinearLayout r = new LinearLayout(this);
                r.setOrientation(LinearLayout.HORIZONTAL);
                r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, (int) (7 * d), 0, (int) (7 * d));
                TextView nm2 = new TextView(this);
                nm2.setText((i + 1) + ". " + sid);
                nm2.setTextSize(12);
                nm2.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                nm2.setTextColor(0xFF146B62);
                nm2.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
                nm2.setSingleLine(true);
                r.addView(nm2, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                double ev = RasdModel.examVal(S, curId(), sid, examKey);
                TextView sc = new TextView(this);
                sc.setText(ev < 0 ? "—" : trim(ev));
                sc.setTextSize(11.5f);
                sc.setGravity(Gravity.CENTER);
                sc.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                sc.setTextColor(ev < 0 ? 0xFF6B8B87 : 0xFF127C73);
                sc.setBackgroundResource(R.drawable.bg_cap_white);
                sc.setPadding((int) (12 * d), (int) (5 * d), (int) (12 * d), (int) (5 * d));
                r.addView(sc);
                r.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) { askExam(sid, examKey); }
                });
                exam.addView(r);
                View sep2 = new View(this);
                sep2.setBackgroundColor(0xFFF0F7F6);
                sep2.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
                exam.addView(sep2);
            }
        }
        wrap.addView(exam);
        return wrap;
    }

    /** إدخال درجة الامتحان الشهري (٠..١٥) في exams[class][student][e1|e2] */
    private void askExam(final String student, final String key) {
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        in.setHint("من ٠ لـ ١٥");
        String cur = RasdModel.examRaw(S, curId(), student, key);
        in.setText(cur);
        int p = (int) (16 * d);
        in.setPadding(p, p, p, p);
        new android.app.AlertDialog.Builder(this)
                .setTitle("امتحان شهر " + Ui.ar(String.valueOf(month + 1)) + " — " + student)
                .setView(in)
                .setPositiveButton("حفظ", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dlg, int w) {
                        String v = in.getText().toString().trim();
                        try {
                            double n = Double.parseDouble(v.replace('٠','0').replace('١','1').replace('٢','2').replace('٣','3').replace('٤','4').replace('٥','5').replace('٦','6').replace('٧','7').replace('٨','8').replace('٩','9'));
                            if (n < 0) n = 0;
                            if (n > 15) n = 15;
                            RasdModel.setExam(S, curId(), student, key, trim(n));
                        } catch (Exception e) {
                            RasdModel.setExam(S, curId(), student, key, "");
                        }
                        RasdStore.save(RasdActivity.this, S);
                        build();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // ===== تاب الكشف: أعمال السنة من ٤٠ (زي ١٢٩٩) =====
    private View kashfView() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int p = (int) (10 * d);
        wrap.setPadding(0, p, 0, p);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_month_card);
        int cp = (int) (12 * d);
        card.setPadding(cp, cp, cp, cp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t1 = new TextView(this);
        t1.setText("كشف الفصل");
        t1.setTextSize(13);
        t1.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t1.setTextColor(0xFF146B62);
        head.addView(t1, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t2 = new TextView(this);
        t2.setText("أعمال السنة من ٤٠");
        t2.setTextSize(10.5f);
        t2.setTypeface(Ui.typeface(this, Ui.W_MED));
        t2.setTextColor(0xFF6B8B87);
        head.addView(t2);
        card.addView(head);

        JSONArray st = students();
        int gaps = 0;
        for (int mi = 0; mi < RasdModel.NMONTH; mi++) gaps += RasdModel.gapCountMonth(S, curId(), mi, st);
        if (gaps > 0) {
            TextView warn = new TextView(this);
            warn.setText("فيه " + Ui.ar(String.valueOf(gaps))
                    + " خانة لسه غير مرصودة. الخانة الفاضية مش بتتحسب صفر، فالمتوسطات ناقصة لحد ما تترصد.");
            warn.setTextSize(9.5f);
            warn.setTypeface(Ui.typeface(this, Ui.W_MED));
            warn.setTextColor(0xFF9A6A2E);
            warn.setBackgroundColor(0xFFFDF3E6);
            int wp = (int) (8 * d);
            warn.setPadding(wp, wp, wp, wp);
            warn.setLineSpacing(0, 1.35f);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = (int) (6 * d);
            card.addView(warn, wlp);
        }

        // رأس سطرين: م / الاسم / الشهور(3) / متوسط الشهور / الامتحانات(2) / متوسط الامتحانات / أعمال السنة
        LinearLayout h1 = new LinearLayout(this);
        h1.setOrientation(LinearLayout.HORIZONTAL);
        h1.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        h1.setBackgroundColor(0xFFF6FBFA);
        h1.addView(cellHead("م", 6, 0xFF6B8B87));
        h1.addView(cellHead("الاسم", 26, 0xFF6B8B87));
        h1.addView(cellHead("الشهور", 22.5f, 0xFF6B8B87));
        h1.addView(cellHead("متوسط الشهور", 9.5f, 0xFF6B8B87));
        h1.addView(cellHead("الامتحانات", 17, 0xFF6B8B87));
        h1.addView(cellHead("متوسط الامتحانات", 9.5f, 0xFF6B8B87));
        h1.addView(cellHead("أعمال السنة", 10, 0xFF6B8B87));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = (int) (8 * d);
        card.addView(h1, hlp);

        LinearLayout h2 = new LinearLayout(this);
        h2.setOrientation(LinearLayout.HORIZONTAL);
        h2.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        h2.setBackgroundColor(0xFFF6FBFA);
        h2.setPadding(0, (int) (4 * d), 0, (int) (4 * d));
        h2.addView(cellHead("", 6, 0xFF6B8B87));
        h2.addView(cellHead("", 26, 0xFF6B8B87));
        for (int i = 1; i <= 3; i++) h2.addView(cellHead(Ui.ar(String.valueOf(i)) + " · ٢٥", 7.5f, 0xFF6B8B87));
        h2.addView(cellHead("", 9.5f, 0xFF6B8B87));
        h2.addView(cellHead("١ · ١٥", 8.5f, 0xFF6B8B87));
        h2.addView(cellHead("٢ · ١٥", 8.5f, 0xFF6B8B87));
        h2.addView(cellHead("", 9.5f, 0xFF6B8B87));
        h2.addView(cellHead("", 10, 0xFF6B8B87));
        card.addView(h2);

        for (int i = 0; i < st.length(); i++) {
            String sid = st.optString(i, "");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (6 * d), 0, (int) (6 * d));

            TextView num = new TextView(this);
            num.setText(Ui.ar(String.valueOf(i + 1)));
            num.setTextSize(9);
            num.setGravity(Gravity.CENTER);
            num.setTextColor(0xFF9AB5B1);
            row.addView(num, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 6f));

            TextView nm = new TextView(this);
            nm.setText(sid);
            nm.setTextSize(11);
            nm.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            nm.setTextColor(0xFF146B62);
            nm.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
            nm.setSingleLine(true);
            row.addView(nm, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 26f));

            for (int mi = 0; mi < RasdModel.NMONTH; mi++) {
                double v = RasdModel.monthTotal(S, curId(), mi, sid);
                row.addView(numCell(v < 0 ? "—" : trim(v), 7.5f, v < 0 ? 0xFF9AB5B1 : 0xFF146B62, false));
            }
            double term = RasdModel.termAvg(S, curId(), sid);
            row.addView(numCell(term < 0 ? "—" : trim(term), 9.5f, term < 0 ? 0xFF9AB5B1 : 0xFF127C73, true));

            double e1 = RasdModel.examVal(S, curId(), sid, "e1");
            double e2 = RasdModel.examVal(S, curId(), sid, "e2");
            row.addView(numCell(e1 < 0 ? "—" : trim(e1), 8.5f, e1 < 0 ? 0xFF9AB5B1 : 0xFF146B62, false));
            row.addView(numCell(e2 < 0 ? "—" : trim(e2), 8.5f, e2 < 0 ? 0xFF9AB5B1 : 0xFF146B62, false));

            double ex = RasdModel.examAvg(S, curId(), sid);
            row.addView(numCell(ex < 0 ? "—" : trim(ex), 9.5f, ex < 0 ? 0xFF9AB5B1 : 0xFF127C73, true));

            double work = RasdModel.workTotal(S, curId(), sid);
            row.addView(numCell(work < 0 ? "—" : trim(work), 10, work < 0 ? 0xFF9AB5B1 : 0xFFB4372C, true));

            card.addView(row);
            View sep = new View(this);
            sep.setBackgroundColor(0xFFF0F7F6);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
            card.addView(sep);
        }

        TextView hint = new TextView(this);
        hint.setText("أعمال السنة = متوسط الشهور (من ٢٥) + متوسط الامتحانين (من ١٥) = ٤٠ · بيتوقف لحد ما الامتحانين يترصدوا");
        hint.setTextSize(9.5f);
        hint.setTypeface(Ui.typeface(this, Ui.W_MED));
        hint.setTextColor(0xFF6B8B87);
        hint.setLineSpacing(0, 1.4f);
        LinearLayout.LayoutParams htp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        htp.topMargin = (int) (8 * d);
        card.addView(hint, htp);

        wrap.addView(card);

        // أزرار: طباعة الكشف (٤ صفحات A4 عرضي) + معاينة
        TextView print = new TextView(this);
        print.setText("طباعة الكشف · ٤ صفحات A4");
        print.setTextSize(13);
        print.setGravity(Gravity.CENTER);
        print.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        print.setTextColor(0xFFFFFFFF);
        print.setBackgroundResource(R.drawable.bg_tab_on);
        print.setPadding(0, (int) (13 * d), 0, (int) (13 * d));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.topMargin = (int) (10 * d);
        print.setLayoutParams(plp);
        print.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { printKashf(); }
        });
        wrap.addView(print);
        return wrap;
    }

    private TextView numCell(String txt, float weight, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(txt);
        t.setTextSize(10);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, bold ? Ui.W_BOLD : Ui.W_MED));
        t.setTextColor(color);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, weight));
        return t;
    }

    /** كشف PDF: صفحة لكل شهر + صفحة ملخّص، A4 عرضي (٨٤٢×٥٩٥ نقطة) زي ١٢٩٩ */
    private void printKashf() {
        try {
            JSONArray st = students();
            android.graphics.pdf.PdfDocument doc = new android.graphics.pdf.PdfDocument();
            android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            pt.setTypeface(Ui.typeface(this, Ui.W_MED));
            int pages = RasdModel.NMONTH + 1;
            for (int pg = 0; pg < pages; pg++) {
                android.graphics.pdf.PdfDocument.PageInfo info =
                        new android.graphics.pdf.PdfDocument.PageInfo.Builder(842, 595, pg + 1).create();
                android.graphics.pdf.PdfDocument.Page page = doc.startPage(info);
                android.graphics.Canvas cv = page.getCanvas();
                cv.drawColor(0xFFFFFFFF);
                String title = pg < RasdModel.NMONTH
                        ? "رصد أعمال السنة — الترم الأول — شهر " + Ui.ar(String.valueOf(pg + 1))
                        : "رصد أعمال السنة — الترم الأول — ملخّص";
                pt.setColor(0xFF146B62);
                pt.setTextSize(15);
                pt.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                cv.drawText(title, 24, 34, pt);
                pt.setTextSize(9);
                pt.setTypeface(Ui.typeface(this, Ui.W_MED));
                pt.setColor(0xFF6B8B87);
                cv.drawText("عدد الطلاب: " + Ui.ar(String.valueOf(st.length())), 24, 50, pt);

                // جدول بسيط: الاسم + القيم
                int y = 76;
                pt.setTextSize(9.5f);
                pt.setColor(0xFF146B62);
                pt.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                cv.drawText("الاسم", 700, y, pt);
                if (pg < RasdModel.NMONTH) {
                    cv.drawText("المجموع", 380, y, pt);
                    cv.drawText("من", 300, y, pt);
                } else {
                    cv.drawText("أعمال السنة", 380, y, pt);
                    cv.drawText("من", 300, y, pt);
                }
                y += 6;
                pt.setColor(0xFFF0F7F6);
                cv.drawRect(20, y, 822, y + 1, pt);
                pt.setTypeface(Ui.typeface(this, Ui.W_MED));
                for (int i = 0; i < st.length() && y < 560; i++) {
                    String sid = st.optString(i, "");
                    y += 14;
                    pt.setTextSize(9);
                    pt.setColor(0xFF146B62);
                    cv.drawText((i + 1) + ". " + sid, 700, y, pt);
                    double v = pg < RasdModel.NMONTH
                            ? RasdModel.monthTotal(S, curId(), pg, sid)
                            : RasdModel.workTotal(S, curId(), sid);
                    cv.drawText(v < 0 ? "—" : trim(v), 400, y, pt);
                    cv.drawText(pg < RasdModel.NMONTH ? "٢٥" : "٤٠", 310, y, pt);
                }
                doc.finishPage(page);
            }
            java.io.File f = new java.io.File(getCacheDir(), "rasd-kashf.pdf");
            java.io.FileOutputStream fo = new java.io.FileOutputStream(f);
            doc.writeTo(fo);
            fo.close();
            doc.close();

            android.print.PrintManager pm = (android.print.PrintManager) getSystemService(android.content.Context.PRINT_SERVICE);
            String job = "كشف الرصد";
            android.print.PrintDocumentAdapter ad = new android.print.PrintDocumentAdapter() {
                public void onLayout(android.print.PrintAttributes o, android.print.PrintAttributes n,
                                     android.os.CancellationSignal c, LayoutResultCallback cb, android.os.Bundle b) {
                    android.print.PrintDocumentInfo pi = new android.print.PrintDocumentInfo.Builder("rasd-kashf.pdf")
                            .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build();
                    cb.onLayoutFinished(pi, true);
                }
                public void onWrite(android.print.PageRange[] r, android.os.ParcelFileDescriptor d,
                                    android.os.CancellationSignal c, WriteResultCallback cb) {
                    java.io.InputStream in = null;
                    java.io.OutputStream out = null;
                    try {
                        in = new java.io.FileInputStream(new java.io.File(getCacheDir(), "rasd-kashf.pdf"));
                        out = new java.io.FileOutputStream(d.getFileDescriptor());
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                        cb.onWriteFinished(new android.print.PageRange[]{ android.print.PageRange.ALL_PAGES });
                    } catch (Exception e) {
                        cb.onWriteFailed("خطأ في الطباعة");
                    } finally {
                        try { if (in != null) in.close(); } catch (Exception e) { }
                        try { if (out != null) out.close(); } catch (Exception e) { }
                    }
                }
            };
            if (pm != null) {
                android.print.PrintAttributes attrs = new android.print.PrintAttributes.Builder()
                        .setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4)
                        .build();
                pm.print(job, ad, attrs);
            } else {
                Ui.toast(this, "الملف جاهز: " + f.getAbsolutePath());
            }
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أجهّز الطباعة");
        }
    }

    private TextView cellHead(String label, float weight, int color) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(10);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(color);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, weight));
        return t;
    }

    private String trim(double v) {
        String s = String.format(java.util.Locale.US, "%.1f", v);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return Ui.ar(s);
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
