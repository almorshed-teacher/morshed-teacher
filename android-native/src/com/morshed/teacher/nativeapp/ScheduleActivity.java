package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** جدولك — المعلم بيدخل حصصه بنفسه (٥ أو ٦ أيام × ٧ حصص)، محفوظ ومتزامن */
public class ScheduleActivity extends BaseActivity {
    public static final int PERIODS = 7;
    private static final String[] AR = {"", "١", "٢", "٣", "٤", "٥", "٦", "٧"};

    private LinearLayout box;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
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
        try {
            return new JSONObject(Prefs.p(this).getString("schedule", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private void save(JSONObject d) {
        Prefs.p(this).edit().putString("schedule", d.toString()).apply();
        Sync.background(this);
    }

    /** مفتاح الحصة باسم اليوم — عشان يفضل سليم لو عدد الأيام اتغير */
    private int lesson(String dayAr, int period) {
        JSONObject d = data();
        int v = d.optInt(dayAr + ":" + period, Integer.MIN_VALUE);
        if (v != Integer.MIN_VALUE) return v;
        // توافق مع النسخ اللي فاتت: كانت بتحفظ برقم اليوم في وضع ٥ أيام
        int idx = dayAr.equals("الأحد") ? 0 : dayAr.equals("الاثنين") ? 1 : dayAr.equals("الثلاثاء") ? 2
                : dayAr.equals("الأربعاء") ? 3 : dayAr.equals("الخميس") ? 4 : -1;
        return idx >= 0 ? d.optInt(idx + ":" + period, -1) : -1;
    }

    private void put(String dayAr, int period, int sub) {
        JSONObject d = data();
        try {
            if (sub < 0) d.remove(dayAr + ":" + period);
            else d.put(dayAr + ":" + period, sub);
        } catch (Exception e) { }
        save(d);
    }

    private void build() {
        box.removeAllViews();

        String wd = Prefs.workDays(this) == 6
                ? getString(R.string.work_days_6) : getString(R.string.work_days_5);
        View head = Rows.add(this, box, R.drawable.ic_calendar,
                getString(R.string.work_days), wd, true);
        head.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickDays(); }
        });

        String[] names = Days.names(this);
        for (int day = 0; day < names.length; day++) {
            View dh = Rows.add(this, box, R.drawable.ic_grid, Days.name(this, day), "", false);
            dh.setBackgroundColor(0x00000000);
            for (int p = 1; p <= PERIODS; p++) {
                int sub = lesson(names[day], p);
                String val = sub >= 0 && sub < Ui.SUBJECTS.length
                        ? Lang.t(this, Ui.SUBJECTS[sub]) : getString(R.string.empty_period);
                final int dd = day, pp = p;
                View row = Rows.add(this, box, R.drawable.ic_book_green,
                        periodLabel(pp), val, true);
                row.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { pick(dd, pp); }
                });
            }
        }
        Ui.fonts(box, this);
        refreshLang(box);
    }

    private String periodLabel(int p) {
        return Lang.on(this) ? "Period " + p : "الحصة " + AR[p];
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
                })
                .show();
    }

    private void pick(final int day, final int period) {
        final String dayAr = Days.names(this)[day];
        final String[] items = new String[Ui.SUBJECTS.length + 1];
        for (int i = 0; i < Ui.SUBJECTS.length; i++) items[i] = Lang.t(this, Ui.SUBJECTS[i]);
        items[Ui.SUBJECTS.length] = getString(R.string.clear_period);
        new AlertDialog.Builder(this)
                .setTitle(Days.name(this, day) + " · " + periodLabel(period))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        put(dayAr, period, which == Ui.SUBJECTS.length ? -1 : which);
                        build();
                    }
                })
                .show();
    }

    /** نص مختصر لحصص النهارده — بيستخدمه لوحة الرئيسية */
    public static String todayText(Activity a) {
        try {
            int day = Days.todayIndex(a);
            if (day < 0) return a.getString(R.string.no_lessons_today);
            String dayAr = Days.names(a)[day];
            StringBuilder sb = new StringBuilder();
            for (int p = 1; p <= PERIODS; p++) {
                int sub = new JSONObject(Prefs.p(a).getString("schedule", "{}"))
                        .optInt(dayAr + ":" + p, -1);
                if (sub < 0 || sub >= Ui.SUBJECTS.length) continue;
                if (sb.length() > 0) sb.append("\n");
                sb.append(Lang.on(a) ? "Period " + p : "الحصة " + AR[p])
                        .append(" — ").append(Lang.t(a, Ui.SUBJECTS[sub]));
            }
            return sb.length() > 0 ? sb.toString() : a.getString(R.string.no_lessons_today);
        } catch (Exception e) {
            return a.getString(R.string.no_lessons_today);
        }
    }
}
