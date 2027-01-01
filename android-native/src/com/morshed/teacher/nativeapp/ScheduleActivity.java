package com.morshed.teacher.nativeapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.Locale;

/** جدولك — شبكة ٧ حصص × أيام العمل زي ١٢٩٩ */
public class ScheduleActivity extends BaseActivity {
    public static final int PERIODS = 7;
    private static final String[] AR = {"", "١", "٢", "٣", "٤", "٥", "٦", "٧"};

    private LinearLayout box;
    private float d;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        d = getResources().getDisplayMetrics().density;
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.schedule_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ScheduleActivity.this, SettingsActivity.class));
            }
        });
        box = (LinearLayout) findViewById(R.id.listBox);
        build();
    }

    private JSONObject data() {
        try { return new JSONObject(Prefs.p(this).getString("schedule", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }

    private void save(JSONObject o) {
        Prefs.p(this).edit().putString("schedule", o.toString()).apply();
        Sync.background(this);
    }

    private int lesson(String dayAr, int period) {
        JSONObject o = data();
        int v = o.optInt(dayAr + ":" + period, Integer.MIN_VALUE);
        if (v != Integer.MIN_VALUE) return v;
        int idx = dayAr.equals("الأحد") ? 0 : dayAr.equals("الاثنين") ? 1 : dayAr.equals("الثلاثاء") ? 2
                : dayAr.equals("الأربعاء") ? 3 : dayAr.equals("الخميس") ? 4 : -1;
        return idx >= 0 ? o.optInt(idx + ":" + period, -1) : -1;
    }

    private void put(String dayAr, int period, int sub) {
        JSONObject o = data();
        try {
            if (sub < 0) o.remove(dayAr + ":" + period);
            else o.put(dayAr + ":" + period, sub);
        } catch (Exception e) { }
        save(o);
    }

    // ===== لوحة «جدولك» — مطابقة لـ١٢٩٩: عرض/تعديل + تفريغ/حفظ + اعتبارًا من + النسخ السابقة =====
    private static boolean editMode = false;
    private static boolean dirty = false;
    private static final String[] PSHORT = {
            "الأولى", "التانية", "التالتة", "الرابعة", "الخامسة", "السادسة", "السابعة"};

    public static void buildInline(final android.app.Activity a, final LinearLayout host) {
        final float d = a.getResources().getDisplayMetrics().density;
        host.removeAllViews();
        host.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout optrow = new LinearLayout(a);
        optrow.setOrientation(LinearLayout.HORIZONTAL);
        optrow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        olp.bottomMargin = (int) (8 * d);
        optrow.setLayoutParams(olp);

        if (editMode) {
            // زي ١٢٩٩: في وضع التعديل زرار واحد عريض «عرض الجدول»
            TextView bBack = pill(a, a.getString(R.string.view_schedule), R.drawable.ic_pencil, true, d);
            bBack.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            bBack.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editMode = false; dirty = false; buildInline(a, host); }
            });
            optrow.addView(bBack);
        } else {
            TextView bView = pill(a, a.getString(R.string.tab_view), R.drawable.ic_eye, true, d);
            TextView bEdit = pill(a, a.getString(R.string.fill_schedule), R.drawable.ic_pencil, false, d);
            LinearLayout.LayoutParams h1 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            h1.setMarginEnd((int) (4 * d));
            bView.setLayoutParams(h1);
            LinearLayout.LayoutParams h2 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            h2.setMarginStart((int) (4 * d));
            bEdit.setLayoutParams(h2);
            bView.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editMode = false; dirty = false; buildInline(a, host); }
            });
            bEdit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editMode = true; dirty = false; buildInline(a, host); }
            });
            optrow.addView(bView);
            optrow.addView(bEdit);
        }
        host.addView(optrow);

        host.addView(grid(a, host, d));

        if (editMode) host.addView(savebar(a, host, d));
        else {
            host.addView(underrow(a, host, d));
            host.addView(togglerow(a, host, d));
        }
    }

    private static TextView pill(android.app.Activity a, String txt, int icon, boolean on, float d) {
        TextView t = new TextView(a);
        t.setText(txt);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        t.setTextColor(on ? 0xFFFFFFFF : 0xFF00A99D);
        t.setBackgroundResource(on ? R.drawable.bg_opt_on : R.drawable.bg_opt_off);
        t.setPadding((int) (8 * d), (int) (9 * d), (int) (8 * d), (int) (9 * d));
        if (icon != 0) {
            t.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
            t.setCompoundDrawablePadding((int) (5 * d));
        }
        return t;
    }

    private static TextView td(android.app.Activity a, String txt, float size, int color, int bg, float d) {
        TextView t = new TextView(a);
        t.setText(txt);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        t.setTextColor(color);
        t.setBackgroundResource(bg);
        t.setPadding((int) (1 * d), (int) (6 * d), (int) (1 * d), (int) (6 * d));
        return t;
    }

    private static LinearLayout grid(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        wrap.setBackgroundResource(R.drawable.bg_tblwrap);
        wrap.setClipToOutline(true);

        int hh = (int) (58 * d), dh = (int) (59 * d);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.addView(corner(a, d, hh));
        for (int p = 0; p < PERIODS; p++) {
            TextView c = td(a, PSHORT[p], 10, 0xFF333333, R.drawable.bg_th_head, d);
            c.setLayoutParams(new LinearLayout.LayoutParams(0, hh, 1f));
            head.addView(c);
        }
        wrap.addView(head);

        final String[] names = Days.names(a);
        for (int day = 0; day < names.length; day++) {
            final String dayAr = names[day];
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView dn = td(a, Days.name(a, day), 9.5f, 0xFF333333, R.drawable.bg_th_day, d);
            dn.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), dh));
            row.addView(dn);
            for (int p = 1; p <= PERIODS; p++) {
                final int pp = p;
                int sub = lessonOf(a, dayAr, p);
                boolean filled = sub >= 0 && sub < Ui.SUBJECTS.length;
                int bg = (day % 2 == 1) ? R.drawable.bg_td_alt : R.drawable.bg_td;
                TextView cell = td(a, filled ? Lang.t(a, Ui.SUBJECTS[sub]) : "—",
                        filled ? 10.5f : 12, filled ? 0xFF103330 : 0xFFA9A9A9, bg, d);
                cell.setLayoutParams(new LinearLayout.LayoutParams(0, dh, 1f));
                if (editMode) {
                    cell.setOnClickListener(new View.OnClickListener() {
                        public void onClick(View v) { pickCell(a, dayAr, pp, host); }
                    });
                }
                row.addView(cell);
            }
            wrap.addView(row);
        }
        return wrap;
    }

    private static android.widget.FrameLayout corner(android.app.Activity a, float d, int h) {
        android.widget.FrameLayout f = new android.widget.FrameLayout(a);
        f.setBackgroundResource(R.drawable.bg_corner);
        f.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), h));
        TextView top = new TextView(a);
        top.setText("الحصة");
        top.setTextSize(7.5f);
        top.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        top.setTextColor(0xFF333333);
        top.setRotation(-45);
        android.widget.FrameLayout.LayoutParams tlp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        tlp.gravity = Gravity.TOP | Gravity.END;
        tlp.topMargin = (int) (14 * d);
        tlp.setMarginEnd((int) (1 * d));
        top.setLayoutParams(tlp);
        TextView bot = new TextView(a);
        bot.setText("اليوم");
        bot.setTextSize(7.5f);
        bot.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        bot.setTextColor(0xFF333333);
        bot.setRotation(-45);
        android.widget.FrameLayout.LayoutParams blp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        blp.gravity = Gravity.BOTTOM | Gravity.START;
        blp.bottomMargin = (int) (12 * d);
        blp.setMarginStart((int) (1 * d));
        bot.setLayoutParams(blp);
        f.addView(top);
        f.addView(bot);
        return f;
    }

    private static LinearLayout savebar(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = (int) (10 * d);
        blp.setMarginStart((int) (5 * d));
        blp.setMarginEnd((int) (5 * d));
        bar.setLayoutParams(blp);

        TextView clear = new TextView(a);
        clear.setText(a.getString(R.string.clear_all));
        clear.setTextSize(11.5f);
        clear.setGravity(Gravity.CENTER);
        clear.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        clear.setTextColor(0xFFB42318);
        clear.setBackgroundResource(R.drawable.bg_clear);
        clear.setPadding((int) (4 * d), (int) (9 * d), (int) (4 * d), (int) (9 * d));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 31f);
        clp.setMarginEnd((int) (4 * d));
        clear.setLayoutParams(clp);
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                setGrid(a, new JSONObject());
                dirty = true;
                buildInline(a, host);
            }
        });

        TextView save = new TextView(a);
        save.setText(a.getString(R.string.save));
        save.setTextSize(12.5f);
        save.setGravity(Gravity.CENTER);
        save.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        save.setTextColor(0xFFFFFFFF);
        save.setBackgroundResource(dirty ? R.drawable.bg_save_on : R.drawable.bg_save_off);
        save.setPadding((int) (4 * d), (int) (9 * d), (int) (4 * d), (int) (9 * d));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 31f);
        slp.setMarginStart((int) (4 * d));
        save.setLayoutParams(slp);
        save.setEnabled(dirty);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!dirty) return;
                pushHistory(a);
                editMode = false;
                dirty = false;
                AlarmScheduler.reschedule(a);
                buildInline(a, host);
            }
        });

        View gap = new View(a);
        gap.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 38f));
        bar.addView(clear);
        bar.addView(gap);
        bar.addView(save);
        return bar;
    }

    private static LinearLayout underrow(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = (int) (14 * d);
        rlp.setMarginStart((int) (10 * d));
        rlp.setMarginEnd((int) (10 * d));
        row.setLayoutParams(rlp);

        LinearLayout eff = new LinearLayout(a);
        eff.setOrientation(LinearLayout.HORIZONTAL);
        eff.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        eff.setGravity(Gravity.CENTER_VERTICAL);
        TextView lbl = new TextView(a);
        lbl.setText(a.getString(R.string.eff_from));
        lbl.setTextSize(11);
        lbl.setTextColor(0xFF00A99D);
        TextView date = new TextView(a);
        date.setText(effDate(a));
        date.setTextSize(11);
        date.setTextColor(0xFF00A99D);
        date.setPadding((int) (5 * d), 0, 0, 0);
        eff.addView(lbl);
        eff.addView(date);
        row.addView(eff);

        View gap = new View(a);
        gap.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        row.addView(gap);

        TextView hist = new TextView(a);
        hist.setText(a.getString(R.string.prev_copies));
        hist.setTextSize(11);
        hist.setTextColor(0xFF54706D);
        hist.setPadding(0, (int) (3 * d), 0, (int) (3 * d));
        hist.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_chev_down, 0, 0, 0);
        hist.setCompoundDrawablePadding((int) (4 * d));
        hist.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { history(a, host); }
        });
        row.addView(hist);
        return row;
    }

    private static LinearLayout togglerow(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = (int) (8 * d);
        col.setLayoutParams(clp);

        View line = new View(a);
        line.setBackgroundColor(0xFFEBFAF8);
        line.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
        col.addView(line);

        final boolean on = ScheduleStore.bellOn(a);
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (6 * d), 0, (int) (2 * d));

        LinearLayout txt = new LinearLayout(a);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(a);
        title.setText(R.string.bell_title);
        title.setTextSize(12);
        title.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        title.setTextColor(0xFF00A99D);
        TextView state = new TextView(a);
        state.setText(on ? R.string.bell_on : R.string.bell_off);
        state.setTextSize(9.5f);
        state.setTypeface(Ui.typeface(a, Ui.W_MED));
        state.setTextColor(0xFF63807D);
        txt.addView(title);
        txt.addView(state);
        row.addView(txt, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.ImageView bell = new android.widget.ImageView(a);
        bell.setImageResource(R.drawable.ic_bell);
        bell.setBackgroundResource(on ? R.drawable.bg_bell_on : R.drawable.bg_bell_off);
        bell.setPadding((int) (10 * d), (int) (10 * d), (int) (10 * d), (int) (10 * d));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams((int) (54 * d), (int) (54 * d));
        blp.setMarginStart((int) (10 * d));
        bell.setLayoutParams(blp);
        bell.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean now = !ScheduleStore.bellOn(a);
                ScheduleStore.p(a).edit().putString("bell", now ? "1" : "0").apply();
                AlarmScheduler.reschedule(a);
                buildInline(a, host);
            }
        });
        row.addView(bell);
        col.addView(row);

        LinearLayout times = new LinearLayout(a);
        times.setOrientation(LinearLayout.HORIZONTAL);
        times.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        times.setGravity(Gravity.CENTER_VERTICAL);
        times.setPadding(0, (int) (8 * d), 0, 0);
        TextView tl = new TextView(a);
        tl.setText(R.string.times_title);
        tl.setTextSize(12);
        tl.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        tl.setTextColor(0xFF00A99D);
        times.addView(tl, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView tv = new TextView(a);
        tv.setText(R.string.times_not_set);
        tv.setTextSize(10.5f);
        tv.setTypeface(Ui.typeface(a, Ui.W_MED));
        tv.setTextColor(0xFF63807D);
        times.addView(tv);
        col.addView(times);
        return col;
    }

    private static String todayStr() {
        return new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
                .format(new java.util.Date());
    }

    private static String effDate(android.app.Activity a) {
        String s = Prefs.p(a).getString("schedule_eff", "");
        if (s.length() == 0) return "—";
        StringBuilder b = new StringBuilder();
        String dg = "٠١٢٣٤٥٦٧٨٩";
        for (char ch : s.toCharArray()) b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        return b.toString();
    }

    private static void pushHistory(android.app.Activity a) {
        try {
            org.json.JSONArray old = new org.json.JSONArray(Prefs.p(a).getString("schedule_hist", "[]"));
            org.json.JSONObject it = new org.json.JSONObject();
            it.put("d", todayStr());
            it.put("k", new JSONObject(Prefs.p(a).getString("schedule", "{}")));
            org.json.JSONArray out = new org.json.JSONArray();
            out.put(it);
            for (int i = 0; i < old.length() && i < 9; i++) out.put(old.get(i));
            Prefs.p(a).edit()
                    .putString("schedule_hist", out.toString())
                    .putString("schedule_eff", todayStr())
                    .apply();
        } catch (Exception e) { }
    }

    private static void history(final android.app.Activity a, final LinearLayout host) {
        try {
            final org.json.JSONArray arr = new org.json.JSONArray(
                    Prefs.p(a).getString("schedule_hist", "[]"));
            if (arr.length() == 0) {
                new AlertDialog.Builder(a).setMessage(R.string.no_prev_copies)
                        .setPositiveButton(R.string.ok, null).show();
                return;
            }
            final String[] items = new String[arr.length()];
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject it = arr.getJSONObject(i);
                items[i] = it.optString("d", "") + (i == 0 ? a.getString(R.string.latest_copy) : "");
            }
            new AlertDialog.Builder(a).setTitle(R.string.prev_copies)
                    .setItems(items, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dlg, int which) {
                            try {
                                org.json.JSONObject it = arr.getJSONObject(which);
                                setGrid(a, it.optJSONObject("k") == null
                                        ? new JSONObject() : it.getJSONObject("k"));
                                buildInline(a, host);
                            } catch (Exception e) { }
                        }
                    }).show();
        } catch (Exception e) { }
    }

    private static void setGrid(android.app.Activity a, JSONObject o) {
        Prefs.p(a).edit().putString("schedule", o.toString()).apply();
        Sync.background(a);
    }

    private static int lessonOf(android.content.Context c, String dayAr, int period) {
        try {
            JSONObject o = new JSONObject(Prefs.p(c).getString("schedule", "{}"));
            int v = o.optInt(dayAr + ":" + period, Integer.MIN_VALUE);
            if (v != Integer.MIN_VALUE) return v;
            int idx = dayAr.equals("الأحد") ? 0 : dayAr.equals("الاثنين") ? 1 : dayAr.equals("الثلاثاء") ? 2
                    : dayAr.equals("الأربعاء") ? 3 : dayAr.equals("الخميس") ? 4 : -1;
            return idx >= 0 ? o.optInt(idx + ":" + period, -1) : -1;
        } catch (Exception e) { return -1; }
    }

    private static void pickCell(final android.app.Activity a, final String dayAr, final int period,
                                 final LinearLayout host) {
        final String[] items = new String[Ui.SUBJECTS.length + 1];
        for (int i = 0; i < Ui.SUBJECTS.length; i++) items[i] = Lang.t(a, Ui.SUBJECTS[i]);
        items[Ui.SUBJECTS.length] = a.getString(R.string.clear_period);
        new AlertDialog.Builder(a)
                .setTitle(Lang.t(a, dayAr) + " · " + (Lang.on(a) ? "Period " + period : "الحصة " + AR[period]))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        try {
                            JSONObject o = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
                            if (which == Ui.SUBJECTS.length) o.remove(dayAr + ":" + period);
                            else o.put(dayAr + ":" + period, which);
                            Prefs.p(a).edit().putString("schedule", o.toString()).apply();
                            Sync.background(a);
                        } catch (Exception e) { }
                        buildInline(a, host);
                    }
                }).show();
    }

    private void build() {
        buildInline(this, box);
    }

    private void pickDays() {
        final String[] items = { getString(R.string.work_days_5), getString(R.string.work_days_6) };
        int cur = Prefs.workDays(this) == 6 ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(R.string.work_days)
                .setSingleChoiceItems(items, cur, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        Prefs.setWorkDays(ScheduleActivity.this, which == 1 ? 6 : 5);
                        dlg.dismiss();
                        build();
                    }
                }).show();
    }

    private void pick(final String dayAr, final int period) {
        final String[] items = new String[Ui.SUBJECTS.length + 1];
        for (int i = 0; i < Ui.SUBJECTS.length; i++) items[i] = Lang.t(this, Ui.SUBJECTS[i]);
        items[Ui.SUBJECTS.length] = getString(R.string.clear_period);
        new AlertDialog.Builder(this)
                .setTitle(Lang.t(this, dayAr) + " · " + (Lang.on(this) ? "Period " + period : "الحصة " + AR[period]))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        put(dayAr, period, which == Ui.SUBJECTS.length ? -1 : which);
                        build();
                    }
                }).show();
    }

    /** نص حصص النهارده للوحة الرئيسية */
    public static String todayText(android.app.Activity a) {
        try {
            int day = Days.todayIndex(a);
            if (day < 0) return a.getString(R.string.no_lessons_today);
            String dayAr = Days.names(a)[day];
            StringBuilder sb = new StringBuilder();
            for (int p = 1; p <= PERIODS; p++) {
                int sub = new JSONObject(Prefs.p(a).getString("schedule", "{}")).optInt(dayAr + ":" + p, -1);
                if (sub < 0 || sub >= Ui.SUBJECTS.length) continue;
                if (sb.length() > 0) sb.append("\n");
                sb.append(Lang.on(a) ? "Period " + p : "الحصة " + AR[p]).append(" — ").append(Lang.t(a, Ui.SUBJECTS[sub]));
            }
            return sb.length() > 0 ? sb.toString() : a.getString(R.string.no_lessons_today);
        } catch (Exception e) { return a.getString(R.string.no_lessons_today); }
    }
}
