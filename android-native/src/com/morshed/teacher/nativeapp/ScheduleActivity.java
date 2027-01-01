package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** جدولك — المعلم بيدخل حصصه بنفسه (٥ أيام × ٧ حصص)، محفوظ ومتزامن */
public class ScheduleActivity extends Activity {
    public static final String[] DAYS = {"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء"};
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

    private void build() {
        box.removeAllViews();
        JSONObject d = data();
        for (int day = 0; day < DAYS.length; day++) {
            View head = Rows.add(this, box, R.drawable.ic_calendar, DAYS[day], "", false);
            head.setBackgroundColor(0x00000000);
            for (int p = 1; p <= PERIODS; p++) {
                int sub = d.optInt(day + ":" + p, -1);
                String val = sub >= 0 && sub < Ui.SUBJECTS.length ? Ui.SUBJECTS[sub] : "فاضي";
                final int dd = day, pp = p;
                View row = Rows.add(this, box, R.drawable.ic_book_green,
                        "الحصة " + AR[p], val, true);
                row.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { pick(dd, pp); }
                });
            }
        }
        Ui.fonts(box, this);
    }

    private void pick(final int day, final int period) {
        final String[] items = new String[Ui.SUBJECTS.length + 1];
        System.arraycopy(Ui.SUBJECTS, 0, items, 0, Ui.SUBJECTS.length);
        items[Ui.SUBJECTS.length] = "مسح الحصة";
        new AlertDialog.Builder(this)
                .setTitle(DAYS[day] + " · الحصة " + AR[period])
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        JSONObject d = data();
                        try {
                            if (which == Ui.SUBJECTS.length) d.remove(day + ":" + period);
                            else d.put(day + ":" + period, which);
                            Prefs.p(ScheduleActivity.this).edit()
                                    .putString("schedule", d.toString()).apply();
                        } catch (Exception e) { }
                        build();
                        Sync.background(ScheduleActivity.this);
                    }
                })
                .show();
    }

    /** نص مختصر لحصص النهارده — بيستخدمه لوحة الرئيسية */
    public static String todayText(Activity a) {
        try {
            java.util.Calendar c = java.util.Calendar.getInstance();
            int dow = c.get(java.util.Calendar.DAY_OF_WEEK); // 1=Sunday .. 7=Saturday
            int day = -1;
            if (dow == java.util.Calendar.SATURDAY) day = 0;
            else if (dow == java.util.Calendar.SUNDAY) day = 1;
            else if (dow == java.util.Calendar.MONDAY) day = 2;
            else if (dow == java.util.Calendar.TUESDAY) day = 3;
            else if (dow == java.util.Calendar.WEDNESDAY) day = 4;
            if (day < 0) return "مفيش حصص النهاردة";
            JSONObject d = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
            StringBuilder sb = new StringBuilder();
            for (int p = 1; p <= PERIODS; p++) {
                int sub = d.optInt(day + ":" + p, -1);
                if (sub < 0 || sub >= Ui.SUBJECTS.length) continue;
                if (sb.length() > 0) sb.append("\n");
                sb.append("الحصة ").append(AR[p]).append(" — ").append(Ui.SUBJECTS[sub]);
            }
            return sb.length() > 0 ? sb.toString() : "مفيش حصص النهاردة";
        } catch (Exception e) {
            return "مفيش حصص النهاردة";
        }
    }
}
