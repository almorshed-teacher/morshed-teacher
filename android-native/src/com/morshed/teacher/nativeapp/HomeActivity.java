package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class HomeActivity extends Activity {
    public static boolean foreground = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_home);
        Ui.fonts(findViewById(android.R.id.content), this);

        ((TextView) findViewById(R.id.greeting)).setText(Ui.greeting(this));
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayLine());

        View.OnClickListener toSettings = new View.OnClickListener() {
            public void onClick(View v) { openSettings(); }
        };
        findViewById(R.id.btnSettings).setOnClickListener(toSettings);
        findViewById(R.id.bannerBtn).setOnClickListener(toSettings);

        View.OnClickListener soon = new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(HomeActivity.this, getString(R.string.soon)); }
        };
        int[] tiles = { R.id.btnClasses, R.id.btnSchedule, R.id.cardDist, R.id.cardBooks,
                R.id.cardPrep, R.id.cardPerf, R.id.cardAssess, R.id.cardRasd };
        for (int i = 0; i < tiles.length; i++) findViewById(tiles[i]).setOnClickListener(soon);
    }

    private void openSettings() {
        try { startActivity(new Intent(this, SettingsActivity.class)); } catch (Exception e) { }
    }

    private void refresh() {
        String name = Prefs.name(this);
        TextView tv = (TextView) findViewById(R.id.userName);
        tv.setText(name.length() == 0 ? "أستاذ" : "أستاذ - " + name);
        ((TextView) findViewById(R.id.greeting)).setText(Ui.greeting(this));
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayLine());
        findViewById(R.id.banner).setVisibility(Perms.critical(this) ? View.GONE : View.VISIBLE);
    }

    /** أول مرة: يسأل الاسم عشان يظهر في الهيدر */
    private void askNameIfEmpty() {
        if (Prefs.name(this).length() > 0) return;
        if (Prefs.p(this).getBoolean("asked_name", false)) return;
        Prefs.p(this).edit().putBoolean("asked_name", true).apply();
        try {
            final EditText et = new EditText(this);
            et.setSingleLine(true);
            et.setTextDirection(View.TEXT_DIRECTION_RTL);
            et.setHint(R.string.s_name_hint);
            et.setTextSize(16f);
            et.setTypeface(Ui.typeface(this, false));
            LinearLayout box = new LinearLayout(this);
            int p = (int) (18 * getResources().getDisplayMetrics().density);
            box.setPadding(p, p / 2, p, 0);
            box.addView(et, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            new AlertDialog.Builder(this)
                    .setTitle("اسمك إيه؟")
                    .setMessage("هيظهر في هيدر التطبيق وفي الإعدادات")
                    .setView(box)
                    .setPositiveButton("حفظ", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            Prefs.setName(HomeActivity.this, et.getText().toString());
                            refresh();
                        }
                    })
                    .setNegativeButton("بعدين", null)
                    .show();
        } catch (Exception e) { }
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        refresh();
        askNameIfEmpty();
        AlarmScheduler.reschedule(this);
    }

    @Override
    protected void onPause() {
        foreground = false;
        super.onPause();
    }
}
