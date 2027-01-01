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

    /** بتبني شبكة الجدول جوه أي حاوية — بتستخدمها شاشة جدولك ولوحة الرئيسية */
    public static void buildInline(final android.app.Activity a, final LinearLayout host) {
        final float d = a.getResources().getDisplayMetrics().density;
        host.removeAllViews();

        TextView fill = new TextView(a);
        fill.setText(R.string.fill_schedule);
        fill.setGravity(Gravity.CENTER);
        fill.setTextSize(13);
        fill.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        fill.setTextColor(0xFF0E9E93);
        fill.setBackgroundResource(R.drawable.bg_fill_btn);
        fill.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_pencil, 0, 0, 0);
        fill.setCompoundDrawablePadding((int) (7 * d));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (40 * d));
        flp.bottomMargin = (int) (10 * d);
        fill.setLayoutParams(flp);
        fill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final String[] items = { a.getString(R.string.work_days_5), a.getString(R.string.work_days_6) };
                int cur = Prefs.workDays(a) == 6 ? 1 : 0;
                new AlertDialog.Builder(a).setTitle(R.string.work_days)
                        .setSingleChoiceItems(items, cur, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dlg, int which) {
                                Prefs.setWorkDays(a, which == 1 ? 6 : 5);
                                dlg.dismiss();
                                buildInline(a, host);
                            }
                        }).show();
            }
        });
        host.addView(fill);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        TextView corner = new TextView(a);
        corner.setText(R.string.period_day);
        corner.setTextSize(8.5f);
        corner.setGravity(Gravity.CENTER);
        corner.setTextColor(0xFF3F6E72);
        corner.setBackgroundResource(R.drawable.bg_cell_head);
        corner.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), (int) (34 * d)));
        head.addView(corner);
        for (int p = 1; p <= PERIODS; p++) {
            TextView c = new TextView(a);
            c.setText(Lang.on(a) ? String.valueOf(p) : AR[p]);
            c.setTextSize(8.5f);
            c.setGravity(Gravity.CENTER);
            c.setTextColor(0xFF3F6E72);
            c.setBackgroundResource(R.drawable.bg_cell_head);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (34 * d), 1f);
            lp.setMarginStart((int) (2 * d));
            c.setLayoutParams(lp);
            head.addView(c);
        }
        host.addView(head);

        final String[] names = Days.names(a);
        for (int day = 0; day < names.length; day++) {
            final String dayAr = names[day];
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = (int) (2 * d);
            row.setLayoutParams(rlp);

            TextView dn = new TextView(a);
            dn.setText(Days.name(a, day));
            dn.setTextSize(9);
            dn.setTypeface(Ui.typeface(a, Ui.W_BOLD));
            dn.setGravity(Gravity.CENTER);
            dn.setTextColor(0xFF0E2E36);
            dn.setBackgroundResource(R.drawable.bg_cell_head);
            dn.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), (int) (56 * d)));
            row.addView(dn);

            for (int p = 1; p <= PERIODS; p++) {
                final int pp = p;
                int sub = lessonOf(a, dayAr, p);
                TextView cell = new TextView(a);
                cell.setText(sub >= 0 && sub < Ui.SUBJECTS.length ? Lang.t(a, Ui.SUBJECTS[sub]) : "—");
                cell.setTextSize(sub >= 0 ? 8f : 11f);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(sub >= 0 ? 0xFF0E7C74 : 0xFF9AB6B3);
                cell.setBackgroundResource(R.drawable.bg_cell);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, (int) (56 * d), 1f);
                clp.setMarginStart((int) (2 * d));
                cell.setLayoutParams(clp);
                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { pickCell(a, dayAr, pp, host); }
                });
                row.addView(cell);
            }
            host.addView(row);
        }

        LinearLayout bell = new LinearLayout(a);
        bell.setOrientation(LinearLayout.HORIZONTAL);
        bell.setGravity(Gravity.CENTER_VERTICAL);
        bell.setPadding(0, (int) (12 * d), 0, (int) (6 * d));
        TextView bl = new TextView(a);
        bl.setText(R.string.bell_title);
        bl.setTextSize(13);
        bl.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        bl.setTextColor(0xFF0E2E36);
        bell.addView(bl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView bs = new TextView(a);
        bs.setText(ScheduleStore.bellOn(a) ? R.string.on : R.string.off);
        bs.setTextSize(11.5f);
        bs.setTextColor(ScheduleStore.bellOn(a) ? 0xFF00877E : 0xFF9AB6B3);
        bell.addView(bs);
        host.addView(bell);

        LinearLayout times = new LinearLayout(a);
        times.setOrientation(LinearLayout.HORIZONTAL);
        times.setGravity(Gravity.CENTER_VERTICAL);
        times.setPadding(0, (int) (4 * d), 0, (int) (4 * d));
        TextView tl = new TextView(a);
        tl.setText(R.string.times_title);
        tl.setTextSize(13);
        tl.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        tl.setTextColor(0xFF0E2E36);
        times.addView(tl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView tv = new TextView(a);
        tv.setText(R.string.coming_soon);
        tv.setTextSize(11);
        tv.setTextColor(0xFF9AB6B3);
        times.addView(tv);
        host.addView(times);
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
        box.removeAllViews();

        // «املأ جدولك»
        TextView fill = new TextView(this);
        fill.setText(R.string.fill_schedule);
        fill.setGravity(Gravity.CENTER);
        fill.setTextSize(14);
        fill.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        fill.setTextColor(0xFF00877E);
        fill.setBackgroundResource(R.drawable.bg_card_mint);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (44 * d));
        flp.bottomMargin = (int) (12 * d);
        fill.setLayoutParams(flp);
        fill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickDays(); }
        });
        box.addView(fill);

        // رأس الشبكة: اليوم + ٧ حصص
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setBackgroundResource(R.drawable.bg_cell_head);
        TextView corner = new TextView(this);
        corner.setText(R.string.period_day);
        corner.setTextSize(9);
        corner.setGravity(Gravity.CENTER);
        corner.setTextColor(0xFF3F6E72);
        corner.setLayoutParams(new LinearLayout.LayoutParams((int) (46 * d), (int) (34 * d)));
        head.addView(corner);
        for (int p = 1; p <= PERIODS; p++) {
            TextView t = new TextView(this);
            t.setText(Lang.on(this) ? String.valueOf(p) : AR[p]);
            t.setTextSize(9);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(0xFF3F6E72);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, (int) (34 * d), 1f));
            head.addView(t);
        }
        box.addView(head);

        String[] names = Days.names(this);
        for (int day = 0; day < names.length; day++) {
            final String dayAr = names[day];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = (int) (2 * d);
            row.setLayoutParams(rlp);

            TextView dn = new TextView(this);
            dn.setText(Days.name(this, day));
            dn.setTextSize(10);
            dn.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            dn.setGravity(Gravity.CENTER);
            dn.setTextColor(0xFF0E2E36);
            dn.setBackgroundResource(R.drawable.bg_cell_head);
            dn.setLayoutParams(new LinearLayout.LayoutParams((int) (46 * d), (int) (48 * d)));
            row.addView(dn);

            for (int p = 1; p <= PERIODS; p++) {
                int sub = lesson(dayAr, p);
                TextView cell = new TextView(this);
                cell.setText(sub >= 0 && sub < Ui.SUBJECTS.length
                        ? Lang.t(this, Ui.SUBJECTS[sub]) : "—");
                cell.setTextSize(sub >= 0 ? 8.5f : 12f);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(sub >= 0 ? 0xFF0E7C74 : 0xFF9AB6B3);
                cell.setBackgroundResource(R.drawable.bg_cell);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, (int) (48 * d), 1f);
                clp.setMarginStart((int) (2 * d));
                cell.setLayoutParams(clp);
                final int pp = p;
                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { pick(dayAr, pp); }
                });
                row.addView(cell);
            }
            box.addView(row);
        }

        // تنبيه الحصص
        LinearLayout bell = new LinearLayout(this);
        bell.setOrientation(LinearLayout.HORIZONTAL);
        bell.setGravity(Gravity.CENTER_VERTICAL);
        bell.setPadding(0, (int) (16 * d), 0, (int) (10 * d));
        TextView bl = new TextView(this);
        bl.setText(R.string.bell_title);
        bl.setTextSize(14);
        bl.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        bl.setTextColor(0xFF0E2E36);
        bell.addView(bl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView bs = new TextView(this);
        bs.setText(ScheduleStore.bellOn(this) ? R.string.on : R.string.off);
        bs.setTextSize(12);
        bs.setTextColor(ScheduleStore.bellOn(this) ? 0xFF00877E : 0xFF9AB6B3);
        bell.addView(bs);
        box.addView(bell);

        // مواعيد الحصص
        LinearLayout times = new LinearLayout(this);
        times.setOrientation(LinearLayout.HORIZONTAL);
        times.setGravity(Gravity.CENTER_VERTICAL);
        times.setPadding(0, (int) (6 * d), 0, (int) (10 * d));
        TextView tl = new TextView(this);
        tl.setText(R.string.times_title);
        tl.setTextSize(14);
        tl.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        tl.setTextColor(0xFF0E2E36);
        times.addView(tl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView tv = new TextView(this);
        tv.setText(R.string.coming_soon);
        tv.setTextSize(11.5f);
        tv.setTextColor(0xFF9AB6B3);
        times.addView(tv);
        box.addView(times);

        Ui.fonts(box, this);
        refreshLang(box);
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
